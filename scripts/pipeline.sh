#!/usr/bin/env bash
# The GitHub workflow's steps, run on this machine against the local dev stack:
#   1. start the dev stack (or reuse it)   2. run the tests   3. build the Allure report
#   4. summarize and apply the quality gate (unexpected failures fail the run)
#
#   TEST_GROUPS="p1" TEST_EXCLUDED_GROUPS="admin" scripts/pipeline.sh
set -euo pipefail
cd "$(dirname "$0")/.."

TEST_GROUPS="${TEST_GROUPS:-}"
TEST_EXCLUDED_GROUPS="${TEST_EXCLUDED_GROUPS-admin}"
export JAVA_HOME="${JAVA_HOME:-$(scripts/find-java.sh)}"
MVN=(./mvnw -B -ntp)

step() { printf '\n\033[1;35m==> %s\033[0m\n' "$*"; }

step "1/4 Dev stack"
scripts/dev-stack.sh up

step "2/4 Tests (groups='${TEST_GROUPS}', excludedGroups='${TEST_EXCLUDED_GROUPS}')"
"${MVN[@]}" clean test -Dgroups="$TEST_GROUPS" -DexcludedGroups="$TEST_EXCLUDED_GROUPS" -Dmaven.test.failure.ignore=true

step "3/4 Allure report"
"${MVN[@]}" allure:report
echo "Report: file://$PWD/target/site/allure-maven-plugin/index.html  (or: make serve)"

step "4/4 Summary and quality gate"
python3 scripts/results-summary.py target/allure-results ${FAIL_ON_KNOWN_ISSUES:+--fail-on-known-issues}
