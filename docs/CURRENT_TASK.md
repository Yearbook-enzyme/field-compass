# Current Task

Create the first Android app skeleton for Field Compass.

Goal:

Build the smallest Manual Compass loop.

MVP screens:

1. Current Operating Conditions
2. Manual Check-in
3. Doorways
4. Settings/Data

Initial implementation constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data

First implementation target:

A fake in-memory state engine that can produce a few sample states before real persistence exists.
