package restapiscore.scoring;

import org.junit.jupiter.api.Test;
import restapiscore.rules.Dimension;
import restapiscore.rules.RuleResult;
import restapiscore.rules.Score;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

class OverallScorerTest {

    @Test
    void overallScoreBaseline() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.TWO, 2, 2, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.ONE, 2, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R1.3", Score.ONE, 2, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R2.1", Score.TWO, 2, 2, List.of(), Dimension.D2, ""),
                new RuleResult("R2.2", Score.TWO, 2, 2, List.of(), Dimension.D2, ""),
                new RuleResult("R2.3", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R2.4", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R2.5", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R3.1", Score.ONE, 2, 1, List.of(), Dimension.D3, ""),
                new RuleResult("R3.2", Score.ONE, 2, 1, List.of(), Dimension.D3, ""),
                new RuleResult("R3.3", Score.ONE, 2, 1, List.of(), Dimension.D3, ""),
                new RuleResult("R3.4", Score.ZERO, 2, 0, List.of(), Dimension.D3, ""),
                new RuleResult("R4.1", Score.TWO, 2, 2, List.of(), Dimension.D4, ""),
                new RuleResult("R4.2", Score.ONE, 2, 1, List.of(), Dimension.D4, ""),
                new RuleResult("R4.3", Score.ONE, 2, 1, List.of(), Dimension.D4, ""),
                new RuleResult("R5.1", Score.ONE, 2, 1, List.of(), Dimension.D5, ""),
                new RuleResult("R5.2", Score.ONE, 2, 1, List.of(), Dimension.D5, ""),
                new RuleResult("R5.3", Score.ONE, 2, 1, List.of(), Dimension.D5, ""),
                new RuleResult("R5.4", Score.ONE, 2, 1, List.of(), Dimension.D5, ""),
                new RuleResult("R5.5", Score.ONE, 2, 1, List.of(), Dimension.D5, ""),
                new RuleResult("R6.1", Score.TWO, 2, 2, List.of(), Dimension.D6, ""),
                new RuleResult("R6.2", Score.TWO, 2, 2, List.of(), Dimension.D6, ""),
                new RuleResult("R6.3", Score.ONE, 2, 1, List.of(), Dimension.D6, ""),
                new RuleResult("R7.1", Score.NA, 0, 0, List.of(), Dimension.D7, ""),
                new RuleResult("R8.1", Score.ZERO, 2, 0, List.of(), Dimension.D8, ""),
                new RuleResult("R8.2", Score.ZERO, 2, 0, List.of(), Dimension.D8, ""),
                new RuleResult("R9.1", Score.ZERO, 2, 0, List.of(), Dimension.D9, ""),
                new RuleResult("R9.2", Score.ZERO, 2, 0, List.of(), Dimension.D9, "")
        );

       Map<Dimension, Double> baselineWeights = WeightSets.baseline();
       OptionalDouble overallScore = OverallScorer.score(baselineWeights, ruleResults);

       assertTrue(overallScore.isPresent());
       assertEquals(53.5, overallScore.getAsDouble(), 0.1);
    }

    @Test
    void zeroScoreIsNotNa() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.ZERO, 2, 0, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.ZERO, 2, 0, List.of(), Dimension.D1, ""),
                new RuleResult("R1.3", Score.ZERO, 2, 0, List.of(), Dimension.D1, "")
        );

        Map<Dimension, Double> baselineWeights = WeightSets.baseline();
        OptionalDouble overallScore = OverallScorer.score(baselineWeights, ruleResults);

        assertFalse(overallScore.isEmpty());
        assertEquals(0.0, overallScore.getAsDouble(), 0.001);
    }

    @Test
    void allNaRulesGivesEmptyScore() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R7.1", Score.NA, 0, 0, List.of(), Dimension.D7, ""),
                new RuleResult("R8.1", Score.NA, 0, 0, List.of(), Dimension.D8, ""),
                new RuleResult("R8.2", Score.NA, 0, 0, List.of(), Dimension.D8, "")
        );

        Map<Dimension, Double> baselineWeights = WeightSets.baseline();
        OptionalDouble overallScore = OverallScorer.score(baselineWeights, ruleResults);

        assertTrue(overallScore.isEmpty());
    }

    @Test
    void emptyRulesGivesEmptyScore() {
        List<RuleResult> ruleResults = List.of();

        Map<Dimension, Double> baselineWeights = WeightSets.baseline();
        OptionalDouble overallScore = OverallScorer.score(baselineWeights, ruleResults);

        assertTrue(overallScore.isEmpty());
    }
}