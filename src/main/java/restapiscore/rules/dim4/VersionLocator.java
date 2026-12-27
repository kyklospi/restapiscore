package restapiscore.rules.dim4;

import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.servers.Server;
import org.apache.commons.lang3.StringUtils;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;
import restapiscore.spec.PathSegments;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to find a version.
 * Finds the places where an API shows its version, namely a server URL, the path of an operation,
 * a header parameter and a media type. A version is a major version such as {@code v1}
 * (pattern {@code v[0-9]+}). Rule R4.1 asks whether a version is visible anywhere,
 * rule R4.2 asks which approach each operation uses, and rule R4.3 compares the version numbers in the path prefix.
 */
public class VersionLocator {
    private static final String VERSION_PATTERN = "v[0-9]+";
    private static final String MEDIA_TYPE_PARAM_VERSION_PATTERN = "[0-9]+";

    /**
     * Checks whether a version is visible anywhere in the document, namely in a server, in the first segment
     * of a path, in a header parameter or in a media type of any operation.
     *
     * @param model the API model document
     * @return true if at least one of these places shows a version
     */
    static boolean isVersionVisible(ApiModel model) {
        return hasServerVersion(model) || hasPathVersion(model) || hasHeaderVersion(model) || hasMediaTypeVersion(model);
    }

    /**
     * Checks whether a header parameter of an operation shows a version. The parameters of the operation and of
     * its path item are checked, and a parameter given by {@code $ref} is resolved. A header counts if its name
     * contains "version" (case-insensitive), whatever its value.
     *
     * @param op the operation to be checked
     * @param model the API model document to find the referenced parameters
     * @return true if a header parameter of the operation or of its path item has "version" in its name
     */
    static boolean hasHeaderVersion(OperationRef op, ApiModel model) {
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
        return false;
    }

    /**
     * Checks whether a media type of an operation shows a version. The media types of the request body and of
     * all responses are checked, and a response given by {@code $ref} is resolved. A media type counts if it has a
     * major version token (e.g., {@code application/vnd.company.v2+json}) or a numeric {@code version} parameter
     * (e.g., {@code application/vnd.company+json;version=2}). A request body given by {@code $ref} is not followed.
     *
     * @param op the operation to be checked
     * @param model the API model document to find the referenced responses
     * @return true if a media type of the request body or of a response shows a version
     */
    static boolean hasMediaTypeVersion(OperationRef op, ApiModel model) {
        if (hasRequestBodyMediaTypeVersion(op)) {
            return true;
        }

        ApiResponses responses = op.operation().getResponses();
        if (responses == null) {
            return false;
        }
        return hasResponseMediaTypeVersion(responses, model);
    }

    /**
     * Checks whether the path of an operation starts with a version. Only the first segment counts,
     * so {@code /v1/users} has a version, but {@code /users/v1} has none.
     *
     * @param op the operation to be checked
     * @return true if the first segment of the path of the operation is a major version
     */
    static boolean hasPathVersion(OperationRef op) {
        return firstSegmentIsVersion(op.path());
    }

    /**
     * Returns the version number from the first segment of the path of an operation,
     * e.g., 2 for {@code /v2/users}.
     *
     * @param op the operation to be checked
     * @return the version number, or -1 if the path does not start with a major version
     */
    static int pathVersionNumber(OperationRef op) {
        String pathPrefix = PathSegments.firstSegment(op.path());

        if (pathPrefix == null || !pathPrefix.matches(VERSION_PATTERN)) {
            return -1;
        }
        String versionNumber = StringUtils.substringAfter(pathPrefix, "v");
        return Integer.parseInt(versionNumber);
    }

    /**
     * Checks whether a server of the document shows a version, namely a server variable named {@code version},
     * a major version in a host label (e.g., {@code https://v2.api.example.com}), or a major version in the
     * first path segment of the server URL (e.g., {@code https://api.example.com/v2} or the relative URL {@code /v2}).
     *
     * @param model the API model document to be checked
     * @return true if at least one server shows a version
     */
    static boolean hasServerVersion(ApiModel model) {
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

    private static boolean hasPathVersion(ApiModel model) {
        for (String path : model.paths()) {
            if (firstSegmentIsVersion(path)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasHeaderVersion(ApiModel model) {
        for (OperationRef op : model.operations()) {
            if (hasHeaderVersion(op, model)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasMediaTypeVersion(ApiModel model) {
        for (OperationRef op : model.operations()) {
            if (hasRequestBodyMediaTypeVersion(op)) {
                return true;
            }

            ApiResponses responses = op.operation().getResponses();
            if (responses == null) {
                continue;
            }
            if (hasResponseMediaTypeVersion(responses, model)) {
                return true;
            }
        }
        return false;
    }

    private static boolean urlContainsVersion(String url) {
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

    private static boolean firstSegmentIsVersion(String path) {
        String firstPathSegment = PathSegments.firstSegment(path);
        return firstPathSegment != null && firstPathSegment.matches(VERSION_PATTERN);
    }

    private static boolean hasRequestBodyMediaTypeVersion(OperationRef op) {
        RequestBody requestBody = op.operation().getRequestBody();
        if (requestBody != null && requestBody.getContent() != null) {
            for (String key : requestBody.getContent().keySet()) {
                if (mediaTypeContainsVersion(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasResponseMediaTypeVersion(ApiResponses responses, ApiModel model) {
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
        return false;
    }

    private static boolean mediaTypeContainsVersion(String mediaTypeKey) {
        // media type key example: application/vnd.company.v2+json; charset=utf-8, or application/vnd.company+json;version=2
        String[] parts = mediaTypeKey.split(";");
        String name = parts[0].trim().toLowerCase();
        // media type name example is application/vnd.company.v2+json or application/vnd.company+json
        for (String token : name.split("[./+]")) {
            if (token.matches(VERSION_PATTERN)) {
                return true;
            }
        }
        //media type param example is charset=utf-8 or version=2
        for (int i = 1; i < parts.length; i++) {
            String typeParam = parts[i].trim().toLowerCase();
            String typeParamValue = StringUtils.substringAfter(typeParam, "=");
            if (typeParam.startsWith("version=") && typeParamValue.matches(MEDIA_TYPE_PARAM_VERSION_PATTERN)) {
                return true;
            }
        }
        return false;
    }
}
