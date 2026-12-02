
package levelGenerators.rhythm;

import engine.core.MarioLevelModel;

import java.util.EnumMap;
import java.util.Map;

import levelGenerators.rhythm.geometries.GeometryBase.GeometryVariant;

public class GeometryConstraints {

    // Map boundary constraints
    private static final int SAFE_START_TILES = 10;
    private static final int SAFE_END_TILES = 10;

    // Geometry spacing constraints
    private static final int MIN_OBSTACLE_SPACING = 4;
    private static final int MIN_DECORATION_SPACING = 1;

    // Geometry repetition constraints
    private static final int MAX_CONSECUTIVE_GEOMETRY = 2;
    private static final int MAX_CONSECUTIVE_CATEGORY = 2;

    // The same decoration (e.g. coin trail) may not appear
    // twice in a row, so movement sections stay varied.
    private static final int MAX_CONSECUTIVE_DECORATION = 1;

    // Minimum geometry diversity targets
    private static final int MIN_GAPS = 1;
    private static final int MIN_PIPES = 1;
    private static final int MIN_ENEMIES = 2;
    private static final int MIN_ELEVATED_PLATFORMS = 1;

    // Maximum number of geometries per category
    private static final int MAX_GAPS = 4;
    private static final int MAX_PIPES = 4;
    private static final int MAX_ENEMIES = 4;
    private static final int MAX_ELEVATED_PLATFORMS = 4;

    

    // Horizontal placement tracking
    private int lastGeometryEndX = -1;
    private int lastObstacleEndX = -1;

    // Terminal-symbol repetition tracking
    private GrammarSymbol lastGeometryType = null;
    private int consecutiveGeometryCount = 0;

    // Decoration repetition tracking
    private GrammarSymbol lastDecorationType = null;
    private int consecutiveDecorationCount = 0;

    // Category repetition tracking
    private GeometryCategory lastCategory = null;
    private int consecutiveCategoryCount = 0;

    // Geometry distribution tracking
    private final Map<GeometryCategory, Integer> categoryCounts =
        new EnumMap<>(GeometryCategory.class);

    /**
     * Determines whether the selected geometry variant
     * satisfies all spatial placement constraints.
     */
    public boolean canPlace(
        GeometryCategory category,
        GeometryVariant variant,
        MarioLevelModel model,
        int x,
        int groundY
    ) {
        return isWithinHorizontalBounds(variant, model, x)
            && isWithinVerticalBounds(variant, model, groundY)
            && hasEnoughSpacing(category, x);
    }

    /**
     * Ensures geometry remains within the usable
     * horizontal boundaries of the level.
     */
    private boolean isWithinHorizontalBounds(
        GeometryVariant variant,
        MarioLevelModel model,
        int x
    ) {
        int endX = x + variant.width();

        return x >= SAFE_START_TILES
            && endX <= model.getWidth() - SAFE_END_TILES;
    }

    /**
     * Ensures geometry remains within the vertical
     * boundaries of the level.
     */
    private boolean isWithinVerticalBounds(
        GeometryVariant variant,
        MarioLevelModel model,
        int groundY
    ) {
        int topY = groundY - variant.height();
        int bottomY = groundY + variant.depth();

        return topY >= 0
            && bottomY <= model.getHeight();
    }

    /**
     * Prevents geometry overlap and maintains safe
     * spacing between actual obstacles.
     */
    private boolean hasEnoughSpacing(
        GeometryCategory category,
        int x
    ) {
        // All geometries must maintain minimum separation.
        if (lastGeometryEndX != -1
                && x < lastGeometryEndX
                       + MIN_DECORATION_SPACING) {

            return false;
        }

        // Decorations do not require obstacle spacing.
        if (category == GeometryCategory.DECORATION) {
            return true;
        }

        // Actual obstacles require additional separation
        // from the previous actual obstacle.
        return lastObstacleEndX == -1
            || x >= lastObstacleEndX
                    + MIN_OBSTACLE_SPACING;
    }

    /**
     * Prevents excessive repetition of the same
     * terminal geometry symbol.
     */
    public boolean canRepeatGeometry(GrammarSymbol type) {

        if (type != lastGeometryType) {
            return true;
        }

        return consecutiveGeometryCount
            < MAX_CONSECUTIVE_GEOMETRY;
    }

    /**
     * Prevents excessive repetition of geometries
     * belonging to the same category.
     */
    public boolean canRepeatCategory(
        GeometryCategory category
    ) {
        // Decorations do not count as obstacles.
        if (category == GeometryCategory.DECORATION) {
            return true;
        }

        if (category != lastCategory) {
            return true;
        }

        return consecutiveCategoryCount
            < MAX_CONSECUTIVE_CATEGORY;
    }

    /**
     * Prevents the same decoration from being placed
     * more than MAX_CONSECUTIVE_DECORATION times in a row.
     * Obstacles are handled by canRepeatGeometry().
     *
     * Rest platforms are exempt: they are the only production
     * for WAITING, so blocking them would leave waits empty.
     */
    public boolean canRepeatDecoration(
        GrammarSymbol type,
        GeometryCategory category
    ) {
        if (category != GeometryCategory.DECORATION
                || type == GrammarSymbol.REST_PLATFORM) {
            return true;
        }

        if (type != lastDecorationType) {
            return true;
        }

        return consecutiveDecorationCount
            < MAX_CONSECUTIVE_DECORATION;
    }

    /**
     * Returns the number of successfully placed
     * geometries belonging to a category.
     */
    public int getCategoryCount(
        GeometryCategory category
    ) {
        return categoryCounts.getOrDefault(category, 0);
    }

    /**
     * Determines whether a category has reached
     * its maximum permitted geometry count.
     */
    public boolean canAddCategory(GeometryCategory category) {
        int count = getCategoryCount(category);

        return switch (category) {
            case GAP -> count < MAX_GAPS;
            case PIPE -> count < MAX_PIPES;
            case ENEMY -> count < MAX_ENEMIES;
            case ELEVATED_PLATFORM ->
                count < MAX_ELEVATED_PLATFORMS;

            case DECORATION -> true;
        };
    }

    /**
     * Determines whether a geometry satisfies
     * all diversity constraints.
     */
    public boolean canGenerate(
        GrammarSymbol type,
        GeometryCategory category
    ) {
        return canRepeatGeometry(type)
            && canRepeatDecoration(type, category)
            && canRepeatCategory(category)
            && canAddCategory(category);
    }

    /**
     * Records a successfully placed geometry and
     * updates all relevant constraints.
     */
    public void recordPlacement(
        GrammarSymbol type,
        GeometryCategory category,
        GeometryVariant variant,
        int x
    ) {
        // Record geometry distribution.
        categoryCounts.merge(category, 1, Integer::sum);

        // Record exclusive ending position.
        lastGeometryEndX = x + variant.width();

        // Decorations do not affect obstacle-specific
        // spacing or repetition tracking, but they do
        // have their own repetition tracking.
        if (category == GeometryCategory.DECORATION) {
            updateDecorationRepetition(type);
            return;
        }

        lastObstacleEndX = lastGeometryEndX;

        updateGeometryRepetition(type);
        updateCategoryRepetition(category);
    }

    /**
     * Updates consecutive terminal-symbol counts.
     */
    private void updateGeometryRepetition(
        GrammarSymbol type
    ) {
        if (type == lastGeometryType) {
            consecutiveGeometryCount++;
        } else {
            lastGeometryType = type;
            consecutiveGeometryCount = 1;
        }
    }

    /**
     * Updates consecutive decoration counts.
     */
    private void updateDecorationRepetition(
        GrammarSymbol type
    ) {
        if (type == lastDecorationType) {
            consecutiveDecorationCount++;
        } else {
            lastDecorationType = type;
            consecutiveDecorationCount = 1;
        }
    }

    /**
     * Updates consecutive category counts.
     */
    private void updateCategoryRepetition(
        GeometryCategory category
    ) {
        if (category == lastCategory) {
            consecutiveCategoryCount++;
        } else {
            lastCategory = category;
            consecutiveCategoryCount = 1;
        }
    }

    /**
     * Resets all placement and diversity constraints
     * before generating a new level.
     */
    public void reset() {

        lastGeometryEndX = -1;
        lastObstacleEndX = -1;

        lastGeometryType = null;
        consecutiveGeometryCount = 0;

        lastDecorationType = null;
        consecutiveDecorationCount = 0;

        lastCategory = null;
        consecutiveCategoryCount = 0;

        categoryCounts.clear();
    }

    /**
     * Returns the minimum desired number of geometries
     * for the specified category.
     */
    public int getMinimumCategoryCount(
        GeometryCategory category
    ) {
        return switch (category) {
            case GAP -> MIN_GAPS;
            case PIPE -> MIN_PIPES;
            case ENEMY -> MIN_ENEMIES;

            case ELEVATED_PLATFORM ->
                MIN_ELEVATED_PLATFORMS;

            case DECORATION -> 0;
        };
    }

    /**
     * Returns the number of additional geometries needed
     * to satisfy the category's minimum target.
     */
    public int getCategoryDeficit(
        GeometryCategory category
    ) {
        int minimum = getMinimumCategoryCount(category);
        int current = getCategoryCount(category);

        return Math.max(0, minimum - current);
    }

    /**
     * Returns the total number of additional geometries
     * needed to satisfy all minimum diversity targets.
     */
    public int getTotalDeficit() {
        int deficit = 0;

        for (GeometryCategory category :
            GeometryCategory.values()) {

            deficit += getCategoryDeficit(category);
        }

        return deficit;
    }

    /**
     * Determines whether all minimum geometry
     * diversity targets have been satisfied.
     */
    public boolean hasMinimumDiversity() {
        return getTotalDeficit() == 0;
    }

}
