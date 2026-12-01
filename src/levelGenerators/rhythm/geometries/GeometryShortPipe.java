
package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryShortPipe extends GeometryBase {

    private static final int WIDTH = 2;

    public GeometryShortPipe(Random random) {
        super(random);

        // Variant 0: two-tile-high pipe
        addVariant(
            1.2,
            WIDTH,
            2,
            0,
            1.0f
        );

        // Variant 1: one-tile-high pipe
        addVariant(
            0.5,
            WIDTH,
            1,
            1,
            0.5f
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
                    x, y - 2, WIDTH, 2,
                    MarioLevelModel.PIPE
                );
                break;

            case 1:
                model.setRectangle(
                    x, y - 1, WIDTH, 2,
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
