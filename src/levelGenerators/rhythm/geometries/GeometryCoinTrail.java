package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Coin formations placed during movement. Coins guide the eye and
 * hint at the line the player should take.
 *
 * y is the top row of the ground.
 */
public class GeometryCoinTrail extends GeometryBase {

    public GeometryCoinTrail(Random random) {
        super(random);

        // Weight, width, height, depth, minimum jump duration

        // Variant 0: short trail at walking height.
        addVariant(1.0, 3, 1, 0, 0.0f);

        // Variant 1: long trail at walking height.
        addVariant(0.7, 5, 1, 0, 0.0f);

        // Variant 2: arch, an invitation to jump.
        addVariant(0.5, 5, 3, 0, 0.0f);

        // Variant 3: floating 3x2 cluster, collected with one jump.
        addVariant(0.4, 3, 3, 0, 0.0f);

        // Variant 4: rising diagonal that pulls the eye forward.
        addVariant(0.35, 4, 4, 0, 0.0f);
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

            case 0 -> model.setRectangle(
                x, y - 1, 3, 1, MarioLevelModel.COIN
            );

            case 1 -> model.setRectangle(
                x, y - 1, 5, 1, MarioLevelModel.COIN
            );

            case 2 -> coinShape(model, x, y, new int[] {1, 2, 3, 2, 1});

            case 3 -> model.setRectangle(
                x, y - 3, 3, 2, MarioLevelModel.COIN
            );

            case 4 -> coinShape(model, x, y, new int[] {1, 2, 3, 4});
        }
    }
}
