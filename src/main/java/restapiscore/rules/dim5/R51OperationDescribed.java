package restapiscore.rules.dim5;

import org.apache.commons.lang3.StringUtils;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

/**
 * Rule R5.1: Operations have a summary or a description.
 * The OpenAPI Specification defines the fields {@code summary} (a short summary of what the operation does)
 * and {@code description} (a detailed explanation of the operation behavior) in the Operation Object (OpenAPI Specification 3.0.3, Operation Object).
 *
 * <p>Element: each operation. Compliant if its {@code summary} or its {@code description} is set
 * and is not empty or blank.
 *
 * <p>Technique: Only the fields of the operation itself are read. A text that consists only of white space
 * counts as not set. The rule is NA if the API has no operation.
 *
 * <p>Known limits: Only the presence of the text is checked, not its quality or its language.
 * Documentation outside of the operation, e.g., in {@code externalDocs} or in the description of a tag, is not checked.
 *
 * <p>Known false positives: A {@code summary} or {@code description} on the path item applies to all operations
 * of that path (OpenAPI Specification, Path Item Object), but it is not read, so an operation that is documented
 * only this way is reported as a violation.
 *
 * <p>Known false negatives: A meaningless text, e.g., "TODO" or a copy of the path, counts as compliant.
 *
 * @see <a href="https://spec.openapis.org/oas/v3.0.3#operation-object">OpenAPI Specification 3.0.3, Operation Object</a>
 */
public class R51OperationDescribed implements Rule {
    private static final String RULE_ID = "R5.1";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D5, "Operation has a summary or description",
            "OpenAPI Specification",
            "Each operation is compliant if it has a non-blank summary or description.",
            "Add a one-line summary and, where useful, a longer description to every operation.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            boolean isDescribed = StringUtils.isNotBlank(op.operation().getSummary()) ||
                    StringUtils.isNotBlank(op.operation().getDescription());

            if (isDescribed) {
                counter.pass();
            } else {
                counter.fail(new Violation(RULE_ID, op.location(), "operation has neither summary nor description"));
            }
        }

        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
