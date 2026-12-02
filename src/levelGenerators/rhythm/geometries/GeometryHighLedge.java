package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * High jump-through platforms for long (1.0 s) jumps. Players can
 * walk underneath them, so they act as optional upper routes that
 * add vertical layering to the level.
 *
 * Previously the minimum jump duration was Float.MAX_VALUE (never
 * placed) and the category was GAP. It is now ELEVATED_PLATFORM,
 * matching the grammar.
 *
 * y is four rows above the top of the ground (getYOffset() = -4).
 * The ground surface is therefore row y + 4.
 */
public class GeometryHighLedge extends GeometryBase {

    private static final int HEIGHT = 4;

    /** Rows of trunk between the platform and the ground. */
    private static final int TRUNK = HEIGHT - 1;

    public GeometryHighLedge(Random random) {
        super(random);

        // Variant 0: four-tile high platform on a trunk.
        addVariant(1.0, 4, 4, 0, 1.0f);

        // Variant 1: high platform topped with a coin row,
        // the reward for taking the upper route.
        addVariant(0.6, 4, 5, 0, 1.0f);

        // Variant 2: assisted climb. A hard block in front is the
        // first step, so the upper route is easy to reach.
        addVariant(0.5, 5, 4, 0, 1.0f);

        // Variant 3: high platform with a power-up block above it,
        // only reachable from the platform.
        addVariant(0.35, 4, 8, 0, 1.0f);
    }

    @Override
    public int getYOffset() {
        return -HEIGHT;
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> platformWithTrunk(model, x, y, 4, TRUNK);

            case 1 -> {
                platformWithTrunk(model, x, y, 4, TRUNK);
                coinShape(model, x, y, new int[] {1, 1, 1, 1});
            }

            case 2 -> {
                model.setBlock(
                    x, y + TRUNK, MarioLevelModel.PYRAMID_BLOCK
                );
                platformWithTrunk(model, x + 1, y, 4, TRUNK);
            }

            case 3 -> {
                platformWithTrunk(model, x, y, 4, TRUNK);
                model.setBlock(
                    x + 1, y - 4, MarioLevelModel.SPECIAL_QUESTION_BLOCK
                );
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ELEVATED_PLATFORM;
	}
}
