# Personalization

Field Compass should eventually adapt to the user's own recurring signals without becoming opaque or creepy.

## Current implementation

The app now includes four local custom check-ins.

Users can:

- rename each custom check-in
- toggle each custom check-in
- include custom check-ins in summaries
- include custom check-ins in JSON backup

These custom signals do not yet rewrite the state engine. They are a safe personalization layer.

## Later learning ideas

Possible future behavior:

1. Let the user map a custom check-in to a state hint.
2. Let the user map a custom check-in to a doorway.
3. Notice which custom check-ins often precede doorway completion.
4. Suggest new check-in labels from daily notes.
5. Suggest doorway presets based on repeated notes.
6. Keep all suggestions local and editable.
7. Never silently change rules without showing the user.

## Guardrails

- No cloud learning.
- No hidden profile.
- No shame language.
- No irreversible personalization.
- User can rename, clear, or ignore suggestions.
- Learned patterns should be phrased as observations, not judgments.
