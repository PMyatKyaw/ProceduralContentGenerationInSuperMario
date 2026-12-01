
package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import engine.core.MarioLevelModel;

import levelGenerators.rhythm.geometries.*;
import levelGenerators.rhythm.geometries.GeometryBase.GeometryVariant;

public class GeometryGenerator {

    // Rhythm-to-position conversion
    private static final float TILES_PER_SECOND = 5.0f;

    // Movement geometry placement buffers
    private static final int MOVEMENT_START_BUFFER = 1;
    private static final int MOVEMENT_END_BUFFER = 2;

	// Begin prioritizing missing categories before
	// the remaining jumping opportunities run out.
	private static final int DIVERSITY_PRIORITY_BUFFER = 2;

    // Core generation components
    private final Random random;
    private final InputGenerator inputGenerator;
    private final GeometryGrammar geometryGrammar;
    private final GeometryConstraints constraints;

    // Geometry registry and level model
    private final Map<GrammarSymbol, GeometryBase> geometries;
    private final MarioLevelModel model;

    // Terminal geometry distribution tracking
    private final Map<GrammarSymbol, Integer> terminalCounts =
        new EnumMap<>(GrammarSymbol.class);

    /**
     * Initializes the geometry generator and its
     * associated generation components.
     */
    public GeometryGenerator(MarioLevelModel model) {
        this.model = model;
        this.random = new Random();

        this.inputGenerator =
            new InputGenerator(model.getWidth());

        this.geometryGrammar = new GeometryGrammar(random);
        this.constraints = new GeometryConstraints();

        this.geometries = new EnumMap<>(GrammarSymbol.class);

        initializeGeometries();
    }

    /**
     * Registers the geometry associated with each
     * terminal grammar symbol.
     */
    private void initializeGeometries() {

        // Resting geometry
        geometries.put(
            GrammarSymbol.REST_PLATFORM,
            new GeometryRestPlatform(random)
        );

        // Gap geometries
        geometries.put(
            GrammarSymbol.SMALL_GAP,
            new GeometrySmallGap(random)
        );

        geometries.put(
            GrammarSymbol.MEDIUM_GAP,
            new GeometryMediumGap(random)
        );

        geometries.put(
            GrammarSymbol.LARGE_GAP,
            new GeometryLargeGap(random)
        );

        // Pipe geometries
        geometries.put(
            GrammarSymbol.SHORT_PIPE,
            new GeometryShortPipe(random)
        );

        geometries.put(
            GrammarSymbol.TALL_PIPE,
            new GeometryTallPipe(random)
        );

        // Enemy geometries
        geometries.put(
            GrammarSymbol.GOOMBA,
            new GeometryGoomba(random)
        );

        geometries.put(
            GrammarSymbol.KOOPA,
            new GeometryKoopa(random)
        );

        // Elevated platform geometries
        geometries.put(
            GrammarSymbol.LOW_LEDGE,
            new GeometryLowLedge(random)
        );

        geometries.put(
            GrammarSymbol.HIGH_LEDGE,
            new GeometryHighLedge(random)
        );

        // Movement and reward geometries
        geometries.put(
            GrammarSymbol.COIN_TRAIL,
            new GeometryCoinTrail(random)
        );

        geometries.put(
            GrammarSymbol.OVERHEAD_BRICKS,
            new GeometryOverheadBricks(random)
        );

        geometries.put(
            GrammarSymbol.QUESTION_BLOCK,
            new GeometryQuestionBlock(random)
        );
    }

	/**
	 * Generates geometry from rhythm actions while
	 * encouraging minimum geometry diversity.
	 */
	public void run() {

		int groundY = model.getHeight() - 2;

		constraints.reset();
		terminalCounts.clear();

		int attemptedPlacements = 0;
		int successfulPlacements = 0;
		int movementPlacements = 0;

		int remainingJumps = inputGenerator.getJumps().size();

		for (InputGenerator.InputState action : getActions()) {

			int x = timeToX(action.startTime());

			float duration =
				action.endTime() - action.startTime();

			GrammarSymbol symbol = switch (action.state()) {
				case MOVING -> GrammarSymbol.MOVING;
				case WAITING -> GrammarSymbol.WAITING;
				case JUMP -> GrammarSymbol.JUMPING;
			};

			// Generate optional movement decorations.
			if (symbol == GrammarSymbol.MOVING) {

				if (generateMovementGeometry(action, groundY)) {
					movementPlacements++;
				}

				continue;
			}

			attemptedPlacements++;

			// Generate jumping or waiting geometry.
			if (generateGeometry(
				symbol,
				x,
				groundY,
				duration,
				remainingJumps
			)) {
				successfulPlacements++;
			}

			// A jumping opportunity has now been consumed,
			// regardless of whether placement succeeded.
			if (symbol == GrammarSymbol.JUMPING) {
				remainingJumps--;
			}
		}

		printGenerationSummary(
			attemptedPlacements,
			successfulPlacements,
			movementPlacements
		);

		printDiversitySummary();
	}


	/**
	 * Expands the grammar using eligible geometry
	 * productions and minimum diversity requirements.
	 */
	private boolean generateGeometry(
		GrammarSymbol action,
		int x,
		int groundY,
		float duration,
		int remainingJumps
	) {
		System.out.printf(
			"%nGenerating %s at x=%d, duration=%.2f%n",
			action,
			x,
			duration
		);

		// Select geometry using diversity-aware expansion.
		GrammarSymbol terminal = selectGeometry(
			action,
			x,
			groundY,
			duration,
			remainingJumps
		);

		if (terminal == null) {

			System.out.printf(
				"  FAILED: No valid geometry at x=%d%n",
				x
			);

			return false;
		}

		GeometryBase geometry = geometries.get(terminal);

		// Select an eligible geometry variant.
		GeometryVariant variant = geometry.pickVariant(
			candidate -> isValidVariant(
				action,
				geometry,
				candidate,
				x,
				groundY,
				duration
			)
		);

		if (variant == null) {

			System.out.printf(
				"  FAILED: No valid variant for %s%n",
				terminal
			);

			return false;
		}

		// Build geometry and update constraints/statistics.
		placeGeometry(
			terminal,
			geometry,
			variant,
			x,
			groundY
		);

		System.out.printf(
			"  ACCEPTED: %s at x=%d, variant=%d, "
				+ "width=%d, height=%d%n",
			terminal,
			x,
			variant.id(),
			variant.width(),
			variant.height()
		);

		return true;
	}


    /**
     * Generates optional decorations and rewards
     * within a movement segment.
     */
    private boolean generateMovementGeometry(
        InputGenerator.InputState movement,
        int groundY
    ) {
        // Avoid generating decorations during jumps.
        if (overlapsJump(movement)) {
            return false;
        }

        int startX = timeToX(movement.startTime());
        int endX = timeToX(movement.endTime());

        float duration =
            movement.endTime() - movement.startTime();

        // Reserve space at both ends of the segment.
        int minX = startX + MOVEMENT_START_BUFFER;
        int maxEndX = endX - MOVEMENT_END_BUFFER;

        // Ensure the movement segment has usable space.
        if (maxEndX <= minX) {
            return false;
        }

        // Expand MOVING using eligible productions.
        GrammarSymbol terminal = geometryGrammar.expand(
            GrammarSymbol.MOVING,
            symbol -> {

                // Flat ground is always a valid production.
                if (symbol == GrammarSymbol.FLAT_GROUND) {
                    return true;
                }

                GeometryBase geometry = geometries.get(symbol);

                if (geometry == null) {
                    return false;
                }

                // Check all diversity constraints.
                if (!constraints.canGenerate(
                    symbol,
                    geometry.getCategory()
                )) {
                    return false;
                }

                // Ensure at least one variant has a
                // valid position within the segment.
                return geometry.hasValidVariant(
                    variant -> !getValidMovementPositions(
                        geometry,
                        variant,
                        minX,
                        maxEndX,
                        groundY,
                        duration
                    ).isEmpty()
                );
            }
        );

        // Flat ground intentionally preserves existing terrain.
        if (terminal == null ||
            terminal == GrammarSymbol.FLAT_GROUND) {

            return false;
        }

        GeometryBase geometry = geometries.get(terminal);

        // Select a weighted variant with at least
        // one valid placement position.
        GeometryVariant variant = geometry.pickVariant(
            candidate -> !getValidMovementPositions(
                geometry,
                candidate,
                minX,
                maxEndX,
                groundY,
                duration
            ).isEmpty()
        );

        if (variant == null) {
            return false;
        }

        // Retrieve all valid positions for the selected variant.
        List<Integer> validPositions =
            getValidMovementPositions(
                geometry,
                variant,
                minX,
                maxEndX,
                groundY,
                duration
            );

        if (validPositions.isEmpty()) {
            return false;
        }

        // Randomly select an eligible starting position.
        int x = validPositions.get(
            random.nextInt(validPositions.size())
        );

        // Build and record the selected geometry.
        placeGeometry(
            terminal,
            geometry,
            variant,
            x,
            groundY
        );

        System.out.printf(
            "  MOVEMENT: %s at x=%d, variant=%d, "
                + "width=%d, height=%d%n",
            terminal,
            x,
            variant.id(),
            variant.width(),
            variant.height()
        );

        return true;
    }

    /**
     * Constructs the selected geometry and updates
     * placement constraints and terminal statistics.
     */
    private void placeGeometry(
        GrammarSymbol terminal,
        GeometryBase geometry,
        GeometryVariant variant,
        int x,
        int groundY
    ) {
        // Build the exact variant that passed validation.
        geometry.buildGeometry(
            variant,
            model,
            x,
            groundY
        );

        // Record spatial and diversity information.
        constraints.recordPlacement(
            terminal,
            geometry.getCategory(),
            variant,
            x
        );

        // Record terminal geometry distribution.
        terminalCounts.merge(
            terminal,
            1,
            Integer::sum
        );
    }

    /**
     * Determines whether a terminal geometry satisfies
     * diversity constraints and has a valid variant.
     */
    private boolean canGenerateGeometry(
        GrammarSymbol terminal,
        GrammarSymbol action,
        int x,
        int groundY,
        float duration
    ) {
        GeometryBase geometry = geometries.get(terminal);

        if (geometry == null) {
            return false;
        }

        // Check all diversity constraints.
        if (!constraints.canGenerate(
            terminal,
            geometry.getCategory()
        )) {
            return false;
        }

        // Determine whether at least one valid variant exists.
        return geometry.hasValidVariant(
            variant -> isValidVariant(
                action,
                geometry,
                variant,
                x,
                groundY,
                duration
            )
        );
    }

    /**
     * Finds all valid positions for a geometry variant
     * within a movement segment.
     */
    private List<Integer> getValidMovementPositions(
        GeometryBase geometry,
        GeometryVariant variant,
        int minX,
        int maxEndX,
        int groundY,
        float duration
    ) {
        List<Integer> positions = new ArrayList<>();

        // Test every possible starting position.
        for (int x = minX;
             x + variant.width() <= maxEndX;
             x++) {

            if (isValidVariant(
                GrammarSymbol.MOVING,
                geometry,
                variant,
                x,
                groundY,
                duration
            )) {
                positions.add(x);
            }
        }

        return positions;
    }

    /**
     * Determines whether an individual geometry variant
     * satisfies placement and jump requirements.
     */
    private boolean isValidVariant(
        GrammarSymbol action,
        GeometryBase geometry,
        GeometryVariant variant,
        int x,
        int groundY,
        float duration
    ) {
        // Check boundaries and geometry spacing.
        boolean validPlacement = constraints.canPlace(
            geometry.getCategory(),
            variant,
            model,
            x,
            groundY
        );

        // Jump compatibility is only required
        // for jumping actions.
        boolean validJump =
            action != GrammarSymbol.JUMPING
            || geometry.isJumpCompatible(
                variant,
                duration
            );

        return validPlacement && validJump;
    }

    /**
     * Determines whether a movement interval overlaps
     * any jumping interval.
     */
    private boolean overlapsJump(
        InputGenerator.InputState movement
    ) {
        for (InputGenerator.InputState jump :
             inputGenerator.getJumps()) {

            boolean overlaps =
                movement.startTime() < jump.endTime()
                && movement.endTime() > jump.startTime();

            if (overlaps) {
                return true;
            }
        }

        return false;
    }

    /**
     * Combines rhythm actions in chronological order.
     */
    private List<InputGenerator.InputState> getActions() {

        List<InputGenerator.InputState> actions =
            new ArrayList<>();

        actions.addAll(inputGenerator.getStates());
        actions.addAll(inputGenerator.getJumps());

        actions.sort(
            Comparator.comparingDouble(
                InputGenerator.InputState::startTime
            )
        );

        return actions;
    }

    /**
     * Converts accumulated movement time into
     * horizontal position.
     *
     * Waiting does not increase horizontal distance.
     */
    private int timeToX(float time) {

        float movingTime = 0.0f;

        for (InputGenerator.InputState state :
             inputGenerator.getStates()) {

            if (state.startTime() >= time) {
                break;
            }

            if (state.state() != InputGenerator.State.MOVING) {
                continue;
            }

            float endTime = Math.min(
                state.endTime(),
                time
            );

            movingTime += Math.max(
                0.0f,
                endTime - state.startTime()
            );
        }

        return (int) (
            movingTime * TILES_PER_SECOND
        );
    }

    /**
     * Displays generation statistics, category
     * distribution, and terminal geometry distribution.
     */
    private void printGenerationSummary(
        int attemptedPlacements,
        int successfulPlacements,
        int movementPlacements
    ) {
        System.out.println(
            "\n===== GENERATION SUMMARY ====="
        );

        System.out.println(
            "Level width: " + model.getWidth()
        );

        System.out.println(
            "Generated jumps: "
                + inputGenerator.getJumps().size()
        );

        System.out.println(
            "Attempted placements: "
                + attemptedPlacements
        );

        System.out.println(
            "Successful placements: "
                + successfulPlacements
        );

        System.out.println(
            "Failed placements: "
                + (attemptedPlacements - successfulPlacements)
        );

        double successRate = attemptedPlacements == 0
            ? 0.0
            : (double) successfulPlacements
                / attemptedPlacements * 100.0;

        System.out.printf(
            "Placement success rate: %.2f%%%n",
            successRate
        );

        System.out.println(
            "Movement decorations: "
                + movementPlacements
        );

        System.out.println(
            "Total accepted geometry productions: "
                + (successfulPlacements + movementPlacements)
        );

        // Display geometry category distribution.
        System.out.println(
            "\n===== GEOMETRY DISTRIBUTION ====="
        );

        for (GeometryCategory category :
             GeometryCategory.values()) {

            System.out.printf(
                "%-20s %d%n",
                category,
                constraints.getCategoryCount(category)
            );
        }

        // Display individual terminal geometry counts.
        System.out.println(
            "\n===== TERMINAL DISTRIBUTION ====="
        );

        for (GrammarSymbol symbol : GrammarSymbol.values()) {

            // Exclude non-terminals and flat ground.
            if (!symbol.isTerminal() ||
                symbol == GrammarSymbol.FLAT_GROUND) {

                continue;
            }

            System.out.printf(
                "%-20s %d%n",
                symbol,
                terminalCounts.getOrDefault(symbol, 0)
            );
        }
    }

	/**
	 * Displays whether minimum geometry diversity
	 * targets were satisfied.
	 */
	private void printDiversitySummary() {

		System.out.println(
			"\n===== MINIMUM DIVERSITY SUMMARY ====="
		);

		for (GeometryCategory category :
			GeometryCategory.values()) {

			int current =
				constraints.getCategoryCount(category);

			int minimum =
				constraints.getMinimumCategoryCount(category);

			int deficit =
				constraints.getCategoryDeficit(category);

			String status = deficit == 0
				? "SATISFIED"
				: "MISSING " + deficit;

			System.out.printf(
				"%-20s Current: %d | Minimum: %d | %s%n",
				category,
				current,
				minimum,
				status
			);
		}

		System.out.println(
			"\nTotal diversity deficit: "
				+ constraints.getTotalDeficit()
		);

		System.out.println(
			"Minimum diversity satisfied: "
				+ constraints.hasMinimumDiversity()
		);
	}

	/**
	 * Selects a geometry using weighted grammar expansion
	 * while prioritizing minimum diversity requirements
	 * when necessary.
	 */
	private GrammarSymbol selectGeometry(
		GrammarSymbol action,
		int x,
		int groundY,
		float duration,
		int remainingJumps
	) {
		int totalDeficit = constraints.getTotalDeficit();

		boolean prioritizeDiversity =
			action == GrammarSymbol.JUMPING
			&& totalDeficit > 0
			&& remainingJumps <=
				totalDeficit + DIVERSITY_PRIORITY_BUFFER;

		if (prioritizeDiversity) {

			// Attempt to select a geometry belonging
			// to an underrepresented category.
			GrammarSymbol prioritized = geometryGrammar.expand(
				action,
				symbol -> {

					GeometryBase geometry = geometries.get(symbol);

					if (geometry == null) {
						return false;
					}

					GeometryCategory category =
						geometry.getCategory();

					// Only consider categories that have
					// not satisfied their minimum targets.
					if (constraints.getCategoryDeficit(category) == 0) {
						return false;
					}

					// Preserve all existing constraints.
					return canGenerateGeometry(
						symbol,
						action,
						x,
						groundY,
						duration
					);
				}
			);

			if (prioritized != null) {

				System.out.printf(
					"  DIVERSITY PRIORITY: %s%n",
					geometries.get(prioritized).getCategory()
				);

				return prioritized;
			}
		}

		// Fall back to normal weighted grammar expansion
		// if no prioritized geometry can be generated.
		return geometryGrammar.expand(
			action,
			symbol -> canGenerateGeometry(
				symbol,
				action,
				x,
				groundY,
				duration
			)
		);
	}

}
