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

class R31ErrorResponseWithSchemaTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim3/R3.1/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R31ErrorResponseWithSchema().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(6, result.checked());
        assertEquals(6, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("6 of 6 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(6, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(5, result.violations().size());
        assertEquals("/paths/~1users/get/responses/400", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1users~1{id}/get/responses/400", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1users~1{id}/get/responses/404", result.violations().get(2).location().pointer());
        assertEquals("/paths/~1users~1{id}/get/responses/4XX", result.violations().get(3).location().pointer());
        assertEquals("/paths/~1users~1{id}/get/responses/default", result.violations().get(4).location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R3.1", v.ruleId());
        assertEquals("error response 400 of GET /users has no schema", v.message());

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