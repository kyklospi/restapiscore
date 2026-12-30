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

class R23PostCreateWith201Test {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim2/R2.3/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R23PostCreateWith201().evaluate(new ApiModel(result.openApi()), config);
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
    void failFileHasThreeViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(4, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(3, result.violations().size());
        assertEquals("/paths/~1orders/post", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1items/post", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1users~1{id}~1orders/post", result.violations().get(2).location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R2.3", v.ruleId());
        assertEquals("POST operation on '/orders' does not document status 201", v.message());
        assertEquals("POST operation on '/items' does not document status 201", result.violations().get(1).message());
        assertEquals("POST operation on '/users/{id}/orders' does not document status 201", result.violations().get(2).message());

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