package restapiscore.rules.dim4;

import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.servers.Server;
import org.apache.commons.lang3.StringUtils;
import restapiscore.config.Config;
import restapiscore.rules.*;
import restapiscore.spec.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule R4.1: Version is visible. Binary rule.
 * In REST APIs the version of different features can be indicated as follows: the version of specific representation formats
 * supported by the client in the content type negotiation headers of HTTP, the version of specific operations is found
 * as part of the resource identifiers, the version of the whole API can also be specified in the host domain name (MAP: Version Identifier).
 *
 * <p>Element: the whole API.
 *
 * <p>Technique: The rule gives the score directly. The pattern {@code v[0-9]+} is a major version and matches a whole
 * segment, label or token, so {@code /v2abc} is not a version.
 * Score 2 if {@code info.version} is not null and not blank, and a version appears in at least one of these places:
 * <ul>
 *   <li>a major version {@code v[0-9]+} in a host label of a server URL, in the first segment of a server URL path,
 *   or in the first segment of any path as prefix,</li>
 *   <li>a server variable named {@code version} (e.g., {@code https://api.example.com/{version}}), whatever its value,</li>
 *   <li>a header parameter of an operation or a path item whose name contains "version" (case-insensitive), whatever its value,</li>
 *   <li>a vendor media type of a request body or a response of any operation with a major version token
 *   (e.g., {@code application/vnd.company.v2+json}),</li>
 *   <li>or a media type with a {@code version} parameter that has a numeric value
 *   (e.g., {@code application/vnd.company+json;version=2}).</li>
 * </ul>
 * Score 1 if only {@code info.version} is set, otherwise 0. An empty specification gives 0.
 *
 * <p>Result: The rule has one element, so checked is 1. Compliant is 1 only for score 2.
 * For score 1 there is one violation, namely that the version is not visible in a server URL, a path, a header parameter
 * or a media type. For score 0 there is one violation, namely that {@code info.version} is missing or blank.
 * The rule is never NA.
 *
 * <p>Known limits: A version in a query parameter or in a title or description is not found.
 * A {@code $ref} parameter without a target is skipped. A version in the URI without {@code info.version} gives 0.
 * A version only in {@code info.version} gets score 1, although it is not visible in requests.
 * A header parameter and a server variable count by their names only, whatever the value.
 * The pattern and the header word are constants now and move to the Config later. A request body {@code $ref} is not followed.
 *
 * <p>Known false positives: Any version notation that is not in the listed patterns.
 * A version in a query parameter such as {@code ?version=2}.
 * An API with a version field only in the payload.
 * A version such as {@code /v1.2} or {@code v1.2.3} is not recognized, because only the major version is accepted.
 *
 * <p>Known false negatives: A {@code /v2} that is not the API version.
 * A header whose name contains "version" but is not the API version.
 *
 * @see <a href="https://microservice-api-patterns.org/patterns/evolution/VersionIdentifier">Microservice API Patterns Section Version Identifier</a>
 */
public class R41VersionVisible implements Rule {
    private static final String RULE_ID = "R4.1";
    private static final RuleCard CARD = new RuleCard(
            RULE_ID, Dimension.D4, "Version is visible",
            "Microservice API Patterns: Version Identifier",
            "The API is fully compliant if info.version is set and the version is visible in the URI or " +
                    "in the host domain or as a server variable, a version header or a vendor media type. " +
                    "It is partially compliant if only info.version is set, otherwise it scores 0.",
            "Set info.version and expose the version in the URI (/v1), a header or the media type.");

    private static final String VERSION_PATTERN = "v[0-9]+";

    @Override
    public RuleCard card() {
        return CARD;
    }

    @Override
    public RuleResult evaluate(ApiModel model, Config config) {
        if (model.hasInfoVersion() && isVersionVisible(model)) {
            return new RuleResult(RULE_ID, Score.TWO, 1, 1, List.of(), Dimension.D4, "");
        }

        if (model.hasInfoVersion()) {
            Violation violation = new Violation(
                    RULE_ID,
                    new Location(""),
                    "version is not visible in a server URL, a path, a header parameter or a media type"
            );
            return new RuleResult(RULE_ID, Score.ONE, 1, 0, List.of(violation), Dimension.D4, "Only info.version is set.");
        }

        Violation violation = new Violation(
                RULE_ID,
                new Location("/info/version"),
                "info.version is missing or blank"
        );
        return new RuleResult(RULE_ID, Score.ZERO, 1, 0, List.of(violation), Dimension.D4, "");
    }

    private boolean isVersionVisible(ApiModel model) {
        return hasServerVersion(model) || hasPathVersion(model) || hasHeaderVersion(model) || hasMediaTypeVersion(model);
    }

    private boolean hasServerVersion(ApiModel model) {
        for (Server server : model.servers()) {
            if (server.getVariables() != null && server.getVariables().containsKey("version")) {
                return true;
            }
            if (urlContainsVersion(server.getUrl())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasPathVersion(ApiModel model) {
        for (String path : model.paths()) {
            if (firstSegmentIsVersion(path)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasHeaderVersion(ApiModel model) {
        for (OperationRef op : model.operations()) {
            List<Parameter> parameters = new ArrayList<>();
            parameters.addAll(op.operationParameters());
            parameters.addAll(op.pathItemParameters());

            for (Parameter param : parameters) {
                Parameter refParam = model.resolveParameter(param);
                if (refParam == null) {
                    continue;
                }
                String paramName = refParam.getName();
                if ("header".equals(refParam.getIn()) && paramName != null && paramName.toLowerCase().contains("version")) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasMediaTypeVersion(ApiModel model) {
        for (OperationRef op : model.operations()) {
            RequestBody requestBody = op.operation().getRequestBody();
            if (requestBody != null && requestBody.getContent() != null) {
                for (String key : requestBody.getContent().keySet()) {
                    if (mediaTypeContainsVersion(key)) {
                        return true;
                    }
                }
            }

            ApiResponses responses = op.operation().getResponses();
            if (responses == null) {
                continue;
            }
            for (ApiResponse response : responses.values()) {
                ApiResponse rsp = model.resolve(response);
                if (rsp != null && rsp.getContent() != null) {
                    for (String key : rsp.getContent().keySet()) {
                        if (mediaTypeContainsVersion(key)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean urlContainsVersion(String url) {
        if (url == null) {
            return false;
        }
        String urlWithoutProtocol = StringUtils.substringAfter(url, "://");
        if (urlWithoutProtocol.isEmpty()) {
            urlWithoutProtocol = url;
        }
        String host = StringUtils.substringBefore(urlWithoutProtocol, "/");
        String path = StringUtils.substringAfter(urlWithoutProtocol, "/");
        String hostWithoutPort =  StringUtils.substringBefore(host, ":");

        for  (String label : hostWithoutPort.split("\\.")) {
            if (label.matches(VERSION_PATTERN)) {
                return true;
            }
        }
        return firstSegmentIsVersion(path);
    }

    private boolean firstSegmentIsVersion(String path) {
        String firstPathSegment = PathSegments.firstSegment(path);
        return firstPathSegment != null && firstPathSegment.matches(VERSION_PATTERN);
    }

    private boolean mediaTypeContainsVersion(String mediaTypeKey) {
        // media type key example: application/vnd.company.v2+json; charset=utf-8, or application/vnd.company+json;version=2
        String[] parts = mediaTypeKey.split(";");
        String name = parts[0].trim().toLowerCase();
        // name example is application/vnd.company.v2+json or application/vnd.company+json
        for (String token : name.split("[./+]")) {
            if (token.matches(VERSION_PATTERN)) {
                return true;
            }
        }
        // typeParam example is charset=utf-8 or version=2
        final String typeParamVersionPattern = "[0-9]+";
        for (int i = 1; i < parts.length; i++) {
            String typeParam = parts[i].trim().toLowerCase();
            String typeParamValue = StringUtils.substringAfter(typeParam, "=");
            if (typeParam.startsWith("version=") && typeParamValue.matches(typeParamVersionPattern)) {
                return true;
            }
        }
        return false;
    }
}
