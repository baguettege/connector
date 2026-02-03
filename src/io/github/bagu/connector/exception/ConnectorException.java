package io.github.bagu.connector.exception;

import java.io.IOException;

/**
 * Base exception for all checked errors within the {@code Connector} framework.
 * <p>
 * All exceptions within the framework extend this class, meaning a user can catch all
 * framework related exceptions within a single catch block if desired.
 */
public class ConnectorException extends IOException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public ConnectorException(String message) {
        super(message);
    }
}
