package restapiscore.rules.dim6;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;

/**
 * Rule R6.3: all server URLs use HTTPS.
 * Bearer tokens must only be sent over TLS by the clients (RFC 6750, section 1 and 5.3).
 * A server URL that starts with {@code http://} sends the requests, and the tokens in them,
 * without encryption.
 *
 * <p>Element: one entry of the {@code servers} list. A server is compliant if its URL starts
 * with {@code https://}. The scheme is compared without regard to case.
 *
 * <p>Technique: A server with a relative URL (it starts with {@code /}) or with a server variable
 * in the URL (for example {@code {scheme}://api.example.com}) is skipped, because
 * the scheme is not known from the document. A server without a URL is also skipped. Every other
 * server that does not start with {@code https://} gives one violation with the location
 * {@code /servers/<index>}. The score is NA if the API declares no server or if every server is skipped.
 *
 * <p>Known limits: Only the servers of the root {@code servers} list are checked. Servers on a path item
 * or an operation are not checked. The values of a server variable are not resolved.
 *
 * <p>Known false positives: A server such as {@code http://localhost:8080} for local development is
 * a violation, because the rule has no exception for local servers.
 *
 * <p>Known false negatives: A URL that starts with {@code https://} is compliant, although the real
 * server may still accept requests over HTTP.
 *
 * @see <a href="https://www.rfc-editor.org/info/rfc6750">RFC 6750</a>
 */
public class R63ServersUseHttps implements Rule {
    private static final String RULE_ID = "R6.3";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D6, "All server URLs use HTTPS",
            "RFC 6750",
            "Each absolute server URL is compliant if it uses the https scheme.",
            "Provide the API over HTTPS only and list only https:// server URLs.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (int i = 0; i < model.servers().size(); i++) {
            String url = model.servers().get(i).getUrl();
            if (url == null || url.isBlank()) {
                continue;
            }
            // relative url or url with variable
            if (url.startsWith("/") || url.contains("{")) {
                continue;
            }

            if (url.toLowerCase().startsWith("https://")) {
                counter.pass();
            } else {
                counter.fail(new Violation(
                        RULE_ID, new Location("/servers/" + i),
                        "server URL " + url + " does not use HTTPS")
                );
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
