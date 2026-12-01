package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryGoomba extends GeometryBase {

	public GeometryGoomba(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.5);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// "y" should be groundY - 1
		switch (variantNum) {
		case 0: // single goomba
			model.setBlock(x, y, MarioLevelModel.GOOMBA);
			break;
		case 1: // double goomba
			model.setBlock(x, y, MarioLevelModel.GOOMBA);
			model.setBlock(x + 1, y, MarioLevelModel.GOOMBA);
			break;
		}
	}
}
