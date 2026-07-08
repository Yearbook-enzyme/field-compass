# Personalization

Field Compass should adapt to the user's own recurring signals without becoming opaque or creepy.

## Current implementation

The app includes four local custom check-ins.

Users can:

- rename each custom check-in
- toggle each custom check-in
- map each custom check-in to a state hint
- map each custom check-in to a doorway hint
- include custom check-ins in summaries
- include custom check-ins in JSON backup

## State hints

Supported state hints:

- `none`
- `fuel`
- `movement`
- `rest`
- `input`
- `avoidance`
- `clarity`
- `social`
- `environment`
- `body`

## Doorway hints

A doorway hint is freeform local text.

Example:

- label: `Discord loop`
- state hint: `input`
- doorway hint: `Close Discord and write the next physical action`

When `Discord loop` is active, the app can treat it as input-saturation evidence and use the doorway hint if no doorway preset is selected.

## Later learning ideas

Possible future behavior:

1. Suggest a state hint from repeated daily note language.
2. Suggest a doorway hint from repeated successful doorway feedback.
3. Notice which custom check-ins often precede doorway completion.
4. Suggest new check-in labels from daily notes.
5. Keep all suggestions local and editable.
6. Never silently change rules without showing the user.

## Guardrails

- No cloud learning.
- No hidden profile.
- No shame language.
- No irreversible personalization.
- User can rename, clear, or ignore suggestions.
- Learned patterns should be phrased as observations, not judgments.
