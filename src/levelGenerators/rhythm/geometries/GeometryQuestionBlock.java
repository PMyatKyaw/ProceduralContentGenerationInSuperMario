package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Question-block reward formations placed during movement.
 *
 * Blocks sit four rows above the ground (three tiles of headroom).
 *
 * y is the top row of the ground.
 */
public class GeometryQuestionBlock extends GeometryBase {

    private static final int BLOCK_HEIGHT = 4;

    public GeometryQuestionBlock(Random random) {
        super(random);

        // Variant 0: single coin question block.
        addVariant(1.0, 1, BLOCK_HEIGHT, 0, 0.0f);

        // Variant 1: single power-up question block.
        addVariant(0.4, 1, BLOCK_HEIGHT, 0, 0.0f);

        // Variant 2: mixed reward formation (coin, brick, power-up).
        addVariant(0.6, 3, BLOCK_HEIGHT, 0, 0.0f);

        // Variant 3: row of three coin question blocks.
        addVariant(0.45, 3, BLOCK_HEIGHT, 0, 0.0f);

        // Variant 4: coin question block above a short coin line.
        // The coins lead the player under the block.
        addVariant(0.35, 3, BLOCK_HEIGHT, 0, 0.0f);
    }

    @Override
    public GeometryCategory getCategory() {
        return GeometryCategory.DECORATION;
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        int blockY = y - BLOCK_HEIGHT;

        switch (variantNum) {

            case 0 -> model.setBlock(
                x, blockY, MarioLevelModel.COIN_QUESTION_BLOCK
            );

            case 1 -> model.setBlock(
                x, blockY, MarioLevelModel.SPECIAL_QUESTION_BLOCK
            );

            case 2 -> {
                model.setBlock(
                    x, blockY, MarioLevelModel.COIN_QUESTION_BLOCK
                );
                model.setBlock(x + 1, blockY, MarioLevelModel.NORMAL_BRICK);
                model.setBlock(
                    x + 2, blockY, MarioLevelModel.SPECIAL_QUESTION_BLOCK
                );
            }

            case 3 -> model.setRectangle(
                x, blockY, 3, 1, MarioLevelModel.COIN_QUESTION_BLOCK
            );

            case 4 -> {
                model.setRectangle(x, y - 1, 3, 1, MarioLevelModel.COIN);
                model.setBlock(
                    x + 1, blockY, MarioLevelModel.COIN_QUESTION_BLOCK
                );
            }
        }
    }
}
