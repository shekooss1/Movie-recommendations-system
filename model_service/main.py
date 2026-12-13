import json
import os
from contextlib import asynccontextmanager
from pathlib import Path

os.environ.setdefault("TF_CPP_MIN_LOG_LEVEL", "2")

import keras
import numpy as np
import pandas as pd
import tensorflow as tf
from fastapi import FastAPI

from text_guard import check_text
from schema import RecommendRequest, RecommendResponse, ReviewRequest, ReviewResponse

ART = Path(os.getenv("ARTIFACTS_DIR", Path(__file__).parent / "artifacts"))
HIST_LEN = 30
models = {}  # filled once at startup


@asynccontextmanager
async def lifespan(app: FastAPI):
    models["review"] = keras.models.load_model(ART / "fake_review.keras")
    vectorizer = next(l for l in models["review"].layers if isinstance(l, keras.layers.TextVectorization))
    models["vocab"] = set(vectorizer.get_vocabulary()) - {"", "[UNK]"}
    models["config"] = json.loads((ART / "config.json").read_text())

    sig = tf.saved_model.load(str(ART / "user_tower")).signatures["serving_default"]
    models["sig"] = sig
    models["has_user_input"] = "user" in sig.structured_input_signature[1]

    models["movie_vectors"] = np.load(ART / "movie_vectors.npy")  # row i = modelIdx i (row 0 = padding)
    catalog = pd.read_csv(ART / "catalog.csv")
    models["popular"] = catalog.sort_values("popularityRank")["modelIdx"].tolist()
    models["n_movies"] = len(catalog)
    yield
    models.clear()


app = FastAPI(lifespan=lifespan)


@app.get("/health")
def health():
    return {"status": "ok", "models_loaded": "review" in models}


@app.post("/predict-review", response_model=ReviewResponse)
def predict_review(req: ReviewRequest):
    blocked = check_text(req.text, models["vocab"])
    if blocked:
        decision, reason = blocked
        return ReviewResponse(score=None, decision=decision, reason=reason)

    score = float(models["review"](tf.constant([req.text]), training=False).numpy()[0][0])
    cfg = models["config"]
    if score >= cfg["t_block"]:
        decision = "BLOCK"
    elif score >= cfg["t_pending"]:
        decision = "PENDING"
    else:
        decision = "PUBLISH"
    reason = None if decision == "PUBLISH" else "model"
    return ReviewResponse(score=score, decision=decision, reason=reason)


@app.post("/recommend", response_model=RecommendResponse)
def recommend(req: RecommendRequest):
    n_movies = models["n_movies"]
    history = [i for i in req.history if 1 <= i <= n_movies][-HIST_LEN:]

    seen = {i for i in req.exclude if 1 <= i <= n_movies} | set(history)

    # no usable history -> popularity fallback
    if not history:
        popular = [i for i in models["popular"] if i not in seen]
        return RecommendResponse(items=popular[: req.n], source="popularity")

    padded = [0] * (HIST_LEN - len(history)) + history
    feed = {
        "history": tf.constant([padded], tf.int32),
        "gender": tf.constant([req.genderI], tf.int32),
        "age": tf.constant([req.ageI], tf.int32),
        "occupation": tf.constant([req.occI], tf.int32),
    }
    if models["has_user_input"]:          # old tower still expects a user id; 0 = unknown
        feed["user"] = tf.constant([0], tf.int32)

    user_vec = list(models["sig"](**feed).values())[0].numpy()[0]
    scores = models["movie_vectors"][1:] @ user_vec      # score of modelIdx 1..N
    scores[np.array(sorted(seen)) - 1] = -np.inf         # never repeat liked or rated movies
    top = np.argsort(-scores)[: req.n] + 1
    return RecommendResponse(items=[int(i) for i in top], source="model")
