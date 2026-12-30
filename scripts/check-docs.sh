#!/usr/bin/env bash
# Runs every documentation check of AGENTS.md: spec lint, strict use case validator,
# feature file checker and the PlantUML syntax check. Exits non-zero on the first error.
set -euo pipefail
cd "$(dirname "$0")/.."

# The AI Unified Process scripts ship with the aiup-core plugin; take its newest installed version.
skills=$(ls -d "$HOME"/.claude/plugins/cache/ai-unified-process-marketplace/aiup-core/*/skills 2>/dev/null | sort -V | tail -1)
[ -n "$skills" ] || { echo "aiup-core plugin not found" >&2; exit 2; }

python3 "$skills/spec-review/scripts/spec_lint.py" --docs docs | tail -1
python3 "$skills/spec-review/scripts/spec_lint.py" --docs docs --questions | tail -1
python3 "$skills/use-case-spec/scripts/validate_use_case.py" --strict docs/use_cases/UC-*.md | tail -1
python3 .agents/skills/cucumber-use-case-test/scripts/check_features.py | tail -1
plantuml -checkonly docs/use_cases.puml && echo "use_cases.puml: ok"
