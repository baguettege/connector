package io.github.bagu.connector.exception.connection;

import io.github.bagu.connector.exception.ConnectorException;

/**
 * Base exception for all transport-layer errors such as invalid or oversized packet lengths.
 */
public class ConnectionException extends ConnectorException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public ConnectionException(String message) {
        super(message);
    }
}
