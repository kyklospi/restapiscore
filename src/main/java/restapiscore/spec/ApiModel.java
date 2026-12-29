package restapiscore.spec;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.servers.Server;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Data transfer object for a parsed OpenAPI document together with its operations.
 *
 * <p>Operations are collected in a list for easy iteration, and each operation is wrapped in an {@link OperationRef}
 * that provides the HTTP method, path template, and enclosing path item.
 */
public class ApiModel {
    private final OpenAPI openApi;
    private final List<OperationRef> operations;

    public ApiModel(OpenAPI openApi) {
        this.openApi = openApi;
        this.operations = collectOperations();
    }

    public OpenAPI openApi() {
        return openApi;
    }

    private List<OperationRef> collectOperations() {
        List<OperationRef> result = new ArrayList<>();
        if (openApi.getPaths() == null) {
            return result;
        }
        for (Map.Entry<String, PathItem> path : openApi.getPaths().entrySet()) {
            PathItem pathItem = path.getValue();
            for (Map.Entry<PathItem.HttpMethod, Operation> op : pathItem.readOperationsMap().entrySet()) {
                result.add(new OperationRef(op.getKey(), path.getKey(), pathItem, op.getValue()));
            }
        }
        return result;
    }

    // document level

    public Info info() {
        return openApi.getInfo() == null ? new Info() : openApi.getInfo();
    }

    public boolean hasInfoVersion() {
        return info().getVersion() != null && !info().getVersion().isBlank();
    }

    public boolean hasInfoTitle() {
        return info().getTitle() != null && !info().getTitle().isBlank();
    }

    public boolean hasInfoDescription() {
        return info().getDescription() != null && !info().getDescription().isBlank();
    }

    public boolean hasInfoContact() {
        Contact contact = info().getContact();
        return contact != null &&
                (
                        (contact.getEmail() != null && !contact.getEmail().isBlank()) ||
                        (contact.getName() != null && !contact.getName().isBlank()) ||
                        (contact.getUrl() != null && !contact.getUrl().isBlank())
                );
    }

    public boolean hasInfoLicense() {
        return info().getLicense() != null &&
                info().getLicense().getName() != null && !info().getLicense().getName().isBlank();
    }

    public String title() {
        return info().getTitle() == null ? "" : info().getTitle();
    }

    public List<Server> servers() {
        return openApi.getServers() == null ? List.of() : openApi.getServers();
    }

    // paths and operations

    public List<String> paths() {
        return openApi.getPaths() == null ? List.of() : new ArrayList<>(openApi.getPaths().keySet());
    }

    public List<OperationRef> operations() {
        return operations;
    }

    public List<OperationRef> operations(PathItem.HttpMethod method) {
        return operations.stream().filter(op -> op.method() == method).toList();
    }

    /**
     * Checks if the API document is secured
     * @return true if the API document contains non-empty security object
     */
    public boolean isSecured() {
        return openApi().getSecurity() != null && !openApi().getSecurity().isEmpty();
    }

    /**
     * Resolves a response that is a reference to a component
     * @param response the response to check for a reference schema
     * @return the referenced response, or null if the target does not exist
     */
    public ApiResponse resolve(ApiResponse response) {
        if (response == null) {
            return null;
        }
        String ref = response.get$ref();
        if (ref == null) {
            return response;
        }

        Components components = openApi.getComponents();
        if (components == null || components.getResponses() == null) {
            return null;
        }

        String name = ref.substring(ref.lastIndexOf("/") + 1);
        return components.getResponses().get(name);
    }

    /**
     * Resolves a schema from a reference
     * @param reference the reference that indicates the schema
     * @return the referenced schema, or null if there is no component schema
     */
    public Schema resolveSchema(String reference) {
        Components components = openApi.getComponents();
        if (components == null || components.getSchemas() == null) {
            return null;
        }
        String name = reference.substring(reference.lastIndexOf("/") + 1);
        return components.getSchemas().get(name);
    }

    /**
     * Resolves a parameter that is a reference to a component
     * @param parameter the parameter to check for a reference schema
     * @return the referenced parameter, or null if the target does not exist
     */
    public Parameter resolveParameter(Parameter parameter) {
        if (parameter == null) {
            return null;
        }

        String ref = parameter.get$ref();
        if (ref == null) {
            return parameter;
        }

        Components components = openApi.getComponents();
        if (components == null || components.getParameters() == null) {
            return null;
        }

        String name = ref.substring(ref.lastIndexOf("/") + 1);
        return components.getParameters().get(name);
    }
}
