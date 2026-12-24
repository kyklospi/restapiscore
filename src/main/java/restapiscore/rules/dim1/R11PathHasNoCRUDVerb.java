package restapiscore.rules.dim1;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.*;

import java.util.List;

/**
 * Rule R1.1: Path has no CRUD verb.
 * CRUD function names should not be used in URIs (Massé 2011, page 18).
 * A verb or verb phrase should be used for controller names. Action verbs are allowed only as the last segment to identify a controller resource (Massé 2011, page 16-17).
 *
 * <p>Element: each path. Compliant if no literal segment starts with a CRUD verb from the verb list.
 * No action verb is used before the last segment.
 *
 * <p>Technique: a segment "starts with a CRUD verb" when its first word (split at hyphens, underscores and camelCase
 * humps) equals a verb, so {@code getUsers} and {@code get-users} are violations while {@code settings} and
 * {@code addresses} are not. {@code /search/repositories} is a violation, because an action verb is not the last segment,
 * and {@code /users/search} is not a violation.
 *
 * <p>Known limits: a controller whose verb is not in {@code ActionVerbs}, such as {@code /orders/export}, is not recognized as a controller.
 *
 * <p>Known false positives: nouns that are also verbs ({@code /post} as in blog post, {@code /load} as in power load).
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 */
public class R11PathHasNoCRUDVerb implements Rule {
    private static final String RULE_ID = "R1.1";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D1, "Path has no CRUD verb",
            "Massé 2011; RESTRuler",
            "Each path is compliant if no literal segment starts with a CRUD verb and no action verb comes before the last segment.",
            "Name resources with nouns and express the action through the HTTP method.");

    /**
     * List of verbs that are not allowed as the first word of a literal segment (Massé 2011, page 18).
     * This list is not exhaustive, but covers the most common verbs used in REST APIs.
     * do and make are included because they are too vague as a controller resource, and should be replaced with a more specific verb.
     * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
     */
    private static final List<String> CRUD_VERBS = List.of("get", "retrieve", "fetch", "load", "find",
            "post", "create", "save", "make", "put", "update", "add", "delete", "remove", "patch", "do");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (String path : model.paths()) {
            String verbSegment = findVerbSegment(path);
            if (verbSegment == null) {
                counter.pass();
            } else {
                Location location = new Location(JsonPointers.path(path));
                String message = "Path '" + verbSegment + "' starts with a CRUD verb";
                counter.fail(new Violation(RULE_ID, location, message));
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    /**
     * Finds the first literal segment of the path that starts with a verb.
     * @param path the path to check
     * @return the first literal segment that starts with a verb, or null if none found.
     */
    private String findVerbSegment(String path) {
        List<String> segments = PathSegments.split(path);
        for (int i = 0; i < segments.size(); i++) {
            String segment = segments.get(i);
            if (PathSegments.isParameter(segment)) {
                continue;
            }
            String word = PathSegments.firstWord(segment);
            boolean isLast = (i == segments.size() - 1);
            if (CRUD_VERBS.contains(word)) {
                return segment;
            }
            if (ActionVerbs.isAction(segment) && !isLast) {
                return segment;
            }
        }
        return null;
    }
}
