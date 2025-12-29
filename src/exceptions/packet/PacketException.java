package exceptions.packet;

/**
 * Thrown once any error occurs when handling {@link api.packet.Packet}s.
 */

public class PacketException extends IllegalArgumentException {
    public PacketException(String message) {
        super(message);
    }
}
