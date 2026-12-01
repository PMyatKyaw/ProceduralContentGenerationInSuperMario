package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryTallPipe extends GeometryBase {

	public GeometryTallPipe(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.5);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// "y" should be groundY
		switch (variantNum) {
		case 0:
			model.setRectangle(x, y - 3, 2, 3, MarioLevelModel.PIPE);
			break;
		case 1:
			model.setRectangle(x, y - 4, 2, 4, MarioLevelModel.PIPE);
			break;
		}
	}
}
