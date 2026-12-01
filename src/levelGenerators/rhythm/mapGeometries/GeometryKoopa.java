package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryKoopa extends GeometryBase {

	public GeometryKoopa(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.5);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// "y" should be groundY - 1
		switch (variantNum) {
		case 0: // single koopa
			model.setBlock(x, y, MarioLevelModel.GREEN_KOOPA);
			break;
		case 1: // double koopa
			model.setBlock(x, y, MarioLevelModel.GREEN_KOOPA);
			model.setBlock(x + 2, y, MarioLevelModel.GREEN_KOOPA);
			break;
		}
	}
}
