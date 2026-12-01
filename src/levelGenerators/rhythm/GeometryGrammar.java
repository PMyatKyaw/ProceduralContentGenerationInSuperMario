
package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Objects;
import java.util.function.Predicate;

import static levelGenerators.rhythm.GrammarSymbol.*;

public class GeometryGrammar {

    private final Map<GrammarSymbol, List<ProductionRule>> graph;
    private final Random random;

    public GeometryGrammar() {
        this(new Random());
    }

    public GeometryGrammar(Random random) {
        this.graph = new EnumMap<>(GrammarSymbol.class);
        this.random = Objects.requireNonNull(random);

        initializeGrammar();
    }

    /**
     * Registers a weighted production rule.
     */
    private void addRule(
        GrammarSymbol source,
        GrammarSymbol target,
        double weight
    ) {
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException(
                "Production weight must be positive and finite."
            );
        }

        ProductionRule rule =
            new ProductionRule(source, target, weight);

        graph.computeIfAbsent(
            source, key -> new ArrayList<>()
        ).add(rule);
    }

    /**
     * Initializes all grammar production rules.
     */
    private void initializeGrammar() {

        // Moving productions
        addRule(MOVING, FLAT_GROUND, 0.45);
        addRule(MOVING, COIN_TRAIL, 0.30);
        addRule(MOVING, OVERHEAD_BRICKS, 0.15);
        addRule(MOVING, QUESTION_BLOCK, 0.10);

        // Balanced jumping productions
        addRule(JUMPING, GAP, 0.25);
        addRule(JUMPING, PIPE, 0.25);
        addRule(JUMPING, ENEMY, 0.25);
        addRule(JUMPING, ELEVATED_PLATFORM, 0.25);

        // Waiting productions
        addRule(WAITING, REST_PLATFORM, 1.00);

        // Gap productions
        addRule(GAP, SMALL_GAP, 0.50);
        addRule(GAP, MEDIUM_GAP, 0.35);
        addRule(GAP, LARGE_GAP, 0.15);

        // Pipe productions
        addRule(PIPE, SHORT_PIPE, 0.70);
        addRule(PIPE, TALL_PIPE, 0.30);

        // Enemy productions
        addRule(ENEMY, GOOMBA, 0.60);
        addRule(ENEMY, KOOPA, 0.40);

        // Elevated platform productions
        addRule(ELEVATED_PLATFORM, LOW_LEDGE, 0.75);
        addRule(ELEVATED_PLATFORM, HIGH_LEDGE, 0.25);
    }

    /**
     * Expands a grammar symbol without constraints.
     */
    public GrammarSymbol expand(GrammarSymbol symbol) {
        return expand(symbol, terminal -> true);
    }

    /**
     * Expands a grammar symbol while considering
     * terminal geometry constraints.
     *
     * Returns null if no valid production exists.
     */
    public GrammarSymbol expand(
        GrammarSymbol symbol,
        Predicate<GrammarSymbol> constraint
    ) {
        // Base case: terminal symbol
        if (symbol.isTerminal()) {
            return constraint.test(symbol)
                ? symbol
                : null;
        }

        List<ProductionRule> rules = getRules(symbol);

        List<ProductionRule> validRules =
            new ArrayList<>();

        // Only retain productions that can reach
        // at least one valid terminal symbol.
        for (ProductionRule rule : rules) {

            if (canExpand(rule.getTarget(), constraint)) {
                validRules.add(rule);
            }
        }

        // No valid terminal geometry is available.
        if (validRules.isEmpty()) {
            return null;
        }

        ProductionRule selected = selectRule(validRules);

        return expand(
            selected.getTarget(),
            constraint
        );
    }

    /**
     * Determines whether a symbol can eventually
     * expand into a valid terminal symbol.
     */
    private boolean canExpand(
        GrammarSymbol symbol,
        Predicate<GrammarSymbol> constraint
    ) {
        if (symbol.isTerminal()) {
            return constraint.test(symbol);
        }

        for (ProductionRule rule : getRules(symbol)) {

            if (canExpand(
                rule.getTarget(),
                constraint
            )) {
                return true;
            }
        }

        return false;
    }

    /**
     * Retrieves all outgoing production rules.
     */
    private List<ProductionRule> getRules(
        GrammarSymbol symbol
    ) {
        List<ProductionRule> rules = graph.get(symbol);

        if (rules == null || rules.isEmpty()) {
            throw new IllegalStateException(
                "No production rules for " + symbol
            );
        }

        return rules;
    }

    /**
     * Performs weighted random selection among
     * eligible production rules.
     */
    private ProductionRule selectRule(
        List<ProductionRule> rules
    ) {
        if (rules.isEmpty()) {
            throw new IllegalArgumentException(
                "No selectable production rules."
            );
        }

        double totalWeight = 0.0;

        for (ProductionRule rule : rules) {
            totalWeight += rule.getWeight();
        }

        double value =
            random.nextDouble() * totalWeight;

        for (ProductionRule rule : rules) {

            value -= rule.getWeight();

            if (value < 0) {
                return rule;
            }
        }

        // Protect against floating-point rounding errors.
        return rules.get(rules.size() - 1);
    }
}
