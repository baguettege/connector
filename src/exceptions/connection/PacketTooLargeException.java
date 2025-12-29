package exceptions.connection;

import api.connection.FramedConnection;

/**
 * Thrown once any packet received within a {@link FramedConnection} is larger than the
 * set maximum packet size limit.
 */

public class PacketTooLargeException extends ConnectionException {
    public PacketTooLargeException(int len) {
        super("Packet too large: " + len);
    }
}
