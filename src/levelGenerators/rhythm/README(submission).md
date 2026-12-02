# Rhythm-Based Procedural Content Generation in Super Mario

## Project Overview

This project implements a rhythm-based procedural level generator within the Mario AI Framework. Inspired by research on rhythm-based procedural content generation, our approach uses a constraint-aware, probabilistic grammar to translate anticipated player actions into level geometry.

The generator first creates a sequence of moving, jumping, and waiting actions with associated durations. These actions are mapped to horizontal tile positions and expanded into geometry through weighted grammar production rules. Individual geometry variants are selected according to their weights, dimensions, placement requirements, and jump compatibility.

## 1. Setup

### Prerequisites

- Java Development Kit (JDK) 17 or later recommended. The implementation uses Java records and switch expressions.
- The complete project repository, including the Mario AI Framework source code and assets.
- An IDE such as IntelliJ IDEA, Eclipse, or Visual Studio Code with Java support, or a terminal with `java` and `javac` available.
- A graphical desktop environment for manual and visual AI testing.

### Installation

1. Clone or download the project repository.
2. Open the repository root in your IDE, or navigate to it in a terminal.
3. Verify that Java is installed:

   ```bash
   java -version
   javac -version
   ```

4. Configure the project's Java source directory and select JDK 17 or later. The commands below assume the standard Mario AI Framework layout, with Java sources under `src/` and `GenerateLevel.java` in the default package.
5. Run the project from its repository root so relative asset and level output paths resolve correctly.

## 2. Project Structure

The custom level generation implementation is located in `levelGenerators/rhythm`, relative to the Java source directory.

| File or directory | Description |
|---|---|
| `levelGenerators/rhythm/` | Contains the rhythm-based procedural level generation system. |
| `InputGenerator.java` | Generates moving, jumping, and waiting actions and their associated durations. |
| `ProductionRule.java` | Represents a weighted grammar production rule connecting a source symbol to a target symbol. |
| `GrammarSymbol.java` | Defines the terminal and non-terminal symbols used by the grammar. |
| `GeometryGrammar.java` | Defines weighted production rules and performs recursive, constraint-aware grammar expansion. |
| `GeometryGenerator.java` | Processes rhythm actions, converts timing into tile positions, selects valid geometries, constructs them, and reports generation statistics. |
| `GeometryConstraints.java` | Manages placement boundaries, spacing, repetition limits, category counts, and minimum diversity targets. |
| `GeometryCategory.java` | Defines the geometry categories used for tracking and regulating level diversity. |
| `geometries/` | Contains concrete geometry implementations and their weighted variants. |
| `geometries/GeometryBase.java` | Abstract base class defining geometry metadata, weighted variant selection, and geometry construction interfaces. |
| `geometries/GeometrySmallGap.java`, `GeometryMediumGap.java`, `GeometryLargeGap.java` | Define gap geometries of different widths. |
| `geometries/GeometryShortPipe.java`, `GeometryTallPipe.java` | Define pipe geometries of different heights and variants. |
| `geometries/GeometryGoomba.java`, `GeometryKoopa.java` | Define enemy placements. |
| `geometries/GeometryLowLedge.java`, `GeometryHighLedge.java` | Define elevated platform geometries. |
| `geometries/GeometryRestPlatform.java` | Defines resting-area variants and optional rewards for waiting actions. |
| `geometries/GeometryCoinTrail.java` | Creates horizontal and arched coin formations. |
| `geometries/GeometryOverheadBricks.java` | Creates suspended brick formations, including reward bricks. |
| `geometries/GeometryQuestionBlock.java` | Creates question-block and reward-block formations. |
| `LevelGenerator.java` | Integrates the custom rhythm-based generator with the Mario AI Framework and initializes the level model. |
| `GenerateLevel.java` | Entry point for manual gameplay, visual AI testing, and automated batch experiments. |
| `MapWriter.java` | Saves generated level strings to text files. |
| `PlayLevel.java` | Existing utility for loading and replaying saved levels. |
| `notes/` | Contains the Markdown grammar documentation and an image of the grammar diagram. |
| `levels/kvp/` | Output directory for individually generated levels. |
| `levels/batch-tests/` | Output directory for automated batch-generated levels. |
| `levels/batch-tests/failed/` | Stores levels that the AI agent did not successfully complete. |

## 3. Level Generation Approach

The generation pipeline consists of the following stages:

1. **Rhythm generation:** `InputGenerator` produces timed movement, jumping, and waiting actions.
2. **Position calculation:** `GeometryGenerator` converts accumulated movement time into horizontal tile coordinates. Waiting does not increase horizontal distance.
3. **Grammar expansion:** `GeometryGrammar` recursively expands action symbols into terminal geometry symbols using weighted production rules, excluding ineligible productions.
4. **Constraint validation:** The generator checks level boundaries, spacing, repetition limits, category limits, and jump-duration compatibility before placement.
5. **Geometry construction:** A weighted eligible variant is selected and built on the level model. Movement rewards may also be placed at randomly selected valid positions within a movement segment.
6. **Diversity tracking:** Successful placements update category and terminal counts. When remaining jumping opportunities become limited, underrepresented obstacle categories are prioritized.
7. **Level output:** The completed level is returned to the Mario AI Framework and can be saved, played, or evaluated automatically.

### Rhythm Actions

| Action | Possible geometry |
|---|---|
| Moving | Flat ground, coin trails, overhead bricks, question blocks |
| Jumping | Gaps, pipes, enemies, elevated platforms |
| Waiting | Rest platforms and their variants |

The complete weighted production rules and grammar diagram are documented in `notes/`.

### Geometry Diversity Constraints

The current minimum and maximum category targets are designed for 150-tile levels.

| Category | Minimum target | Maximum allowed |
|---|---:|---:|
| Gap | 1 | 4 |
| Pipe | 1 | 4 |
| Enemy | 2 | 4 |
| Elevated platform | 1 | 4 |
| Decoration | 0 | Unlimited |

## 4. Running the Generator

Open `GenerateLevel.java` and select a testing mode using the `TEST_MODE` constant.

The default experimental configuration is:

```java
private static final int LEVEL_WIDTH = 150;
private static final int LEVEL_HEIGHT = 16;
private static final int GAME_TIME = 200;
private static final int MARIO_MODE = 0;
```

These settings correspond to a 150 × 16 tile level, a 200-second game timer, and small Mario at the beginning of gameplay.

### Manual Testing

To generate a level and play it yourself, select:

```java
private static final TestMode TEST_MODE = TestMode.MANUAL;
```

Run `GenerateLevel.java` from your IDE or, after compiling from the terminal, execute:

```bash
java -cp out GenerateLevel
```

The program generates a new level, prints its tile representation, saves it to `levels/kvp/lvl-1.txt`, and opens the game window for manual gameplay.

### Visual AI Agent Testing

To observe the Robin Baumgarten AI agent navigating a generated level, select:

```java
private static final TestMode TEST_MODE = TestMode.AGENT;
```

Recompile if using the terminal, then run the same command:

```bash
java -cp out GenerateLevel
```

This mode generates and saves a level and runs the AI agent with gameplay visualization enabled. It is useful for inspecting obstacle navigation, reward accessibility, and geometry placement issues.

### Automated Batch Testing

To generate and evaluate multiple levels automatically, select:

```java
private static final TestMode TEST_MODE = TestMode.BATCH;
private static final int NUM_TEST_LEVELS = 100;
```

Recompile and run `GenerateLevel.java`. Each iteration creates a fresh level generator, level model, Mario game, and AI agent. Gameplay visualization is disabled, allowing the levels to be evaluated without opening individual game windows.

Generated levels are saved to `levels/batch-tests/` using numbered filenames such as `lvl-001.txt`. Levels that the agent does not complete are additionally saved under `levels/batch-tests/failed/` for debugging.

## 5. Reproducing the Experiments

Two automated experiments were conducted using 20 and 100 independently generated levels. Both experiments used the same rhythm-based generation approach and testing configuration.

### Experimental Configuration

| Parameter | Value |
|---|---|
| Testing mode | `BATCH` |
| Level generator | `levelGenerators.rhythm.LevelGenerator` |
| AI agent | `agents.robinBaumgarten.Agent` |
| Level width | 150 tiles |
| Level height | 16 tiles |
| Game timer | 200 seconds |
| Initial Mario mode | 0 (small Mario) |
| Gameplay visualization | Disabled |
| Minimum diversity targets | 1 gap, 1 pipe, 2 enemies, 1 elevated platform |
| Diversity priority buffer | 2 jumping opportunities |
| Movement conversion rate | 5 tiles per second |
| Movement placement buffers | 1 tile at the start, 2 tiles at the end |

### Experiment 1: 20-Level Batch

1. Set `TEST_MODE` to `TestMode.BATCH`.
2. Set `NUM_TEST_LEVELS` to `20`.
3. Retain the experimental configuration above and the existing grammar and constraint settings.
4. Build and run `GenerateLevel.java`.
5. Record the final batch summary and preserve the generated level files before running another experiment.

### Experiment 2: 100-Level Batch

1. Keep `TEST_MODE` set to `TestMode.BATCH`.
2. Change `NUM_TEST_LEVELS` to `100`.
3. Keep all other generation and game settings unchanged.
4. Rebuild and run `GenerateLevel.java`.
5. Record the final batch summary and inspect any unsuccessful levels.

For terminal-based testing, the console output can be saved using:

```bash
mkdir -p results
java -cp out GenerateLevel | tee results/batch-20.txt
```

After changing the test count to 100 and recompiling:

```bash
java -cp out GenerateLevel | tee results/batch-100.txt
```

The `results/` directory is an optional location for preserving experiment logs; it is not automatically created by the generator itself.

**Important:** Repeated batch runs use the same numbered output filenames. Archive `levels/batch-tests/` before starting another experiment to prevent overwriting earlier levels or confusing old failed levels with new ones.

### Reproducibility Limitations

The current generator uses random selection without an explicitly configured, shared experiment seed. Therefore, repeating the same experiment reproduces the procedure and configuration, but not necessarily the exact level layouts or numerical results. Preserve the original generated level files and console logs to replay and inspect the exact maps used in an experiment. Execution times also depend on hardware, JVM warm-up, logging, and runtime conditions.

## 6. Experimental Results

The following results were recorded from our completed automated batch experiments.

| Evaluation metric | 20-level experiment | 100-level experiment |
|---|---:|---:|
| Total levels tested | 20 | 100 |
| Wins | 20 | 100 |
| Non-wins | 0 | 0 |
| Win rate | 100.00% | 100.00% |
| Average completion | 100.00% | 100.00% |
| Average coins collected | 9.25 | 8.07 |
| Average jumps performed | 4.90 | 5.34 |
| Average generation time | 3.61 ms | 1.61 ms |
| Average gameplay time | 670.14 ms | 661.90 ms |
| Total batch execution time | 13.51 s | 66.44 s |

Across both experiments, the Robin Baumgarten agent successfully completed all 120 tested levels. These results provide evidence that the implemented generation policies support playable levels and efficient procedural generation. However, successful agent completion does not guarantee the playability of every possible level or establish the difficulty and enjoyment of the levels for human players.

### Interpreting the Statistics

- **Win rate:** Percentage of tested levels for which the agent achieved a `WIN` game status.
- **Average completion:** Mean proportion of each level completed, expressed as a percentage.
- **Average coins collected:** Mean number of coins collected during gameplay, not the number of coins generated.
- **Average jumps performed:** Mean number of actual jumps executed by the AI agent, which may differ from the number of planned rhythm-based jumping actions.
- **Generation time:** Time spent generating the level, including existing generation logging.
- **Gameplay time:** Time spent evaluating a level with the AI agent.

The generator also prints placement success rates, geometry category and terminal distributions, and minimum diversity satisfaction for individual levels. The current batch summary aggregates gameplay and timing statistics only.

## Acknowledgments

This project builds on the Mario AI Framework and is inspired by research on [rhythm-based procedural content generation](https://www.cas.mcmaster.ca/~carette/CAS761/rhythm-based-level-generation-platformers.pdf) for platform games. The grammar documentation and diagram developed for this project are available in `notes/`.
