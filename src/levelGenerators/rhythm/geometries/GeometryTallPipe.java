package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Tall pipes for long (1.0 s) jumps. These give the level its
 * strongest vertical silhouettes.
 *
 * Previously the minimum jump duration was Float.MAX_VALUE, which
 * meant tall pipes could never be placed.
 *
 * y is the top row of the ground.
 */
public class GeometryTallPipe extends GeometryBase {

    public GeometryTallPipe(Random random) {
        super(random);

        // Variant 0: three-tile-high pipe.
        addVariant(1.0, 2, 3, 0, 1.0f);

        // Variant 1: assisted four-tile pipe. A hard block in front
        // acts as a step, so the tallest pipe stays fair.
        addVariant(0.5, 3, 4, 0, 1.0f);

        // Variant 2: three-tile pipe with a piranha plant.
        addVariant(0.35, 2, 3, 0, 1.0f);

        // Variant 3: four-tile pipe without a step, for players who
        // have mastered the full jump.
        addVariant(0.3, 2, 4, 0, 1.0f);
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> pipe(model, x, y - 3, 3, false);

            case 1 -> {
                model.setBlock(x, y - 1, MarioLevelModel.PYRAMID_BLOCK);
                pipe(model, x + 1, y - 4, 4, false);
            }

            case 2 -> pipe(model, x, y - 3, 3, true);

            case 3 -> pipe(model, x, y - 4, 4, false);
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.PIPE;
	}
}
