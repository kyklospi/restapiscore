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

class R32ErrorResponsesShareSchemaTest {
    private RuleResult run(String fileName) throws Exception {
        URL resource = getClass().getResource("/rules/dim3/R3.2/" + fileName);
        Assertions.assertNotNull(resource);
        Path file = Path.of(resource.toURI());
        SpecLoader.ParsedResult result = SpecLoader.load(file);

        URL configUrl = getClass().getResource("/config/test.yaml");
        Assertions.assertNotNull(configUrl);
        Config config = Config.loadFromYaml(Path.of(configUrl.toURI()));

        return new R32ErrorResponsesShareSchema().evaluate(new ApiModel(result.openApi()), config);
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
        assertEquals(2, result.compliant());
        assertEquals(4, result.violations().size());
        assertEquals("/paths/~1orders/get/responses/400", result.violations().getFirst().location().pointer());
        assertEquals("/paths/~1orders/get/responses/422", result.violations().get(1).location().pointer());
        assertEquals("/paths/~1items/get/responses/400", result.violations().get(2).location().pointer());
        assertEquals("/paths/~1items/get/responses/500", result.violations().get(3).location().pointer());

        Violation v = result.violations().getFirst();
        assertEquals("R3.2", v.ruleId());
        assertEquals("error schema #/components/schemas/ValidationError differs from the most common schema #/components/schemas/Error", v.message());

        assertEquals(Score.ZERO, result.score());
    }

    @Test
    void tieCountsTakesFirstSchemaInDocOrder() throws Exception {
        RuleResult result = run("tie.yaml");
        assertEquals(2, result.checked());
        assertEquals(1, result.compliant());
        assertEquals(1, result.violations().size());

        Violation v = result.violations().getFirst();
        assertEquals("/paths/~1orders/get/responses/400", v.location().pointer());
        assertEquals("error schema #/components/schemas/ErrorXml differs from the most common schema #/components/schemas/Error", v.message());

        assertEquals(Score.ONE, result.score());
    }

    @Test
    void singleResponseIsCompliant() throws Exception {
        RuleResult result = run("single.yaml");
        assertEquals(1, result.checked());
        assertEquals(1, result.compliant());
        assertTrue(result.violations().isEmpty());
        assertEquals(Score.TWO, result.score());
        assertEquals("1 of 1 elements are compliant.", result.note());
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