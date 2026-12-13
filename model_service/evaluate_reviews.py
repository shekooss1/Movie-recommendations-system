"""Test fake-review detection.
   python evaluate_reviews.py                 unseen test split of your dataset
   python evaluate_reviews.py my_cases.csv    your own CSV with columns text,label (1=fake, 0=real)
"""
import sys
from collections import Counter

import pandas as pd
from fastapi.testclient import TestClient
from sklearn.model_selection import train_test_split

from main import app

if len(sys.argv) > 1:
    data = pd.read_csv(sys.argv[1])
else:
    full = pd.read_csv("ML/fake_review/fake_reviews_dataset.csv")
    # same split as the notebook, so these rows were never used for training
    _, data = train_test_split(full, test_size=0.2, random_state=0, stratify=full["label"])
    data = data.sample(300, random_state=1)

results = Counter()
with TestClient(app) as client:
    for text, label in zip(data["text"], data["label"]):
        body = client.post("/predict-review", json={"text": str(text)[:2000]}).json()
        results[(int(label), body["decision"])] += 1

for label, name in ((0, "REAL"), (1, "FAKE")):
    total = sum(v for (l, _), v in results.items() if l == label)
    print(f"{name} ({total}):", {d: f"{results[(label, d)] / max(total, 1):.1%}" for d in ("PUBLISH", "PENDING", "BLOCK")})
