package exceptions.connection;

import api.connection.FramedConnection;

/**
 * Thrown once any packet received within a {@link FramedConnection} is an invalid size.
 */

public class InvalidPacketLengthException extends RuntimeException {
    public InvalidPacketLengthException(int len) {
        super("Invalid packet length: " + len);
    }
}
