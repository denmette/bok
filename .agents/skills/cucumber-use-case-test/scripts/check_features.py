#!/usr/bin/env python3
"""Checks the Gherkin feature files of the use cases against the AI Unified Process specifications.

Usage: python3 check_features.py [--docs docs] [--features src/test/resources/features] [--only UC-009] [--strict]

ERROR  the feature file does not trace to its use case (name, tag, title, a tag of a flow, rule or requirement
       the use case does not have, an FR tag, an Obsolete use case)
WARN   a gap or a wording problem (an alternative flow or business rule without a scenario, no main success
       scenario, a word from the Avoid column of the glossary, user interface detail in a step)
INFO   the use case is not yet Approved

Exit code 1 on an ERROR, or on a WARN with --strict. Reads files only; writes nothing.
"""
import argparse
import pathlib
import re
import sys

STEP = re.compile(r"^\s*(Given|When|Then|And|But|\*)\s+(.*)$")
UI_DETAIL = re.compile(r"\b(click|clicks|clicked|button|text ?field|input field|checkbox|dropdown|xpath|css|"
                       r"selector|id=|url|route)\b", re.I)
KNOWN_TAGS = {"@wip"}


def read_use_cases(docs):
    names = {}
    for line in (docs / "use_cases.puml").read_text(encoding="utf-8").splitlines():
        m = re.search(r'usecase\s+"(UC-\d{3})\\n([^"]+)"', line)
        if m:
            names[m.group(1)] = m.group(2).strip()
    specs = {}
    for path in docs.glob("use_cases/**/UC-*.md"):
        m = re.match(r"(UC-\d{3})-", path.name)
        if not m:
            continue
        text = path.read_text(encoding="utf-8")
        status = re.search(r"^\*\*Status:\*\*\s*(\w+)", text, re.M)
        reqs = re.search(r"^\*\*Requirements:\*\*\s*(.*)$", text, re.M)
        specs[m.group(1)] = {
            "path": path,
            "status": status.group(1) if status else "",
            "flows": set(re.findall(r"^###\s+(A\d+):", text, re.M)),
            "rules": set(re.findall(r"^###\s+(BR-\d{3})\b", text, re.M)),
            "requirements": set(re.findall(r"\b((?:NFR|C)-\d{3})\b", reqs.group(1))) if reqs else set(),
        }
    return names, specs


def read_avoid_words(docs):
    glossary = docs / "glossary.md"
    words = {}
    if not glossary.exists():
        return words
    for line in glossary.read_text(encoding="utf-8").splitlines():
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cells) == 3 and cells[0] not in ("Term", "") and not set(cells[0]) <= set("-"):
            for word in filter(None, (w.strip() for w in cells[2].split(","))):
                words[word] = cells[0]
    return words


def parse_feature(path):
    """Returns the feature tags, the feature title, and the scenarios with their tags and steps."""
    feature_tags, title, scenarios, pending = [], None, [], []
    current = None
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if line.startswith("#") or not line:
            continue
        if line.startswith("@"):
            pending += line.split()
        elif line.startswith("Feature:"):
            feature_tags, pending = pending, []
            title = line[len("Feature:"):].strip()
        elif re.match(r"(Scenario|Scenario Outline|Scenario Template|Example):", line):
            current = {"name": line.split(":", 1)[1].strip(), "line": number, "tags": pending, "steps": []}
            scenarios.append(current)
            pending = []
        elif line.startswith("Examples:"):
            if current is not None:
                current["tags"] = current["tags"] + pending
            pending = []
        elif line.startswith("Background:"):
            current = None
        elif current is not None and STEP.match(raw):
            current["steps"].append((number, STEP.match(raw).group(2)))
    return feature_tags, title, scenarios


def check(args):
    docs, features = pathlib.Path(args.docs), pathlib.Path(args.features)
    names, specs = read_use_cases(docs)
    avoid = read_avoid_words(docs)
    findings = []

    def add(severity, path, line, message):
        findings.append((severity, f"{path}:{line}", message))

    for path in sorted(features.glob("**/*.feature")):
        m = re.match(r"(UC-\d{3})-(.+)\.feature$", path.name)
        if not m:
            add("ERROR", path, 1, "file name is not UC-XXX-<use-case-name>.feature")
            continue
        uc, slug = m.group(1), m.group(2)
        if args.only and uc != args.only:
            continue
        spec = specs.get(uc)
        if spec is None:
            add("ERROR", path, 1, f"{uc} has no specification under {docs}/use_cases/")
            continue
        name = names.get(uc, "")
        expected_slug = name.lower().replace(" ", "-")
        if slug != expected_slug:
            add("ERROR", path, 1, f"file name should be {uc}-{expected_slug}.feature (name in the use case diagram)")
        if spec["status"] == "Obsolete":
            add("ERROR", path, 1, f"{uc} is Obsolete: it gets no tests")
        elif spec["status"] in ("Draft", "Reviewed"):
            add("INFO", path, 1, f"{uc} is {spec['status']}: its expected values may still change")

        feature_tags, title, scenarios = parse_feature(path)
        if f"@{uc}" not in feature_tags:
            add("ERROR", path, 1, f"the Feature has no @{uc} tag")
        if title != f"{uc} {name}":
            add("ERROR", path, 1, f'title should be "Feature: {uc} {name}"')

        tested_flows, tested_rules, main = set(), set(), False
        for sc in scenarios:
            flow_tags = []
            for tag in sc["tags"]:
                bare = tag[1:]
                if re.fullmatch(r"A\d+", bare):
                    flow_tags.append(bare)
                    if bare not in spec["flows"]:
                        add("ERROR", path, sc["line"], f"{tag}: {uc} has no alternative flow {bare}")
                    tested_flows.add(bare)
                elif re.fullmatch(r"BR-\d{3}", bare):
                    if bare not in spec["rules"]:
                        add("ERROR", path, sc["line"], f"{tag}: {uc} has no business rule {bare}")
                    tested_rules.add(bare)
                elif re.fullmatch(r"(NFR|C)-\d{3}", bare):
                    if bare not in spec["requirements"]:
                        add("ERROR", path, sc["line"], f"{tag} is not on the Requirements line of {uc}")
                elif re.fullmatch(r"FR-\d{3}", bare):
                    add("ERROR", path, sc["line"], f"{tag}: a use case realizes its FRs as a whole; no FR tags")
                elif re.fullmatch(r"UC-\d{3}", bare):
                    add("ERROR", path, sc["line"], f"{tag}: the use case tag belongs on the Feature only")
                elif tag not in KNOWN_TAGS:
                    add("WARN", path, sc["line"], f"{tag} is no AI Unified Process tag")
            if not flow_tags:
                main = True
            for number, text in sc["steps"]:
                unquoted = re.sub(r'"[^"]*"', '""', text)
                for word, term in avoid.items():
                    if re.search(rf"\b{re.escape(word)}\b", unquoted, re.I):
                        add("WARN", path, number, f'"{word}" is in the Avoid column of the glossary: say "{term}"')
                if UI_DETAIL.search(unquoted):
                    add("WARN", path, number, f"user interface detail in a step: {UI_DETAIL.search(unquoted).group(0)}")

        if not main:
            add("WARN", path, 1, "no scenario covers the Main Success Scenario (a scenario without a flow tag)")
        for flow in sorted(spec["flows"] - tested_flows):
            add("WARN", path, 1, f"alternative flow {flow} of {uc} has no scenario")
        for rule in sorted(spec["rules"] - tested_rules):
            add("WARN", path, 1, f"business rule {rule} of {uc} has no scenario")

    for severity, where, message in findings:
        print(f"{severity:5} {where}: {message}")
    counts = {s: sum(1 for f in findings if f[0] == s) for s in ("ERROR", "WARN", "INFO")}
    print(f"{counts['ERROR']} error(s), {counts['WARN']} warning(s), {counts['INFO']} info(s)")
    return 1 if counts["ERROR"] or (args.strict and counts["WARN"]) else 0


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--docs", default="docs")
    parser.add_argument("--features", default="src/test/resources/features")
    parser.add_argument("--only", help="check one use case, e.g. UC-009")
    parser.add_argument("--strict", action="store_true", help="fail on warnings too")
    sys.exit(check(parser.parse_args()))
