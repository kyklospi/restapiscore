package restapiscore.rules.dim2;

import io.swagger.v3.oas.models.PathItem;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.*;

import java.util.List;

/**
 * R2.2 GET is not used for change actions.
 * GET must not be used to tunnel other methods (Massé 2011, page 24), and it is a safe method that must not change state (RFC 9110, section 9.2.1).
 * R1.1 reports CRUD verbs in a path for every method, so GET /deleteUser fails both rules on purpose.
 *
 * <p>Element: each GET operation. Compliant if no literal segment nor the operationId starts with a change verb from the verb list.
 *
 * <p>Technique: a segment "starts with a change verb" when its first word (split at hyphens, underscores and camelCase
 * humps) equals a verb, so {@code GET /deleteUser}, {@code GET /users/{id}/delete} are violations while {@code settings} is not.
 *
 * <p>Known false positives: nouns that are also verbs ({@code /put} as in golf).
 *
 * <p>Known false negatives: {@code GET /users/{id}/do-delete} is not treated as a violation, since only first word is checked.
 * This is intended since checking the last word as well would flag {@code GET /users/{id}/last-update}, which is a noun and not a change.
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://www.rfc-editor.org/info/rfc9110/#section-9.2.1">RFC 9110 section 9.2.1</a>
 */
public class R22GetNotForChange implements Rule {
    private static final String RULE_ID = "R2.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D2, "GET is not used for change actions",
            "Massé 2011; RESTRuler; RFC 9110",
            "Each GET operation is compliant if no literal segment nor its operationId starts with a change verb.",
            "Use POST, PUT, PATCH or DELETE for operations that change state.");

    /**
     * Change verbs are not allowed as the first word of a literal segment or operation id (Massé 2011, page 24; RFC 9110, section 9.2.1).
     * Nouns that are also verbs, such as {@code /set} as in sport match or {@code /post} as in blog post, are not in the list.
     * Verbs make and do are not in the list because they are too vague as a change verb.
     */
    private static final List<String> CHANGE_VERBS = List.of(
            "create", "update", "delete", "add", "remove", "save", "insert", "put", "patch");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations(PathItem.HttpMethod.GET)) {
            String operationId = op.operation().getOperationId();
            String opVerbSegment = operationId == null ? null : findVerbSegment(operationId);
            String verbSegment = findVerbSegment(op.path());

            if (opVerbSegment != null) {
                String message = "GET operation with id '" + operationId + "' starts with a change verb";
                counter.fail(new Violation(RULE_ID, op.location(), message));
            } else if (verbSegment != null) {
                String message = "GET operation path '" + verbSegment + "' starts with a change verb";
                counter.fail(new Violation(RULE_ID, op.location(), message));
            } else {
                counter.pass();
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), null);
    }

    /**
     * Finds the first literal segment of the path that starts with a verb.
     * @param name the name to check. It can be an operation id or a path
     * @return the first literal segment that starts with a change verb, or null if none found
     */
    private String findVerbSegment(String name) {
        List<String> segments = PathSegments.split(name);
        for (String segment : segments) {
            if (PathSegments.isParameter(segment)) {
                continue;
            }
            String firstWord = PathSegments.firstWord(segment);
            if (CHANGE_VERBS.contains(firstWord)) {
                return segment;
            }
        }
        return null;
    }
}
