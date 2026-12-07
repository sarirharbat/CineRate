#!/usr/bin/env python3
"""
CineRate - downloads real movies from TMDB ONCE and saves them in
CineRateService/src/main/resources/tmdb-movies.json.

The service reads that file when it fills an empty database, so the
application never needs internet access or the TMDB key at runtime.
The key is only given on the command line: it is never saved in a file.

Usage (from the root of the project):
    python3 tools/tmdb_download.py YOUR_TMDB_KEY

YOUR_TMDB_KEY can be the "API Key" (short) or the "API Read Access Token" (long).
Optional second argument: the number of movies to keep (default 1200).

Movie data and posters come from TMDB (https://www.themoviedb.org).
This product uses the TMDB API but is not endorsed or certified by TMDB.
"""

import json
import os
import ssl
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

API = "https://api.themoviedb.org/3"
POSTER_BASE = "https://image.tmdb.org/t/p/w342"
OUTPUT = os.path.join("CineRateService", "src", "main", "resources", "tmdb-movies.json")
MAX_CAST = 5
MAX_KEYWORDS = 6


def fetch(path, key, params=None):
    """GET a TMDB url and return the JSON answer (with a few retries)."""
    params = dict(params or {})
    headers = {"Accept": "application/json"}
    if len(key) > 40:
        headers["Authorization"] = "Bearer " + key  # API Read Access Token
    else:
        params["api_key"] = key  # API Key
    url = API + path + "?" + urllib.parse.urlencode(params)
    for attempt in range(5):
        try:
            return fetch_url(url, headers)
        except urllib.error.HTTPError as error:
            if error.code == 401:
                sys.exit("TMDB refused the key (401). Check that you copied it completely.")
            if error.code == 404:
                return None
            time.sleep(1 + attempt)  # 429 (too many requests) or server error: wait and retry
        except (urllib.error.URLError, OSError, ValueError):
            time.sleep(1 + attempt)
    print("  giving up on " + path)
    return None


def fetch_url(url, headers):
    try:
        request = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(request, timeout=20) as answer:
            return json.loads(answer.read().decode("utf-8"))
    except urllib.error.URLError as error:
        if not isinstance(error.reason, ssl.SSLError):
            raise
        # Some Python installations on macOS have no SSL certificates: use curl instead
        command = ["curl", "-sS", "--fail", "--max-time", "20"]
        for name, value in headers.items():
            command += ["-H", name + ": " + value]
        result = subprocess.run(command + [url], capture_output=True, text=True)
        if result.returncode != 0:
            if "401" in result.stderr:
                raise urllib.error.HTTPError(url, 401, "Unauthorized", None, None)
            raise urllib.error.URLError(result.stderr)
        return json.loads(result.stdout)


def main():
    if len(sys.argv) < 2:
        sys.exit("Usage: python3 tools/tmdb_download.py YOUR_TMDB_KEY [number_of_movies]")
    key = sys.argv[1].strip()
    wanted = int(sys.argv[2]) if len(sys.argv) > 2 else 1200
    if not os.path.isdir(os.path.dirname(OUTPUT)):
        sys.exit("Run this script from the root of the CineRate project (the folder with docker-compose.yml).")

    # 1. The genre names (TMDB gives numbers in the lists)
    answer = fetch("/genre/movie/list", key, {"language": "en-US"})
    if not answer:
        sys.exit("Could not reach TMDB. Check your internet connection and try again.")
    genres = {g["id"]: g["name"] for g in answer["genres"]}

    # 2. The best-known movies (sorted by number of votes)
    print("Looking for the " + str(wanted) + " best-known movies...")
    ids = []
    page = 1
    while len(ids) < wanted * 1.15 and page <= 500:
        answer = fetch("/discover/movie", key, {
            "sort_by": "vote_count.desc", "include_adult": "false", "language": "en-US", "page": page})
        if not answer or not answer.get("results"):
            break
        for movie in answer["results"]:
            if movie["id"] not in ids:
                ids.append(movie["id"])
        page += 1

    # 3. The details of each movie: runtime, director, actors, keywords
    movies = []
    titles = set()
    for number, movie_id in enumerate(ids, start=1):
        if len(movies) >= wanted:
            break
        details = fetch("/movie/" + str(movie_id), key, {
            "language": "en-US", "append_to_response": "credits,keywords"})
        if not details:
            continue
        title = (details.get("title") or "").strip()
        date = details.get("release_date") or ""
        if not title or len(date) < 4 or not details.get("poster_path") or not details.get("overview"):
            continue
        if title.lower() in titles:  # we keep titles unique
            continue
        titles.add(title.lower())
        credits = details.get("credits") or {}
        director = next((p["name"] for p in credits.get("crew", []) if p.get("job") == "Director"), None)
        cast = [p["name"] for p in sorted(credits.get("cast", []), key=lambda p: p.get("order", 99))][:MAX_CAST]
        keywords = [k["name"] for k in (details.get("keywords") or {}).get("keywords", [])][:MAX_KEYWORDS]
        movies.append({
            "tmdbId": details["id"],
            "title": title,
            "year": int(date[:4]),
            "overview": details["overview"][:2000],
            "runtime": details.get("runtime") or 0,
            "posterUrl": POSTER_BASE + details["poster_path"],
            "genres": [g["name"] for g in details.get("genres", []) if g.get("name") in genres.values()],
            "director": director,
            "cast": cast,
            "keywords": keywords,
        })
        if number % 100 == 0:
            print("  " + str(len(movies)) + " movies ready...")
        time.sleep(0.03)  # stay far below TMDB's limit (about 40 requests per second)

    with open(OUTPUT, "w", encoding="utf-8") as output:
        json.dump({"source": "TMDB (https://www.themoviedb.org)", "movies": movies},
                  output, ensure_ascii=False, indent=1)
    print("Done: " + str(len(movies)) + " movies saved in " + OUTPUT)


if __name__ == "__main__":
    main()
