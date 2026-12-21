SHELL := /bin/bash
.DEFAULT_GOAL := help

APP_DIR := app
GRADLE_IMAGE := gradle:8.12-jdk21
DOCKER_RUN := docker run --rm -v $(PWD)/$(APP_DIR):/workspace -w /workspace -p 8080:8080 $(GRADLE_IMAGE)
COMPOSE_DEV := docker compose --env-file .env.dev -f docker-compose.yml
COMPOSE_PROD := docker compose --env-file .env.prod -f docker-compose.prod.yml
PROFILE ?= dev

# Local mode requires Java + (Gradle wrapper or system Gradle).
# If Java is unavailable, fall back to Docker even when gradlew exists.
LOCAL_GRADLE := $(shell \
  if command -v java >/dev/null 2>&1 && [ -x "$(APP_DIR)/gradlew" ]; then echo "./gradlew"; \
  elif command -v java >/dev/null 2>&1 && command -v gradle >/dev/null 2>&1; then echo "gradle"; \
  else echo ""; fi)

.PHONY: help env up up-dev up-prod down stop logs logs-dev logs-prod ps ps-dev ps-prod \
        check test run docker-check docker-test docker-run build clean dev prod dev-logs prod-logs

help: ## Show available targets
	@printf "Targets:\n"
	@grep -E '^[a-zA-Z_-]+:.*?## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  %-14s %s\n", $$1, $$2}'
	@printf "\nUse 'make up' (dev) or 'make up PROFILE=prod'.\n"

env: ## Create .env/.env.dev/.env.prod from examples if missing
	@for f in .env .env.dev .env.prod; do \
		if [ ! -f "$$f" ]; then cp "$$f.example" "$$f"; echo "[make] created $$f"; fi; \
	done

up: env ## Start the stack (default dev; use PROFILE=prod for prod)
	@if [ "$(PROFILE)" = "prod" ]; then \
		$(MAKE) up-prod; \
	elif [ "$(PROFILE)" = "dev" ]; then \
		$(MAKE) up-dev; \
	else \
		echo "Unknown PROFILE='$(PROFILE)' (use dev or prod)" >&2; exit 1; \
	fi

up-dev: env ## Start dev stack (app + PostgreSQL) in background
	$(COMPOSE_DEV) up -d --build

up-prod: env ## Start prod stack (multi-stage image + PostgreSQL) in background
	$(COMPOSE_PROD) up -d --build

down: ## Stop and remove both stacks (containers + networks; volumes kept)
	$(COMPOSE_DEV) down
	$(COMPOSE_PROD) down

stop: down ## Alias for down

logs: logs-dev ## Follow dev logs (alias)

logs-dev: ## Follow dev logs
	$(COMPOSE_DEV) logs -f

logs-prod: ## Follow prod logs
	$(COMPOSE_PROD) logs -f

ps: ## Show status of both stacks
	$(COMPOSE_DEV) ps
	$(COMPOSE_PROD) ps

ps-dev: ## Show dev stack status
	$(COMPOSE_DEV) ps

ps-prod: ## Show prod stack status
	$(COMPOSE_PROD) ps

check: ## Smoke test (auto: local Java+Gradle, fallback to docker)
	@if [ -n "$(LOCAL_GRADLE)" ]; then \
		echo "[make] local mode ($(LOCAL_GRADLE))"; \
		cd $(APP_DIR) && $(LOCAL_GRADLE) test; \
	else \
		echo "[make] docker mode ($(GRADLE_IMAGE))"; \
		$(MAKE) docker-test; \
	fi

test: check ## Alias for check

run: ## Run the app on :8080 (auto: local Java+Gradle, fallback to docker)
	@if [ -n "$(LOCAL_GRADLE)" ]; then \
		echo "[make] local mode ($(LOCAL_GRADLE))"; \
		cd $(APP_DIR) && $(LOCAL_GRADLE) bootRun --args='--spring.profiles.active=dev'; \
	else \
		echo "[make] docker mode ($(GRADLE_IMAGE))"; \
		$(MAKE) docker-run; \
	fi

docker-check: docker-test ## Smoke test in Docker

docker-test: ## Run tests in Docker (no local Java/Gradle required)
	docker run --rm -v $(PWD)/$(APP_DIR):/workspace -w /workspace $(GRADLE_IMAGE) gradle test

docker-run: ## Run the app in Docker on :8080 (no local Java/Gradle required)
	$(DOCKER_RUN) gradle bootRun --args='--spring.profiles.active=dev'

build: ## Build production JAR via Docker
	docker run --rm -v $(PWD)/$(APP_DIR):/workspace -w /workspace $(GRADLE_IMAGE) gradle bootJar

clean: ## Clean build artifacts
	@if [ -n "$(LOCAL_GRADLE)" ]; then cd $(APP_DIR) && $(LOCAL_GRADLE) clean; else docker run --rm -v $(PWD)/$(APP_DIR):/workspace -w /workspace $(GRADLE_IMAGE) gradle clean; fi

# Backwards-compatible aliases
dev: up-dev ## Alias for up-dev
prod: up-prod ## Alias for up-prod
dev-logs: logs-dev ## Alias for logs-dev
prod-logs: logs-prod ## Alias for logs-prod
