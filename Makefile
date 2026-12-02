# Runlist API tests. `make help` lists the commands; docs/RUNNING.md explains them.
# Java targets find a JDK 21+ themselves (scripts/find-java.sh); the dev stack needs Docker.
SHELL := /bin/bash
JAVA_HOME := $(shell scripts/find-java.sh)
export JAVA_HOME
MVNW := ./mvnw -B -ntp
REPORT := target/site/allure-maven-plugin/index.html

.DEFAULT_GOAL := help
.PHONY: help env stack-up stack-down stack-status stack-reset sweep \
        test smoke regression full green area admin framework report serve open \
        pipeline act act-list clean

help: ## List the commands
	@grep -E '^[a-z-]+:.*##' $(MAKEFILE_LIST) | awk -F':.*## ' '{printf "  \033[36m%-13s\033[0m %s\n", $$1, $$2}'

env: ## Create .env, taking the admin credentials from ../restapi-spring-runlist/.env
	@test ! -f .env || { echo ".env already exists"; exit 1; }
	@{ echo "# Local settings (git-ignored). See .env.example."; \
	   grep -E '^BASE_URL=' .env.example; \
	   grep -E '^APP_ADMIN_(USERNAME|PASSWORD)=' ../restapi-spring-runlist/.env 2>/dev/null || grep -E '^APP_ADMIN_' .env.example; } > .env
	@chmod 600 .env && echo "Created .env (admin password copied, not shown)."

# ---- dev stack ---------------------------------------------------------------------------------
stack-up: ## Start the local dev stack (DB + API in Docker), or reuse it if it's running
	scripts/dev-stack.sh up

stack-down: ## Stop the dev stack (keeps the data)
	scripts/dev-stack.sh down

stack-status: ## Show the dev stack and whether the API answers
	scripts/dev-stack.sh status

stack-reset: ## Reload the seed and restart the API (removes admin test rows too)
	scripts/dev-stack.sh reset

sweep: ## Delete leftover test users of interrupted runs (dev DB only)
	scripts/dev-stack.sh sweep

# ---- tests -------------------------------------------------------------------------------------
test: ## Everything but the opt-in admin tests (the default run)
	$(MVNW) clean test

smoke: ## p1: every H1 (each endpoint's happy path)
	$(MVNW) clean test -Dgroups=p1

regression: ## p1 + p2: every build
	$(MVNW) clean test -Dgroups='p1 | p2'

full: ## Everything, admin included (needs APP_ADMIN_PASSWORD; leaves catalog rows)
	$(MVNW) clean test -DexcludedGroups=

green: ## Everything except admin and the known API differences (docs/FINDINGS.md)
	$(MVNW) clean test -DexcludedGroups='admin | known-issue'

area: ## One area: make area AREA=playlists (auth, account, users, tracks, catalog, cross…)
	$(MVNW) clean test -Dgroups=$(AREA)

admin: ## Only the admin tests (opt-in)
	$(MVNW) clean test -Dgroups=admin -DexcludedGroups=

framework: ## The framework's own tests (no API needed)
	$(MVNW) clean test -Dgroups=framework

# ---- report ------------------------------------------------------------------------------------
report: ## Build the Allure 3 report from the last run (target/site/allure-maven-plugin)
	$(MVNW) allure:report
	@echo "Open: $(REPORT)"

serve: ## Build the Allure report and open it in a browser
	$(MVNW) allure:serve

open: ## Open the last built report
	open $(REPORT) 2>/dev/null || xdg-open $(REPORT)

# ---- pipeline ----------------------------------------------------------------------------------
pipeline: ## Run the CI pipeline locally: stack, tests, report, summary + quality gate
	scripts/pipeline.sh

act: ## Run the GitHub workflow itself locally with act (stack must be up); report lands in target/
	act workflow_dispatch -W .github/workflows/api-tests.yml \
	  --input groups="$(GROUPS_INPUT)" --input excluded_groups="admin" \
	  --env-file .env --bind

act-list: ## Show the workflow's jobs as act sees them
	act workflow_dispatch -W .github/workflows/api-tests.yml -l

clean: ## Delete build output and reports
	$(MVNW) clean
