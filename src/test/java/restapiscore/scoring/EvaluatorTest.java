package restapiscore.scoring;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import restapiscore.config.Config;
import restapiscore.rules.Dimension;
import restapiscore.rules.RuleResult;
import restapiscore.rules.Score;
import restapiscore.spec.ApiModel;
import restapiscore.spec.SpecLoader;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EvaluatorTest {
    private List<RuleResult> run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/scoring/" + fileName);
        assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return Evaluator.evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolationsForAllRules() throws Exception {
        List<RuleResult> results = run("evaluator-pass.yaml");
        assertEquals(26, results.size());

        assertEquals("R1.1", results.getFirst().ruleId());
        assertEquals(Dimension.D1, results.getFirst().dimension());
        assertEquals(3, results.getFirst().checked());
        assertEquals(3, results.getFirst().compliant());
        assertEquals(Score.TWO, results.getFirst().score());

        assertEquals("R1.2", results.get(1).ruleId());
        assertEquals(Dimension.D1, results.get(1).dimension());
        assertEquals(2, results.get(1).checked());
        assertEquals(2, results.get(1).compliant());
        assertEquals(Score.TWO, results.get(1).score());

        assertEquals("R1.3", results.get(2).ruleId());
        assertEquals(Dimension.D1, results.get(2).dimension());
        assertEquals(3, results.get(2).checked());
        assertEquals(3, results.get(2).compliant());
        assertEquals(Score.TWO, results.get(2).score());

        assertEquals("R2.1", results.get(3).ruleId());
        assertEquals(Dimension.D2, results.get(3).dimension());
        assertEquals(3, results.get(3).checked());
        assertEquals(3, results.get(3).compliant());
        assertEquals(Score.TWO, results.get(3).score());

        assertEquals("R2.2", results.get(4).ruleId());
        assertEquals(Dimension.D2, results.get(4).dimension());
        assertEquals(3, results.get(4).checked());
        assertEquals(3, results.get(4).compliant());
        assertEquals(Score.TWO, results.get(4).score());

        assertEquals("R2.3", results.get(5).ruleId());
        assertEquals(Dimension.D2, results.get(5).dimension());
        assertEquals(1, results.get(5).checked());
        assertEquals(1, results.get(5).compliant());
        assertEquals(Score.TWO, results.get(5).score());

        assertEquals("R2.4", results.get(6).ruleId());
        assertEquals(Dimension.D2, results.get(6).dimension());
        assertEquals(4, results.get(6).checked());
        assertEquals(4, results.get(6).compliant());
        assertEquals(Score.TWO, results.get(6).score());

        assertEquals("R2.5", results.get(7).ruleId());
        assertEquals(Dimension.D2, results.get(7).dimension());
        assertEquals(5, results.get(7).checked());
        assertEquals(5, results.get(7).compliant());
        assertEquals(Score.TWO, results.get(7).score());

        assertEquals("R3.1", results.get(8).ruleId());
        assertEquals(Dimension.D3, results.get(8).dimension());
        assertEquals(6, results.get(8).checked());
        assertEquals(0, results.get(8).compliant());
        assertEquals(Score.ZERO, results.get(8).score());

        assertEquals("R3.2", results.get(9).ruleId());
        assertEquals(Dimension.D3, results.get(9).dimension());
        assertEquals(0, results.get(9).checked());
        assertEquals(0, results.get(9).compliant());
        assertEquals(Score.NA, results.get(9).score());

        assertEquals("R3.3", results.get(10).ruleId());
        assertEquals(Dimension.D3, results.get(10).dimension());
        assertEquals(0, results.get(10).checked());
        assertEquals(0, results.get(10).compliant());
        assertEquals(Score.NA, results.get(10).score());

        assertEquals("R3.4", results.get(11).ruleId());
        assertEquals(Dimension.D3, results.get(11).dimension());
        assertEquals(0, results.get(11).checked());
        assertEquals(0, results.get(11).compliant());
        assertEquals(Score.NA, results.get(11).score());

        assertEquals("R4.1", results.get(12).ruleId());
        assertEquals(Dimension.D4, results.get(12).dimension());
        assertEquals(1, results.get(12).checked());
        assertEquals(0, results.get(12).compliant());
        assertEquals(Score.ONE, results.get(12).score());

        assertEquals("R4.2", results.get(13).ruleId());
        assertEquals(Dimension.D4, results.get(13).dimension());
        assertEquals(0, results.get(13).checked());
        assertEquals(0, results.get(13).compliant());
        assertEquals(Score.NA, results.get(13).score());

        assertEquals("R4.3", results.get(14).ruleId());
        assertEquals(Dimension.D4, results.get(14).dimension());
        assertEquals(0, results.get(14).checked());
        assertEquals(0, results.get(14).compliant());
        assertEquals(Score.NA, results.get(14).score());

        assertEquals("R5.1", results.get(15).ruleId());
        assertEquals(Dimension.D5, results.get(15).dimension());
        assertEquals(5, results.get(15).checked());
        assertEquals(5, results.get(15).compliant());
        assertEquals(Score.TWO, results.get(15).score());

        assertEquals("R5.2", results.get(16).ruleId());
        assertEquals(Dimension.D5, results.get(16).dimension());
        assertEquals(5, results.get(16).checked());
        assertEquals(0, results.get(16).compliant());
        assertEquals(Score.ZERO, results.get(16).score());

        assertEquals("R5.3", results.get(17).ruleId());
        assertEquals(Dimension.D5, results.get(17).dimension());
        assertEquals(5, results.get(17).checked());
        assertEquals(0, results.get(17).compliant());
        assertEquals(Score.ZERO, results.get(17).score());

        assertEquals("R5.4", results.get(18).ruleId());
        assertEquals(Dimension.D5, results.get(18).dimension());
        assertEquals(1, results.get(18).checked());
        assertEquals(0, results.get(18).compliant());
        assertEquals(Score.ZERO, results.get(18).score());

        assertEquals("R6.1", results.get(19).ruleId());
        assertEquals(Dimension.D6, results.get(19).dimension());
        assertEquals(5, results.get(19).checked());
        assertEquals(5, results.get(19).compliant());
        assertEquals(Score.TWO, results.get(19).score());

        assertEquals("R6.2", results.get(20).ruleId());
        assertEquals(Dimension.D6, results.get(20).dimension());
        assertEquals(0, results.get(20).checked());
        assertEquals(0, results.get(20).compliant());
        assertEquals(Score.NA, results.get(20).score());

        assertEquals("R6.3", results.get(21).ruleId());
        assertEquals(Dimension.D6, results.get(21).dimension());
        assertEquals(1, results.get(21).checked());
        assertEquals(1, results.get(21).compliant());
        assertEquals(Score.TWO, results.get(21).score());

        assertEquals("R8.1", results.get(22).ruleId());
        assertEquals(Dimension.D8, results.get(22).dimension());
        assertEquals(3, results.get(22).checked());
        assertEquals(3, results.get(22).compliant());
        assertEquals(Score.TWO, results.get(22).score());

        assertEquals("R8.2", results.get(23).ruleId());
        assertEquals(Dimension.D8, results.get(23).dimension());
        assertEquals(1, results.get(23).checked());
        assertEquals(0, results.get(23).compliant());
        assertEquals(Score.ZERO, results.get(23).score());

        assertEquals("R9.1", results.get(24).ruleId());
        assertEquals(Dimension.D9, results.get(24).dimension());
        assertEquals(4, results.get(24).checked());
        assertEquals(0, results.get(24).compliant());
        assertEquals(Score.ZERO, results.get(24).score());

        assertEquals("R9.2", results.getLast().ruleId());
        assertEquals(Dimension.D9, results.getLast().dimension());
        assertEquals(1, results.getLast().checked());
        assertEquals(0, results.getLast().compliant());
        assertEquals(Score.ZERO, results.getLast().score());
    }

    @Test
    void emptyFileChecksNothingOnAllRules() throws Exception {
        List<RuleResult> results = run("evaluator-empty.yaml");
        assertEquals(26, results.size());
        assertEquals("R1.1", results.getFirst().ruleId());

        assertEquals("R4.1", results.get(12).ruleId());
        assertEquals(1, results.get(12).checked());
        assertEquals(0, results.get(12).compliant());
        assertEquals(1, results.get(12).violations().size());

        assertEquals("R5.4", results.get(18).ruleId());
        assertEquals(1, results.get(18).checked());
        assertEquals(0, results.get(18).compliant());
        assertEquals(2, results.get(18).violations().size());

        assertEquals("R9.2", results.getLast().ruleId());
        assertEquals(1, results.getLast().checked());
        assertEquals(0, results.getLast().compliant());
        assertEquals(1, results.getLast().violations().size());

        List<RuleResult> commonResults = results.stream().filter(
                ruleResult -> !ruleResult.ruleId().equals("R4.1") &&
                        !ruleResult.ruleId().equals("R5.4") &&
                        !ruleResult.ruleId().equals("R9.2")
        ).toList();

        for (RuleResult result : commonResults) {
            assertEquals(0, result.checked());
            assertEquals(0, result.compliant());
            assertTrue(result.violations().isEmpty());
            assertEquals(Score.NA, result.score());
            assertEquals("Nothing was checked", result.note());
        }
    }
}