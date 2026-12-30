package restapiscore.rules.dim4;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.servers.ServerVariable;
import io.swagger.v3.oas.models.servers.ServerVariables;
import org.junit.jupiter.api.Test;
import restapiscore.TestUtil;
import restapiscore.spec.ApiModel;
import restapiscore.spec.OperationRef;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VersionLocatorTest {
    private final ApiModel model = TestUtil.model("rules/dim4/R4.2/locator.yaml");

    private OperationRef operation(String path) {
        for (OperationRef op : model.operations()) {
            if (op.path().equals(path)) {
                return op;
            }
        }
        throw new IllegalArgumentException("no operation for path " + path);
    }

    private ApiModel modelWithServer(String url) {
        return new ApiModel(new OpenAPI().servers(List.of(new Server().url(url))));
    }

    private OperationRef operationWithPath(String path) {
        return new OperationRef(PathItem.HttpMethod.GET, path, new PathItem(), new Operation());
    }

    @Test
    void headerVersionIsFoundInOperationPathItemAndReference() {
        assertTrue(VersionLocator.hasHeaderVersion(operation("/header-direct"), model));
        assertTrue(VersionLocator.hasHeaderVersion(operation("/header-pathitem"), model));
        assertTrue(VersionLocator.hasHeaderVersion(operation("/header-ref"), model));
        assertFalse(VersionLocator.hasHeaderVersion(operation("/none"), model));
    }

    @Test
    void mediaTypeVersionIsFoundInRequestBodyAndReferencedResponse() {
        assertTrue(VersionLocator.hasMediaTypeVersion(operation("/media-request"), model));
        assertTrue(VersionLocator.hasMediaTypeVersion(operation("/media-ref"), model));
        assertFalse(VersionLocator.hasMediaTypeVersion(operation("/none"), model));
    }

    @Test
    void pathVersionIsFoundOnlyInTheFirstSegment() {
        assertTrue(VersionLocator.hasPathVersion(operation("/v1/plain")));
        assertFalse(VersionLocator.hasPathVersion(operation("/orders/v1")));
        assertFalse(VersionLocator.hasPathVersion(operation("/none")));
    }

    @Test
    void pathVersionNumberIsReadFromTheFirstSegment() {
        assertEquals(1, VersionLocator.pathVersionNumber(operation("/v1/plain")));
        assertEquals(2, VersionLocator.pathVersionNumber(operationWithPath("/v2/users")));
        assertEquals(10, VersionLocator.pathVersionNumber(operationWithPath("/v10/users")));
        assertEquals(0, VersionLocator.pathVersionNumber(operationWithPath("/v0/users")));
    }

    @Test
    void pathVersionNumberIsMinusOneWithoutVersionPrefix() {
        assertEquals(-1, VersionLocator.pathVersionNumber(operation("/orders/v1")));
        assertEquals(-1, VersionLocator.pathVersionNumber(operation("/none")));
        assertEquals(-1, VersionLocator.pathVersionNumber(operationWithPath("/version/users")));
        assertEquals(-1, VersionLocator.pathVersionNumber(operationWithPath("/")));
    }

    @Test
    void serverVersionIsFoundInHostPathAndRelativeUrl() {
        assertTrue(VersionLocator.hasServerVersion(modelWithServer("https://v2.api.example.com")));
        assertTrue(VersionLocator.hasServerVersion(modelWithServer("https://api.example.com/v2")));
        assertTrue(VersionLocator.hasServerVersion(modelWithServer("/v2")));
        assertFalse(VersionLocator.hasServerVersion(modelWithServer("https://api.example.com")));
    }

    @Test
    void serverVariableNamedVersionIsFound() {
        Server server = new Server().url("https://api.example.com/{version}");
        ServerVariables variables = new ServerVariables();
        variables.addServerVariable("version", new ServerVariable()._default("stable"));
        server.setVariables(variables);

        assertTrue(VersionLocator.hasServerVersion(new ApiModel(new OpenAPI().servers(List.of(server)))));
    }

    @Test
    void versionOnlyInLaterOperationsIsFound() {
        ApiModel lateModel = TestUtil.model("rules/dim4/R4.2/locator-late.yaml");
        assertTrue(VersionLocator.isVersionVisible(lateModel));
    }
}