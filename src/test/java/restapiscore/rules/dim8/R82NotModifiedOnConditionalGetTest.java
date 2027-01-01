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

class R82NotModifiedOnConditionalGetTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim8/R8.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R82NotModifiedOnConditionalGet().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(2, result.checked());
        assertEquals(2, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("2 of 2 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(3, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(3, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R8.2", v.ruleId());
        assertEquals("/paths/~1users/get", v.location().pointer());
        assertEquals("GET operation with ETag or Last-Modified on its 200 response does not document 304", v.message());
        assertEquals("/paths/~1users~1{id}/get", result.violations().get(1).location().pointer());
        assertEquals("304 response must not have a body", result.violations().get(1).message());
        assertEquals("/paths/~1orders/get", result.violations().get(2).location().pointer());
        assertEquals("GET operation with ETag or Last-Modified on its 200 response does not document 304", result.violations().get(2).message());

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