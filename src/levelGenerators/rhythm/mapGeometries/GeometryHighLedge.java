package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryHighLedge extends GeometryBase {

	public GeometryHighLedge(Random random) {
		super(random);
		addVariant(1.2);
		addVariant(0.5);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		// High Ledge "y" should be "groundY - 4"
		// Low Ledge "y" should be "groundY - 2"
		// This basically means we start counting (x,y) at the left ledge
		switch (variantNum) {
		case 0:
			model.setRectangle(x, y, 4, 1, MarioLevelModel.PYRAMID_BLOCK);
			model.setRectangle(x, y + 4, 4, 100, MarioLevelModel.EMPTY);
			break;
		case 1:
			model.setRectangle(x, y, 4, 1, MarioLevelModel.PYRAMID_BLOCK);
			model.setRectangle(x - 1, y + 4, 6, 100, MarioLevelModel.EMPTY);
			break;
		}
	}
}
