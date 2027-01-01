package restapiscore.rules.dim3;

import io.swagger.v3.oas.models.responses.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;
import restapiscore.spec.OperationRef;
import restapiscore.spec.ResponseSchemas;

import java.util.Map;
import java.util.Set;

/**
 * Rule R3.4: error response uses a Problem Details media type.
 * The data model for problem details is a JSON object, which uses the "application/problem+json" media type, or
 * an equivalent XML format, which uses the "application/problem+xml" media type (RFC 9457).
 *
 * <p>Element: each error response that has at least one media type. Compliant if at least one media type is
 * {@code application/problem+json} or {@code application/problem+xml}.
 *
 * <p>Technique: A violation is an error response that does not document a media type {@code application/problem+json} or
 * {@code application/problem+xml}. A response {@code $ref} is followed one level into {@code components.responses}.
 * Media types are compared case-insensitively. {@code application/problem+json; charset=utf-8} counts as compliant.
 * The code ignores the part after {@code ;}.
 *
 * <p>Known limits: Only the media type is checked. The schema and the member names (type, title, status, detail, instance)
 * are not checked, because R3.3 covers part of this.
 * Error responses without content are skipped, because rule R3.1 already checks them.
 * An error response {@code $ref} without a target is skipped. Wildcard types such as {@code application/*} count as violations.
 * A document without an error response with content is not applicable (NA).
 *
 * <p>Known false positives: an API that sends Problem Details but documents it as plain {@code application/json},
 * or as a wildcard such as {@code application/*}.
 *
 * <p>Known false negatives: an error response with {@code application/problem+json} whose schema is not Problem Details.
 *
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9457.html#name-introduction">RFC 9457 Section 1</a>
 */
public class R34ErrorResponseMediaType implements Rule {
    private static final String RULE_ID = "R3.4";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D3, "Error response uses a Problem Details media type",
            "RFC 9457",
            "Each error response is compliant if it documents a Problem Details media type.",
            "Use application/problem+json or application/problem+xml as the media type of the error response.");

    private static final String[] MEDIA_TYPE_NAMES = {"application/problem+json", "application/problem+xml"};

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
                ApiResponse response = model.resolve(errorEntry.getValue());
                if (response == null || response.getContent() == null || response.getContent().isEmpty()) {
                    continue;
                }
                Set<String> mediaTypeNames = ResponseSchemas.mediaTypeNames(response);
                if (containsAny(mediaTypeNames, MEDIA_TYPE_NAMES)) {
                    counter.pass();
                } else {
                    Location location = new Location(op.pointer() + "/responses/" + errorEntry.getKey());
                    String message = "error response has no media type " + StringUtils.join(MEDIA_TYPE_NAMES, " or ");
                    counter.fail(new Violation(RULE_ID, location, message));
                }
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private boolean containsAny(Set<String> mediaTypeNames, String[] compliantNames) {
        for (String name : compliantNames) {
            if (mediaTypeNames.contains(name)) {
                return true;
            }
        }
        return false;
    }
}
