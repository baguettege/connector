package exceptions.packet;

/**
 * Thrown once an unknown packet is received.
 */

public class UnknownPacketException extends PacketException {
    public UnknownPacketException(int id) {
        super("Unknown packet id: " + id);
    }
}
