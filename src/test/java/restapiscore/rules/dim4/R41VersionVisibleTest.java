package restapiscore.rules.dim4;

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

class R41VersionVisibleTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim4/R4.1/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R41VersionVisible().evaluate(new ApiModel(result.openApi()), config);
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
    void failFileHasViolation() throws Exception {
        RuleResult result = run("fail.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());
        assertEquals("/info/version", result.violations().getFirst().location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R4.1", v.ruleId());
        assertEquals("info.version is missing or blank", v.message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("0 of 1 elements are compliant.", result.note());
    }

    @Test
    void partialFileHasViolation() throws Exception {
        RuleResult result = run("partial.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());
        assertEquals("", result.violations().getFirst().location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R4.1", v.ruleId());
        assertEquals("version is not visible in a server URL, a path, a header parameter or a media type", v.message());

        assertEquals(Score.ONE, result.score());
        assertEquals("Only info.version is set.", result.note());
    }

    @Test
    void emptyFileHasViolation() throws Exception {
        RuleResult result = run("empty.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("/info/version", v.location().pointer());
        assertEquals("info.version is missing or blank", v.message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("0 of 1 elements are compliant.", result.note());
    }
}