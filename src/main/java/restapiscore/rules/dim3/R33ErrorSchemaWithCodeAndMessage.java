package restapiscore.rules.dim3;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;
import restapiscore.spec.OperationRef;
import restapiscore.spec.ResponseSchemas;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Rule R3.3: Error schema has a machine-readable code and a human-readable message.
 * The "status" member is a JSON number indicating the HTTP status code (RFC 9457).
 * The "title" member is a JSON string containing a short, human-readable summary of the problem type (RFC 9457).
 * The "detail" member is a JSON string containing a human-readable explanation specific to this occurrence of the problem (RFC 9457).
 *
 * <p>Element: each error response with a schema ({@code $ref} of the first media type). Compliant if it has a property
 * from the default code name 'status' and one from the default message names 'title' or 'detail'.
 *
 * <p>Technique: The schema {@code $ref} of the first media type is resolved one level into {@code components.schemas},
 * and the names of its properties are collected. Property names are compared case-insensitively.
 * A response {@code $ref} is followed one level into {@code components.responses}.
 *
 * <p>Known limits: property names (e.g., code, description) other than the ones from the list are not checked.
 * Properties nested inside an {@code error} wrapper object are not checked. The type and the content of the properties are not checked.
 * Error responses with only inline schema are not checked. Error responses without a schema are skipped, because R3.1 checks them.
 * A response {@code $ref} or a schema {@code $ref} without a target is skipped.
 * A document without such an error response is not applicable (NA).
 * {@code allOf}, {@code oneOf} and chains of {@code $ref} inside the error schema are not followed.
 *
 * <p>Known false positives: an error schema that names its code {@code code} or {@code errorCode} is judged as a violation,
 * because only the listed names are accepted.
 *
 * <p>Known false negatives: a property such as {@code title} whose content is misleading or does not describe the error
 * counts as compliant.
 *
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9457.html#name-members-of-a-problem-detail">RFC 9457 Section 3.1</a>
 */
public class R33ErrorSchemaWithCodeAndMessage implements Rule {
    private static final String RULE_ID = "R3.3";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D3, "Error schema has code and message",
            "RFC 9457",
            "Each error response with a schema is compliant if it has a machine-readable code property and a "
                    + "human-readable message property.",
            "Add a code with property 'status' and a message with property 'title' or 'detail' to the error schema.");

    private static final String[] CODE_NAMES = {"status"};
    private static final String[] MESSAGE_NAMES = {"title", "detail"};

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            Map<String, ApiResponse> errorRspMap = op.errorResponses();
            for (Map.Entry<String, ApiResponse> errorEntry : errorRspMap.entrySet()) {
                String schemaRef = ResponseSchemas.firstSchemaRef(model.resolve(errorEntry.getValue()));
                if (schemaRef == null) {
                    continue;
                }
                Schema schema = model.resolveSchema(schemaRef);
                if (schema == null) {
                    continue;
                }
                Set<String> names = collectPropertyNames(schema);
                if (containsAny(names, CODE_NAMES) && containsAny(names, MESSAGE_NAMES)) {
                    counter.pass();
                } else {
                    Location location = new Location(op.pointer() + "/responses/" + errorEntry.getKey());
                    String message = "error schema " + schemaRef + " has no code property or no message property";
                    counter.fail(new Violation(RULE_ID, location, message));
                }
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private Set<String> collectPropertyNames(Schema schema) {
        Set<String> names = new HashSet<>();

        if (schema.getProperties() == null) {
            return names;
        }

        Set<String> propertyNames = schema.getProperties().keySet();
        for (String key : propertyNames) {
            names.add(key.toLowerCase());
        }

        return names;
    }

    private boolean containsAny(Set<String> propertyNames, String[] compliantNames) {
        for (String name : compliantNames) {
            if (propertyNames.contains(name.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
