package restapiscore.rules.dim2;

import io.swagger.v3.oas.models.PathItem;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ActionVerbs;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.PathSegments;

/**
 * Rule R2.3: POST is used for creating a resource in a collection with HTTP response status code 201.
 * POST must be used to create a new resource in a collection (Massé 2011, page 26),
 * 201 ("Created") must be used to indicate successful resource creation (Massé 2011, page 28).
 * POST is used for creating a new resource that has yet to be identified by the origin server (RFC 9110, section 9.3.3).
 *
 * <p>Element: each POST operation on a collection path (not ending with a parameter and not an action).
 * The first word of the last segment is not in {@code ActionVerbs}.
 * Compliant if the exact status 201 is documented.
 *
 * <p>Technique: A violation is only a POST on a collection path, such as {@code POST /users}, that does not document 201.
 * {@code POST /users/{id}} is not checked, because it ends with a parameter.
 * {@code POST /users/search} is not checked, because it ends with an action.
 * {@code POST /} is not checked.
 *
 * <p>Known false positives: POST on a collection that only triggers processing (for example {@code /orders/batch})
 * is treated as a creation. {@code batch} is not listed as an action.
 * Other 2xx statuses (200, 202, 204) for creation of a resource are possible false positives.
 * OpenAPI response key 'default' is for any status code that is not listed.
 * 'default' key may be a false positive, because it does not name a specific status but the API may return 201 in practice.
 *
 * <p>Known false negatives: a creation on a path ending with a parameter, such as {@code POST /accounts/{id}}, is not checked.
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-9.3.3">RFC 9110 section 9.3.3</a>
 * @see <a href="https://spec.openapis.org/oas/v3.0.3.html#responses-object">OpenAPI response object default keyword</a>
 */
public class R23PostCreateWith201 implements Rule {
    private static final String RULE_ID = "R2.3";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D2, "POST that creates a resource documents status code 201",
            "Massé 2011; RFC 9110",
            "Each POST on a collection path (not ending with a parameter and not an action) is compliant if it "
                    + "documents status code 201.",
            "Document 201 (\"Created\") for POST operations that create resources.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations(PathItem.HttpMethod.POST)) {
            // POST '/users/{id}' is skipped
            if (PathSegments.endsWithParameter(op.path())) {
                continue;
            }
            String lastSegment = PathSegments.lastLiteralSegment(op.path());
            // POST '/' is skipped
            if (lastSegment == null) {
                continue;
            }
            // POST '/search' is skipped
            if (ActionVerbs.isAction(lastSegment)) {
                continue;
            }
            if (op.hasResponse("201")) {
                counter.pass();
            } else {
                String message = "POST operation on '" + op.path() + "' does not document status 201";
                counter.fail(new Violation(RULE_ID, op.location(), message));
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
