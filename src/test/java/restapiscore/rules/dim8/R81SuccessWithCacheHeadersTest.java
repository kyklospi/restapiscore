package restapiscore.rules.dim8;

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

class R81SuccessWithCacheHeadersTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim8/R8.1/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R81SuccessWithCacheHeaders().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(5, result.checked());
        assertEquals(5, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("5 of 5 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(2, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(2, result.violations().size());
        assertEquals("/paths/~1users/get", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1users~1{id}/get", result.violations().get(1).location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R8.1", v.ruleId());
        assertEquals("GET operation with 200 response does not document cache headers", v.message());

        assertEquals(Score.ZERO, result.score());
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