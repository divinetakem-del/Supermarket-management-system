package cm.isj.supergest.security;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt hashing. The random salt is stored inside the hash itself. */
public class PasswordHasher {

    private static final int COST = 12;

    public String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public boolean matches(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
