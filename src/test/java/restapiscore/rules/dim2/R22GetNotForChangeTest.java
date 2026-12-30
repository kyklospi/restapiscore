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

class R22GetNotForChangeTest {

    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim2/R2.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R22GetNotForChange().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void failFileHasFourViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(5, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(4, result.violations().size());
        assertEquals("/paths/~1accounts/get", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1users~1{id}~1delete/get", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1users~1{id}~1remove/get", result.violations().get(2).location().pointer());
        assertEquals("/paths/~1users~1{id}~1create/get", result.violations().getLast().location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R2.2", v.ruleId());
        assertEquals("GET operation with id 'deleteAccount' starts with a change verb", v.message());
        assertEquals("GET operation path 'delete' starts with a change verb", result.violations().get(1).message());
        assertEquals("GET operation with id 'removeUser' starts with a change verb", result.violations().get(2).message());
        assertEquals("GET operation path 'create' starts with a change verb", result.violations().getLast().message());

        assertEquals(Score.ZERO, result.score());
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(3, result.checked());
        assertEquals(3, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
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