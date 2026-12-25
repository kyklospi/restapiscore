package restapiscore.spec;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.servers.Server;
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

    @Test
    void resolveParameterReturnsNullForNullParameter() {
        ApiModel model = new ApiModel(new OpenAPI());

        assertNull(model.resolveParameter(null));
    }

    @Test
    void resolveParameterReturnsParameterWithoutRefAsItIs() {
        ApiModel model = new ApiModel(new OpenAPI());
        Parameter parameter = new Parameter().name("X-API-Version").in("header");

        assertSame(parameter, model.resolveParameter(parameter));
    }

    @Test
    void resolveParameterReturnsComponentForExistingRef() {
        Parameter target = new Parameter().name("X-API-Version").in("header");
        ApiModel model = new ApiModel(new OpenAPI()
                .components(new Components().addParameters("ApiVersion", target)));

        assertSame(target, model.resolveParameter(new Parameter().$ref("#/components/parameters/ApiVersion")));
    }

    @Test
    void resolveParameterReturnsNullForRefWithoutTarget() {
        ApiModel model = new ApiModel(new OpenAPI()
                .components(new Components().addParameters("ApiVersion", new Parameter())));

        assertNull(model.resolveParameter(new Parameter().$ref("#/components/parameters/DoesNotExist")));
    }

    @Test
    void resolveParameterReturnsNullWithoutComponents() {
        ApiModel model = new ApiModel(new OpenAPI());

        assertNull(model.resolveParameter(new Parameter().$ref("#/components/parameters/ApiVersion")));
    }

    @Test
    void resolveParameterReturnsNullWhenComponentsHaveNoParameters() {
        ApiModel model = new ApiModel(new OpenAPI().components(new Components()));

        assertNull(model.resolveParameter(new Parameter().$ref("#/components/parameters/ApiVersion")));
    }

    @Test
    void hasInfoVersionIsFalseWithoutInfoOrVersion() {
        assertFalse(new ApiModel(new OpenAPI()).hasInfoVersion());
        assertFalse(new ApiModel(new OpenAPI().info(new Info().title("API"))).hasInfoVersion());
    }

    @Test
    void hasInfoVersionIsFalseForBlankVersion() {
        assertFalse(new ApiModel(new OpenAPI().info(new Info().version(""))).hasInfoVersion());
        assertFalse(new ApiModel(new OpenAPI().info(new Info().version("  "))).hasInfoVersion());
    }

    @Test
    void hasInfoVersionIsTrueForVersion() {
        assertTrue(new ApiModel(new OpenAPI().info(new Info().version("1.0.0"))).hasInfoVersion());
    }

    @Test
    void serversAreEmptyWithoutServers() {
        assertTrue(new ApiModel(new OpenAPI()).servers().isEmpty());
    }

    @Test
    void serversAreReturnedInOrder() {
        ApiModel model = new ApiModel(new OpenAPI().servers(List.of(
                new Server().url("https://a.example.com"), new Server().url("https://b.example.com"))));

        assertEquals(2, model.servers().size());
        assertEquals("https://a.example.com", model.servers().getFirst().getUrl());
        assertEquals("https://b.example.com", model.servers().getLast().getUrl());
    }
}
