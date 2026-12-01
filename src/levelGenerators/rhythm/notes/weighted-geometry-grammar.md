## Weighted Geometry Grammar

The following production rules define how abstract player actions
are expanded into concrete geometry components. The weights in
brackets represent the probability of selecting each production
when all associated constraints are satisfied.

### Player Action Production Rules

```text
Moving   → FlatGround          [0.45]
         | Coin Trail          [0.30]
         | Overhead Bricks     [0.15]
         | Question Block      [0.10]

Jumping  → Gap                 [0.25]
         | Pipe                [0.25]
         | Enemy               [0.25]
         | ElevatedPlatform    [0.25]

Waiting  → RestPlatform        [1.00]
```

### Geometry Production Rules

```text
Gap      → SmallGap            [0.50]
         | MediumGap           [0.35]
         | LargeGap            [0.15]

Pipe     → ShortPipe           [0.70]
         | TallPipe            [0.30]

Enemy    → Goomba              [0.60]
         | Koopa               [0.40]

ElevatedPlatform
         → LowLedge            [0.75]
         | HighLedge           [0.25]
```

### Grammar Notation

- `→` represents a production rule.
- `|` represents an alternative production.
- `[w]` represents the weight associated with a production.
- The weights of all outgoing productions from a non-terminal
  symbol sum to 1.00.
- Productions are subject to physics and placement constraints.
- If a production violates a constraint, it is excluded from
  consideration, and the remaining weights are normalized.

## Weighted Geometry Grammar Graph

![Weighted Geometry Grammar Graph](Mario-PCG.png)