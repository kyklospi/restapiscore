package restapiscore.rules.dim6;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

/**
 * Rule R6.2: secured operations document the status codes 401 and 403.
 * 401 indicates missing or invalid credentials and 403 indicates that access is forbidden regardless of
 * the authorization state of the client (Massé 2011, page 31).
 * RFC 9110 defines 401 as a request without valid credentials and 403 as a refusal of a request that the
 * server understood (RFC 9110, section 15.5.2 and 15.5.4).
 * RESTRuler checks a similar rule for 401 (RESTRuler 2024, section 4).
 *
 * <p>Element: one secured operation. An operation is secured if its own {@code security} list is not empty.
 * If the operation has no {@code security} field, the global {@code security} list of the document counts.
 * An empty list {@code security: []} on an operation switches the global security off, so this operation
 * is public and is not checked. An operation is compliant if it documents 401 and 403.
 *
 * <p>Technique: The response key {@code default} counts for both codes, because it covers every status code
 * that is not listed. A range key such as {@code 4XX} does not count, as in rule R2.5. A violation names the
 * missing code, namely 401, 403, or both. The score is NA if the API has no secured operation.
 *
 * <p>Known limits: Only the presence of the response key is checked, and not the content of the response.
 * The security schemes behind the {@code security} requirements are not resolved or checked.
 *
 * <p>Known false positives: An optional security requirement, namely an empty requirement
 * object {@code {}} next to other requirements, allows calls without credentials. Only the test that the
 * list is not empty is used, so such an operation counts as secured, and it is reported if it does not
 * document 401 and 403, although the API may never send these codes.
 *
 * <p>Known false negatives: A secured operation that documents {@code default} is compliant,
 * although the default response may not describe an authentication error.
 *
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-15.5">RFC 9110 Section 15.5</a>
 * @see <a href="https://arxiv.org/pdf/2402.13710v1">RESTRuler 2024 Section 4</a>
 */
public class R62SecuredOperationWith401And403 implements Rule {
    private static final String RULE_ID = "R6.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D6, "Secured operations document 401 and 403",
            "Massé 2011; RESTRuler; RFC 9110",
            "Each secured operation is compliant if it documents 401 and 403 (or a default response).",
            "Document 401 Unauthorized and 403 Forbidden for every operation that requires authentication.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            if (!isSecured(op, model)) {
                continue;
            }
            if (documentsCodeOrDefault(op, "401") && documentsCodeOrDefault(op, "403")) {
                counter.pass();
            } else if (!documentsCodeOrDefault(op, "401") && !documentsCodeOrDefault(op, "403")) {
                counter.fail(new Violation(RULE_ID, op.location(), "secured operation does not document 401 and 403"));
            } else if (!documentsCodeOrDefault(op, "401")) {
                counter.fail(new Violation(RULE_ID, op.location(), "secured operation does not document 401"));
            } else if (!documentsCodeOrDefault(op, "403")) {
                counter.fail(new Violation(RULE_ID, op.location(), "secured operation does not document 403"));
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private boolean isSecured(OperationRef op, ApiModel model) {
        if (op.operation().getSecurity() != null) {
            return !op.operation().getSecurity().isEmpty();
        }
        return model.isSecured();
    }

    private boolean documentsCodeOrDefault(OperationRef op, String statusCode) {
        return op.hasResponse(statusCode) || op.hasResponse("default");
    }
}
