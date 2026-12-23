package restapiscore.spec;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
