package restapiscore.spec;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;

/**
 * Utility class for response schemas.
 * Many rules look at single response schema.
 */
public class ResponseSchemas {

    /**
     * Checks a response for a schema
     * @param response the response to be checked for the schema
     * @return true if the response contains a schema
     */
    public static boolean hasSchema(ApiResponse response) {
        if (response == null) {
            return false;
        }

        Content content = response.getContent();
        if (content == null || content.isEmpty()) {
            return false;
        }

        for (MediaType mediaType : content.values()) {
            if (mediaType.getSchema() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the first schema signature in $ref, and null if there is none
     * @param response the response in which its first schema signature needs to be returned
     * @return the first schema signature in $ref, and null if there is none
     */
    public static String firstSchemaRef(ApiResponse response) {
        if (response == null) {
            return null;
        }

        Content content = response.getContent();
        if (content == null || content.isEmpty()) {
            return null;
        }

        for (MediaType mediaType : content.values()) {
            if (mediaType.getSchema() != null) {
                if (mediaType.getSchema().get$ref() != null) {
                    return mediaType.getSchema().get$ref();
                }
            }
        }
        return null;
    }
}
