# Luctify — Music Streaming & Karaoke
#
# Based on Metrolist.
# Modified by: Louie Cabataña
# Email: luc.cabatana5344@outlook.ph
# Copyright (c) 2026 Louie Cabataña (modifications)
#
# Modifications include Luctify-specific features,
# interface redesigns, and functionality enhancements.

.DEFAULT_GOAL := help

.PHONY: help
help:
	@echo "Available targets:"
	@echo "  deps                 Install Java and Android SDK"
	@echo "  android-debug         Assemble Android debug APK"
	@echo "  android-debug-clean   Clean and assemble Android debug APK"
	@echo "  android-release       Assemble Android release APK"
	@echo "  android-release-clean Clean and assemble Android release APK"
	@echo "  test                  Run unit tests"
	@echo "  lint                  Run ktlint checks"
	@echo "  format                Format Kotlin files with ktlint"
	@echo "  clean                 Clean Gradle build artifacts"

.PHONY: deps
deps:
	./scripts/deps.sh

.PHONY: android-debug android-debug-clean android-release android-release-clean
android-debug:
	./gradlew :app:assembleDebug

android-debug-clean:
	./gradlew clean :app:assembleDebug

android-release:
	./gradlew :app:assembleRelease

android-release-clean:
	./gradlew clean :app:assembleRelease

.PHONY: test lint format
test:
	./gradlew test

lint:
	./gradlew ktlintCheck

format:
	./gradlew ktlintFormat

.PHONY: clean
clean:
	./gradlew clean
