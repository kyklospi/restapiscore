package restapiscore.spec;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OperationRefTest {
    @Test
    void pointerPointsToTheOperation() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users/{id}", new PathItem(), new Operation()
        );

        assertEquals("/paths/~1users~1{id}/get", ref.pointer());
    }

    @Test
    void locationHoldsThePointer() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.DELETE, "/users/{id}", new PathItem(), new Operation()
        );

        assertEquals("/paths/~1users~1{id}/delete", ref.location().pointer());
    }

    @Test
    void successResponsesKeepDocumentOrderAndSkipOthers() {
        ApiResponses responses = new ApiResponses();
        responses.addApiResponse("200", new ApiResponse());
        responses.addApiResponse("500", new ApiResponse());
        responses.addApiResponse("204", new ApiResponse());
        responses.addApiResponse("301", new ApiResponse());
        responses.addApiResponse("404", new ApiResponse());
        responses.addApiResponse("2XX", new ApiResponse());
        responses.addApiResponse("default", new ApiResponse());
        responses.addApiResponse("4XX", new ApiResponse());
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation().responses(responses)
        );

        List<String> codes = new ArrayList<>(ref.successResponses().keySet());

        assertEquals(List.of("200", "204", "2XX"), codes);
    }

    @Test
    void successResponsesAreEmptyWithoutResponses() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation()
        );

        assertTrue(ref.successResponses().isEmpty());
    }

    @Test
    void errorResponsesKeepDocumentOrderAndSkipOthers() {
        ApiResponses responses = new ApiResponses();
        responses.addApiResponse("200", new ApiResponse());
        responses.addApiResponse("500", new ApiResponse());
        responses.addApiResponse("301", new ApiResponse());
        responses.addApiResponse("404", new ApiResponse());
        responses.addApiResponse("2XX", new ApiResponse());
        responses.addApiResponse("default", new ApiResponse());
        responses.addApiResponse("4XX", new ApiResponse());
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation().responses(responses)
        );

        List<String> codes = new ArrayList<>(ref.errorResponses().keySet());

        assertEquals(List.of("500", "404", "default", "4XX"), codes);
    }

    @Test
    void errorResponsesAreEmptyWithoutResponses() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation()
        );

        assertTrue(ref.errorResponses().isEmpty());
    }

    @Test
    void operationParametersAreEmptyWithoutParameters() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation()
        );

        assertTrue(ref.operationParameters().isEmpty());
    }

    @Test
    void operationParametersKeepAllKindsAndReferencesInOrder() {
        Parameter path = new Parameter().name("id").in("path");
        Parameter header = new Parameter().name("X-API-Version").in("header");
        Parameter reference = new Parameter().$ref("#/components/parameters/Shared");
        Operation operation = new Operation()
                .addParametersItem(path).addParametersItem(header).addParametersItem(reference);
        OperationRef ref = new OperationRef(PathItem.HttpMethod.GET, "/users/{id}", new PathItem(), operation);

        List<Parameter> parameters = ref.operationParameters();

        assertEquals(3, parameters.size());
        assertSame(path, parameters.get(0));
        assertSame(header, parameters.get(1));
        assertSame(reference, parameters.get(2));
    }

    @Test
    void pathItemParametersAreEmptyWithoutParameters() {
        OperationRef ref = new OperationRef(
                PathItem.HttpMethod.GET, "/users", new PathItem(), new Operation()
        );

        assertTrue(ref.pathItemParameters().isEmpty());
    }

    @Test
    void pathItemParametersKeepAllKindsAndReferencesInOrder() {
        Parameter query = new Parameter().name("limit").in("query");
        Parameter reference = new Parameter().$ref("#/components/parameters/Shared");
        PathItem pathItem = new PathItem().addParametersItem(query).addParametersItem(reference);
        OperationRef ref = new OperationRef(PathItem.HttpMethod.GET, "/users", pathItem, new Operation());

        List<Parameter> parameters = ref.pathItemParameters();

        assertEquals(2, parameters.size());
        assertSame(query, parameters.get(0));
        assertSame(reference, parameters.get(1));
    }
}
