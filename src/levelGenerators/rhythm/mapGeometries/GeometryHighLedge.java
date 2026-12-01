package levelGenerators.rhythm.mapGeometries;

import java.util.Random;

import engine.core.MarioLevelModel;

public class GeometryHighLedge extends GeometryBase {

	public GeometryHighLedge(Random random) {
		super(random);
		addVariant(0.5);
		addVariant(1.2);
	}

	@Override
	protected void buildVariant(int variantNum, MarioLevelModel model, int x, int y) {
		switch (variantNum) {
		case 0:
			break;
		case 1:
			break;
		}
	}
}
