package io.github.bagu.connector.exception.codec;

/**
 * Thrown when a {@link io.github.bagu.connector.packet.Packet} is unable to be serialized.
 */
public class EncodingException extends CodecException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public EncodingException(String message) {
        super(message);
    }
}
