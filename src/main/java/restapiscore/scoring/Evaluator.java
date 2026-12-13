package restapiscore.scoring;

import restapiscore.config.Config;
import restapiscore.rules.RuleRegistry;
import restapiscore.rules.RuleResult;
import restapiscore.spec.ApiModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates all rules against an API model.
 */
public class Evaluator {

    /**
     * Evaluates all rules against an API model.
     *
     * @param model  the API model to evaluate
     * @param config the configuration to use for evaluation
     * @return a list of all rule results in rule catalogue order
     */
    public static List<RuleResult> evaluate(ApiModel model, Config config) {
        List<RuleResult> results = new ArrayList<>();
        for (var rule : RuleRegistry.all()) {
            RuleResult result = rule.evaluate(model, config);
            results.add(result);
        }
        return results;
    }
}
