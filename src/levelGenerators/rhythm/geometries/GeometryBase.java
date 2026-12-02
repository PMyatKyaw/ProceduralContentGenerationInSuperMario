
package levelGenerators.rhythm.geometries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import levelGenerators.rhythm.GeometryCategory;

import engine.core.MarioLevelModel;

public abstract class GeometryBase {

    /**
     * Represents a weighted geometry variant and its
     * placement requirements.
     *
     * Height: number of tiles above groundY.
     * Depth: number of tiles at or below groundY.
     */
    public record GeometryVariant(
        int id,
        double weight,
        int width,
        int height,
        int depth,
        float minJumpDuration
    ) {}

    private final List<GeometryVariant> variants;
    private final Random random;

    protected GeometryBase(Random random) {
        this.random = random;
        this.variants = new ArrayList<>();
    }

    /**
     * Registers a new weighted geometry variant.
     */
    protected final void addVariant(
        double weight,
        int width,
        int height,
        int depth,
        float minJumpDuration
    ) {
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException(
                "Weight must be positive and finite"
            );
        }

        if (width <= 0 || height < 0 || depth < 0 ||
            !Float.isFinite(minJumpDuration) ||
            minJumpDuration < 0) {

            throw new IllegalArgumentException(
                "Invalid geometry properties"
            );
        }

        this.variants.add(new GeometryVariant(
            this.variants.size(),
            weight,
            width,
            height,
            depth,
            minJumpDuration
        ));
    }

    /**
     * Selects a weighted variant without additional
     * constraints.
     */
    public GeometryVariant pickVariant() {
        return pickVariant(variant -> true);
    }

    /**
     * Selects a weighted variant from the variants
     * that satisfy the provided constraints.
     */
    public GeometryVariant pickVariant(
        Predicate<GeometryVariant> constraint
    ) {
        List<GeometryVariant> validVariants =
            this.variants.stream()
                .filter(constraint)
                .toList();

        if (validVariants.isEmpty()) {
            return null;
        }

        double total = 0;

        for (GeometryVariant variant : validVariants) {
            total += variant.weight();
        }

        double r = this.random.nextDouble() * total;

        for (GeometryVariant variant : validVariants) {
            r -= variant.weight();

            if (r < 0) {
                return variant;
            }
        }

        return validVariants.get(
            validVariants.size() - 1
        );
    }

    /**
     * Builds a randomly selected geometry variant.
     */
    public void buildGeometry(
        MarioLevelModel model,
        int x,
        int groundY
    ) {
        GeometryVariant variant = pickVariant();

        if (variant != null) {
            buildGeometry(variant, model, x, groundY);
        }
    }

    /**
     * Builds a specific, previously selected variant.
     */
    public void buildGeometry(
        GeometryVariant variant,
        MarioLevelModel model,
        int x,
        int groundY
    ) {
        this.buildVariant(
            variant.id(),
            model,
            x,
            groundY + getYOffset()
        );
    }

    /**
     * How much longer than a variant's minimum jump duration
     * a jump may be and still use that variant (exclusive).
     *
     * With 0.5 s and 1.0 s jumps, this pairs short jumps with
     * small obstacles and long jumps with large obstacles, so
     * the level geometry visibly follows the rhythm instead of
     * long jumps landing on one-tile obstacles.
     */
    private static final float JUMP_MATCH_TOLERANCE = 0.5f;

    /**
     * Determines whether a variant is compatible
     * with the generated jump duration.
     *
     * A variant is compatible when the jump is at least its
     * minimum duration, but less than
     * minimum + JUMP_MATCH_TOLERANCE.
     */
    public boolean isJumpCompatible(
        GeometryVariant variant,
        float jumpDuration
    ) {
        float min = variant.minJumpDuration();

        return jumpDuration >= min
            && jumpDuration < min + JUMP_MATCH_TOLERANCE;
    }

    // ------------------------------------------------------------
    // Shared drawing helpers used by the concrete geometries.
    // ------------------------------------------------------------

    /** Removes ground from row y to the bottom of the map. */
    protected static void carvePit(
        MarioLevelModel model, int x, int y, int width
    ) {
        model.setRectangle(
            x, y, width, model.getHeight() - y,
            MarioLevelModel.EMPTY
        );
    }

    /** Fills a solid ground column from topY to the bottom of the map. */
    protected static void groundPillar(
        MarioLevelModel model, int x, int topY, int width
    ) {
        model.setRectangle(
            x, topY, width, model.getHeight() - topY,
            MarioLevelModel.GROUND
        );
    }

    /**
     * Draws a pipe whose top row is topY. If withFlower is set, the
     * pipe's top-left tile becomes a piranha-plant pipe tile.
     */
    protected static void pipe(
        MarioLevelModel model, int x, int topY,
        int height, boolean withFlower
    ) {
        model.setRectangle(x, topY, 2, height, MarioLevelModel.PIPE);

        if (withFlower) {
            model.setBlock(x, topY, MarioLevelModel.PIPE_FLOWER);
        }
    }

    /**
     * Draws coins at heights above baseY, one column per entry
     * (heights[i] tiles above baseY in column x + i).
     */
    protected static void coinShape(
        MarioLevelModel model, int x, int baseY, int[] heights
    ) {
        for (int i = 0; i < heights.length; i++) {
            model.setBlock(
                x + i, baseY - heights[i], MarioLevelModel.COIN
            );
        }
    }

    /**
     * Draws a jump-through platform at row y with a decorative,
     * non-solid trunk of trunkHeight rows underneath it.
     */
    protected static void platformWithTrunk(
        MarioLevelModel model, int x, int y,
        int width, int trunkHeight
    ) {
        if (trunkHeight > 0) {
            model.setRectangle(
                x, y + 1, width, trunkHeight,
                MarioLevelModel.PLATFORM_BACKGROUND
            );
        }

        model.setRectangle(x, y, width, 1, MarioLevelModel.PLATFORM);
    }

    public int getYOffset() {
        return 0;
    }

    protected abstract void buildVariant(
        int variantNum,
        MarioLevelModel model,
        int x,
        int y
    );

	/**
	 * Determines whether at least one geometry variant
	 * satisfies the provided constraints.
	 */
	public boolean hasValidVariant(
		Predicate<GeometryVariant> constraint
	) {
		return this.variants.stream()
			.anyMatch(constraint);
	}

	public abstract GeometryCategory getCategory();
}
