package io.github.zeekjager.hms.data;

/** An expected, user-facing failure (validation, conflict, unreachable database). */
public class DataException extends RuntimeException {

    public DataException(String message) {
        super(message);
    }

    public DataException(String message, Throwable cause) {
        super(message, cause);
    }
}
