package restapiscore.rules.dim4;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rule R4.2: One versioning approach is used for all paths.
 * The version identifier can be placed in the endpoint address, in a protocol header or in the message payload.
 * The pattern presents these placements as alternatives (MAP: Version Identifier). The thesis requires that
 * an API uses one of them for all its operations, because combining several mechanisms in one API makes the
 * clients uncertain.
 *
 * <p>Element: each operation that shows a version.
 *
 * <p>Technique: An operation shows a version in one or more of these approaches:
 * <ul>
 *   <li>URI: a major version {@code v[0-9]+} in a host label or in the first path segment of a server URL,
 *   a server variable named {@code version}, or a major version in the first segment of the path of the operation,</li>
 *   <li>HEADER: a header parameter of the operation or of its path item whose name contains "version"
 *   (case-insensitive),</li>
 *   <li>MEDIA TYPE: a vendor media type of the request body or of a response with a major version token
 *   (e.g., {@code application/vnd.company.v2+json}) or a numeric {@code version} parameter
 *   (e.g., {@code application/vnd.company+json;version=2}).</li>
 * </ul>
 * The main approach is the one used by most of these operations. Compliant if an operation uses only the main approach.
 * If two approaches are used equally often, the first in the order URI, HEADER, MEDIA TYPE is the main approach.
 * The share of compliant operations gives the score with the thresholds of the Config.
 *
 * <p>Result: Checked is the number of operations that show a version. A violation is reported for each
 * operation that uses another approach or more than one approach, at the pointer of the operation.
 * The rule is NA if no operation shows a version.
 *
 * <p>Known limits: Operations without a version are not checked, so an API with a version in only some of its
 * paths is not reported. A version in a query parameter or in the payload is not found.
 * A server URL with a version counts as the URI approach for every operation.
 * Different version values (e.g., {@code /v1} and {@code /v2}) are the same approach.
 * A request body {@code $ref} is not followed.
 *
 * <p>Known false positives: A header whose name contains "version" but is not the API version, or a first segment
 * such as {@code /v2} that is not a version, can make an API with one approach look mixed.
 *
 * <p>Known false negatives: A version that is only in the payload or in a query parameter is not found, so a mix
 * with this approach is not reported.
 *
 * @see <a href="https://microservice-api-patterns.org/patterns/evolution/VersionIdentifier">Microservice API Patterns Section Version Identifier</a>
 */
public class R42UniformVersionApproach implements Rule {
    private static final String RULE_ID = "R4.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D4, "Uniform versioning approach",
            "Microservice API Patterns: Version Identifier",
            "Each operation with a detectable version is compliant if it uses the same "
                    + "approach (URI prefix, version header or vendor media type).",
            "Version the whole API in one way instead of mixing URI prefixes, headers and media types.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        Map<OperationRef, List<Versioning>> operationsApproaches = new LinkedHashMap<>();
        Map<Versioning, Integer> approachCounts = new LinkedHashMap<>();
        boolean versionInServer = VersionLocator.hasServerVersion(model);

        for (OperationRef op : model.operations()) {
            List<Versioning> approaches = new ArrayList<>();

            if (versionInServer || VersionLocator.hasPathVersion(op)) {
                approaches.add(Versioning.URI);
            }
            if (VersionLocator.hasHeaderVersion(op, model)) {
                approaches.add(Versioning.HEADER);
            }
            if (VersionLocator.hasMediaTypeVersion(op, model)) {
                approaches.add(Versioning.MEDIA_TYPE);
            }

            if (!approaches.isEmpty()) {
                operationsApproaches.put(op, approaches);
                for (Versioning approach : approaches) {
                    int approachCount = approachCounts.getOrDefault(approach, 0);
                    approachCounts.put(approach, approachCount + 1);
                }
            }
        }

        if (operationsApproaches.isEmpty()) {
            return new RuleResult(RULE_ID, Score.NA, 0, 0, List.of(), Dimension.D4, "No versioning approach found");
        }

        Versioning mainVersioningApproach = mainVersioning(approachCounts);
        ElementCounter counter = new ElementCounter();

        for (Map.Entry<OperationRef, List<Versioning>> operationApproachesEntry : operationsApproaches.entrySet()) {
            List<Versioning> operationApproaches = operationApproachesEntry.getValue();
            if (operationApproaches.size() == 1 && operationApproaches.getFirst().equals(mainVersioningApproach)) {
                counter.pass();
            } else {
                OperationRef op = operationApproachesEntry.getKey();
                List<String> approachTitles = toVersioningTitles(operationApproaches);
                String message = "operation uses " + String.join(", ", approachTitles) + ". Main approach is " + mainVersioningApproach.title();
                counter.fail(new Violation(RULE_ID, op.location(), message));
            }
        }

        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private Versioning mainVersioning(Map<Versioning, Integer> versioningCounts) {
        List<Versioning> versioningOrders = List.of(Versioning.URI, Versioning.HEADER, Versioning.MEDIA_TYPE);
        Versioning mainVersioning = null;
        int maxCount = -1;

        for (Versioning versioning : versioningOrders) {
            int versioningCount = versioningCounts.getOrDefault(versioning, 0);
            if (versioningCount > maxCount) {
                mainVersioning = versioning;
                maxCount = versioningCount;
            }
        }

        return mainVersioning;
    }

    private static List<String> toVersioningTitles(List<Versioning> versioningList) {
        if (versioningList == null || versioningList.isEmpty()) {
            return List.of("");
        }

        List<String> versioningTitles = new ArrayList<>();
        for (Versioning versioning : versioningList) {
            versioningTitles.add(versioning.title());
        }
        return versioningTitles;
    }

    enum Versioning {
        URI("URI versioning"),
        HEADER("Header versioning"),
        MEDIA_TYPE("Media type versioning");

        private final String title;

        Versioning(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }
    }
}
