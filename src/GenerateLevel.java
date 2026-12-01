import java.io.IOException;
import java.nio.file.Path;

import engine.core.*;
import levelGenerators.rhythm.MapWriter;

public class GenerateLevel {
	public static void printResults(MarioResult result) {
		System.out.println("****************************************************************");
		System.out.println("Game Status: " + result.getGameStatus().toString() + " Percentage Completion: "
				+ result.getCompletionPercentage());
		System.out.println("Lives: " + result.getCurrentLives() + " Coins: " + result.getCurrentCoins()
				+ " Remaining Time: " + (int) Math.ceil(result.getRemainingTime() / 1000f));
		System.out.println("Mario State: " + result.getMarioMode() + " (Mushrooms: " + result.getNumCollectedMushrooms()
				+ " Fire Flowers: " + result.getNumCollectedFireflower() + ")");
		System.out.println("Total Kills: " + result.getKillsTotal() + " (Stomps: " + result.getKillsByStomp()
				+ " Fireballs: " + result.getKillsByFire() + " Shells: " + result.getKillsByShell() + " Falls: "
				+ result.getKillsByFall() + ")");
		System.out.println("Bricks: " + result.getNumDestroyedBricks() + " Jumps: " + result.getNumJumps()
				+ " Max X Jump: " + result.getMaxXJump() + " Max Air Time: " + result.getMaxJumpAirTime());
		System.out.println("****************************************************************");
	}

	public static void main(String[] args) {
		MarioLevelGenerator generator = new levelGenerators.rhythm.LevelGenerator();
		String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(5 * 60 * 60 * 1000));
		MarioGame game = new MarioGame();
		// printResults(game.playGame(level, 200, 0));
//		printResults(game.runGame(new agents.robinBaumgarten.Agent(), level, 20, 0, true));

		// Write the file first and then use the written file to generate level
		try {
			Path saved = MapWriter.write(level, "levels/kvp", "lvl-1.txt");
			System.out.println("\nLevel saved to " + saved + '\n');
		} catch (IOException e) {
			System.err.println("Could not save level: " + e.getMessage());
		}
		printResults(game.playGame(PlayLevel.getLevel("./levels/kvp/lvl-1.txt"), 200, 0));

	}
}
