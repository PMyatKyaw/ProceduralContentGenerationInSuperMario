
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryLargeGap extends GeometryBase {

    private static final int WIDTH = 6;

    public GeometryLargeGap(Random random) {
        super(random);

        addVariant(
            1.2,
            WIDTH,
            0,
            2,
            Float.MAX_VALUE
        );
    }

    @Override
    protected void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    ) {
    	model.setRectangle(
            x,
            y,
            WIDTH,
            model.getHeight() - y,
            MarioLevelModel.EMPTY
        );
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.GAP;
	}
}
