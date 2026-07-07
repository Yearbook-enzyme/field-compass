set shell := ["bash", "-cu"]

default:
    just --list

doctor:
    echo "ANDROID_HOME=$ANDROID_HOME"
    adb version
    java -version
    gradle --version
    direnv --version
    git status --short

context:
    mkdir -p .context
    printf "%s\n\n" "# Field Compass Context Pack" > .context/context-pack.md
    printf "%s\n\n" "## Current Task" >> .context/context-pack.md
    cat docs/CURRENT_TASK.md >> .context/context-pack.md
    printf "\n\n%s\n\n" "## Product Brief" >> .context/context-pack.md
    cat docs/PRODUCT_BRIEF.md >> .context/context-pack.md
    printf "\n\n%s\n\n" "## Participation Philosophy" >> .context/context-pack.md
    cat docs/PARTICIPATION_PHILOSOPHY.md >> .context/context-pack.md
    printf "\n\n%s\n\n" "## State Engine Spec" >> .context/context-pack.md
    cat docs/STATE_ENGINE_SPEC.md >> .context/context-pack.md
    printf "\n\n%s\n\n" "## Decisions" >> .context/context-pack.md
    cat docs/DECISIONS.md >> .context/context-pack.md
    printf "\n\n%s\n\n" "## Git Diff" >> .context/context-pack.md
    git diff -- . ':!/.context' >> .context/context-pack.md || true
    echo ".context/context-pack.md"

status:
    git status --short
    git log --oneline -5 || true

first-commit:
    git add .
    git commit -m "Create Field Compass project skeleton"

android-build:
    ./gradlew assembleDebug

android-install:
    ./gradlew installDebug

android-clean:
    ./gradlew clean

android-reinstall:
    ./gradlew installDebug

android-uninstall:
    adb uninstall org.fieldcompass.app || true

android-open:
    adb shell monkey -p org.fieldcompass.app 1

android-apk-path:
    echo app/build/outputs/apk/debug/app-debug.apk
