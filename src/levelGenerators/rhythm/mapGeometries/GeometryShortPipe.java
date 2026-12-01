package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryShortPipe extends GeometryBase {

	public GeometryShortPipe(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.5);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// "y" should be groundY
		switch (variantNum) {
		case 0:
			model.setRectangle(x, y - 2, 2, 2, MarioLevelModel.PIPE);
			break;
		case 1:
			model.setRectangle(x, y - 1, 2, 2, MarioLevelModel.PIPE);
			break;
		}
	}
}
