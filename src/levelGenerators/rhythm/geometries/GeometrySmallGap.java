package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Short pits for short (0.5 s) jumps.
 *
 * y is the top row of the ground.
 */
public class GeometrySmallGap extends GeometryBase {

    public GeometrySmallGap(Random random) {
        super(random);

        // Variant 0: plain two-tile pit.
        addVariant(1.0, 2, 0, 2, 0.5f);

        // Variant 1: pit with two coins at the top of the jump arc,
        // rewarding a well-timed jump and pointing the eye across.
        addVariant(0.6, 2, 3, 2, 0.5f);

        // Variant 2: hard block on the near edge of the pit.
        // The player hops onto the lip and off it over the pit,
        // like the stair ends in classic Mario levels.
        addVariant(0.4, 3, 1, 2, 0.5f);
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
        switch (variantNum) {

            case 0 -> carvePit(model, x, y, 2);

            case 1 -> {
                carvePit(model, x, y, 2);
                coinShape(model, x, y, new int[] {3, 3});
            }

            case 2 -> {
                model.setBlock(x, y - 1, MarioLevelModel.PYRAMID_BLOCK);
                carvePit(model, x + 1, y, 2);
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.GAP;
	}
}
