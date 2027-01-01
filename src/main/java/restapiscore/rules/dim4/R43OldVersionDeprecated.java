package restapiscore.rules.dim4;

import org.apache.commons.lang3.StringUtils;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.PathSegments;

import java.util.HashMap;
import java.util.Map;

/**
 * Rule R4.3: Old operations are deprecated when a newer version exists.
 * Declare the obsolete API parts to be still available but no longer recommended to be used so that clients have just
 * enough time to upgrade to a newer or alternative version before the API parts they depend on disappear (MAP: Aggressive Obsolescence).
 *
 * <p>Element: each operation of an older version that has the same operation in a newer version.
 * Compliant if an operation of an older version is marked as deprecated when the same operation (method and path) exists
 * in a newer version.
 *
 * <p>Technique: A version is recognized only as a prefix in the URI, e.g., /v1/orders and /v2/orders.
 * The same operation means the same method and the same path after the version prefix.
 * Path parameter names are compared as written. An operation is checked only if a newer version of it exists.
 * An operation is compliant if its {@code deprecated} field is true.
 * The newest version of an operation and operations without a counterpart are not checked.
 * The rule is NA if no operation has a newer version.
 *
 * <p>Known limits: Operations without a version as a URI prefix are not checked. A version in a query parameter or
 * in the payload is not found.
 *
 * <p>Known false positives: {@code /v1} and {@code /v2} are not API versions (e.g., two different resources),
 * so the operation under {@code /v1} is reported as a violation.
 * An operation under {@code /v1} is announced as deprecated somewhere other than the {@code deprecated} field
 * (e.g., the description), so it is reported as a violation.
 *
 * @see <a href="https://microservice-api-patterns.org/patterns/evolution/AggressiveObsolescence">Microservice API Patterns Section Aggressive Obsolescence</a>
 */
public class R43OldVersionDeprecated implements Rule {
    private static final String RULE_ID = "R4.3";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D4, "Old versions are deprecated",
            "Microservice API Patterns: Aggressive Obsolescence",
            "Each operation of an older version of a resource that also exists in a newer version is compliant if "
                    + "it is marked deprecated.",
            "Set field 'deprecated: true' on operations of superseded versions.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        Map<String, Integer> operationHighestVersionMap = toOperationHighestVersionMap(model);

        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            int versionNumber = VersionLocator.pathVersionNumber(op);
            if (versionNumber == -1) {
                continue;
            }

            // newest or only version, not checked
            String opPath = toOpPathKey(op);
            if (versionNumber == operationHighestVersionMap.get(opPath)) {
                continue;
            }

            if (Boolean.TRUE.equals(op.operation().getDeprecated())) {
                counter.pass();
            } else {
                counter.fail(new Violation(
                        RULE_ID, op.location(),
                        "operation exists in a newer version but is not marked as deprecated")
                );
            }
        }

        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private Map<String, Integer> toOperationHighestVersionMap(ApiModel model) {
        Map<String, Integer> operationVersionMap = new HashMap<>();
        for (OperationRef op : model.operations()) {
            int versionNumber = VersionLocator.pathVersionNumber(op);
            if (versionNumber == -1) {
                continue;
            }

            String opPath = toOpPathKey(op);
            int opVersion = operationVersionMap.getOrDefault(opPath, -1);

            if (versionNumber > opVersion) {
                operationVersionMap.put(opPath, versionNumber);
            }
        }
        return operationVersionMap;
    }

    private String toOpPathKey(OperationRef op) {
        // e.g., /v1/users
        String firstSegment = PathSegments.firstSegment(op.path());  // "v1"
        String pathWithoutVersion = StringUtils.substringAfter(op.path(), "/"+firstSegment); // /users
        return op.method().name() + " " + pathWithoutVersion;
    }

}
