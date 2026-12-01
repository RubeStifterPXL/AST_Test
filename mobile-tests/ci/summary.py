#!/usr/bin/env python3
"""Markdown-samenvatting van het Cucumber JSON-rapport voor de GitHub job summary.

Gebruik: python3 ci/summary.py target/reports/cucumber.json "Android API 34" >> "$GITHUB_STEP_SUMMARY"

Toont totalen per scenario, elke gefaalde stap met de eerste regel van de fout en de user
story (@M..-tag), zodat je zonder de code te openen ziet wat faalt en waarom.
"""
import json
import os
import sys


def first_line(text, limit=220):
    text = (text or "").strip()
    line = text.splitlines()[0] if text else ""
    line = line.replace("|", "\\|")
    return line if len(line) <= limit else line[:limit] + "..."


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else "target/reports/cucumber.json"
    label = sys.argv[2] if len(sys.argv) > 2 else ""
    if not os.path.isfile(path):
        print(f"## ❌ QAcademy mobile tests {('- ' + label) if label else ''}\n")
        print("> Geen Cucumber-rapport gevonden: de build faalde vóór de tests (compilatie, emulator of Appium).\n")
        return

    with open(path, encoding="utf-8") as f:
        features = json.load(f)

    total = passed = failed = skipped = 0
    failures = []
    per_story = {}
    for feature in features:
        for scenario in feature.get("elements", []):
            if scenario.get("type") != "scenario":
                continue
            total += 1
            tags = [t["name"] for t in scenario.get("tags", [])]
            story = next((t[1:] for t in tags if t[1:2] in ("M", "E") and t[2:3].isalnum()), "-")
            statuses = [s.get("result", {}).get("status") for s in scenario.get("steps", [])]
            statuses += [h.get("result", {}).get("status") for h in scenario.get("before", []) + scenario.get("after", [])]
            stats = per_story.setdefault(story, [0, 0])
            if "failed" in statuses:
                failed += 1
                stats[1] += 1
                step = next((s for s in scenario.get("steps", []) if s.get("result", {}).get("status") == "failed"), None)
                hook = next((h for h in scenario.get("before", []) + scenario.get("after", [])
                             if h.get("result", {}).get("status") == "failed"), None)
                where = (step["keyword"].strip() + " " + step["name"]) if step else "hook"
                message = (step or hook or {}).get("result", {}).get("error_message", "")
                failures.append((story, scenario.get("name", ""), where, first_line(message)))
            elif all(s == "passed" for s in statuses if s):
                passed += 1
                stats[0] += 1
            else:
                skipped += 1

    status = "✅" if failed == 0 else "❌"
    print(f"## {status} QAcademy mobile tests {('- ' + label) if label else ''}\n")
    print("| Scenario's | Geslaagd | Gefaald | Overgeslagen/onvolledig |")
    print("|---|---|---|---|")
    print(f"| {total} | {passed} | {failed} | {skipped} |\n")
    print("| Story | Geslaagd | Gefaald |\n|---|---|---|")
    for story in sorted(per_story, key=lambda s: (s[0], int(s[1:]) if s[1:].isdigit() else 999)):
        ok, ko = per_story[story]
        print(f"| {story} | {ok} | {ko} |")
    print()
    if failures:
        print("### Gefaalde scenario's\n")
        print("| Story | Scenario | Stap | Fout |\n|---|---|---|---|")
        for story, name, where, message in failures:
            print(f"| {story} | {name.replace('|', '/')} | {where.replace('|', '/')} | {message} |")
        print()
    print("Rapporten: artifact `mobile-report-*` (Cucumber HTML/JSON, JUnit-XML, Appium-log) en "
          "`mobile-failures-*` (screenshot + page source per gefaald scenario). "
          "Bugrapporten: `bug-reports/mobile/`.")


if __name__ == "__main__":
    main()
