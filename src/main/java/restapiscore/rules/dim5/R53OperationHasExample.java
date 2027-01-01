package restapiscore.rules.dim5;

import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule R5.3: Operations have a request or response example.
 * The OpenAPI Specification defines the fields {@code example} and {@code examples} in the Media Type Object
 * (OpenAPI Specification 3.0.3, Media Type Object).
 *
 * <p>Element: each operation that has content, namely a request body or a response with at least one media type.
 * Compliant if at least one of these media types has an {@code example} or a non-empty {@code examples}.
 *
 * <p>Technique: The media types of the request body and of all responses are checked, and a response given
 * by {@code $ref} is resolved. An operation without any content, e.g., a DELETE that only returns 204, is not checked.
 * A violation is reported at the operation. The rule is NA if no operation has content.
 *
 * <p>Known limits: Only the presence of an example is checked, not whether it is valid for its schema.
 * A request body given by {@code $ref} is not followed.
 *
 * <p>Known false positives: An example in the Schema Object or in a parameter is not read, so an operation that is
 * documented only this way is reported as a violation.
 *
 * <p>Known false negatives: An example that is empty or meaningless, e.g., an empty object, counts as compliant.
 *
 * @see <a href="https://spec.openapis.org/oas/v3.0.3#media-type-object">OpenAPI Specification 3.0.3, Media Type Object</a>
 */
public class R53OperationHasExample implements Rule {
    private static final String RULE_ID = "R5.3";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D5, "Operation has an example",
            "OpenAPI Specification",
            "Each operation is compliant if a request or response media type has an example.",
            "Add example or examples to the request and response media types.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            List<MediaType> mediaTypes = collectMediaTypes(model, op);

            if (mediaTypes.isEmpty()) {
                continue;
            }

            if (hasExample(mediaTypes)) {
                counter.pass();
            } else {
                counter.fail(new Violation(RULE_ID, op.location(), "operation has content but no example"));
            }
        }

        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private static boolean hasExample(List<MediaType> mediaTypes) {
        for (MediaType mediaType : mediaTypes) {
            if (mediaType.getExample() != null ||
                    (mediaType.getExamples() != null && !mediaType.getExamples().isEmpty())) {

               return true;
            }
        }
        return false;
    }

    private static List<MediaType> collectMediaTypes(ApiModel model, OperationRef op) {
        List<MediaType> mediaTypes = new ArrayList<>(op.operationReqBodyMediaTypes());

        ApiResponses responses = op.operation().getResponses();
        if (responses != null) {
            for (ApiResponse response : responses.values()) {
                ApiResponse refRsp = model.resolve(response);
                if (refRsp != null && refRsp.getContent() != null) {
                    mediaTypes.addAll(refRsp.getContent().values());
                }
            }
        }
        return mediaTypes;
    }
}
