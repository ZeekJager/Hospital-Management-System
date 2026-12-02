package io.github.zeekjager.hms.data;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt hashing so passwords are never stored or compared in plain text. */
public final class PasswordHasher {

    private static final int COST = 10;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public static boolean matches(String password, String hash) {
        if (password == null || hash == null || !hash.startsWith("$2a$")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException malformed) {
            return false;
        }
    }

    /** Prints a hash for the given password; used to write the seed data. */
    public static void main(String[] args) {
        System.out.println(hash(args.length > 0 ? args[0] : "demo1234"));
    }
}
