# UI Structure

Field Compass is now arranged around an action-first flow.

## Top flow

1. Header
2. At a glance
3. Quick check-ins
4. Reality asking note
5. Evidence and missing data
6. Recent local history
7. Tools / backup

## Design intent

The previous UI exposed every technical feature in a long scroll. That was good for proving the system worked, but not good for daily use.

The new structure keeps the real practice loop near the top:

- What state am I in?
- What is the doorway?
- What check-ins are true?
- What is reality asking?
- What evidence/missing data supports this?

Debug and backup features remain available, but they sit lower in the app.

## Current limitations

The UI is still plain Android Views, not Compose.

That is intentional for now because the project goal is to stabilize behavior before adding heavier dependencies.
