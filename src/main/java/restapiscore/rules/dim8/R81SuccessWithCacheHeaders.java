package restapiscore.rules.dim8;

import io.swagger.v3.oas.models.PathItem;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

/**
 * Rule R8.1: GET operation documents at least one of Cache-Control, Expires, Date, ETag or Last-Modified header on its 200 response.
 * Last-Modified and ETag should be used in responses (Massé 2011, page 35-36).
 * Cache-Control, Expires, and Date response headers should be used to encourage caching (Massé 2011, page 37).
 * Expiration caching headers should be used with 200 ("OK") responses (Massé 2011, page 38).
 *
 * <p>Element: each GET operation that documents a 200 response. It is compliant if that response documents
 * at least one of the five headers.
 *
 * <p>Technique: A violation is a GET operation that documents a 200 response but does not document any of the headers.
 * Header names are case-insensitive (RFC 9110, Section 5.1).
 * The 2XX range key and default do not count as a 200.
 *
 * <p>Known limits: A GET operation with no 200 response, with 2XX range key or default response is not checked.
 *
 * <p>Known false positives: a server may send the header without documenting it, which the tool cannot see.
 *
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-5.1">RFC 9110 section 5.1</a>
 */
public class R81SuccessWithCacheHeaders implements Rule {
    private static final String RULE_ID = "R8.1";
    private static final RuleCard CARD = new RuleCard(RULE_ID, Dimension.D8, "Cache headers are documented",
            "Massé 2011", "Each GET operation is compliant if it documents at least one of Cache-Control, Expires, Date, ETag or Last-Modified.",
            "Document Cache-Control, Expires, Date, ETag or Last-Modified header on the 200 response of GET operations");

    private static final String[] CACHE_RESPONSE_HEADERS = {"Cache-Control", "Expires", "Date", "ETag", "Last-Modified"};

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations(PathItem.HttpMethod.GET)) {
            if (!op.hasResponse("200")) {
                continue;
            }

            boolean found = false;
            for (String headerName : CACHE_RESPONSE_HEADERS) {
                if (op.hasResponseHeader("200", headerName)) {
                    found = true;
                    break;
                }
            }

            if (found) {
                counter.pass();
            } else {
                counter.fail(new Violation(RULE_ID, op.location(), "GET operation with 200 response does not document cache headers"));
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
