package restapiscore.spec;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PathSegmentsTest {

    @Test
    void splitsPathIntoSegments() {
      assertEquals(List.of("users", "{id}", "orders"), PathSegments.split("/users/{id}/orders"));
    }

    @Test
    void firstSegmentReturnsTheFirstSegment() {
        assertEquals("v2", PathSegments.firstSegment("/v2/users"));
        assertEquals("users", PathSegments.firstSegment("users"));
    }

    @Test
    void firstSegmentIsNullWithoutSegments() {
        assertNull(PathSegments.firstSegment("/"));
        assertNull(PathSegments.firstSegment(""));
    }

    @Test
    void rootPathHasNoSegments() {
        assertTrue(PathSegments.split("/").isEmpty());
    }

    @Test
    void recognizesPathParameters() {
        assertTrue(PathSegments.isParameter("{id}"));
        assertFalse(PathSegments.isParameter("users"));
    }

    @Test
    void endsWithParameter() {
        assertTrue(PathSegments.endsWithParameter("/users/{id}"));
        assertFalse(PathSegments.endsWithParameter("/users"));
        assertFalse(PathSegments.endsWithParameter("/"));
    }

    @Test
    void literalSegmentsSkipParameters() {
        assertEquals(List.of("users", "orders"), PathSegments.literalSegments("/users/{id}/orders"));
    }

    @Test
    void lastLiteralSegmentReturnsLastNonParameterSegment() {
        assertEquals("login", PathSegments.lastLiteralSegment("/users/{userId}/login"));
        assertNull(PathSegments.lastLiteralSegment("/{id}"));
        assertNull(PathSegments.lastLiteralSegment("/"));
    }

    @Test
    void firstWordIsCutAtHyphenUnderscoreOrCapital() {
        assertEquals("get", PathSegments.firstWord("getUsers"));
        assertEquals("user", PathSegments.firstWord("user-id"));
        assertEquals("create", PathSegments.firstWord("create_user"));
        assertEquals("users", PathSegments.firstWord("users"));
    }

    @Test
    void lastWordIsTheWholeSegmentIfNoSeparators() {
        assertEquals("users", PathSegments.lastWord("users"));
    }

    @Test
    void lastWordIsAfterLastHyphenUnderscoreOrCapital() {
        assertEquals("users", PathSegments.lastWord("getUsers"));
        assertEquals("id", PathSegments.lastWord("user-id"));
        assertEquals("user", PathSegments.lastWord("create_user"));
    }
}