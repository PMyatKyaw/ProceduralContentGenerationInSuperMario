package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryMediumGap extends GeometryBase {

    private static final int WIDTH = 4;

    public GeometryMediumGap(Random random) {
        super(random);

        addVariant(
            1.2,    	// Weight
            WIDTH,  		 // Width
            0,      	// Height
            2,      	// Depth
            1.0f    // Minimum jump duration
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