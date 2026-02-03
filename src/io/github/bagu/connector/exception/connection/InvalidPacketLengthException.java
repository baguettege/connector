package io.github.bagu.connector.exception.connection;

/**
 * Thrown when a received frame length header is negative.
 */
public class InvalidPacketLengthException extends ConnectionException {
    /**
     * Constructs a new exception with the specified received length.
     *
     * @param len the negative length value that was received
     */
    public InvalidPacketLengthException(int len) {
        super("Invalid packet length: " + len);
    }
}
