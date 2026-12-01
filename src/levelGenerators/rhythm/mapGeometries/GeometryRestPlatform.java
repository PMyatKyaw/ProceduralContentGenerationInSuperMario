package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryRestPlatform extends GeometryBase {

	public GeometryRestPlatform(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.6);
		addVariant(0.6);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// "y" should be groundY
		switch (variantNum) {
		case 0:
			model.setRectangle(x, y, 3, 1, MarioLevelModel.PLATFORM);
			model.setRectangle(x, y + 1, 3, 1, MarioLevelModel.PLATFORM_BACKGROUND);
			break;
		case 1:
			model.setBlock(x + 1, y - 2, MarioLevelModel.LIFE_HIDDEN_BLOCK);
			model.setRectangle(x, y, 3, 1, MarioLevelModel.PLATFORM);
			model.setRectangle(x, y + 1, 3, 1, MarioLevelModel.PLATFORM_BACKGROUND);
			break;
		case 2:
			model.setBlock(x + 1, y - 2, MarioLevelModel.COIN_BRICK);
			model.setRectangle(x, y, 3, 1, MarioLevelModel.PLATFORM);
			model.setRectangle(x, y + 1, 3, 1, MarioLevelModel.PLATFORM_BACKGROUND);
			break;
		}
	}
}
