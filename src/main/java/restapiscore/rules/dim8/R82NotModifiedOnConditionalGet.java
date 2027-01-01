package restapiscore.rules.dim8;

import io.swagger.v3.oas.models.PathItem;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

/**
 * Rule R8.2: a GET operation whose 200 response documents ETag or Last-Modified also documents 304 without content.
 * The status code 304 should be used in conjunction with conditional HTTP requests when there is
 * resource's state information to preserve bandwidth, and its response body must be empty (Massé 2011, page 30).
 * Last-Modified and ETag are the headers that carry the resource's state information (Massé 2011, pages 35 and 36).
 *
 * <p>Element: each GET operation that documents a 200 response with an ETag or Last-Modified header.
 * It is compliant if it also documents the response 304 without content.
 *
 * <p>Technique: Header names are case-insensitive (RFC 9110, Section 5.1). A GET operation without a
 * 200 response, or whose 200 response documents neither header, is not checked. Only the key
 * {@code 304} counts. The range key {@code 3XX} and {@code default} do not count.
 * A violation is reported at the operation, either because 304 is missing or because the 304 response
 * has content. The score is NA if no operation was checked.
 *
 * <p>Known limits: The rule does not check the conditional request headers {@code If-None-Match} and
 * {@code If-Modified-Since}, because the book does not name them. A 304 response that is a reference to
 * {@code components/responses} is not resolved, so its content is not checked.
 *
 * <p>Known false positives: An API that answers 304 without documenting it, for example because a cache
 * or a framework handles conditional requests, is reported as a violation. An API that documents 304 only with
 * {@code default} or {@code 3XX} is reported too. A 304 response documented with a schema is a violation,
 * although the API may not send a body in practice.
 *
 * <p>Known false negatives: An operation that documents 304 but has no ETag or Last-Modified on its 200 response
 * is not checked. A 304 response with content given as a reference is not checked.
 *
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-5.1">RFC 9110 section 5.1</a>
 */
public class R82NotModifiedOnConditionalGet implements Rule {
    private static final String RULE_ID = "R8.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D8, "304 is documented on GET operation with ETag or Last-Modified",
            "Massé 2011",
            "Each GET operation with ETag or Last-Modified on its 200 response is compliant if " +
                    "it documents 304 without response body.",
            "Document the 304 response without body on GET operations that return ETag or Last-Modified.");

    private static final String[] CONDITIONAL_HEADERS = {"ETag", "Last-Modified"};

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations(PathItem.HttpMethod.GET)) {
            if (!hasConditionalGet(op)) {
                continue;
            }

            if (!op.hasResponse("304")) {
                String message = "GET operation with ETag or Last-Modified on its 200 response does not document 304";
                counter.fail(new Violation(RULE_ID, op.location(), message));
            } else if (op.hasResponseBody("304")) {
                counter.fail(new Violation(RULE_ID, op.location(), "304 response must not have a body"));
            } else {
                counter.pass();
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private boolean hasConditionalGet(OperationRef op) {
        if (!op.hasResponse("200")) {
            return false;
        }
        for (String name : CONDITIONAL_HEADERS) {
            if (op.hasResponseHeader("200", name)) {
                return true;
            }
        }
        return false;
    }
}
