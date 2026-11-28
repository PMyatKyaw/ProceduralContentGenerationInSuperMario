package levelGenerators.rhythm;

import java.util.EnumMap;
import java.util.Map;

// DELETE FILE ONCE DONE 
// Tests that the grammar outputs the expected probabilities
public class GrammarTest {

    public static void main(String[] args) {
        GeometryGrammar grammar = new GeometryGrammar();

        Map<GrammarSymbol, Integer> counts = new EnumMap<>(GrammarSymbol.class);

        int trials = 10000;

        for (int i = 0; i < trials; i++) {

            GrammarSymbol result =
                grammar.expand(GrammarSymbol.JUMPING);

            counts.merge(result, 1, Integer::sum);
        }

        for (GrammarSymbol symbol : counts.keySet()) {

            double percentage =
                100.0 * counts.get(symbol) / trials;

            System.out.printf(
                "%s: %.2f%%%n",
                symbol, percentage
            );
        }
    }
}