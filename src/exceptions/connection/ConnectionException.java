package exceptions.connection;

import java.io.IOException;

/**
 * Thrown once an exception occurs within {@link api.connection.Connection} implementations.
 */

public class ConnectionException extends IOException {
    public ConnectionException(String message) {
        super(message);
    }
}
