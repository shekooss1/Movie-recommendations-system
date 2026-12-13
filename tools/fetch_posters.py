"""Fill posterUrl in the backend catalog with high-quality TMDB posters.

    pip install requests
    set TMDB_API_KEY=your_key          (PowerShell: $env:TMDB_API_KEY="your_key")
    python tools/fetch_posters.py --limit 300     (most popular first)
    python tools/fetch_posters.py                 (all movies)
Then restart Spring Boot. Safe to run again: it only fills empty rows.
"""
import argparse
import csv
import os
import re
import sys
import time
from pathlib import Path

import requests

CATALOG = Path(__file__).resolve().parents[1] / "backend/src/main/resources/catalog.csv"
IMAGE = "https://image.tmdb.org/t/p/w780"     # use /original for the biggest (much slower pages)


def clean(title):
    """'American President, The (Alt title)' -> 'The American President'"""
    title = re.sub(r"\s*\(.*?\)", "", title).strip()
    return re.sub(r"^(.*), (The|A|An)$", r"\2 \1", title)


def find_poster(session, key, title, year):
    params = {"query": clean(title)}
    headers = {}
    if len(key) > 40:                              # long v4 "read access token"
        headers["Authorization"] = f"Bearer {key}"
    else:
        params["api_key"] = key
    for extra in ({"year": year}, {}):             # retry without the year if nothing matches
        r = session.get("https://api.themoviedb.org/3/search/movie",
                        params={**params, **extra}, headers=headers, timeout=15)
        r.raise_for_status()
        for hit in r.json()["results"]:
            if hit.get("poster_path"):
                return IMAGE + hit["poster_path"]
    return ""


def save(rows):
    tmp = CATALOG.with_suffix(".tmp")
    with tmp.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=rows[0].keys())
        writer.writeheader()
        writer.writerows(rows)
    tmp.replace(CATALOG)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--limit", type=int, default=10**6)
    args = ap.parse_args()
    key = os.getenv("TMDB_API_KEY") or sys.exit("Set TMDB_API_KEY first (themoviedb.org > Settings > API)")

    with CATALOG.open(newline="", encoding="utf-8") as f:
        rows = list(csv.DictReader(f))
    todo = sorted((r for r in rows if not r["posterUrl"]), key=lambda r: int(r["popularityRank"]))[:args.limit]

    session = requests.Session()
    try:
        for i, row in enumerate(todo, 1):
            try:
                row["posterUrl"] = find_poster(session, key, row["title"], row["year"])
            except requests.RequestException as e:
                # don't print e itself: the URL inside it contains your API key
                code = getattr(e.response, "status_code", None)
                if code == 401:
                    sys.exit("TMDB rejected the key")
                print("skipped:", row["title"], code or type(e).__name__)
            if i % 100 == 0:
                save(rows)
                print(f"{i}/{len(todo)}")
            time.sleep(0.05)
    finally:
        save(rows)
    print("done:", sum(bool(r["posterUrl"]) for r in rows), "movies now have posters")


if __name__ == "__main__":
    main()
