package restapiscore.spec;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.Set;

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

    /**
     * Collects all media type names before ';' of the given response. The names are trimmed and lowercased.
     * @param response the response from which the media type names should be collected
     * @return a set of media types of the given response, or an empty set if there is none
     */
    public static Set<String> mediaTypeNames(ApiResponse response) {
        Set<String> mediaTypeNames = new HashSet<>();

        if (response == null) {
            return mediaTypeNames;
        }

        Content content = response.getContent();
        if (content == null || content.isEmpty()) {
            return mediaTypeNames;
        }

        for (String name : content.keySet()) {
            String nameNorm = StringUtils.substringBefore(name, ";").trim().toLowerCase();
            mediaTypeNames.add(nameNorm);
        }

        return mediaTypeNames;
    }
}
