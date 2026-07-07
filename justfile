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
    {
      echo "# Field Compass Context Pack"
      echo
      echo "## Current Task"
      cat docs/CURRENT_TASK.md
      echo
      echo "## Product Brief"
      cat docs/PRODUCT_BRIEF.md
      echo
      echo "## Participation Philosophy"
      cat docs/PARTICIPATION_PHILOSOPHY.md
      echo
      echo "## State Engine Spec"
      cat docs/STATE_ENGINE_SPEC.md
      echo
      echo "## Decisions"
      cat docs/DECISIONS.md
      echo
      echo "## Git Diff"
      git diff -- . ':!/.context'
    } > .context/context-pack.md
    echo ".context/context-pack.md"

status:
    git status --short
    git log --oneline -5 || true

first-commit:
    git add .
    git commit -m "Create Field Compass project skeleton"
