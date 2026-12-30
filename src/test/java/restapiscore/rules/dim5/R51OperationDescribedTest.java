package restapiscore.rules.dim5;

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

class R51OperationDescribedTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim5/R5.1/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R51OperationDescribed().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(3, result.checked());
        assertEquals(3, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("3 of 3 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(3, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(2, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R5.1", v.ruleId());
        assertEquals("/paths/~1users/post", v.location().pointer());
        assertEquals("operation has neither summary nor description", v.message());
        assertEquals("/paths/~1orders/get", result.violations().get(1).location().pointer());
        assertEquals("operation has neither summary nor description", result.violations().get(1).message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("1 of 3 elements are compliant.", result.note());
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