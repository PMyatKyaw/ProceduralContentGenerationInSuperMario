package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Floating brick formations placed during movement.
 *
 * Bricks sit four rows above the ground (three tiles of headroom),
 * the standard Mario block height.
 *
 * y is the top row of the ground.
 */
public class GeometryOverheadBricks extends GeometryBase {

    private static final int BRICK_HEIGHT = 4;

    /** Second tier, reachable by standing on the first tier. */
    private static final int UPPER_HEIGHT = 8;

    public GeometryOverheadBricks(Random random) {
        super(random);

        // Variant 0: small three-brick row.
        addVariant(1.0, 3, BRICK_HEIGHT, 0, 0.0f);

        // Variant 1: long five-brick row.
        addVariant(0.6, 5, BRICK_HEIGHT, 0, 0.0f);

        // Variant 2: five bricks with a hidden coin brick.
        addVariant(0.7, 5, BRICK_HEIGHT, 0, 0.0f);

        // Variant 3: classic layout. Bricks and question blocks
        // alternate, with a power-up block floating above the middle.
        addVariant(0.45, 5, UPPER_HEIGHT, 0, 0.0f);

        // Variant 4: three bricks hiding a power-up in the middle.
        addVariant(0.4, 3, BRICK_HEIGHT, 0, 0.0f);

        // Variant 5: four bricks with a coin row on top, which
        // encourages the player to jump up onto the bricks.
        addVariant(0.35, 4, BRICK_HEIGHT + 1, 0, 0.0f);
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
        int brickY = y - BRICK_HEIGHT;

        switch (variantNum) {

            case 0 -> model.setRectangle(
                x, brickY, 3, 1, MarioLevelModel.NORMAL_BRICK
            );

            case 1 -> model.setRectangle(
                x, brickY, 5, 1, MarioLevelModel.NORMAL_BRICK
            );

            case 2 -> {
                model.setRectangle(
                    x, brickY, 5, 1, MarioLevelModel.NORMAL_BRICK
                );
                model.setBlock(x + 2, brickY, MarioLevelModel.COIN_BRICK);
            }

            case 3 -> {
                model.setBlock(x, brickY, MarioLevelModel.NORMAL_BRICK);
                model.setBlock(
                    x + 1, brickY, MarioLevelModel.COIN_QUESTION_BLOCK
                );
                model.setBlock(x + 2, brickY, MarioLevelModel.NORMAL_BRICK);
                model.setBlock(
                    x + 3, brickY, MarioLevelModel.COIN_QUESTION_BLOCK
                );
                model.setBlock(x + 4, brickY, MarioLevelModel.NORMAL_BRICK);

                model.setBlock(
                    x + 2, y - UPPER_HEIGHT,
                    MarioLevelModel.SPECIAL_QUESTION_BLOCK
                );
            }

            case 4 -> {
                model.setRectangle(
                    x, brickY, 3, 1, MarioLevelModel.NORMAL_BRICK
                );
                model.setBlock(
                    x + 1, brickY, MarioLevelModel.SPECIAL_BRICK
                );
            }

            case 5 -> {
                model.setRectangle(
                    x, brickY, 4, 1, MarioLevelModel.NORMAL_BRICK
                );
                model.setRectangle(
                    x, brickY - 1, 4, 1, MarioLevelModel.COIN
                );
            }
        }
    }
}
