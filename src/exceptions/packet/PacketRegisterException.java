package exceptions.packet;

/**
 * Thrown once any error occurs during the registration of packets.
 */

public class PacketRegisterException extends PacketException {
    public PacketRegisterException(String message) {
        super(message);
    }
}
