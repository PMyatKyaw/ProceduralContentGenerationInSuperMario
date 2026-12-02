package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Wide pits for long (1.0 s) jumps. These are the biggest
 * gap set pieces and are kept rarer through the grammar weights.
 *
 * Previously the minimum jump duration was Float.MAX_VALUE, which
 * meant large gaps could never be placed.
 *
 * y is the top row of the ground.
 */
public class GeometryLargeGap extends GeometryBase {

    public GeometryLargeGap(Random random) {
        super(random);

        // Variant 0: plain five-tile pit.
        addVariant(0.8, 5, 0, 2, 1.0f);

        // Variant 1: island. A raised two-tile pillar in the middle
        // of a six-tile pit gives a safe landing spot and turns the
        // jump into a hop-hop.
        addVariant(0.8, 6, 1, 2, 1.0f);

        // Variant 2: five-tile pit with a tall coin arc that shows
        // the player how high to jump.
        addVariant(0.5, 5, 5, 2, 1.0f);
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> carvePit(model, x, y, 5);

            case 1 -> {
                carvePit(model, x, y, 6);
                groundPillar(model, x + 2, y - 1, 2);
            }

            case 2 -> {
                carvePit(model, x, y, 5);
                coinShape(model, x, y, new int[] {3, 4, 5, 4, 3});
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.GAP;
	}
}
