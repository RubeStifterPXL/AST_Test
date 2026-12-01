#!/usr/bin/env python3
"""Koppelt Allure-resultaten aan de bugrapporten en maakt het rapport leesbaar zonder de code te openen.

Twee stappen:

  process   na elke testsuite, op haar eigen allure-results:
            - zet de laag (API, Web, Mobile) als parentSuite, zodat het gecombineerde rapport per laag ordent;
            - geeft elke issue-link (@Issue("WEB-BUG-01"), @issue=MOB-BUG-01, // @allure.link.issue=BUG-01)
              de URL van het bijbehorende bestand in bug-reports/ en de titel van de bug;
            - zet bij een rode test met zo'n link "[ID] titel van de bug" vóór de foutmelding.

  finalize  vlak voor het genereren van een rapport:
            - categories.json: "Gekende bug in de app" (rood, met bugrapport) vs. "Onverwacht rood";
            - environment.properties en executor.json (server, suite, link naar de GitHub Actions-run).

Gebruik:
  allure_bugs.py process  --layer Web --bugs-dir bug-reports --bugs-url <url naar bug-reports/> <results>
  allure_bugs.py finalize --env Server=https://... --env Suite=full --run-url <url> --run-name "run 12" <results>
  allure_bugs.py summary <results>    Markdown voor de job summary: per laag de totalen en elke rode test
                                      met zijn bugrapport (of "onverwacht").
"""
import argparse
import glob
import json
import os
import re

BUG_ID = re.compile(r"^((?:MOB-BUG|WEB-BUG|BUG|PERF)-\d+)\b")
KNOWN_BUG_MESSAGE = r"(?s)\[(?:MOB-BUG|WEB-BUG|BUG|PERF)-\d+\].*"


def index_bugs(bugs_dir):
    bugs = {}
    for path in sorted(glob.glob(os.path.join(bugs_dir, "*", "*.md"))):
        name = os.path.basename(path)
        m = BUG_ID.match(name)
        if not m or "-000-" in name:
            continue
        with open(path, encoding="utf-8") as f:
            first = next((line for line in f if line.startswith("# ")), "# " + m.group(1))
        title = re.sub(r"^" + re.escape(m.group(1)) + r"\s*[-–:]\s*", "", first[2:].strip())
        bugs[m.group(1)] = {"path": os.path.relpath(path, bugs_dir).replace(os.sep, "/"), "title": title}
    return bugs


def set_layer(result, layer):
    labels = result.setdefault("labels", [])
    old = {l["name"]: l["value"] for l in labels if l.get("name") in ("parentSuite", "suite", "subSuite")}
    chain = [v for v in (old.get("parentSuite"), old.get("suite"), old.get("subSuite")) if v]
    labels[:] = [l for l in labels if l.get("name") not in ("parentSuite", "suite", "subSuite")]
    for name, value in zip(("parentSuite", "suite", "subSuite"), [layer] + chain[:2]):
        labels.append({"name": name, "value": value})
    labels.append({"name": "epic", "value": layer})


def process(args):
    bugs = index_bugs(args.bugs_dir)
    base = args.bugs_url.rstrip("/")
    linked = unknown = 0
    for path in glob.glob(os.path.join(args.results, "*-result.json")):
        with open(path, encoding="utf-8") as f:
            result = json.load(f)
        set_layer(result, args.layer)
        found = []
        for link in result.get("links", []):
            if link.get("type") != "issue":
                continue
            raw = link.get("name") or link.get("url") or ""
            m = BUG_ID.match(raw.rsplit("#", 1)[-1].rsplit("/", 1)[-1])
            if not m or m.group(1) not in bugs:
                unknown += 1
                continue
            bug_id = m.group(1)
            bug = bugs[bug_id]
            link.update({"name": f"{bug_id}: {bug['title']}", "url": f"{base}/{bug['path']}"})
            found.append(bug_id)
        # Enkel bij een falende assertie (failed): een exception (broken) is geen bewijs van de bug.
        if found and result.get("status") == "failed":
            details = result.setdefault("statusDetails", {})
            prefix = " ".join(f"[{b}] {bugs[b]['title']}." for b in dict.fromkeys(found))
            details["message"] = f"{prefix} Gekende bug, zie het bugrapport.\n\n{details.get('message') or ''}".rstrip()
            linked += 1
        with open(path, "w", encoding="utf-8") as f:
            json.dump(result, f, ensure_ascii=False)
    print(f"allure-bugs: laag {args.layer}, {len(bugs)} bugrapporten, {linked} rode tests gekoppeld"
          + (f", {unknown} onbekende issue-links" if unknown else ""))


def finalize(args):
    os.makedirs(args.results, exist_ok=True)
    categories = [
        {"name": "Gekende bug in de app (met bugrapport)", "matchedStatuses": ["failed", "broken"],
         "messageRegex": KNOWN_BUG_MESSAGE},
        {"name": "Onverwacht rood: assertie faalt zonder bugrapport (onderzoeken)", "matchedStatuses": ["failed"],
         "messageRegex": r"(?s)(?!\[(?:MOB-BUG|WEB-BUG|BUG|PERF)-\d+\]).*"},
        {"name": "Testfout of omgeving (exception, geen assertie)", "matchedStatuses": ["broken"],
         "messageRegex": r"(?s)(?!\[(?:MOB-BUG|WEB-BUG|BUG|PERF)-\d+\]).*"},
    ]
    with open(os.path.join(args.results, "categories.json"), "w", encoding="utf-8") as f:
        json.dump(categories, f, ensure_ascii=False, indent=2)
    with open(os.path.join(args.results, "environment.properties"), "w", encoding="utf-8") as f:
        for item in args.env or []:
            key, _, value = item.partition("=")
            f.write(f"{key.replace(' ', '_')}={value}\n")
    if args.run_url:
        executor = {"name": "GitHub Actions", "type": "github", "url": args.run_url, "buildUrl": args.run_url,
                    "buildName": args.run_name or args.run_url, "reportName": args.report_name}
        with open(os.path.join(args.results, "executor.json"), "w", encoding="utf-8") as f:
            json.dump(executor, f, ensure_ascii=False)


def summary(args):
    results = []
    for path in glob.glob(os.path.join(args.results, "*-result.json")):
        with open(path, encoding="utf-8") as f:
            results.append(json.load(f))
    # Bij een retry (web, surefire) telt enkel de laatste poging per test
    latest = {}
    for r in results:
        key = r.get("historyId") or r.get("uuid")
        if key not in latest or r.get("stop", 0) > latest[key].get("stop", 0):
            latest[key] = r
    layers = {}
    for r in latest.values():
        layer = next((l["value"] for l in r.get("labels", []) if l.get("name") == "parentSuite"), "?")
        layers.setdefault(layer, []).append(r)
    print("## Volledige testsuite: overzicht\n")
    print("| Laag | Tests | Geslaagd | Rood: gekende bug | Rood: onverwacht | Overgeslagen |")
    print("|---|---|---|---|---|---|")
    red_rows = []
    for layer in sorted(layers, key=lambda x: ["API", "Web", "Mobile"].index(x) if x in ("API", "Web", "Mobile") else 9):
        rs = layers[layer]
        passed = sum(r.get("status") == "passed" for r in rs)
        skipped = sum(r.get("status") == "skipped" for r in rs)
        known = unexpected = 0
        for r in rs:
            if r.get("status") not in ("failed", "broken"):
                continue
            message = (r.get("statusDetails") or {}).get("message") or ""
            bug_links = [l for l in r.get("links", []) if l.get("type") == "issue" and l.get("url", "").startswith("http")]
            is_known = bool(re.match(KNOWN_BUG_MESSAGE, message))
            known += is_known
            unexpected += not is_known
            cause = ", ".join(f"[{l['name'].split(':')[0]}]({l['url']})" for l in bug_links) if is_known else \
                "**onverwacht**: " + message.strip().splitlines()[0][:150].replace("|", "/") if message.strip() else "**onverwacht**"
            red_rows.append(f"| {layer} | {r.get('name', '').replace('|', '/')} | {cause} |")
        print(f"| {layer} | {len(rs)} | {passed} | {known} | {unexpected} | {skipped} |")
    if red_rows:
        print("\n### Rode tests en hun oorzaak\n")
        print("| Laag | Test | Oorzaak |\n|---|---|---|")
        print("\n".join(red_rows))
    print("\nHet volledige rapport (Allure, één HTML-bestand) staat bij de artifacts van deze run.")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    p = sub.add_parser("process")
    p.add_argument("--layer", required=True)
    p.add_argument("--bugs-dir", default="bug-reports")
    p.add_argument("--bugs-url", required=True)
    p.add_argument("results")
    f = sub.add_parser("finalize")
    f.add_argument("--env", action="append")
    f.add_argument("--run-url")
    f.add_argument("--run-name")
    f.add_argument("--report-name", default="QAcademy TAS")
    f.add_argument("results")
    sm = sub.add_parser("summary")
    sm.add_argument("results")
    args = parser.parse_args()
    {"process": process, "finalize": finalize, "summary": summary}[args.command](args)


if __name__ == "__main__":
    main()
