package restapiscore.rules.dim3;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;
import restapiscore.spec.OperationRef;

import java.util.Map;

/**
 * Rule R3.1: Error responses have a schema
 * Problem Details carry machine-readable details of errors in HTTP response content
 * to avoid the need to define new error response formats for HTTP APIs (RFC 9457).
 *
 * <p>Element: each error response (any 4xx, any 5xx or OpenAPI {@code default}, {@code 4XX}, {@code 5XX}).
 * Compliant if it declares at least one media type with a schema.
 *
 * <p>Technique: A violation is an error response that does not document any media type schema.
 * OpenAPI {@code default}, {@code 4XX}, {@code 5XX} counts as an error response.
 * {@code default} covers all codes that are not listed, so it is mostly used for errors.
 * A response {@code $ref} is followed one level into {@code components.responses}.
 * A response {@code $ref} without a target counts as a response without schema.
 *
 * <p>Known limits: No error responses means it is not applicable (NA). The rule only checks for the {@code schema} key.
 * A chain of references {@code $ref} is not followed.
 *
 * <p>Known false positives: an API that uses {@code default} for success is judged wrongly.
 *
 * <p>Known false negatives: an empty schema {@code schema: {}} counts as compliant.
 *
 * @see <a href="https://www.rfc-editor.org/info/rfc9457">RFC 9457 Abstract</a>
 */
public class R31ErrorResponseWithSchema implements Rule {
    private static final String RULE_ID = "R3.1";
    private static final RuleCard CARD = new RuleCard(RULE_ID, Dimension.D3, "Error responses have a schema",
            "RFC 9457", "Each error response is compliant if it documents a media type with a schema",
    "Declare at least one media type with a schema on any error response");

    /**
     * Regex for response error codes and OpenAPI key 4XX, 5XX and default
     */
    private static final String ERROR_CODES_REGEX = "^(4\\d{2}|5\\d{2}|4XX|5XX|default)$";

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            ApiResponses responses = op.operation().getResponses();
            if (responses == null) {
                continue;
            }
            for (Map.Entry<String, ApiResponse> statusCodeResponseEntry : responses.entrySet()) {
                if (isErrorCode(statusCodeResponseEntry.getKey())) {
                    ApiResponse errorRsp = model.resolve(statusCodeResponseEntry.getValue());
                    if (hasSchema(errorRsp)) {
                        counter.pass();
                    } else {
                        String errorCode = statusCodeResponseEntry.getKey();
                        Location location = new Location(op.pointer() + "/responses/" + errorCode);
                        counter.fail(new Violation(RULE_ID, location, "error response " + errorCode + " of " + op.describe() + " has no schema"));
                    }
                }
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), Dimension.D3, null);
    }

    private boolean isErrorCode(String code) {
        return code.matches(ERROR_CODES_REGEX);
    }

    private boolean hasSchema(ApiResponse response) {
        if (response == null) {
            return false;
        }

        Content content = response.getContent();
        if (content == null || content.isEmpty()) {
            return false;
        }

        for (MediaType mediaType : content.values()) {
            if (mediaType.getSchema() != null) {
                return true;
            }
        }
        return false;
    }
}
