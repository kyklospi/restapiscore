package restapiscore.scoring;

import restapiscore.rules.Dimension;
import restapiscore.rules.RuleResult;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Calculates the overall score of an OpenAPI description {@code S = sum(w_a * D_a) / sum(w_a)}.
 */
public class OverallScorer {

    /**
     * Calculates the overall score {@code S}, which is the sum of weight times dimension score that are applicable {@code D_a},
     * divided by the sum of the weights of those dimensions. A dimension without a score (NA) is left out of both sums.
     * {@code sum(w_a * D_a) / sum(w_a)}
     *
     * @param weightSet the weight set of each dimension.
     * @param ruleResults the result of each rule.
     *
     * @return the overall score as percentage, or empty (means NA)
     */
    public static OptionalDouble score(Map<Dimension, Double> weightSet, List<RuleResult> ruleResults) {
        double weightApplicableSum = 0.0;
        double weightedScoreApplicableSum = 0.0;

        for (Dimension dim : weightSet.keySet()) {
            OptionalDouble dimScore = DimensionScorer.score(dim, ruleResults);
            if (dimScore.isEmpty()) {
                continue;
            }
            weightedScoreApplicableSum += ( weightSet.get(dim) * dimScore.getAsDouble() );
            weightApplicableSum += weightSet.get(dim);
        }

        // no weight was used, all NA
        if (weightApplicableSum == 0.0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(weightedScoreApplicableSum / weightApplicableSum);
    }

}
