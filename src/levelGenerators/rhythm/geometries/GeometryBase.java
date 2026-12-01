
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
     * Determines whether a variant is compatible
     * with the generated jump duration.
     */
    public boolean isJumpCompatible(
        GeometryVariant variant,
        float jumpDuration
    ) {
        return jumpDuration >= variant.minJumpDuration();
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
