package io.github.bagu.connector.exception.connection;

/**
 * Thrown when a received frame length header is larger than the configured maximum.
 */
public class PacketTooLargeException extends ConnectionException {
    /**
     * Constructs a new exception with the specified received length.
     *
     * @param len the length value that was received
     */
    public PacketTooLargeException(int len) {
        super("Packet too large: " + len);
    }
}
