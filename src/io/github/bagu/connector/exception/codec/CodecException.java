package io.github.bagu.connector.exception.codec;

import io.github.bagu.connector.exception.ConnectorException;

/**
 * Base exception for errors during packet serialization or deserialization.
 */
public class CodecException extends ConnectorException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public CodecException(String message) {
        super(message);
    }
}
