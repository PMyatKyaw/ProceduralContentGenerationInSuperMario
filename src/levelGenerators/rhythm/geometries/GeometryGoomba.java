package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Goomba encounters.
 *
 * y is the row directly above the ground (getYOffset() = -1),
 * where enemies stand.
 */
public class GeometryGoomba extends GeometryBase {

    public GeometryGoomba(Random random) {
        super(random);

        // Variant 0: single goomba.
        addVariant(1.0, 1, 1, 0, 0.5f);

        // Variant 1: goomba pair, the classic double stomp.
        addVariant(0.6, 3, 1, 0, 1.0f);

        // Variant 2: winged goomba that hops, which changes the
        // timing of the jump.
        addVariant(0.35, 1, 1, 0, 1.0f);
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

            case 0 -> model.setBlock(x, y, MarioLevelModel.GOOMBA);

            case 1 -> {
                model.setBlock(x, y, MarioLevelModel.GOOMBA);
                model.setBlock(x + 2, y, MarioLevelModel.GOOMBA);
            }

            case 2 -> model.setBlock(x, y, MarioLevelModel.GOOMBA_WINGED);
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ENEMY;
	}
}
