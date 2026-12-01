
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryQuestionBlock extends GeometryBase {

    private static final int BLOCK_HEIGHT = 4;

    public GeometryQuestionBlock(Random random) {
        super(random);

        // Single coin question block
        addVariant(1.2, 1, BLOCK_HEIGHT, 0, 0.0f);

        // Single power-up question block
        addVariant(0.4, 1, BLOCK_HEIGHT, 0, 0.0f);

        // Mixed reward formation
        addVariant(0.6, 3, BLOCK_HEIGHT, 0, 0.0f);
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

            case 0 -> {
                model.setBlock(
                    x, blockY,
                    MarioLevelModel.COIN_QUESTION_BLOCK
                );
            }

            case 1 -> {
                model.setBlock(
                    x, blockY,
                    MarioLevelModel.SPECIAL_QUESTION_BLOCK
                );
            }

            case 2 -> {
                model.setBlock(
                    x, blockY,
                    MarioLevelModel.COIN_QUESTION_BLOCK
                );

                model.setBlock(
                    x + 1, blockY,
                    MarioLevelModel.NORMAL_BRICK
                );

                model.setBlock(
                    x + 2, blockY,
                    MarioLevelModel.SPECIAL_QUESTION_BLOCK
                );
            }
        }
    }
}
