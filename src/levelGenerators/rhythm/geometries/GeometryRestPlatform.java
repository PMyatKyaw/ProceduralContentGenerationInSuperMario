
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryRestPlatform extends GeometryBase {

    private static final int WIDTH = 3;

    public GeometryRestPlatform(Random random) {
		super(random);

		// Plain resting area
		addVariant(1.2, 3, 0, 0, 0.0f);

		// Hidden life block
		addVariant(0.6, 3, 2, 0, 0.0f);

		// Coin brick
		addVariant(0.6, 3, 2, 0, 0.0f);
	}

    @Override
	protected void buildVariant(
		int variantNum,
		MarioLevelModel model,
		int x,
		int y
	) {
		switch (variantNum) {

			case 0:
				// Plain resting area.
				// Preserve the existing flat ground.
				break;

			case 1:
				// Resting area with a hidden life block.
				model.setBlock(
					x + 1,
					y - 2,
					MarioLevelModel.LIFE_HIDDEN_BLOCK
				);
				break;

			case 2:
				// Resting area with a coin brick.
				model.setBlock(
					x + 1,
					y - 2,
					MarioLevelModel.COIN_BRICK
				);
				break;
		}
	}

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.DECORATION;
	}
}
