package restapiscore.rules.dim6;

import io.swagger.v3.oas.models.parameters.Parameter;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule R6.1: no access token in the query string.
 * The query parameter {@code access_token} is one way to send a token. Tokens in the URL can
 * end up in server logs, browser history and referrer headers. Therefore, it should not be used
 * when the Authorization header can be used (RFC 6750, Section 2.3).
 * An API is vulnerable if it sends sensitive authentication details, such as auth tokens and passwords in the URL (OWASP API2:2023 Broken Authentication).
 *
 * <p>Element: one operation. An operation is compliant if neither its own parameters
 * nor the parameters of its path item contain a parameter with {@code in: query} and the
 * name {@code access_token}.
 *
 * <p>Technique: Parameters given as a reference to {@code components/parameters} are resolved first.
 * A parameter on the path item counts for every operation of that path. The score is NA
 * if the API has no operation. Every operation with the parameter gives one violation
 * with the location of the operation.
 *
 * <p>Known limits: A parameter with the name {@code access_token} in a header, a cookie or the request body is not a violation.
 * A parameter without a {@code in} or {@code name} field is skipped.
 *
 * <p>Known false positives: A parameter named {@code access_token} that does not carry a token is reported,
 * although it is harmless. The case is rare.
 *
 * <p>Known false negatives: A token that is sent with another parameter name (e.g., {@code token} or {@code key})
 * is not found. A security scheme of type {@code apiKey} with {@code in: query} is not checked,
 * although a key in the URL can also be logged.
 *
 * @see <a href="https://www.rfc-editor.org/info/rfc6750/#section-2.3">RFC 6750, Section 2.3</a>
 * @see <a href="https://api-security.owasp.org/editions/2023/en/0xa2-broken-authentication">OWASP API2:2023 Broken Authentication</a>
 */
public class R61NoAccessTokenInQuery implements Rule {
    private static final String RULE_ID = "R6.1";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D6, "No access token in the query string",
            "RFC 6750; OWASP API2",
            "Each operation is compliant if no query parameter is named access_token.",
            "Send credentials in the Authorization header, never in the URL.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();

        for (OperationRef op : model.operations()) {
            List<Parameter> parameters = new ArrayList<>();
            parameters.addAll(op.pathItemParameters());
            parameters.addAll(op.operationParameters());

            if (containsTokenQuery(parameters, model)) {
                counter.fail(new Violation(RULE_ID, op.location(), "operation has 'access_token' query parameter"));
            } else {
                counter.pass();
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private static boolean containsTokenQuery(List<Parameter> parameters, ApiModel model) {
        for (Parameter param : parameters) {
            Parameter refParam = model.resolveParameter(param);
            if (refParam == null) {
                continue;
            }
            String paramName = refParam.getName();
            if ("query".equals(refParam.getIn()) && paramName != null && paramName.equals("access_token")) {
                return true;
            }
        }
        return false;
    }
}
