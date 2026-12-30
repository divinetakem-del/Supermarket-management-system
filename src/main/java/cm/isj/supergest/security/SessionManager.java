package cm.isj.supergest.security;

import cm.isj.supergest.exception.AccessDeniedException;
import cm.isj.supergest.exception.AuthenticationException;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Permission;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Remembers who is logged in and checks permissions. Every service method starts with
 * {@link #require(Permission)}, so hiding a button in the interface is never the only protection.
 */
public class SessionManager {

    static final Duration TIMEOUT = Duration.ofMinutes(30);

    private final Clock clock;
    private User user;
    private Instant lastActivity;

    public SessionManager(Clock clock) {
        this.clock = clock;
    }

    public synchronized void open(User loggedInUser) {
        user = loggedInUser;
        lastActivity = clock.instant();
    }

    public synchronized void close() {
        user = null;
    }

    /** Returns the current user, or refuses when nobody is logged in or the session has expired. */
    public synchronized User currentUser() {
        if (user == null) {
            throw new AuthenticationException("Please log in.");
        }
        Instant now = clock.instant();
        if (lastActivity.plus(TIMEOUT).isBefore(now)) {
            close();
            throw new AuthenticationException("Your session has expired. Please log in again.");
        }
        lastActivity = now;
        return user;
    }

    /** Refuses the operation unless the role of the current user grants the permission. */
    public User require(Permission permission) {
        User current = currentUser();
        if (!current.getRole().can(permission)) {
            throw new AccessDeniedException("The role \"" + current.getRole()
                    + "\" is not allowed to perform this operation.");
        }
        return current;
    }

    public synchronized boolean can(Permission permission) {
        return user != null && user.getRole().can(permission);
    }
}
