
import java.io.IOException;

import engine.core.MarioGame;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

import levelGenerators.rhythm.LevelGenerator;
import levelGenerators.rhythm.MapWriter;

public class GenerateLevel {

    /**
     * Available testing modes.
     */
    private enum TestMode {
        MANUAL,
        AGENT,
        BATCH
    }

    // Testing configuration
    private static final TestMode TEST_MODE = TestMode.BATCH;
    private static final int NUM_TEST_LEVELS = 100;

    // Level configuration
    private static final int LEVEL_WIDTH = 150;
    private static final int LEVEL_HEIGHT = 16;

    // Game configuration
    private static final int GAME_TIME = 200;
    private static final int MARIO_MODE = 0;

    private static final int GENERATION_TIME_LIMIT =
        5 * 60 * 60 * 1000;

    /**
     * Executes the selected testing mode.
     */
    public static void main(String[] args) throws IOException {

        switch (TEST_MODE) {
            case MANUAL -> testManually();
            case AGENT -> testWithAgent();
            case BATCH -> testAutomatically();
        }
    }

    /**
     * Generates a new independent Mario level.
     */
    private static String generateLevel() {

        LevelGenerator generator = new LevelGenerator();

        return generator.getGeneratedLevel(
            new MarioLevelModel(
                LEVEL_WIDTH,
                LEVEL_HEIGHT
            ),
            new MarioTimer(GENERATION_TIME_LIMIT)
        );
    }

    /**
     * Generates a level and allows the user to
     * manually control Mario.
     */
    private static void testManually() throws IOException {

        String level = generateLevel();

        System.out.println("\nGENERATED LEVEL:");
        System.out.println(level);

        // Save the generated level.
        MapWriter.write(
            level,
            "levels/kvp",
            "lvl-1.txt"
        );

        MarioGame game = new MarioGame();

        MarioResult result = game.playGame(
            level,
            GAME_TIME,
            MARIO_MODE
        );

        printResults(result);
    }

    /**
     * Generates a level and displays the AI agent
     * playing through the level.
     */
    private static void testWithAgent() throws IOException {

        String level = generateLevel();

        System.out.println("\nGENERATED LEVEL:");
        System.out.println(level);

        // Save the generated level.
        MapWriter.write(
            level,
            "levels/kvp",
            "lvl-1.txt"
        );

        MarioGame game = new MarioGame();

        MarioResult result = game.runGame(
            new agents.robinBaumgarten.Agent(),
            level,
            GAME_TIME,
            MARIO_MODE,
            true
        );

        printResults(result);
    }

    /**
     * Generates and evaluates multiple independent
     * levels without gameplay visualization.
     */
    private static void testAutomatically() throws IOException {

        int wins = 0;
        int losses = 0;

        double totalCompletion = 0.0;
        double totalGenerationTime = 0.0;
        double totalGameplayTime = 0.0;

        int totalCoins = 0;
        int totalJumps = 0;

        long batchStartTime = System.nanoTime();

        System.out.println(
            "\n===== AUTOMATED BATCH TESTING ====="
        );

        System.out.println(
            "Number of levels: " + NUM_TEST_LEVELS
        );

        for (int i = 1; i <= NUM_TEST_LEVELS; i++) {

            System.out.printf(
                "%n===== LEVEL %d / %d =====%n",
                i,
                NUM_TEST_LEVELS
            );

            // Measure generation time.
            long generationStartTime = System.nanoTime();

            String level = generateLevel();

            double generationTime =
                (System.nanoTime() - generationStartTime)
                / 1_000_000.0;

            totalGenerationTime += generationTime;

            // Save each generated level.
            MapWriter.write(
                level,
                "levels/batch-tests",
                String.format("lvl-%03d.txt", i)
            );

            // Create a fresh game and agent.
            MarioGame game = new MarioGame();

            long gameplayStartTime = System.nanoTime();

            MarioResult result = game.runGame(
                new agents.robinBaumgarten.Agent(),
                level,
                GAME_TIME,
                MARIO_MODE,
                false
            );

            double gameplayTime =
                (System.nanoTime() - gameplayStartTime)
                / 1_000_000.0;

            totalGameplayTime += gameplayTime;

            // Determine whether the agent won.
            boolean won = result.getGameStatus()
                .toString()
                .equals("WIN");

            if (won) {
                wins++;
            } else {
                losses++;

                // Preserve failed levels for debugging.
                MapWriter.write(
                    level,
                    "levels/batch-tests/failed",
                    String.format("lvl-%03d.txt", i)
                );
            }

            // Accumulate gameplay statistics.
            totalCompletion += result.getCompletionPercentage();
            totalCoins += result.getCurrentCoins();
            totalJumps += result.getNumJumps();

            printResults(result);

            System.out.printf(
                "Generation time: %.2f ms%n",
                generationTime
            );

            System.out.printf(
                "Gameplay time: %.2f ms%n",
                gameplayTime
            );

            System.out.printf(
                "Current win rate: %.2f%%%n",
                (double) wins / i * 100.0
            );
        }

        double batchTime =
            (System.nanoTime() - batchStartTime)
            / 1_000_000_000.0;

        // Calculate aggregate statistics.
        double winRate =
            (double) wins / NUM_TEST_LEVELS * 100.0;

        double averageCompletion =
            totalCompletion / NUM_TEST_LEVELS * 100.0;

        double averageCoins =
            (double) totalCoins / NUM_TEST_LEVELS;

        double averageJumps =
            (double) totalJumps / NUM_TEST_LEVELS;

        double averageGenerationTime =
            totalGenerationTime / NUM_TEST_LEVELS;

        double averageGameplayTime =
            totalGameplayTime / NUM_TEST_LEVELS;

        // Display the final batch summary.
        System.out.println(
            "\n========================================"
        );

        System.out.println(
            "           BATCH TEST SUMMARY"
        );

        System.out.println(
            "========================================"
        );

        System.out.println(
            "Total levels tested: " + NUM_TEST_LEVELS
        );

        System.out.println("Wins: " + wins);
        System.out.println("Non-wins: " + losses);

        System.out.printf(
            "Win rate: %.2f%%%n",
            winRate
        );

        System.out.printf(
            "Average completion: %.2f%%%n",
            averageCompletion
        );

        System.out.printf(
            "Average coins collected: %.2f%n",
            averageCoins
        );

        System.out.printf(
            "Average jumps performed: %.2f%n",
            averageJumps
        );

        System.out.printf(
            "Average generation time: %.2f ms%n",
            averageGenerationTime
        );

        System.out.printf(
            "Average gameplay time: %.2f ms%n",
            averageGameplayTime
        );

        System.out.printf(
            "Total batch execution time: %.2f seconds%n",
            batchTime
        );
    }

    /**
     * Displays the gameplay results of a single level.
     */
    public static void printResults(MarioResult result) {

        System.out.println(
            "****************************************************************"
        );

        System.out.println(
            "Game Status: " + result.getGameStatus()
            + " Percentage Completion: "
            + result.getCompletionPercentage()
        );

        System.out.println(
            "Lives: " + result.getCurrentLives()
            + " Coins: " + result.getCurrentCoins()
            + " Remaining Time: "
            + (result.getRemainingTime() / 1000)
        );

        System.out.println(
            "Mario State: " + result.getMarioMode()
            + " (Mushrooms: " + result.getNumCollectedMushrooms()
            + " Fire Flowers: "
            + result.getNumCollectedFireflower() + ")"
        );

        System.out.println(
            "Total Kills: " + result.getKillsTotal()
            + " (Stomps: " + result.getKillsByStomp()
            + " Fireballs: " + result.getKillsByFire()
            + " Shells: " + result.getKillsByShell()
            + " Falls: " + result.getKillsByFall() + ")"
        );

        System.out.println(
            "Bricks: " + result.getNumDestroyedBricks()
            + " Jumps: " + result.getNumJumps()
            + " Max X Jump: " + result.getMaxXJump()
            + " Max Air Time: " + result.getMaxJumpAirTime()
        );

        System.out.println(
            "****************************************************************"
        );
    }
}
