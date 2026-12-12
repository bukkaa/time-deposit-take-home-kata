#!/usr/bin/env bash
# PreToolUse hook: reads the tool call from stdin and blocks `git commit` while the build is red.
command=$(grep -oE '"command"[[:space:]]*:[[:space:]]*"(\\.|[^"\\])*"')
grep -qE 'git(\.exe)?[[:space:]]([^;&|]*[[:space:]])?commit($|[^[:alnum:]_-])' <<<"$command" || exit 0

if output=$(bash "$(dirname "$0")/check.sh" 2>&1); then
    cat <<'JSON'
{"hookSpecificOutput":{"hookEventName":"PreToolUse","additionalContext":"Build and tests are green. Before committing, complete the acceptance checklist of the pre-commit-check skill if you have not done it for this change."}}
JSON
else
    {
        echo "$output"
        echo "Commit blocked: the build or tests failed. Fix them, then run the pre-commit-check skill, including its checklist."
    } >&2
    exit 2
fi
