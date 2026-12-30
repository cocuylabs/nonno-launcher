#!/usr/bin/env python3
"""Rebuild Nonno's list of numbers reported to the FTC (plan 013), with no dependencies.

The main path (JC, 2026-12-29) is the CSV files on the FTC's page, read in the browser by scripts/ftc-browser.js:

  import FILE  Check the file that script downloads and write it as the app's list.

The API (fetch, build) is the fallback: it lags the page by a week or more and slows to about 1,000 pages an hour.

Two steps, because the FTC's API gives 50 reports a page and a month is about 250,000 reports:

  fetch  Download the days missing from the cache and keep, per day, only each number's report count and the
         states it was reported from. Nothing else of a report is kept (no city, no reporter's area code).
  build  Write app/src/main/res/raw/ftc_numbers.txt from the last DAYS cached days: the numbers reported
         MIN_REPORTS times or more from MIN_STATES states or more.

The API key comes from FTC_API_KEY, or else from ~/.config/nonno/ftc-api-key (an api.data.gov key, JC's; never
in the repo). It runs on JC's Mac once a month, before a release; nothing runs on GitHub (JC, 2026-12-29). The FTC does not verify
reports, so Nonno only warns about these numbers and never silences them (DECISIONS.md, 2026-12-29).
"""

import argparse
import datetime as dt
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

API = "https://api.ftc.gov/v0/dnc-complaints"
PAGE = 50
# The key's header says 20,000 an hour, but the API answers HTTP 429 near 1,000 an hour and then asks to wait up
# to an hour (2026-12-29). One page every 3.6 seconds stays under it: a month is about four hours, in the background.
PACE_SECONDS = 3.6
OUT = Path(__file__).resolve().parent.parent / "app/src/main/res/raw/ftc_numbers.txt"


def nanp(raw):
    """The 10 digits of a North American number, or None. Same rule as ReportedNumbers.key in the app."""
    digits = "".join(c for c in str(raw or "") if c.isdigit())
    if len(digits) == 11 and digits[0] == "1":
        digits = digits[1:]
    if len(digits) != 10 or digits[0] < "2" or digits[3] < "2":
        return None
    return digits


def get(params, key, retries=8):
    # The key goes in a header, so it never shows in a URL or a log.
    url = API + "?" + urllib.parse.urlencode(params)
    wait = 60
    for _ in range(retries):
        time.sleep(PACE_SECONDS)
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "nonno-build", "X-Api-Key": key}), timeout=60) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            if e.code != 429 and e.code < 500:
                raise
            reason = f"HTTP {e.code}"
            after = e.headers.get("Retry-After") if e.headers else None
            if after and after.isdigit():
                wait = max(wait, int(after))
        except (urllib.error.URLError, OSError) as e:
            # A reset or a timeout mid-answer (seen 2026-12-29) is the network, not a reason to stop.
            reason = type(e).__name__
        print(f"  waiting {wait}s ({reason})", file=sys.stderr, flush=True)
        time.sleep(wait)
        wait = min(wait * 2, 3600)
    raise RuntimeError("the FTC API kept refusing")


def fetch_day(day, key, deadline):
    counts = {}
    offset = 0
    while True:
        if time.time() > deadline:
            return None
        # The API wants the date in double quotes; without a date it mixes in broken rows.
        page = get({"created_date": f'"{day}"', "items_per_page": PAGE, "offset": offset}, key)
        rows = page.get("data") or []
        for row in rows:
            a = row.get("attributes") or {}
            number = nanp(a.get("company-phone-number"))
            if number is None:
                continue
            entry = counts.setdefault(number, [0, set()])
            entry[0] += 1
            state = (a.get("consumer-state") or "").strip()
            if state:
                entry[1].add(state)
        if len(rows) < PAGE:
            return {n: [c, sorted(s)] for n, (c, s) in counts.items()}
        offset += PAGE
        if offset % (PAGE * 20) == 0:
            print(f"  {day}: {offset} reports", file=sys.stderr, flush=True)


KEY_FILE = Path.home() / ".config/nonno/ftc-api-key"


def api_key():
    key = os.environ.get("FTC_API_KEY")
    if not key and KEY_FILE.exists():
        key = KEY_FILE.read_text().strip()
    return key


def cmd_fetch(args):
    key = api_key()
    if not key:
        sys.exit(f"no API key: set FTC_API_KEY or write it to {KEY_FILE}")
    cache = Path(args.cache)
    cache.mkdir(parents=True, exist_ok=True)
    deadline = time.time() + args.budget_minutes * 60
    today = dt.date.today()
    # Yesterday back: the FTC posts each weekday's file by about noon Eastern.
    for back in range(1, args.days + 1):
        day = (today - dt.timedelta(days=back)).isoformat()
        path = cache / f"{day}.json"
        if path.exists():
            continue
        print(f"fetching {day}", file=sys.stderr, flush=True)
        result = fetch_day(day, key, deadline)
        if result is None:
            print("time budget used; the rest waits for the next run", file=sys.stderr)
            return
        if not result:
            # Weekends come in Monday's file, and the API can lag the newest days: an empty day is asked again next
            # run instead of being kept as «no reports» (seen 2026-12-29).
            print(f"  {day}: nothing yet", file=sys.stderr, flush=True)
            continue
        path.write_text(json.dumps(result, separators=(",", ":")))
    for old in cache.glob("*.json"):
        if old.stem < (today - dt.timedelta(days=args.days + 7)).isoformat():
            old.unlink()


def cmd_build(args):
    cache = Path(args.cache)
    days = sorted(cache.glob("*.json"))[-args.days:]
    if len(days) < args.min_days:
        sys.exit(f"only {len(days)} days cached; need {args.min_days}")
    totals = {}
    for path in days:
        for number, (count, states) in json.loads(path.read_text()).items():
            entry = totals.setdefault(number, [0, set()])
            entry[0] += count
            entry[1].update(states)
    keep = sorted(n for n, (c, s) in totals.items() if c >= args.min_reports and len(s) >= args.min_states)
    first, last = days[0].stem, days[-1].stem
    with open(args.out, "w") as f:
        f.write(
            f"# Numbers reported to the FTC (Do Not Call reported calls data, ftc.gov/DNCData) {args.min_reports} or more"
            f" times from {args.min_states} or more states.\n"
        )
        f.write(
            f"# Unverified reports. From {first} to {last}, {len(days)} days. Rebuilt by scripts/ftc-numbers.py."
            " Nonno only warns.\n"
        )
        for n in keep:
            f.write(n + "\n")
    print(f"{len(keep)} numbers from {len(totals)} reported, {first} to {last}")


def cmd_import(args):
    """The browser's file: «# …» header lines, then number,reports,states. Only well-formed numbers go in."""
    lines = Path(args.file).read_text().splitlines()
    header = next((l for l in lines if l.startswith("#")), "")
    numbers = sorted({n for n in (nanp(l.split(",")[0]) for l in lines if l[:1].isdigit()) if n})
    if len(numbers) < args.min_numbers:
        sys.exit(f"only {len(numbers)} numbers; refusing to replace the list (need {args.min_numbers})")
    source = header.lstrip("# ").split(". Unverified")[0] if header else "the FTC page"
    with open(args.out, "w") as f:
        f.write(f"# Numbers reported to the FTC 3 or more times from 2 or more states. {source}.\n")
        f.write("# Unverified reports. Read in the browser by scripts/ftc-browser.js, written by scripts/ftc-numbers.py import. Nonno only warns.\n")
        for n in numbers:
            f.write(n + "\n")
    print(f"{len(numbers)} numbers written to {args.out}")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = p.add_subparsers(dest="cmd", required=True)
    f = sub.add_parser("fetch")
    f.add_argument("--cache", default="build/ftc-cache")
    f.add_argument("--days", type=int, default=30)
    f.add_argument("--budget-minutes", type=int, default=360)
    f.set_defaults(run=cmd_fetch)
    b = sub.add_parser("build")
    b.add_argument("--cache", default="build/ftc-cache")
    b.add_argument("--days", type=int, default=30)
    b.add_argument("--min-days", type=int, default=15)
    b.add_argument("--min-reports", type=int, default=3)
    b.add_argument("--min-states", type=int, default=2)
    b.add_argument("--out", default=str(OUT))
    b.set_defaults(run=cmd_build)
    i = sub.add_parser("import")
    i.add_argument("file")
    i.add_argument("--min-numbers", type=int, default=500)
    i.add_argument("--out", default=str(OUT))
    i.set_defaults(run=cmd_import)
    args = p.parse_args()
    args.run(args)


if __name__ == "__main__":
    main()
