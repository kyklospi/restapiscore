package restapiscore.spec;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ResponseSchemasTest {

    private MediaType withRef(String ref) {
        return new MediaType().schema(new Schema<>().$ref(ref));
    }

    private MediaType withInlineSchema() {
        return new MediaType().schema(new Schema<>().type("string"));
    }

    @Test
    void hasSchemaIsFalseForNullResponse() {
        assertFalse(ResponseSchemas.hasSchema(null));
    }

    @Test
    void hasSchemaIsFalseWithoutContent() {
        assertFalse(ResponseSchemas.hasSchema(new ApiResponse()));
    }

    @Test
    void hasSchemaIsFalseForMediaTypeWithoutSchema() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content().addMediaType("application/json", new MediaType())
                );

        assertFalse(ResponseSchemas.hasSchema(response));
    }

    @Test
    void hasSchemaIsTrueWhenOneMediaTypeHasSchema() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content()
                        .addMediaType("text/plain", new MediaType())
                        .addMediaType("application/json", withInlineSchema())
                );

        assertTrue(ResponseSchemas.hasSchema(response));
    }

    @Test
    void firstSchemaRefIsNullForNullResponse() {
        assertNull(ResponseSchemas.firstSchemaRef(null));
    }

    @Test
    void firstSchemaRefIsNullWithoutContent() {
        assertNull(ResponseSchemas.firstSchemaRef(new ApiResponse()));
    }

    @Test
    void firstSchemaRefIsNullForInlineSchemaOnly() {
        ApiResponse response = new ApiResponse()
                .content(new Content().addMediaType("application/json", withInlineSchema()));

        assertNull(ResponseSchemas.firstSchemaRef(response));
    }

    @Test
    void firstSchemaRefSkipsInlineMediaTypeBeforeRef() {
        ApiResponse response = new ApiResponse()
                .content(new Content()
                        .addMediaType("text/plain", withInlineSchema())
                        .addMediaType("application/json", withRef("#/components/schemas/Error")));

        assertEquals("#/components/schemas/Error", ResponseSchemas.firstSchemaRef(response));
    }

    @Test
    void firstSchemaRefTakesTheFirstRefInOrder() {
        ApiResponse response = new ApiResponse()
                .content(new Content()
                        .addMediaType("application/xml", withRef("#/components/schemas/ErrorXml"))
                        .addMediaType("application/json", withRef("#/components/schemas/Error")));

        assertEquals("#/components/schemas/ErrorXml", ResponseSchemas.firstSchemaRef(response));
    }

    @Test
    void mediaTypeNamesIsEmptyForNullResponse() {
        assertTrue(ResponseSchemas.mediaTypeNames(null).isEmpty());
    }

    @Test
    void mediaTypeNamesIsEmptyWithoutContent() {
        assertTrue(ResponseSchemas.mediaTypeNames(new ApiResponse()).isEmpty());
    }

    @Test
    void mediaTypeNamesIsEmptyForEmptyContent() {
        ApiResponse response = new ApiResponse().content(new Content());

        assertTrue(ResponseSchemas.mediaTypeNames(response).isEmpty());
    }

    @Test
    void mediaTypeNamesCollectsAllMediaTypes() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content()
                                .addMediaType("text/plain", new MediaType())
                                .addMediaType("application/json", new MediaType())
                );

        assertEquals(Set.of("text/plain", "application/json"), ResponseSchemas.mediaTypeNames(response));
    }

    @Test
    void mediaTypeNamesIgnoresParameterAfterSemicolon() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content().addMediaType("application/problem+json; charset=utf-8", new MediaType())
                );

        assertEquals(Set.of("application/problem+json"), ResponseSchemas.mediaTypeNames(response));
    }

    @Test
    void mediaTypeNamesIsLowerCaseAndTrimmed() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content().addMediaType(" Application/Problem+JSON ;charset=utf-8", new MediaType())
                );

        assertEquals(Set.of("application/problem+json"), ResponseSchemas.mediaTypeNames(response));
    }

    @Test
    void mediaTypeNamesMergesSameMediaTypeWithAndWithoutParameter() {
        ApiResponse response = new ApiResponse()
                .content(
                        new Content()
                                .addMediaType("application/json", new MediaType())
                                .addMediaType("application/json; charset=utf-8", new MediaType())
                );

        assertEquals(1, ResponseSchemas.mediaTypeNames(response).size());
        assertTrue(ResponseSchemas.mediaTypeNames(response).contains("application/json"));
    }
}