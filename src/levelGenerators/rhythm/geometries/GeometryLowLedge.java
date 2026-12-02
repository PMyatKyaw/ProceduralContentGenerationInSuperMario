package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Low raised terrain: jump-through platforms and block hills.
 *
 * y is two rows above the top of the ground (getYOffset() = -2).
 * The ground surface is therefore row y + 2, and the row the player
 * walks in is y + 1.
 */
public class GeometryLowLedge extends GeometryBase {

    private static final int HEIGHT = 2;

    public GeometryLowLedge(Random random) {
        super(random);

        // Variant 0: three-tile jump-through platform on a
        // decorative trunk.
        addVariant(1.0, 3, 2, 0, 0.5f);

        // Variant 1: wide five-tile platform with coins on top.
        addVariant(0.6, 5, 3, 0, 1.0f);

        // Variant 2: hill. A solid block pyramid (1-2-2-1) the player
        // has to jump onto or over.
        addVariant(0.5, 4, 2, 0, 1.0f);

        // Variant 3: two-tier platforms, a small staircase in the
        // sky that rewards climbing.
        addVariant(0.45, 5, 4, 0, 1.0f);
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

            case 0 -> platformWithTrunk(model, x, y, 3, 1);

            case 1 -> {
                platformWithTrunk(model, x, y, 5, 1);
                coinShape(model, x + 1, y, new int[] {1, 1, 1});
            }

            case 2 -> {
                int bottom = y + 1;
                model.setBlock(x, bottom, MarioLevelModel.PYRAMID_BLOCK);
                model.setRectangle(
                    x + 1, y, 2, 2, MarioLevelModel.PYRAMID_BLOCK
                );
                model.setBlock(x + 3, bottom, MarioLevelModel.PYRAMID_BLOCK);
            }

            case 3 -> {
                // Trunks first, platforms on top.
                // Low tier: columns x..x+2 at row y.
                // High tier: columns x+2..x+4 at row y-2.
                model.setRectangle(
                    x, y + 1, 3, 1, MarioLevelModel.PLATFORM_BACKGROUND
                );
                model.setBlock(
                    x + 2, y - 1, MarioLevelModel.PLATFORM_BACKGROUND
                );
                model.setRectangle(
                    x + 3, y - 1, 2, 3, MarioLevelModel.PLATFORM_BACKGROUND
                );

                model.setRectangle(x, y, 3, 1, MarioLevelModel.PLATFORM);
                model.setRectangle(
                    x + 2, y - 2, 3, 1, MarioLevelModel.PLATFORM
                );
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ELEVATED_PLATFORM;
	}
}
