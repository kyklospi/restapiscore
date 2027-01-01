package restapiscore.rules.dim9;

import io.swagger.v3.oas.models.PathItem;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.spec.ApiModel;
import restapiscore.spec.JsonPointers;
import restapiscore.spec.Location;
import restapiscore.spec.OperationRef;

import java.util.List;

/**
 * Rule R9.2: an entry point (root resource) exists. Binary rule.
 * A REST API should advertise few entry points, and a docroot should link to every other resource (Massé 2011, pages 54 and 55).
 * The rule does not check the links of the docroot. R9.1 checks links. It only checks that the entry point exists.
 *
 * <p>Element: The whole API.
 *
 * <p>Technique: The root path is the path {@code /}. The API is compliant if this path has a GET operation.
 * It scores 2 in this case and 0 otherwise. It is a binary rule like R4.1 and R5.4. It gives the score
 * directly and is never NA. An empty specification has no entry point and scores 0.
 * A violation is reported at {@code /paths/~1/get} if there is no GET operation on the root path.
 *
 * <p>Known limits: Only the method GET and only the path {@code /} count. Other methods on the
 * root path, such as HEAD or OPTIONS, are not checked. The content of the response and the links in it
 * are not checked.
 *
 * <p>Known false positives: An API whose entry point is another path, for example {@code /v1} or
 * {@code /api}, is reported without an entry point. The same is true if the server URL already contains
 * the base path and the root path of the document is therefore not used.
 *
 * <p>Known false negatives: A GET operation on {@code /} that is not a docroot, for example a health check,
 * counts as an entry point.
 *
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 */
public class R92EntryPointExists implements Rule {
    private static final String RULE_ID = "R9.2";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D9, "An entry point (root resource) exists",
            "Massé 2011",
            "The API is fully compliant (scores 2) if the root path has a GET operation, " +
                    "otherwise it scores 0.",
            "Provide a GET operation on the API root path that links to the main resources.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        List<OperationRef> getOperations = model.operations(PathItem.HttpMethod.GET);

        if (hasGetOperationOnRoot(getOperations)) {
            return new RuleResult(RULE_ID, Score.TWO, 1, 1, List.of(), Dimension.D9, null);
        }

        String pointer = JsonPointers.operation("/", "GET");
        Violation violation = new Violation(RULE_ID, new Location(pointer), "no GET operation on the root path '/'.");
        return new RuleResult(RULE_ID, Score.ZERO, 1, 0, List.of(violation), Dimension.D9, null);
    }

    private boolean hasGetOperationOnRoot(List<OperationRef> getOperations) {
        for (OperationRef op : getOperations) {
            if (op.path().equals("/")) {
                return true;
            }
        }
        return false;
    }
}
