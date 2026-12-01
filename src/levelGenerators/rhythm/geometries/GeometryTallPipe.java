package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryTallPipe extends GeometryBase {

    private static final int WIDTH = 2;
    private static final int VARIANT_0_HEIGHT = 4;
    private static final int VARIANT_1_HEIGHT = 3;

    public GeometryTallPipe(Random random) {
        super(random);

        // Variant 0: four-tile-high pipe
        addVariant(
            1.2,
            WIDTH,
            VARIANT_0_HEIGHT,
            0,
            Float.MAX_VALUE
        );

        // Variant 1: three-tile-high pipe
        addVariant(
            0.5,
            WIDTH,
            VARIANT_1_HEIGHT,
            0,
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
        switch (variantNum) {
            case 0:
                model.setRectangle(
                    x,
                    y - VARIANT_0_HEIGHT,
                    WIDTH,
                    VARIANT_0_HEIGHT,
                    MarioLevelModel.PIPE
                );
                break;

            case 1:
                model.setRectangle(
                    x,
                    y - VARIANT_1_HEIGHT,
                    WIDTH,
                    VARIANT_1_HEIGHT,
                    MarioLevelModel.PIPE
                );
                break;
        }
    }
	
	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.PIPE;
	}
}