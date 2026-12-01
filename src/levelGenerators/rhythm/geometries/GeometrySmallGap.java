
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometrySmallGap extends GeometryBase {

    private static final int WIDTH = 2;

    public GeometrySmallGap(Random random) {
        super(random);

        addVariant(
            1.2,    // Weight
            WIDTH,  // Width
            0,      // Height above ground
            2,      // Depth below and including groundY
            0.5f    // Minimum jump duration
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
