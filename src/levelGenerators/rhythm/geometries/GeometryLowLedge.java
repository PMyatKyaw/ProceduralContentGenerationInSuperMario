package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryLowLedge extends GeometryBase {

    private static final int WIDTH = 3;
    private static final int HEIGHT = 2;

    public GeometryLowLedge(Random random) {
        super(random);

        addVariant(
            1.2,
            WIDTH,
            HEIGHT,
            0,
            0.5f
        );
    }

    @Override
    public int getYOffset() {
        return -HEIGHT;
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
                    y,
                    WIDTH,
                    1,
                    MarioLevelModel.PLATFORM
                );
                break;
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ELEVATED_PLATFORM;
	}
}