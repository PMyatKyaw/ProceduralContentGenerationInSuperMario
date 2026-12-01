
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryCoinTrail extends GeometryBase {

    public GeometryCoinTrail(Random random) {
        super(random);

        // Weight, width, height, depth, minimum jump duration
        addVariant(1.2, 3, 1, 0, 0.0f);
        addVariant(0.8, 5, 1, 0, 0.0f);
        addVariant(0.5, 5, 3, 0, 0.0f);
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
        switch (variantNum) {

            case 0 -> {
                // Short horizontal coin trail
                model.setRectangle(
                    x, y - 1, 3, 1,
                    MarioLevelModel.COIN
                );
            }

            case 1 -> {
                // Long horizontal coin trail
                model.setRectangle(
                    x, y - 1, 5, 1,
                    MarioLevelModel.COIN
                );
            }

            case 2 -> {
                // Arched coin trail
                int[] heights = {1, 2, 3, 2, 1};

                for (int i = 0; i < heights.length; i++) {
                    model.setBlock(
                        x + i,
                        y - heights[i],
                        MarioLevelModel.COIN
                    );
                }
            }
        }
    }
}
