import pytest
from fastapi.testclient import TestClient

from main import app


@pytest.fixture(scope="module")
def client():
    with TestClient(app) as c:      # `with` runs the lifespan (loads models)
        yield c


def test_health(client):
    assert client.get("/health").json() == {"status": "ok", "models_loaded": True}


def test_predict_ok(client):
    r = client.post("/predict-review", json={"text": "Great movie, loved the acting"})
    body = r.json()
    assert r.status_code == 200
    assert 0 <= body["score"] <= 1
    assert body["decision"] in ("PUBLISH", "PENDING", "BLOCK")


def test_predict_empty_text(client):
    assert client.post("/predict-review", json={"text": ""}).status_code == 422
    assert client.post("/predict-review", json={"text": "   "}).status_code == 422


def test_predict_very_long_text(client):
    assert client.post("/predict-review", json={"text": "a" * 5000}).status_code == 422


def test_recommend_no_history(client):
    r = client.post("/recommend", json={"history": [], "n": 5})
    assert r.status_code == 200
    assert r.json()["source"] == "popularity"
    assert len(r.json()["items"]) == 5


def test_recommend_with_history(client):
    hist = [1, 50, 260]
    r = client.post("/recommend", json={"history": hist, "genderI": 1, "ageI": 2, "occI": 4, "n": 10})
    body = r.json()
    assert r.status_code == 200
    assert body["source"] == "model"
    assert len(body["items"]) == 10 and len(set(body["items"])) == 10
    assert not set(body["items"]) & set(hist)


def test_recommend_bad_ids_fall_back(client):
    r = client.post("/recommend", json={"history": [999999, -3], "n": 5})
    assert r.json()["source"] == "popularity"


def test_recommend_bad_demographics(client):
    assert client.post("/recommend", json={"history": [1], "ageI": 99}).status_code == 422


@pytest.mark.parametrize("text", [
    "ojowrnbgowrngowrnfiwrnifnrwifbqwrijgbqwrigniwr", "asdkj qwe zxc", "!!!! 12345",
    "good good good good good good good good"])
def test_junk_is_blocked(client, text):
    assert client.post("/predict-review", json={"text": text}).json()["decision"] == "BLOCK"


@pytest.mark.parametrize("text", ["good", "فيلم رائع جدا"])
def test_unjudgeable_goes_to_moderator(client, text):
    assert client.post("/predict-review", json={"text": text}).json()["decision"] == "PENDING"


def test_recommend_respects_exclude(client):
    first = client.post("/recommend", json={"history": [1], "n": 5}).json()["items"]
    again = client.post("/recommend", json={"history": [1], "exclude": first, "n": 5}).json()["items"]
    assert not set(first) & set(again)
