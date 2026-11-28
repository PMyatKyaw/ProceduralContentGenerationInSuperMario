package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static levelGenerators.rhythm.GrammarSymbol.*;

public class GeometryGrammar {

    private final Map<GrammarSymbol, List<ProductionRule>> graph;
    private final Random random;

    public GeometryGrammar() {
        graph = new EnumMap<>(GrammarSymbol.class);
        random = new Random();

        initializeGrammar();
    }

    private void addRule(
            GrammarSymbol source,
            GrammarSymbol target,
            double weight) {

        ProductionRule rule =
            new ProductionRule(source, target, weight);

        graph.computeIfAbsent(
            source, key -> new ArrayList<>()
        ).add(rule);
    }

    private void initializeGrammar() {

        // Moving productions
        addRule(MOVING, FLAT_GROUND, 1.00);

        // Jumping productions
        addRule(JUMPING, GAP, 0.40);
        addRule(JUMPING, PIPE, 0.25);
        addRule(JUMPING, ENEMY, 0.20);
        addRule(JUMPING, ELEVATED_PLATFORM, 0.15);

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

    public GrammarSymbol expand(GrammarSymbol symbol) {
        // Base case: a terminal symbol has been reached
        if (symbol.isTerminal()) {
            return symbol;
        }

        // Retrieve all outgoing production rules
        List<ProductionRule> rules = graph.get(symbol);

        if (rules == null || rules.isEmpty()) {
            throw new IllegalStateException(
                "No production rules for " + symbol
            );
        }

        // Select a production based on its weight
        ProductionRule selected = selectRule(rules);

        // Expand the selected production recursively
        return expand(selected.getTarget());
    }

    private ProductionRule selectRule(List<ProductionRule> rules) {

        double totalWeight = 0.0;

        // Calculate the total outgoing weight.
        for (ProductionRule rule : rules) {
            totalWeight += rule.getWeight();
        }

        if (totalWeight <= 0.0) {
            throw new IllegalStateException(
                "No selectable production rules."
            );
        }

        // Generate a random value between 0 and totalWeight.
        double value = random.nextDouble() * totalWeight;

        // Find the production containing the random value.
        for (ProductionRule rule : rules) {

            value -= rule.getWeight();

            if (value < 0) {
                return rule;
            }
        }

        throw new IllegalStateException(
            "Unable to select production rule."
        );
    }
}