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

class R54InfoDescribedTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim5/R5.4/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R54InfoDescribed().evaluate(new ApiModel(result.openApi()), config);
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
        assertEquals(2, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R5.4", v.ruleId());
        assertEquals("/info/description", v.location().pointer());
        assertEquals("info.description is missing or blank", v.message());
        assertEquals("/info/contact", result.violations().get(1).location().pointer());
        assertEquals("info.contact or info.license is missing or blank", result.violations().get(1).message());

        assertEquals(Score.ZERO, result.score());
        assertEquals("0 of 1 elements are compliant.", result.note());
    }

    @Test
    void partialFileHasViolation() throws Exception {
        RuleResult result = run("partial.yaml");
        assertEquals(1, result.checked());
        assertEquals(0, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("R5.4", v.ruleId());
        assertEquals("/info/description", v.location().pointer());
        assertEquals("info.description is missing or blank", v.message());

        assertEquals(Score.ONE, result.score());
        assertEquals("Info object is not fully described.", result.note());
    }
}