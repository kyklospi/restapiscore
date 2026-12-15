package restapiscore.scoring;

import restapiscore.rules.Dimension;
import restapiscore.rules.RuleResult;

import java.util.List;
import java.util.OptionalDouble;

/**
 * Turns the rule scores of one dimension into a percentage and gives NA if no rule applies.
 */
public class DimensionScorer {
    /**
     * Calculates the dimension score {@code D_d} over the applicable rules {@code A_d}.
     * {@code D_d = sum(scores) / (2 * |A_d|) * 100}
     * The results of other dimensions are ignored.
     *
     * @param dimension the dimension to be calculated
     * @param ruleResults the rule results
     * @return the dimension score as percentage or empty (means NA)
     */
    public static OptionalDouble score(Dimension dimension, List<RuleResult> ruleResults) {
        int sum = 0;
        int applicable = 0;
        for (RuleResult ruleResult : ruleResults) {
            if (ruleResult.dimension() == dimension && ruleResult.score().isApplicable()) {
                applicable++;
                sum += ruleResult.score().points();
            }
        }
        if (applicable == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(sum / (2.0 * applicable) * 100);
    }
}
