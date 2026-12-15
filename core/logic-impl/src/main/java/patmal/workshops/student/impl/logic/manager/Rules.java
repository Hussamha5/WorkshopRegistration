package patmal.workshops.student.impl.logic.manager;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Small shared helpers of the managers. It has no state, so it is a plain class
 * with static methods and not a bean.
 */
final class Rules {
    private static final Logger log = LogManager.getLogger(Rules.class);

    private Rules() {
        // only static methods
    }

    /** Logs a rejected operation at warn level and returns the exception to throw. */
    static IllegalArgumentException rejected(String message) {
        log.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }

    /** E-mail validation with commons-validator. null, empty and blank are invalid as well. */
    static void validateEmail(String email, String owner) {
        if (!EmailValidator.getInstance().isValid(email)) {
            throw rejected("Invalid e-mail address for " + owner + ": " + email);
        }
    }
}