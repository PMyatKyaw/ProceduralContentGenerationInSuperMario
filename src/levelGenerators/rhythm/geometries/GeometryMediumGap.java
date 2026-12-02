package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Medium pits for long (1.0 s) jumps.
 *
 * y is the top row of the ground.
 */
public class GeometryMediumGap extends GeometryBase {

    public GeometryMediumGap(Random random) {
        super(random);

        // Variant 0: plain four-tile pit.
        addVariant(1.0, 4, 0, 2, 1.0f);

        // Variant 1: pit with a coin arc tracing the jump.
        addVariant(0.7, 4, 4, 2, 1.0f);

        // Variant 2: stepping stone. A one-tile pillar splits a
        // five-tile pit into two short hops. Confident players
        // clear it in one jump, cautious ones can tap the pillar.
        addVariant(0.6, 5, 0, 2, 1.0f);

        // Variant 3: framed pit. Hard blocks on both edges make the
        // pit readable from a distance.
        addVariant(0.4, 5, 1, 2, 1.0f);
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> carvePit(model, x, y, 4);

            case 1 -> {
                carvePit(model, x, y, 4);
                coinShape(model, x, y, new int[] {3, 4, 4, 3});
            }

            case 2 -> {
                carvePit(model, x, y, 5);
                groundPillar(model, x + 2, y, 1);
            }

            case 3 -> {
                model.setBlock(x, y - 1, MarioLevelModel.PYRAMID_BLOCK);
                carvePit(model, x + 1, y, 3);
                model.setBlock(x + 4, y - 1, MarioLevelModel.PYRAMID_BLOCK);
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.GAP;
	}
}
