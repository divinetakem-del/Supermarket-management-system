package cm.isj.supergest.service;

import cm.isj.supergest.dao.UserDao;
import cm.isj.supergest.exception.AuthenticationException;
import cm.isj.supergest.model.User;
import cm.isj.supergest.security.PasswordHasher;
import cm.isj.supergest.security.SessionManager;

import java.util.Optional;

/** Login and logout. User management belongs to Module 1. */
public class AuthenticationService {

    private final UserDao userDao;
    private final PasswordHasher passwordHasher;
    private final SessionManager session;
    private final AuditService audit;

    public AuthenticationService(UserDao userDao, PasswordHasher passwordHasher,
                                 SessionManager session, AuditService audit) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
        this.session = session;
        this.audit = audit;
    }

    public User login(String username, String password) {
        Optional<User> found = username == null ? Optional.empty() : userDao.findByUsername(username.trim());
        boolean valid = found.isPresent()
                && found.get().isActive()
                && password != null
                && passwordHasher.matches(password, found.get().getPasswordHash());
        if (!valid) {
            audit.record(found.map(User::getId).orElse(null), "LOGIN_FAILED", "Username: " + username);
            // The same message in every case: it must not reveal which usernames exist.
            throw new AuthenticationException("Invalid username or password.");
        }
        User user = found.get();
        audit.record(user.getId(), "LOGIN", user.getUsername());
        session.open(user);
        return user;
    }

    public void logout() {
        session.close();
    }
}
