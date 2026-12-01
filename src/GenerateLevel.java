
import java.io.IOException;
import java.nio.file.Path;

import engine.core.*;
import levelGenerators.rhythm.MapWriter;

public class GenerateLevel {

    private static final int LEVEL_WIDTH = 150;
    private static final int LEVEL_HEIGHT = 16;

    private static final int GAME_TIME = 200;
    private static final int MARIO_MODE = 0;

    private static final int NUM_TEST_LEVELS = 20;

    private static final boolean AUTOMATED_TESTING = true;
    private static final boolean VISUALIZE = false;

    /**
     * Generates a new randomized rhythm-based level.
     */
    private static String generateLevel() {

        MarioLevelGenerator generator =
            new levelGenerators.rhythm.LevelGenerator();

        return generator.getGeneratedLevel(
            new MarioLevelModel(
                LEVEL_WIDTH,
                LEVEL_HEIGHT
            ),
            new MarioTimer(60 * 1000)
        );
    }

    /**
     * Saves a generated level to a text file.
     */
    private static void saveLevel(
        String level,
        String fileName
    ) {
        try {
            Path saved = MapWriter.write(
                level,
                "levels/kvp",
                fileName
            );

            System.out.println("Level saved to " + saved);

        } catch (IOException e) {
            System.err.println(
                "Could not save level: " + e.getMessage()
            );
        }
    }

    /**
     * Generates a level for manual gameplay.
     */
    private static void testManually() {

        String level = generateLevel();

        saveLevel(level, "lvl-1.txt");

        MarioGame game = new MarioGame();

        MarioResult result = game.playGame(
            level,
            GAME_TIME,
            MARIO_MODE
        );

        printResults(result);
    }

    /**
     * Generates multiple levels and evaluates
     * their playability using an automated agent.
     */
    private static void testAutomatically() {

        int completedLevels = 0;
        double totalCompletion = 0.0;

        for (int i = 1; i <= NUM_TEST_LEVELS; i++) {

            System.out.println(
                "\n========== LEVEL " + i + " =========="
            );

            // Generate a fresh level
            String level = generateLevel();

            // Save each generated level separately
            saveLevel(level, "lvl-" + i + ".txt");

            MarioGame game = new MarioGame();

            MarioResult result = game.runGame(
                new agents.robinBaumgarten.Agent(),
                level,
                GAME_TIME,
                MARIO_MODE,
                VISUALIZE
            );

            printResults(result);

            totalCompletion +=
                result.getCompletionPercentage();

            if (result.getGameStatus()
                    .toString().equals("WIN")) {

                completedLevels++;
            }
        }

        // Calculate summary statistics
        double successRate =
            (double) completedLevels
                / NUM_TEST_LEVELS * 100.0;

        double averageCompletion =
            totalCompletion / NUM_TEST_LEVELS * 100.0;

        System.out.println(
            "\n========== TEST SUMMARY =========="
        );

        System.out.println(
            "Total Levels: " + NUM_TEST_LEVELS
        );

        System.out.println(
            "Completed Levels: " + completedLevels
        );

        System.out.println(
            "Failed Levels: "
                + (NUM_TEST_LEVELS - completedLevels)
        );

        System.out.printf(
            "Success Rate: %.2f%%%n",
            successRate
        );

        System.out.printf(
            "Average Completion: %.2f%%%n",
            averageCompletion
        );
    }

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
            + (int) Math.ceil(
                result.getRemainingTime() / 1000f
            )
        );

        System.out.println(
            "Mario State: " + result.getMarioMode()
            + " (Mushrooms: "
            + result.getNumCollectedMushrooms()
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
            + " Max Air Time: "
            + result.getMaxJumpAirTime()
        );

        System.out.println(
            "****************************************************************"
        );
    }

    public static void main(String[] args) {

		MarioLevelGenerator generator =
			new levelGenerators.rhythm.LevelGenerator();

		String level = generator.getGeneratedLevel(
			new MarioLevelModel(150, 16),
			new MarioTimer(60 * 1000)
		);

		// Print the entire generated map
		System.out.println("\nGENERATED LEVEL:");
		System.out.println(level);

		// Save the generated map
		try {
			Path saved = MapWriter.write(
				level, "levels/kvp", "lvl-1.txt"
			);

			System.out.println("\nLevel saved to " + saved);

		} catch (IOException e) {
			System.err.println(
				"Could not save level: " + e.getMessage()
			);
		}

		MarioGame game = new MarioGame();

		// Watch the AI agent play the generated level
		printResults(game.runGame(
			new agents.robinBaumgarten.Agent(),
			level,
			200,
			0,
			true
		));
	}
}
