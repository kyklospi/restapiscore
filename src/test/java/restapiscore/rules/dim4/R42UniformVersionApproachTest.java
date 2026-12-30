package restapiscore.rules.dim4;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import restapiscore.config.Config;
import restapiscore.rules.RuleResult;
import restapiscore.rules.Score;
import restapiscore.rules.Violation;
import restapiscore.spec.ApiModel;
import restapiscore.spec.SpecLoader;

import java.net.URL;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class R42UniformVersionApproachTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim4/R4.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R42UniformVersionApproach().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(4, result.checked());
        assertEquals(4, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("4 of 4 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(4, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(3, result.violations().size());
        assertEquals("/paths/~1orders/get", result.violations().getFirst().location().pointer());
        assertEquals("operation uses Header versioning. Main approach is URI versioning", result.violations().getFirst().message());
        assertEquals("/paths/~1products/get", result.violations().get(1).location().pointer());
        assertEquals("operation uses Media type versioning. Main approach is URI versioning", result.violations().get(1).message());
        assertEquals("/paths/~1v1~1invoices/get", result.violations().get(2).location().pointer());
        assertEquals("operation uses URI versioning, Header versioning. Main approach is URI versioning", result.violations().get(2).message());

        Violation v = result.violations().getFirst();
        assertEquals("R4.2", v.ruleId());

        assertEquals(Score.ZERO, result.score());
        assertEquals("1 of 4 elements are compliant.", result.note());
    }

    @Test
    void partialFileHasViolation() throws Exception {
        RuleResult result = run("partial.yaml");
        assertEquals(4, result.checked());
        assertEquals(3, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R4.2", v.ruleId());

        assertEquals(Score.ONE, result.score());
        assertEquals("3 of 4 elements are compliant.", result.note());
    }

    @Test
    void emptyFileChecksNothing() throws Exception {
        RuleResult result = run("empty.yaml");
        assertEquals(0, result.checked());
        assertEquals(0, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.NA, result.score());
        assertEquals("Nothing was checked", result.note());
    }
}