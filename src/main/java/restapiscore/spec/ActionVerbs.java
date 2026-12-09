package restapiscore.spec;

import java.util.List;

/**
 * This class holds the action verbs shared by rules R1.1, R2.3, and R2.4.
 */
public class ActionVerbs {
    /**
     * Action verbs are allowed only as the last segment to identify a controller resource (Massé 2011, page 16-17).
     * Controller resource models an action that does not fit the CRUD methods.
     * R1.1, R2.3, R2.4 use this list.
     * e.g. /students/morgan/register is allowed, but /register/students/morgan is not.
     * @see <a href="https://archive.org/details/restapidesignrul0000mass">Massé 2011</a>
     */
    public static final List<String> ACTION_VERBS = List.of("register", "dedupe", "search", "execute", "send",
            "receive", "approve", "reject", "activate", "deactivate", "enable", "disable", "start", "stop", "pause", "resume",
            "cancel", "confirm", "decline", "subscribe", "unsubscribe", "login", "logout", "authenticate", "authorize");

    /**
     * Checks if a segment starts with an action verb. It compares the first word, so send-email counts.
     * @param segment segment of a path
     * @return true if segment starts with an action verb
     */
    public static boolean isAction(String segment) {
        String firstWord = PathSegments.firstWord(segment);
        return ACTION_VERBS.contains(firstWord);
    }
}
