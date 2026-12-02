## Weighted Geometry Grammar

The following production rules define how abstract player actions
are expanded into concrete geometry components. The weights in
brackets represent the probability of selecting each production
when all associated constraints are satisfied.

### Player Action Production Rules

```text
Moving   → FlatGround          [0.35]
         | Coin Trail          [0.25]
         | Overhead Bricks     [0.22]
         | Question Block      [0.18]

Jumping  → Gap                 [0.25]
         | Pipe                [0.25]
         | Enemy               [0.25]
         | ElevatedPlatform    [0.25]

Waiting  → RestPlatform        [1.00]
```

### Geometry Production Rules

```text
Gap      → SmallGap            [0.45]
         | MediumGap           [0.35]
         | LargeGap            [0.20]

Pipe     → ShortPipe           [0.60]
         | TallPipe            [0.40]

Enemy    → Goomba              [0.55]
         | Koopa               [0.45]

ElevatedPlatform
         → LowLedge            [0.60]
         | HighLedge           [0.40]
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

### Geometry Variants

Each terminal geometry has several weighted variants. For jumping
geometry, a variant is only used when the jump duration matches its
minimum jump duration (within 0.5 s), so short (0.5 s) jumps produce
small obstacles and long (1.0 s) jumps produce large ones.

| Terminal | 0.5 s jump variants | 1.0 s jump variants |
|---|---|---|
| SmallGap | plain pit, pit with coins, pit with block lip | none |
| MediumGap | none | plain pit, coin arc, stepping stone, framed pit |
| LargeGap | none | plain pit, island, tall coin arc |
| ShortPipe | one-tile stub | two-tile pipe, piranha pipe, pipe pair |
| TallPipe | none | three-tile, assisted four-tile, piranha, four-tile |
| Goomba | single goomba | goomba pair, winged goomba |
| Koopa | green koopa, red koopa | paratroopa, spiny, koopa + goomba |
| LowLedge | small platform | wide platform with coins, block hill, two-tier platforms |
| HighLedge | none | high platform, with coins, assisted climb, with power-up |

| Movement / waiting terminal | Variants |
|---|---|
| CoinTrail | short line, long line, arch, floating cluster, rising diagonal |
| OverheadBricks | 3 bricks, 5 bricks, coin brick, classic brick/question layout, hidden power-up, bricks topped with coins |
| QuestionBlock | coin block, power-up block, mixed formation, row of three, block over coin line |
| RestPlatform | plain, hidden 1-up, coin brick, coin arch |

## Weighted Geometry Grammar Graph

![Weighted Geometry Grammar Graph](Mario-PCG.png)