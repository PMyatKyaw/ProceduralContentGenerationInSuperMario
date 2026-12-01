
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryOverheadBricks extends GeometryBase {

    private static final int BRICK_HEIGHT = 4;

    public GeometryOverheadBricks(Random random) {
        super(random);

        // Small brick formation
        addVariant(1.2, 3, BRICK_HEIGHT, 0, 0.0f);

        // Large brick formation
        addVariant(0.6, 5, BRICK_HEIGHT, 0, 0.0f);

        // Brick formation containing a coin
        addVariant(0.8, 5, BRICK_HEIGHT, 0, 0.0f);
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

            case 0 -> {
                model.setRectangle(
                    x, brickY, 3, 1,
                    MarioLevelModel.NORMAL_BRICK
                );
            }

            case 1 -> {
                model.setRectangle(
                    x, brickY, 5, 1,
                    MarioLevelModel.NORMAL_BRICK
                );
            }

            case 2 -> {
                model.setRectangle(
                    x, brickY, 5, 1,
                    MarioLevelModel.NORMAL_BRICK
                );

                model.setBlock(
                    x + 2,
                    brickY,
                    MarioLevelModel.COIN_BRICK
                );
            }
        }
    }
}
