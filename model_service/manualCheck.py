# run while the server is up: python manual_check.py
import requests

BASE = "http://localhost:8000"
print(requests.get(f"{BASE}/health").json())
print(requests.post(f"{BASE}/predict-review", json={"text": "Great movie, loved it"}).json())
print(requests.post(f"{BASE}/recommend", json={"history": [1, 2, 3], "genderI": 1, "ageI": 2, "occI": 4, "n": 5}).json())
