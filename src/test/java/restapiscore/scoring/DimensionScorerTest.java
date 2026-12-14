package restapiscore.scoring;

import org.junit.jupiter.api.Test;
import restapiscore.rules.Dimension;
import restapiscore.rules.RuleResult;
import restapiscore.rules.Score;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

class DimensionScorerTest {

    @Test
    void dimension1ScoreFromThreeRules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.TWO, 2, 2, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.ONE, 3, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R1.3", Score.ONE, 2, 1, List.of(), Dimension.D1, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D1, ruleResults);
        assertEquals(OptionalDouble.of(66.66666666666666), score);
    }

    @Test
    void dimension2ScoreFromFiveRules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R2.1", Score.TWO, 2, 2, List.of(), Dimension.D2, ""),
                new RuleResult("R2.2", Score.TWO, 3, 3, List.of(), Dimension.D2, ""),
                new RuleResult("R2.3", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R2.4", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R2.5", Score.ONE, 2, 1, List.of(), Dimension.D2, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D2, ruleResults);
        assertEquals(OptionalDouble.of(70), score);
    }

    @Test
    void dimension3ScoreFromFourRules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R3.1", Score.ONE, 2, 1, List.of(), Dimension.D3, ""),
                new RuleResult("R3.2", Score.ONE, 3, 2, List.of(), Dimension.D3, ""),
                new RuleResult("R3.3", Score.ONE, 2, 1, List.of(), Dimension.D3, ""),
                new RuleResult("R3.4", Score.ZERO, 2, 0, List.of(), Dimension.D3, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D3, ruleResults);
        assertEquals(OptionalDouble.of(37.5), score);
    }

    @Test
    void dimension6ScoreFromThreeRules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R6.1", Score.TWO, 2, 2, List.of(), Dimension.D6, ""),
                new RuleResult("R6.2", Score.TWO, 3, 3, List.of(), Dimension.D6, ""),
                new RuleResult("R6.3", Score.ONE, 2, 1, List.of(), Dimension.D6, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D6, ruleResults);
        assertEquals(OptionalDouble.of(83.33333333333334), score);
    }

    @Test
    void dimension8ScoreFromTwoRules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R8.1", Score.ZERO, 3, 0, List.of(), Dimension.D8, ""),
                new RuleResult("R8.2", Score.ZERO, 3, 0, List.of(), Dimension.D8, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D8, ruleResults);
        assertEquals(OptionalDouble.of(0), score);
    }

    @Test
    void dimensionScoreIgnoresResultsOfOtherDimensions() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.TWO, 2, 2, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.ONE, 3, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R1.3", Score.ONE, 2, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R2.1", Score.TWO, 2, 2, List.of(), Dimension.D2, ""),
                new RuleResult("R2.2", Score.NA, 0, 0, List.of(), Dimension.D2, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D1, ruleResults);
        assertEquals(OptionalDouble.of(66.66666666666666), score);
    }

    @Test
    void dimensionScoreEmptyWhenNoRuleOfDimension() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.TWO, 2, 2, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.ONE, 3, 1, List.of(), Dimension.D1, ""),
                new RuleResult("R1.3", Score.ONE, 2, 1, List.of(), Dimension.D1, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D2, ruleResults);
        assertEquals(OptionalDouble.empty(), score);
    }

    @Test
    void dimensionScoreFromSomeNARules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R2.1", Score.TWO, 2, 2, List.of(), Dimension.D2, ""),
                new RuleResult("R2.2", Score.NA, 0, 0, List.of(), Dimension.D2, ""),
                new RuleResult("R2.3", Score.ONE, 2, 1, List.of(), Dimension.D2, ""),
                new RuleResult("R2.4", Score.ZERO, 2, 0, List.of(), Dimension.D2, ""),
                new RuleResult("R2.5", Score.NA, 0, 0, List.of(), Dimension.D2, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D2, ruleResults);
        assertEquals(OptionalDouble.of(50), score);
    }

    @Test
    void dimensionScoreEmptyFromAllNARules() {
        List<RuleResult> ruleResults = List.of(
                new RuleResult("R1.1", Score.NA, 0, 0, List.of(), Dimension.D1, ""),
                new RuleResult("R1.2", Score.NA, 0, 0, List.of(), Dimension.D1, "")
        );

        OptionalDouble score = DimensionScorer.score(Dimension.D1, ruleResults);
        assertEquals(OptionalDouble.empty(), score);
    }

    @Test
    void dimensionScoreEmptyFromEmptyList() {
        List<RuleResult> ruleResults = List.of();

        OptionalDouble score = DimensionScorer.score(Dimension.D9, ruleResults);
        assertEquals(OptionalDouble.empty(), score);
    }
}