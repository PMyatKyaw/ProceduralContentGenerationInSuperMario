package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Safe resting areas for waiting actions. Rests are flat and free of
 * hazards, and often hold a small reward.
 *
 * Reward blocks sit four rows above the ground. Previously they were
 * two rows up, low enough that big Mario walked into them.
 *
 * y is the top row of the ground.
 */
public class GeometryRestPlatform extends GeometryBase {

    private static final int WIDTH = 3;
    private static final int BLOCK_HEIGHT = 4;

    public GeometryRestPlatform(Random random) {
		super(random);

		// Variant 0: plain resting area.
		addVariant(1.0, WIDTH, 0, 0, 0.0f);

		// Variant 1: hidden 1-up block, a secret for curious players.
		addVariant(0.4, WIDTH, BLOCK_HEIGHT, 0, 0.0f);

		// Variant 2: coin brick.
		addVariant(0.6, WIDTH, BLOCK_HEIGHT, 0, 0.0f);

		// Variant 3: small coin arch.
		addVariant(0.5, WIDTH, 3, 0, 0.0f);
	}

    @Override
	protected void buildVariant(
		int variantNum,
		MarioLevelModel model,
		int x,
		int y
	) {
		int blockY = y - BLOCK_HEIGHT;

		switch (variantNum) {

			case 0 -> {
				// Plain resting area.
				// Preserve the existing flat ground.
			}

			case 1 -> model.setBlock(
				x + 1, blockY, MarioLevelModel.LIFE_HIDDEN_BLOCK
			);

			case 2 -> model.setBlock(
				x + 1, blockY, MarioLevelModel.COIN_BRICK
			);

			case 3 -> coinShape(model, x, y, new int[] {2, 3, 2});
		}
	}

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.DECORATION;
	}
}
