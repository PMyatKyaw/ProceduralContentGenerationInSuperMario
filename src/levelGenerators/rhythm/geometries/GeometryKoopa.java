package levelGenerators.rhythm.geometries;

import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryCategory;

/**
 * Shelled enemy encounters.
 *
 * y is the row directly above the ground (getYOffset() = -1),
 * where enemies stand.
 */
public class GeometryKoopa extends GeometryBase {

    public GeometryKoopa(Random random) {
        super(random);

        // Variant 0: green koopa.
        addVariant(1.0, 1, 1, 0, 0.5f);

        // Variant 1: red koopa, a different colour for visual
        // variety with the same jump.
        addVariant(0.6, 1, 1, 0, 0.5f);

        // Variant 2: winged green koopa (paratroopa) that bounces
        // toward the player.
        addVariant(0.35, 1, 1, 0, 1.0f);

        // Variant 3: spiny. It cannot be stomped, so the player has
        // to clear it completely with a full jump.
        addVariant(0.25, 1, 1, 0, 1.0f);

        // Variant 4: koopa and goomba convoy. Stomping the koopa and
        // kicking its shell into the goomba is the reward.
        addVariant(0.4, 3, 1, 0, 1.0f);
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

            case 0 -> model.setBlock(x, y, MarioLevelModel.GREEN_KOOPA);

            case 1 -> model.setBlock(x, y, MarioLevelModel.RED_KOOPA);

            case 2 -> model.setBlock(
                x, y, MarioLevelModel.GREEN_KOOPA_WINGED
            );

            case 3 -> model.setBlock(x, y, MarioLevelModel.SPIKY);

            case 4 -> {
                model.setBlock(x, y, MarioLevelModel.GREEN_KOOPA);
                model.setBlock(x + 2, y, MarioLevelModel.GOOMBA);
            }
        }
    }

	@Override
	public GeometryCategory getCategory() {
		return GeometryCategory.ENEMY;
	}
}
