package restapiscore.rules.dim3;

import io.swagger.v3.oas.models.responses.ApiResponse;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;
import restapiscore.spec.OperationRef;
import restapiscore.spec.ResponseSchemas;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rule R3.2: Error responses use the same schema.
 * Problem Details specification's aim is to define common error formats for applications that need one,
 * so that they aren't required to define their own or, worse, tempted to redefine the semantics of
 * existing HTTP status codes (RFC 9457).
 *
 * <p>Element: each error response (any 4xx, any 5xx or OpenAPI {@code default}, {@code 4XX}, {@code 5XX}) with a schema that has a {@code $ref}.
 * Compliant if its first schema signature ({@code $ref} value) equals the most common error schema signature of the API.
 *
 * <p>Technique: The rule takes the {@code $ref} of the first media type that has one as the signature of the error response,
 * and checks whether it equals the most common one.
 * If two schemas are equally common, the rule takes the one found first in document order.
 * A violation is an error response that has a different schema signature ({@code $ref} value) than
 * the most common documented error schema signature of the API.
 * A response {@code $ref} is followed one level into {@code components.responses}.
 *
 * <p>Known limits: The rule only compares the error schema signature from {@code $ref} value.
 * Error responses without schema are skipped, because it is already checked by rule R3.1.
 * An error response that has one inline media type and one with a {@code $ref} is checked through the {@code $ref} one.
 * Error responses with only inline schema are not checked. A response {@code $ref} without a target is skipped.
 * A document with only one error response that has a {@code $ref} is always compliant.
 * A document without such an error response is not applicable (NA).
 *
 * <p>Known false negatives: an inline error schema that differs from the shared error schema is not found.
 *
 * @see <a href="https://www.rfc-editor.org/info/rfc9457/#name-introduction">RFC 9457 Section 1</a>
 */
public class R32ErrorResponsesShareSchema implements Rule {
    private static final String RULE_ID = "R3.2";
    private static final RuleCard CARD = new RuleCard(RULE_ID, Dimension.D3, "Error responses use the same schema",
            "RFC 9457", "Each error response is compliant if it documents a shared error schema of the API",
            "Document a shared error schema for an error response");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        String mostCommonRef = mostCommonSchemaRef(model);

        for (OperationRef op : model.operations()) {
            Map<String, ApiResponse> errorRspMap = op.errorResponses();

            for (Map.Entry<String, ApiResponse> errorEntry : errorRspMap.entrySet()) {
                String schemaRef = ResponseSchemas.firstSchemaRef(model.resolve(errorEntry.getValue()));
                if (schemaRef == null) {
                    continue;
                }
                if (schemaRef.equals(mostCommonRef)) {
                    counter.pass();
                } else {
                    String errorCode = errorEntry.getKey();
                    Location location = new Location(op.pointer() + "/responses/" + errorCode);
                    String message = "error schema " + schemaRef + " differs from the most common schema " + mostCommonRef;
                    counter.fail(new Violation(RULE_ID, location, message));
                }
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private String mostCommonSchemaRef(ApiModel model) {
        Map<String, Integer> refCounts = new LinkedHashMap<>();
        for (OperationRef op : model.operations()) {
            Map<String, ApiResponse> errorRspMap = op.errorResponses();

            for (Map.Entry<String, ApiResponse> errorEntry : errorRspMap.entrySet()) {
                String schemaRef = ResponseSchemas.firstSchemaRef(model.resolve(errorEntry.getValue()));
                if (schemaRef == null) {
                    continue;
                }
                // add schema reference signature to the count or increase its existing count
                refCounts.put(schemaRef, refCounts.getOrDefault(schemaRef, 0) + 1);
            }
        }

        String mostCommonRef = null;
        int bestCount = 0;
        for (Map.Entry<String, Integer> refEntry : refCounts.entrySet()) {
            if (refEntry.getValue() > bestCount) {
                bestCount = refEntry.getValue();
                mostCommonRef = refEntry.getKey();
            }
        }
        return mostCommonRef;
    }
}
