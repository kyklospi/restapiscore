package restapiscore.spec;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * One operation of the API together with its method, path and JSON pointer.
 *
 * @param method    the HTTP method
 * @param path      the path template, for example {@code /users/{id}}
 * @param pathItem  the path item object, for example operation and parameters of the {@code /users/{id}} path
 * @param operation the operation object, for example responses and request body of the {@code post} operation
 */
public record OperationRef(PathItem.HttpMethod method, String path, PathItem pathItem, Operation operation) {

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

    /** Checks whether path item has a path parameter. */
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

    /** Checks whether operation has a path parameter. */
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

    /** Checks whether path item has a query parameter. */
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

    /** Checks whether operation has a query parameter. */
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
}
