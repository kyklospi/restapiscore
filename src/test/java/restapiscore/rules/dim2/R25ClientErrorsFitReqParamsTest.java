package restapiscore.rules.dim2;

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

class R25ClientErrorsFitReqParamsTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim2/R2.5/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R25ClientErrorsFitReqParams().evaluate(new ApiModel(result.openApi()), config);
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
        assertEquals(6, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(6, result.violations().size());
        assertEquals("/paths/~1users/get", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1users~1{id}/get", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1users~1{id}/put", result.violations().get(2).location().pointer());
        assertEquals("/paths/~1users~1{id}/patch", result.violations().get(3).location().pointer());
        assertEquals("/paths/~1orders/get", result.violations().get(4).location().pointer());
        assertEquals("/paths/~1orders~1{id}/get", result.violations().getLast().location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R2.5", v.ruleId());
        assertEquals("operation takes query parameters or request body but documents neither 400 nor default", v.message());
        assertEquals("path has a parameter but operation documents neither 404 nor default", result.violations().get(1).message());
        assertEquals("path has a parameter but operation documents neither 404 nor default", result.violations().get(2).message());
        assertEquals("operation takes query parameters or request body and path has a parameter but operation documents neither 400 nor default and neither 404 nor default", result.violations().get(3).message());
        assertEquals("operation takes query parameters or request body but documents neither 400 nor default", result.violations().get(4).message());
        assertEquals("path has a parameter but operation documents neither 404 nor default", result.violations().getLast().message());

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