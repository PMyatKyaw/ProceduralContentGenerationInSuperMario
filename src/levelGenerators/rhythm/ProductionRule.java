package levelGenerators.rhythm;

public class ProductionRule {

    private final GrammarSymbol source;
    private final GrammarSymbol target;
    private final double weight;

    public ProductionRule(
            GrammarSymbol source,
            GrammarSymbol target,
            double weight) {

        if (!Double.isFinite(weight) || weight < 0) {
            throw new IllegalArgumentException(
                "Weight must be finite and non-negative."
            );
        }

        this.source = source;
        this.target = target;
        this.weight = weight;
    }

    public GrammarSymbol getSource() {
        return source;
    }

    public GrammarSymbol getTarget() {
        return target;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target
                + " [" + weight + "]";
    }
}