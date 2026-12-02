package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Low pipes.
 *
 * y is the top row of the ground.
 */
public class GeometryShortPipe extends GeometryBase {

    public GeometryShortPipe(Random random) {
        super(random);

        // Variant 0: two-tile-high pipe.
        addVariant(1.0, 2, 2, 0, 1.0f);

        // Variant 1: one-tile stub, half sunk into the ground.
        addVariant(0.8, 2, 1, 1, 0.5f);

        // Variant 2: two-tile pipe with a piranha plant.
        // Rare, so it reads as a surprise rather than a pattern.
        addVariant(0.35, 2, 2, 0, 1.0f);

        // Variant 3: pipe pair. A stub followed by a taller pipe
        // reads as a little skyline and invites a hop-hop.
        addVariant(0.5, 5, 2, 1, 1.0f);
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> pipe(model, x, y - 2, 2, false);

            case 1 -> pipe(model, x, y - 1, 2, false);

            case 2 -> pipe(model, x, y - 2, 2, true);

            case 3 -> {
                pipe(model, x, y - 1, 2, false);
                pipe(model, x + 3, y - 2, 2, false);
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.PIPE;
	}
}
