package restapiscore.rules.dim2;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ActionVerbs;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.PathSegments;

/**
 * Rule R2.4: A documented success response fits its body.
 * 200 ("OK") response should include a body (Massé 2011, page 28).
 * Only controller resources may send 202 ("Accepted") (Massé 2011, page 29).
 * 204 ("No Content") should be used when the response body is intentionally empty (Massé 2011, page 29).
 * 204 (No Content) denotes a successful response without additional content (RFC 9110, section 15.3.5).
 *
 * <p>Element: each documented success response, namely 200, 204 and 202.
 * Compliant if the documented success response fits the body requirements.
 *
 * <p>Technique: A violation is a success response that does not fit the body requirements,
 * namely 200 without content, 204 with content, and 202 on a path that is not a controller.
 *
 * <p>Known limits: OpenAPI response key 'default' is for any status code that is not listed, so it is not checked for body requirements.
 * Operations that document none of 200, 204 and 202 are not checked for body requirements.
 * 2XX range key is treated as an undocumented success code, so it is not checked for body requirements.
 * 202 on a path with no literal segment, such as {@code /{id}}, is skipped because it is not possible to determine whether the path is a controller.
 * <p>Known false positives: 200 may be documented without a schema although the API does return a body in practice.
 * <p>Known false negatives: 200 may be documented with a schema although the API does not return a body in practice.
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-15.3.5">RFC 9110 section 15.3.5</a>
 */
public class R24SuccessCodesFitBody implements Rule {
    private static final String RULE_ID = "R2.4";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D2, "Success responses 200, 202, 204 fit the body requirements",
            "Massé 2011; RFC 9110 section 15.3.5",
            "Each success response with 200, 202, 204 status code is compliant if it fits the response body requirements.",
            "Document success response 200 with body, 204 without content, and 202 on a path that is a controller."
    );

    private static final String[] SUCCESS_CODES = {"200", "202", "204"};

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            // check 200, 202, 204 documented responses
            for (String code : SUCCESS_CODES) {
                if (!op.hasResponse(code)) {
                    continue;
                }

                switch (code) {
                    case "200" -> {
                        // 200 must have a body
                        boolean hasBody = op.hasResponseBody(code);
                        if (hasBody) {
                            counter.pass();
                        } else {
                            counter.fail(new Violation(RULE_ID, op.location(), "200 response must have a body"));
                        }
                    }
                    case "204" -> {
                        // 204 must not have a body
                        boolean hasBody = op.hasResponseBody(code);
                        if (!hasBody) {
                            counter.pass();
                        } else {
                            counter.fail(new Violation(RULE_ID, op.location(), "204 response must not have a body"));
                        }
                    }
                    case "202" -> {
                        // 202 must be on a controller path
                        String lastSegment = PathSegments.lastLiteralSegment(op.path());
                        if (lastSegment == null) {
                            continue;
                        }
                        if (ActionVerbs.isAction(lastSegment)) {
                            counter.pass();
                        } else {
                            counter.fail(new Violation(RULE_ID, op.location(), "202 response must be on a controller path"));
                        }
                    }
                }
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
