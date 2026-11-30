package restapiscore.spec;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ActionVerbsTest {

    @Test
    void isActionTrue() {
        assertTrue(ActionVerbs.isAction("register"));
        assertTrue(ActionVerbs.isAction("send-email"));
        assertTrue(ActionVerbs.isAction("searchUsers"));
        assertTrue(ActionVerbs.isAction("login_user"));
    }

    @Test
    void isActionFalse() {
        assertFalse(ActionVerbs.isAction("users"));
        assertFalse(ActionVerbs.isAction("settings"));
        assertFalse(ActionVerbs.isAction("batch"));
        assertFalse(ActionVerbs.isAction("getUsers"));
        assertFalse(ActionVerbs.isAction("post-users"));
        assertFalse(ActionVerbs.isAction("delete_user"));
        assertFalse(ActionVerbs.isAction("user_login"));
    }
}