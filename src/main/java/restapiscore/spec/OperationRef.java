package restapiscore.spec;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

import java.util.*;

/**
 * One operation of the API together with its method, path and JSON pointer.
 *
 * @param method    the HTTP method
 * @param path      the path template, for example {@code /users/{id}}
 * @param pathItem  the path item object, for example operation and parameters of the {@code /users/{id}} path
 * @param operation the operation object, for example responses and request body of the {@code post} operation
 */
public record OperationRef(PathItem.HttpMethod method, String path, PathItem pathItem, Operation operation) {
    /**
     * Regex for response error codes 4xx, 5xx, and OpenAPI key 4XX, 5XX and default.
     */
    private static final String ERROR_CODES_REGEX = "^(4\\d{2}|5\\d{2}|4XX|5XX|default)$";

    /** Human-readable form such as {@code GET /users/{id}}, used as element description in violations. */
    public String describe() {
        return method.name() + " " + path;
    }

    /** JSON pointer to the operation, for example {@code /paths/~1users~1{id}/get}. */
    public String pointer() {
        return JsonPointers.operation(path, method.name());
    }

    /** Location of the operation in the OpenAPI document. */
    public Location location() {
        return new Location(pointer());
    }

    /** Checks whether operation responses contains status code. */
    public boolean hasResponse(String code) {
        return operation.getResponses() != null && operation.getResponses().containsKey(code);
    }

    /** Checks whether operation responses contains status code with header with name */
    public boolean hasResponseHeader(String code, String headerName) {
        if (operation.getResponses() == null) {
            return false;
        }

        if (operation.getResponses().containsKey(code)) {
            ApiResponse response = operation.getResponses().get(code);
            if (response == null || response.getHeaders() == null || response.getHeaders().isEmpty()) {
                return false;
            }

            for (String header: response.getHeaders().keySet()) {
                if (header.equalsIgnoreCase(headerName)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Checks whether operation response contains status code and has a body. */
    public boolean hasResponseBody(String code) {
        if (operation().getResponses() == null) {
            return false;
        }

        if (operation.getResponses().containsKey(code)) {
            ApiResponse response = operation.getResponses().get(code);
            if (response == null) {
                return false;
            }
            return response.getContent() != null && !response.getContent().isEmpty();
        }
        return false;
    }

    /**
     * Collects success responses of an operation as a map with success code as the key.
     *
     * @return the collection of success responses of an operation as a map with the success code as key
     */
    public Map<String, ApiResponse> successResponses() {
        Map<String, ApiResponse> successRspMap = new LinkedHashMap<>();

        ApiResponses responses = operation.getResponses();
        if (responses == null) {
            return successRspMap;
        }

        for (Map.Entry<String, ApiResponse> codeRspEntry : responses.entrySet()) {
            if (codeRspEntry.getKey().startsWith("2")) {
                successRspMap.put(codeRspEntry.getKey(), codeRspEntry.getValue());
            }
        }
        return successRspMap;
    }

    /**
     * Collects error responses of an operation as a map with error code as the key.
     *
     * @return the collection of error responses of an operation as a map with the error code as key
     */
    public Map<String, ApiResponse> errorResponses() {
        Map<String, ApiResponse> errorRspMap = new LinkedHashMap<>();

        ApiResponses responses = operation.getResponses();
        if (responses == null) {
            return errorRspMap;
        }

        for (Map.Entry<String, ApiResponse> codeRspEntry : responses.entrySet()) {
            if (codeRspEntry.getKey().matches(ERROR_CODES_REGEX)) {
                errorRspMap.put(codeRspEntry.getKey(), codeRspEntry.getValue());
            }
        }
        return errorRspMap;
    }

    /** Collects all parameters from an operation. */
    public List<Parameter> operationParameters() {
        List<Parameter> opParams = new ArrayList<>();
        if (operation.getParameters() == null) {
            return opParams;
        }
        opParams.addAll(operation().getParameters());
        return opParams;
    }

    /** Collects path parameters from an operation. */
    public List<Parameter> operationPathParameters() {
        List<Parameter> pathParams = new ArrayList<>();
        if (operation.getParameters() == null) {
            return pathParams;
        }
        for (Parameter param : operation.getParameters()) {
            if (param.getIn() != null && param.getIn().equals("path")) {
                pathParams.add(param);
            }
        }
        return pathParams;
    }

    /** Collects query parameters from an operation. */
    public List<Parameter> operationQueryParameters() {
        List<Parameter> queryParams = new ArrayList<>();
        if (operation.getParameters() == null) {
            return queryParams;
        }
        for (Parameter param : operation.getParameters()) {
            if (param.getIn() != null && param.getIn().equals("query")) {
                queryParams.add(param);
            }
        }
        return queryParams;
    }

    /** Collects all media types from a request body of an operation. */
    public List<MediaType> operationReqBodyMediaTypes() {
        List<MediaType> mediaTypes = new ArrayList<>();

        RequestBody requestBody = operation.getRequestBody();
        if (requestBody != null && requestBody.getContent() != null) {
           mediaTypes.addAll(requestBody.getContent().values());
        }
        return mediaTypes;
    }

    /** Collects all parameters from a path item. */
    public List<Parameter> pathItemParameters() {
        List<Parameter> pathItemParams = new ArrayList<>();
        if (pathItem.getParameters() == null) {
            return pathItemParams;
        }
        pathItemParams.addAll(pathItem.getParameters());
        return pathItemParams;
    }

    /** Collects path parameters from a path item. */
    public List<Parameter> pathItemPathParameters() {
        List<Parameter> pathParams = new ArrayList<>();
        if (pathItem.getParameters() == null) {
            return pathParams;
        }
        for (Parameter param : pathItem.getParameters()) {
            if (param.getIn() != null && param.getIn().equals("path")) {
                pathParams.add(param);
            }
        }
        return pathParams;
    }

    /** Collects query parameters from a path item. */
    public List<Parameter> pathItemQueryParameters() {
        List<Parameter> queryParams = new ArrayList<>();
        if (pathItem.getParameters() == null) {
            return queryParams;
        }
        for (Parameter param : pathItem.getParameters()) {
            if (param.getIn() != null && param.getIn().equals("query")) {
                queryParams.add(param);
            }
        }
        return queryParams;
    }
}
