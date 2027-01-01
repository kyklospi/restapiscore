package restapiscore.rules.dim9;

import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.scoring.RuleScorer;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.ResponseSchemas;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rule R9.1: responses define links.
 * A response at level 3 of the Richardson Maturity Model contains hypermedia controls, so that a client
 * can follow the next steps from the response (Fowler 2010, section "Level 3 - Hypermedia Controls").
 * The rulebook asks for links with the attributes {@code href} and {@code rel} in a structure named
 * {@code links} (Massé 2011, pages 49 to 54).
 * In order to obtain a uniform interface, multiple architectural constraints are needed to guide
 * the behavior of components. REST is defined by four interface constraints, and one of them is
 * hypermedia as the engine of application state (Fielding 2000).
 *
 * <p>Element: one operation that has at least one success response (status code 2xx) with a schema.
 * An operation is compliant if at least one of these responses defines links.
 *
 * <p>Technique: A response defines links if it has an OpenAPI {@code links} object that is not empty, or
 * if its schema has a property named {@code links} whose items have the properties {@code href} and
 * {@code rel}. A response given as a reference to {@code components/responses} and a schema given as a
 * reference to {@code components/schemas} are resolved first. If the {@code links} property is a reference,
 * it is resolved first, and if it is an array, the schema of its items is checked.
 * A success response without a schema, such as 204, is skipped, and an operation without any success response
 * with a schema is not checked. Every operation without links gives one violation with the location of the operation.
 * The score is NA if no operation was checked.
 *
 * <p>Known limits: Only the first level of the response schema is checked. {@code allOf}, {@code oneOf}
 * and links inside a wrapper object are not followed. The self link, the values of {@code rel} and the
 * target of {@code href} are not checked. The name of the link property can only be {@code links}.
 * A response without a schema is not checked, because there is nothing to look at.
 * The response {@code default} is not treated as a success response, so an operation that documents only
 * {@code default} is not checked.
 *
 * <p>Known false positives: An API that sends its links in another structure, for example {@code _links},
 * or only in the {@code Link} response header, is reported without links.
 *
 * <p>Known false negatives: An operation is compliant if one success response defines links, although
 * other success responses of the same operation do not. An OpenAPI {@code links} object counts without a
 * check of its content.
 *
 * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
 * @see <a href="https://martinfowler.com/articles/richardsonMaturityModel.html">Fowler 2010</a>
 * @see <a href="https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm#sec_5_1_5">Fielding 2000</a>
 */
public class R91ResponseWithLinks implements Rule {
    private static final String RULE_ID = "R9.1";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D9, "Responses define links",
            "Richardson Maturity Model; Massé 2011; Fielding 2000",
            "Each operation is compliant if at least one of its success responses defines " +
                    "'links' with 'href' and 'rel'.",
            "Add hypermedia links to the success responses (a 'links' structure with 'href' and 'rel') " +
                    "or use the OpenAPI links object.");

    private static final String[] LINK_NAMES = {"links"};

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        ElementCounter counter = new ElementCounter();
        for (OperationRef op : model.operations()) {
            Map<String, ApiResponse> successWithSchemaMap = successResponsesWithSchema(model, op.successResponses());
            if (successWithSchemaMap.isEmpty()) {
                continue;
            }

            if (hasLinks(model, successWithSchemaMap)) {
                counter.pass();
            } else {
                counter.fail(new Violation(RULE_ID,
                        op.location(), "operation does not define links in its success responses")
                );
            }
        }
        Score score = RuleScorer.score(counter.checked(), counter.compliant(), config.thresholds());
        return new RuleResult(RULE_ID, score, counter.checked(), counter.compliant(), counter.violations(), CARD.dimension(), null);
    }

    private Map<String, ApiResponse> successResponsesWithSchema(ApiModel model, Map<String, ApiResponse> successResponses) {
        Map<String, ApiResponse> successRspWithSchemaMap = new LinkedHashMap<>();
        for (Map.Entry<String, ApiResponse> successRspEntry : successResponses.entrySet()) {
            ApiResponse refRsp = model.resolve(successRspEntry.getValue());
            if (ResponseSchemas.hasSchema(refRsp)) {
                successRspWithSchemaMap.put(successRspEntry.getKey(), refRsp);
            }
        }
        return successRspWithSchemaMap;
    }

    private boolean hasLinks(ApiModel model, Map<String, ApiResponse> successWithSchemaMap) {
        for (Map.Entry<String, ApiResponse> successRspEntry : successWithSchemaMap.entrySet()) {
            if (responseHasLinks(model, successRspEntry.getValue())) {
                return true;
            }
        }
        return false;
    }

    private boolean responseHasLinks(ApiModel model, ApiResponse response) {
        // OpenAPI links object
        if (response.getLinks() != null && !response.getLinks().isEmpty()) {
            return true;
        }

        // 'links' structure with 'href' and 'rel' in media type schema and ref target
        for (MediaType mediaType : response.getContent().values()) {
            Schema schema = mediaType.getSchema();
            if (schema == null) {
                continue;
            }
            if (schema.get$ref() != null) {
                schema = model.resolveSchema(schema.get$ref());
            }
            if (schema == null || schema.getProperties() == null) {
                continue;
            }
            for (String name : LINK_NAMES) {
                Schema property = (Schema) schema.getProperties().get(name);
                if (property == null) {
                    continue;
                }
                if (propertyHasHrefAndRel(model, property)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean propertyHasHrefAndRel(ApiModel model, Schema property) {
        Schema currentSchema = property;

        // links is a reference to a list
        if (currentSchema.get$ref() != null) {
            currentSchema = model.resolveSchema(currentSchema.get$ref());
        }
        if (currentSchema == null) {
            return false;
        }
        // links is an array schema which does not have href and rel directly. its items have them.
        if (currentSchema instanceof ArraySchema) {
            currentSchema = ((ArraySchema) currentSchema).getItems();
        }
        // array items are usually a reference. find its target
        if (currentSchema == null) {
            return false;
        }
        if (currentSchema.get$ref() != null) {
            currentSchema = model.resolveSchema(currentSchema.get$ref());
        }
        if (currentSchema == null || currentSchema.getProperties() == null) {
            return false;
        }
        // link object
        return currentSchema.getProperties().containsKey("href") && currentSchema.getProperties().containsKey("rel");
    }
}
