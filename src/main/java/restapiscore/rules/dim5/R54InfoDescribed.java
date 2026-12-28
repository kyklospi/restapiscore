package restapiscore.rules.dim5;

import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.spec.ApiModel;
import restapiscore.spec.Location;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule R5.4: {@code info} object has title, description, and contact or license. Binary rule.
 * The OpenAPI Specification defines the fields {@code title}, {@code description}, {@code contact}, and {@code license}
 * in the Info Object (OpenAPI Specification 3.0.3, Info Object).
 *
 * <p>Element: The whole API.
 *
 * <p>Technique: The whole API is checked on the info object for {@code title}, {@code description},
 * and {@code contact} or {@code license}. Contact or license counts as one part. Fully compliant if all 3 parts are set.
 * It is partially compliant if two of the three are present, otherwise it scores 0.
 * It is a binary rule like R4.1. It gives the score directly and is never NA.
 * A violation is reported if info has no title or info has no description or info has no contact or license.
 *
 * <p>Known limits: Only the presence of fields is checked, not whether the text is meaningful.
 * The {@code license} name is required by the OAS only if the license object exists. A url or identifier alone does not count.
 *
 * <p>Known false positives: An API that documents its contact somewhere else, for example on a website, counts as a violation.
 *
 * <p>Known false negatives: A meaningless text such as "API" counts as compliant.
 *
 * @see <a href="https://spec.openapis.org/oas/v3.0.3#info-object">OpenAPI Specification 3.0.3, Info Object</a>
 */
public class R54InfoDescribed implements Rule {
    private static final String RULE_ID = "R5.4";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D5, "info has title, description and contact or license",
            "OpenAPI Specification",
            "The API is fully compliant if info has a title, a description and a contact or license. " +
                    "It is partially compliant if two of the three are present, otherwise it scores 0.",
            "Fill in info.title, info.description and info.contact or info.license.");

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        List<Violation> violations = new ArrayList<>();

        if (!model.hasInfoTitle()) {
            violations.add(new Violation(RULE_ID, new Location("/info/title"), "info.title is missing or blank"));
        }
        if (!model.hasInfoDescription()) {
            violations.add(new Violation(RULE_ID, new Location("/info/description"), "info.description is missing or blank"));
        }
        if (!model.hasInfoContact() && !model.hasInfoLicense()) {
            violations.add(new Violation(RULE_ID, new Location("/info/contact"), "info.contact or info.license is missing or blank"));
        }

        if (violations.isEmpty()) {
            return new RuleResult(RULE_ID, Score.TWO, 1, 1, violations, Dimension.D5, "");
        }
        if (violations.size() == 1) {
            return new RuleResult(RULE_ID, Score.ONE, 1, 0, violations, Dimension.D5, "Info object is not fully described.");
        }
        return new RuleResult(RULE_ID, Score.ZERO, 1, 0, violations, Dimension.D5, "");
    }
}
