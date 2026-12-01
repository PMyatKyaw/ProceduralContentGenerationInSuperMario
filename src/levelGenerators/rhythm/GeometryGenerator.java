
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

    private static final float TILES_PER_SECOND = 5.0f;

    private final InputGenerator inputGenerator;
    private final GeometryGrammar geometryGrammar;
    private final GeometryConstraints constraints;

    private final Map<GrammarSymbol, GeometryBase> geometries;
    private final MarioLevelModel model;

    public GeometryGenerator(MarioLevelModel model) {
        this.model = model;
        this.inputGenerator = new InputGenerator(model.getWidth());
        this.geometryGrammar = new GeometryGrammar();
        this.constraints = new GeometryConstraints();

        this.geometries = new EnumMap<>(GrammarSymbol.class);

        initializeGeometries();
    }

    /**
     * Registers the geometry associated with each
     * terminal grammar symbol.
     */
    private void initializeGeometries() {
        Random random = new Random();

        geometries.put(
            GrammarSymbol.REST_PLATFORM,
            new GeometryRestPlatform(random)
        );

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

        geometries.put(
            GrammarSymbol.SHORT_PIPE,
            new GeometryShortPipe(random)
        );

        geometries.put(
            GrammarSymbol.TALL_PIPE,
            new GeometryTallPipe(random)
        );

        geometries.put(
            GrammarSymbol.GOOMBA,
            new GeometryGoomba(random)
        );

        geometries.put(
            GrammarSymbol.KOOPA,
            new GeometryKoopa(random)
        );

        geometries.put(
            GrammarSymbol.LOW_LEDGE,
            new GeometryLowLedge(random)
        );

        geometries.put(
            GrammarSymbol.HIGH_LEDGE,
            new GeometryHighLedge(random)
        );
    }

    /**
     * Generates geometry from the rhythm actions.
     * Assumes the model starts with flat ground.
     */
    public void run() {
        int groundY = model.getHeight() - 2;

        constraints.reset();

        int attemptedPlacements = 0;
        int successfulPlacements = 0;

        for (InputGenerator.InputState action : getActions()) {

            int x = timeToX(action.startTime());

            float duration =
                action.endTime() - action.startTime();

            // Map input states to grammar symbols.
            GrammarSymbol symbol = switch (action.state()) {
                case MOVING -> GrammarSymbol.MOVING;
                case WAITING -> GrammarSymbol.WAITING;
                case JUMP -> GrammarSymbol.JUMPING;
            };

            // Moving preserves existing flat ground.
            if (symbol == GrammarSymbol.MOVING) {
                continue;
            }

            attemptedPlacements++;

            if (generateGeometry(symbol, x, groundY, duration)) {
                successfulPlacements++;
            }
        }

        printGenerationSummary(
            attemptedPlacements,
            successfulPlacements
        );
    }

    /**
     * Expands the grammar using only eligible geometry
     * productions and builds a valid geometry variant.
     */
    private boolean generateGeometry(
        GrammarSymbol action,
        int x,
        int groundY,
        float duration
    ) {
        System.out.printf(
            "%nGenerating %s at x=%d, duration=%.2f%n",
            action, x, duration
        );

        // Filter invalid geometries before grammar selection.
        GrammarSymbol terminal = geometryGrammar.expand(
            action,
            symbol -> canGenerateGeometry(
                symbol,
                action,
                x,
                groundY,
                duration
            )
        );

        // No eligible terminal geometry exists.
        if (terminal == null) {
            System.out.printf(
                "  FAILED: No valid geometry at x=%d%n",
                x
            );

            return false;
        }

        GeometryBase geometry = geometries.get(terminal);
        GeometryCategory category = geometry.getCategory();

        // Select a weighted variant from eligible variants.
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

        // Build the exact variant that passed validation.
        geometry.buildGeometry(
            variant,
            model,
            x,
            groundY
        );

        // Record the successful placement.
        constraints.recordPlacement(
            terminal,
            category,
            variant,
            x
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
		boolean validPlacement = constraints.canPlace(
			geometry.getCategory(),
			variant,
			model,
			x,
			groundY
		);

		boolean validJump =
			action != GrammarSymbol.JUMPING
			|| geometry.isJumpCompatible(
				variant,
				duration
			);

		return validPlacement && validJump;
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
     * Converts movement time into horizontal position.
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
     * Displays generation and geometry diversity statistics.
     */
    private void printGenerationSummary(
        int attemptedPlacements,
        int successfulPlacements
    ) {
        System.out.println("\n===== GENERATION SUMMARY =====");

        System.out.println(
            "Level width: " + model.getWidth()
        );

        System.out.println(
            "Generated jumps: " + inputGenerator.getJumps().size()
        );

        System.out.println(
            "Attempted placements: " + attemptedPlacements
        );

        System.out.println(
            "Successful placements: " + successfulPlacements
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

        System.out.println("\n===== GEOMETRY DISTRIBUTION =====");

        for (GeometryCategory category :
             GeometryCategory.values()) {

            System.out.printf(
                "%-20s %d%n",
                category,
                constraints.getCategoryCount(category)
            );
        }
    }
}
