# Current Task

Build the first runnable Android MVP.

Current state:

- Android project skeleton exists.
- The app uses a plain Java Activity for maximum build stability.
- The first demo state engine exists in memory.
- No persistence, permissions, Health Connect, launcher behavior, or network access yet.

Next implementation target:

Add manual check-ins.

Needed pieces:

1. Manual check-in model
2. In-memory check-in state
3. Buttons that update current state
4. StateEngine rules that respond to check-ins
5. Clear evidence and missing-data output

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
