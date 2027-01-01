package restapiscore.rules.dim5;

import io.swagger.v3.oas.models.parameters.Parameter;
import org.apache.commons.lang3.StringUtils;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule R5.2: Parameters have a description.
 * The OpenAPI Specification defines the field {@code description} (a brief description of the parameter)
 * in the Parameter Object (OpenAPI Specification 3.0.3, Parameter Object).
 *
 * <p>Element: each parameter of an operation, namely the parameters of the operation itself and the parameters
 * of its path item. Compliant if its {@code description} is set and is not empty or blank.
 *
 * <p>Technique: A parameter given by {@code $ref} is resolved first, and a reference that cannot be resolved is
 * skipped. All kinds of parameters are checked, namely path, query, header and cookie parameters.
 * A parameter of a path item belongs to every operation of that path, so a missing description there is reported
 * once for each operation. A text that consists only of white space counts as not set.
 * A violation is reported at the operation, and the message names the parameter.
 * The rule is NA if no operation has a parameter.
 *
 * <p>Known limits: Only the presence of the text is checked, not its quality or its language.
 * Parameters in {@code components} that no operation uses are not checked.
 *
 * <p>Known false positives: A text in the {@code description} of the parameter schema or in the description
 * of the operation is not read, so a parameter that is documented only this way is reported as a violation.
 * A path item parameter overridden by an operation parameter of the same name and location is still checked.
 *
 * <p>Known false negatives: A meaningless text, e.g., "id" or "the parameter", counts as compliant.
 *
 * @see <a href="https://spec.openapis.org/oas/v3.0.3#parameter-object">OpenAPI Specification 3.0.3, Parameter Object</a>
 */
public class R52ParameterDescribed implements Rule {
    private static final String RULE_ID = "R5.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D5, "Parameter has a description",
            "OpenAPI Specification",
            "Each parameter (including path-level parameters) is compliant if it has a non-blank description.",
            "Describe every parameter: meaning, format and default value.");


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

            for (Parameter param : parameters) {
               Parameter refParam = model.resolveParameter(param);
               if (refParam == null) {
                   continue;
               }

               if (StringUtils.isNotBlank(refParam.getDescription())) {
                   counter.pass();
               } else {
                   counter.fail(new Violation(
                           RULE_ID, op.location(),
                           refParam.getIn() + " parameter " + refParam.getName() + " has no description")
                   );
               }
            }
        }

        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }
}
