# Integration-Aware Rules

Field Compass now has a `StateContext` layer.

`StateContext` combines:

- manual signals
- daily note
- selected doorway
- step-counter snapshot
- usage snapshot
- custom check-in hints
- custom doorway hints

## Passive thresholds

Current local thresholds:

- `1200+` steps since local baseline can satisfy movement evidence.
- `100+` foreground minutes in the sampled usage window can contribute to input saturation.

These are intentionally simple and visible. They are not scores.

## Custom check-in hints

Each custom check-in can be mapped to one state hint:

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

Each custom check-in can also have a doorway hint. When that custom check-in is active and no doorway preset is selected, the doorway hint can become the current doorway.

## Rule behavior

The state engine can now treat signals as satisfied by more than one source.

Examples:

- Movement can come from the manual Moved button, step signal, or a custom movement hint.
- Input saturation can come from Too much input, Overstimulated, high usage time, or a custom input hint.
- Avoidance can come from Avoiding, Task vague, Task scary, or a custom avoidance hint.
- Clarity can come from the Clear button or a custom clarity hint.

## Guardrail

Passive/custom signals are evidence, not authority. The UI should always show why a rule fired and what data is missing.
