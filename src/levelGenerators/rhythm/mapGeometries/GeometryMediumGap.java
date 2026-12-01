package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryMediumGap extends GeometryBase {

	public GeometryMediumGap(Random random) {
		super(random);
		addVariant(1.2);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// Small Gap Width : 2
		// Medium Gap Width : 4
		// Large Gap Width : 6
		// "y" should be groundY
		switch (variantNum) {
		case 0:
			model.setRectangle(x, y, 4, 100, MarioLevelModel.EMPTY);
			break;
		}
	}
}
