package restapiscore.rules.dim3;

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

class R34ErrorResponseMediaTypeTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim3/R3.4/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R34ErrorResponseMediaType().evaluate(new ApiModel(result.openApi()), config);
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
        assertEquals(6, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(6, result.violations().size());
        assertEquals("/paths/~1orders/get/responses/400", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1orders/get/responses/404", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1orders/get/responses/422", result.violations().get(2).location().pointer());
        assertEquals("/paths/~1orders/get/responses/500", result.violations().get(3).location().pointer());
        assertEquals("/paths/~1items/get/responses/400", result.violations().get(4).location().pointer());
        assertEquals("/paths/~1items/get/responses/404", result.violations().getLast().location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R3.4", v.ruleId());
        assertEquals("error response has no media type application/problem+json or application/problem+xml", v.message());

        assertEquals(Score.ZERO, result.score());
    }

    @Test
    void partialViolationsReturnThresholdScore() throws Exception {
        RuleResult result = run("partial.yaml");
        assertEquals(3, result.checked());
        assertEquals(2, result.compliant());
        assertEquals(1, result.violations().size());
        assertEquals("/paths/~1orders/get/responses/500", result.violations().getFirst().location().pointer());
        assertEquals(Score.ONE, result.score());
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