name: Build Release APK

on:
  push:
    branches: ["main"]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: 17

      - name: Install Gradle 8.7
        run: |
          set -e
          curl -fsSL -o /tmp/gradle.zip https://services.gradle.org/distributions/gradle-8.7-bin.zip
          unzip -q /tmp/gradle.zip -d /tmp/gradle-dist

      - name: Build Debug APK
        env:
          JAVA_TOOL_OPTIONS: ""
          GRADLE_OPTS: "-Dorg.gradle.jvmargs=-Xmx2048m"
        run: |
          set -o pipefail
          WORKDIR="."
          if [ ! -f "./settings.gradle.kts" ] && [ -f "./field-tracker-v2/settings.gradle.kts" ]; then
            WORKDIR="./field-tracker-v2"
          fi
          /tmp/gradle-dist/gradle-8.7/bin/gradle -p "$WORKDIR" assembleDebug --no-daemon 2>&1 | tee /tmp/gradle.log || {
            echo "=== LAST ERRORS ==="
            grep -nE "FAILURE:|Caused by:|> Task |e: |error:" /tmp/gradle.log | tail -n 25
            exit 1
          }

      - name: Upload APK Artifact
        if: success()
        uses: actions/upload-artifact@v4
        with:
          name: app-debug
          path: "**/build/outputs/apk/debug/*.apk"
