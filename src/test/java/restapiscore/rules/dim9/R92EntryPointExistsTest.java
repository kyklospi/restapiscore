package restapiscore.rules.dim9;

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

class R92EntryPointExistsTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim9/R9.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R92EntryPointExists().evaluate(new ApiModel(result.openApi()), config);
    }

    @Test
    void passFileHasNoViolations() throws Exception {
        RuleResult result = run("pass.yaml");
        assertEquals(1, result.checked());
        assertEquals(1, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("1 of 1 elements are compliant.", result.note());
    }

    @Test
    void failFileHasViolations() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R9.2", v.ruleId());
        assertEquals("/paths/~1/get", v.location().pointer());
        assertEquals("no GET operation on the root path '/'.", v.message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("0 of 1 elements are compliant.", result.note());
    }

    @Test
    void emptyFileHasViolation() throws Exception {
        RuleResult result = run("empty.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R9.2", v.ruleId());
        assertEquals("/paths/~1/get", v.location().pointer());
        assertEquals("no GET operation on the root path '/'.", v.message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("0 of 1 elements are compliant.", result.note());
    }
}