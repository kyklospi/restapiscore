package restapiscore.rules.dim2;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.PathSegments;

import java.util.List;


/**
 * Rule R2.5: Client errors are documented.
 * 400 (Bad Request) indicates a client error (e.g., malformed request syntax, invalid request message framing) (RFC 9110, section 15.5.1).
 * 404 ("Not Found") must be used when a client's URI cannot be mapped to a resource (Massé 2011, page 31).
 *
 * <p>Element: each operation. If the operation has query parameters or a request body, it is compliant if 400 or
 * {@code default} is documented. If the operation has a path parameter, it is compliant if 404 or {@code default} is documented.
 * An operation that needs both 400 and 404 is compliant when both are documented.
 *
 * <p>Technique: A violation is an operation that has query parameters or a request body but does not document 400 or {@code default},
 * or an operation that has a path parameter but does not document 404 or {@code default}.
 * An operation with only a 4XX range key is a violation, since the range key does not count as documenting 400 or 404.
 * An operation that has only a path parameter (e.g., {@code /users/{id}}, {@code in: path}) is checked for 404 but not for 400.
 *
 * <p>Known limits: An operation without query parameters, request body, or path parameters is not checked.
 * An operation with header or cookie parameters but no query or path parameters is not checked.
 * A path with an undeclared brace, namely {@code /users/{id}} without {@code in: path} is not checked.
 *
 * <p>Known false negatives: OpenAPI response key {@code default} is for any status code that is not listed, so it counts for both 400 and 404.
 * 400 or 404 may be documented although the API does not return it in practice.
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-15.5.1">RFC 9110 section 15.5.1</a>
 */
public class R25ClientErrorsFitReqParams implements Rule {
    private static final String RULE_ID = "R2.5";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D2, "Client errors are documented",
            "Massé 2011; RFC 9110 section 15.5.1",
            "Each operation is compliant if it documents 400 (or default) when it takes query parameters or a request body" +
                    " and 404 (or default) when its path has a parameter.",
            "Document 400 for operations with query parameters or request body and 404 for operations with a path parameter."
    );

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            if (!hasQueryOrBody(op) && !hasPathParameter(op)) {
                // operation has neither query parameters nor request body nor path parameters, so skip it
                continue;
            }
            if (missing400orDefault(op) && missing404orDefault(op)) {
                counter.fail(new Violation(RULE_ID, op.location(), "operation takes query parameters or request body and path has a parameter but operation documents neither 400 nor default and neither 404 nor default"));
            } else if (missing400orDefault(op)) {
                counter.fail(new Violation(RULE_ID, op.location(), "operation takes query parameters or request body but documents neither 400 nor default"));
            } else if (missing404orDefault(op)) {
                counter.fail(new Violation(RULE_ID, op.location(), "path has a parameter but operation documents neither 404 nor default"));
            } else {
                counter.pass();
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private boolean missing400orDefault(OperationRef op) {
        return hasQueryOrBody(op) && !documents400orDefault(op);
    }

    private boolean missing404orDefault(OperationRef op) {
        return hasPathParameter(op) && !documents404orDefault(op);
    }

    private boolean hasQueryOrBody(OperationRef op) {
        return !op.operationQueryParameters().isEmpty() || !op.pathItemQueryParameters().isEmpty() || op.operation().getRequestBody() != null;
    }

    private boolean documents400orDefault(OperationRef op) {
        return op.hasResponse("400") || op.hasResponse("default");
    }

    private boolean hasPathParameter(OperationRef op) {
        List<String> pathSegments = PathSegments.split(op.path());
        for (String segment : pathSegments) {
            if (PathSegments.isParameter(segment) && (!op.pathItemPathParameters().isEmpty() || !op.operationPathParameters().isEmpty())) {
                return true;
            }
        }
        return false;
    }

    private boolean documents404orDefault(OperationRef op) {
        return op.hasResponse("404") || op.hasResponse("default");
    }
}
