package restapiscore.spec;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.responses.ApiResponse;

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

    /** Checks whether operation response contains status code and has a body. */
    public boolean hasResponseBody(String code) {
        if (operation().getResponses() == null) {
            return false;
        }

        if (operation.getResponses().containsKey(code)) {
            ApiResponse response = operation.getResponses().get(code);
            return response.getContent() != null && !response.getContent().isEmpty();
        }
        return false;
    }
}
