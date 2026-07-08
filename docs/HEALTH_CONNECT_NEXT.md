# Health Connect Next

Health Connect is the first integration that should use an external AndroidX dependency.

## Why not bundle full reads yet?

The current app is Java-only and dependency-light. The official Health Connect SDK uses the AndroidX Health Connect client and permission flow. Adding it should be done as a focused dependency patch so build failures are isolated.

## Target data

Initial reads:

- steps
- sleep sessions
- exercise sessions

Later:

- heart rate
- resting heart rate, if available
- HRV-like signals, if available through a supported record
- hydration/nutrition only if user explicitly wants it

## Rule integration

Health data should feed evidence, not scores.

Examples:

- sleep session is short → missing data / rest evidence
- steps high → movement evidence
- exercise session today → exertion evidence
- low sleep + high usage → input saturation warning

## Guardrails

- no diagnosis
- no medical interpretation
- no cloud
- no hidden score
- all permission use is visible
- user can disable Health Connect foundation
