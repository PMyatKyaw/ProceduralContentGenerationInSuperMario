package levelGenerators.rhythm;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;

public class LevelGenerator implements MarioLevelGenerator {
    
    /**
     * Generates a playable Mario level
     *
     * @param model the model used to construct the level
     * @param timer the time available for generation
     * @return the generated level as a string
     */
    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {

        // Retrieve the dimensions of the level
        int width = model.getWidth();
        int height = model.getHeight();

        // Initialize the level with empty tiles
        model.clearMap();

        // Determine the starting height of the ground
        int groundY = height - 2;

        // Generate two rows of solid ground
        model.setRectangle(
            0,
            groundY,
            width,
            2,
            MarioLevelModel.GROUND
        );

        // Place Mario at the beginning of the level
        model.setBlock(
            1,
            groundY - 1,
            MarioLevelModel.MARIO_START
        );

        // Place the exit at the end of the level
        model.setBlock(
            width - 2,
            groundY - 1,
            MarioLevelModel.MARIO_EXIT
        );

        // Return the completed level
        return model.getMap();
    }

    @Override
    public String getGeneratorName() {
        return "Rhythm-Based Level Generator";
    }
}
