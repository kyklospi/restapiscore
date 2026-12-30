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

class R52ParameterDescribedTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim5/R5.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R52ParameterDescribed().evaluate(new ApiModel(result.openApi()), config);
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
        assertEquals(4, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(3, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R5.2", v.ruleId());
        assertEquals("/paths/~1users/get", v.location().pointer());
        assertEquals("query parameter offset has no description", v.message());
        assertEquals("/paths/~1users~1{id}/get", result.violations().get(1).location().pointer());
        assertEquals("path parameter id has no description", result.violations().get(1).message());
        assertEquals("/paths/~1users~1{id}/delete", result.violations().get(2).location().pointer());
        assertEquals("path parameter id has no description", result.violations().get(2).message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("1 of 4 elements are compliant.", result.note());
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