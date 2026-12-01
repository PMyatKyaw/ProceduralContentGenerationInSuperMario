package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

public class GeometryKoopa extends GeometryBase {

    public GeometryKoopa(Random random) {
        super(random);

        addVariant(
            1.2,    // Weight
            1,      // Width
            1,      // Height of placed map tile
            0,      // Depth
            0.5f    // Minimum jump duration
        );
    }

    @Override
    public int getYOffset() {
        return -1;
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
                model.setBlock(
                    x,
                    y,
                    MarioLevelModel.GREEN_KOOPA
                );
                break;
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ENEMY;
	}
}