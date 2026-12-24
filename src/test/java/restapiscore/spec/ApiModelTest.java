package restapiscore.spec;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.junit.jupiter.api.Test;
import restapiscore.TestUtil;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiModelTest {

    @Test
    void operationsAreInDocumentOrder() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        List<String> descriptions = new ArrayList<>();
        for (OperationRef op : model.operations()) {
            descriptions.add(op.describe());
        }

        assertEquals(List.of("GET /books", "POST /books", "GET /books/{bookId}",
                "DELETE /books/{bookId}", "GET /getStats"), descriptions);
    }

    @Test
    void operationsCanBeFilteredByMethod() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        assertEquals(3, model.operations(PathItem.HttpMethod.GET).size());
        assertEquals(1, model.operations(PathItem.HttpMethod.POST).size());
    }

    @Test
    void resolveReturnsResponseWithoutRefAsItIs() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        ApiResponse response = new ApiResponse().description("inline");

        assertSame(response, model.resolve(response));
    }

    @Test
    void resolveReturnsComponentForExistingRef() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        ApiResponse reference = new ApiResponse().$ref("#/components/responses/Error");
        ApiResponse expected = model.openApi().getComponents().getResponses().get("Error");

        assertNotNull(model.resolve(reference));
        assertSame(expected, model.resolve(reference));
    }

    @Test
    void resolveReturnsNullForNullResponse() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        assertNull(model.resolve(null));
    }

    @Test
    void resolveReturnsNullForRefWithoutTarget() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        ApiResponse reference = new ApiResponse().$ref("#/components/responses/DoesNotExist");

        assertNull(model.resolve(reference));
    }

    @Test
    void resolveReturnsNullWithoutComponents() {
        ApiModel model = new ApiModel(new OpenAPI());
        ApiResponse reference = new ApiResponse().$ref("#/components/responses/NotFound");

        assertNull(model.resolve(reference));
    }

    @Test
    void resolveReturnsNullWhenComponentsHaveNoResponses() {
        ApiModel model = TestUtil.model("spec/no-paths.yaml");
        ApiResponse reference = new ApiResponse().$ref("#/components/responses/NotFound");

        assertNull(model.resolve(reference));
    }

    @Test
    void resolveSchemaReturnsComponentForExistingRef() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");
        Schema expected = model.openApi().getComponents().getSchemas().get("Error");

        assertNotNull(expected);
        assertSame(expected, model.resolveSchema("#/components/schemas/Error"));
    }

    @Test
    void resolveSchemaReturnsNullForRefWithoutTarget() {
        ApiModel model = TestUtil.model("spec/test-api.yaml");

        assertNull(model.resolveSchema("#/components/schemas/DoesNotExist"));
    }

    @Test
    void resolveSchemaReturnsNullWithoutComponents() {
        ApiModel model = new ApiModel(new OpenAPI());

        assertNull(model.resolveSchema("#/components/schemas/Error"));
    }

    @Test
    void resolveSchemaReturnsNullWhenComponentsHaveNoSchemas() {
        ApiModel model = TestUtil.model("spec/no-paths.yaml");

        assertNull(model.resolveSchema("#/components/schemas/Error"));
    }
}
