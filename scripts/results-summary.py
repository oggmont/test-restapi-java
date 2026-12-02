#!/usr/bin/env python3
"""Summarizes target/allure-results as Markdown and works as the suite's quality gate.

    python3 scripts/results-summary.py [results-dir] [--fail-on-known-issues]

Prints totals, a table per area (Allure epic) and the failing cases, split into known API
differences (tag known-issue, see docs/FINDINGS.md) and unexpected failures. In GitHub Actions the
Markdown is also appended to the job summary.

Exit code: 1 when a test failed or broke that isn't a known difference (or any failure with
--fail-on-known-issues), 2 when there are no results, else 0.
"""
import collections
import glob
import json
import os
import sys
import xml.etree.ElementTree as ET

args = [a for a in sys.argv[1:] if not a.startswith("--")]
fail_on_known = "--fail-on-known-issues" in sys.argv
results_dir = args[0] if args else "target/allure-results"

results = []
for path in glob.glob(os.path.join(results_dir, "*-result.json")):
    with open(path, encoding="utf-8") as f:
        results.append(json.load(f))

# Failures JUnit saw but Allure didn't (a class whose setup failed never gets an Allure result).
surefire_dir = os.path.join(os.path.dirname(os.path.abspath(results_dir)), "surefire-reports")
surefire_failed = []
for path in glob.glob(os.path.join(surefire_dir, "TEST-*.xml")):
    for case in ET.parse(path).getroot().iter("testcase"):
        problem = case.find("failure") if case.find("failure") is not None else case.find("error")
        if problem is not None:
            surefire_failed.append((case.get("classname", "?").rsplit(".", 1)[-1], case.get("name", "?"),
                                    (problem.get("message") or "").strip()))

if not results and not surefire_failed:
    print(f"No results in {results_dir}. Did the tests run?")
    sys.exit(2)

def labels(result, name):
    return [l["value"] for l in result.get("labels", []) if l["name"] == name]

ICON = {"passed": "✅", "failed": "❌", "broken": "💥", "skipped": "⏭️", "unknown": "❔"}
totals = collections.Counter(r["status"] for r in results)
by_epic = collections.defaultdict(collections.Counter)
known, unexpected = [], []
for r in results:
    epic = (labels(r, "epic") or ["(framework)"])[0]
    by_epic[epic][r["status"]] += 1
    if r["status"] in ("failed", "broken"):
        issue = (labels(r, "issue") or [""])[0] or next(
            (l["name"] for l in r.get("links", []) if l.get("type") == "issue"), "")
        item = (epic, r.get("name", "?"), issue, (r.get("statusDetails") or {}).get("message", "").strip())
        (known if "known-issue" in labels(r, "tag") else unexpected).append(item)

out = ["## Runlist API tests (dev)", ""]
out.append(" · ".join(f"{ICON[s]} {s} **{totals[s]}**" for s in ("passed", "failed", "broken", "skipped") if totals[s]))
out.append(f"\nTotal: **{len(results)}**\n")
out += ["| Area | ✅ | ❌ | 💥 | ⏭️ |", "|---|---:|---:|---:|---:|"]
for epic in sorted(by_epic):
    c = by_epic[epic]
    out.append(f"| {epic} | {c['passed']} | {c['failed']} | {c['broken']} | {c['skipped']} |")

def table(title, items):
    if not items:
        return []
    lines = ["", f"### {title} ({len(items)})", "", "| Area | Case | Finding |", "|---|---|---|"]
    for epic, name, issue, _ in sorted(items):
        lines.append(f"| {epic} | {name} | {issue} |")
    return lines

# setup failures and anything else Allure didn't record
missing_from_allure = len(surefire_failed) - len(known) - len(unexpected)
if missing_from_allure > 0:
    names = {name for _, name, _, _ in known + unexpected}
    for cls, name, message in surefire_failed:
        if name not in names and len(unexpected) < len(surefire_failed) - len(known):
            unexpected.append(("(setup)", f"{cls} {name}", "", message))

out += table("Known API differences (docs/FINDINGS.md)", known)
out += table("Unexpected failures", unexpected)
if unexpected:
    out += ["", "<details><summary>Messages</summary>", ""]
    for epic, name, _, message in sorted(unexpected):
        out += [f"**{name}**", "```", message[:1500], "```"]
    out += ["</details>"]

markdown = "\n".join(out) + "\n"
print(markdown)
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
        f.write(markdown)

if unexpected or (fail_on_known and known):
    print(f"Quality gate: FAILED ({len(unexpected)} unexpected, {len(known)} known differences)")
    sys.exit(1)
print(f"Quality gate: passed ({len(known)} known differences, see docs/FINDINGS.md)")
