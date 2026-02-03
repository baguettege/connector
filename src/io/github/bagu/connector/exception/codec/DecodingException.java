package io.github.bagu.connector.exception.codec;

/**
 * Thrown when a byte array is unable to be deserialized into a {@link io.github.bagu.connector.packet.Packet}.
 */
public class DecodingException extends CodecException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public DecodingException(String message) {
        super(message);
    }
}
