package api.packet;

import api.binary.BinaryReader;

import java.io.IOException;

/**
 * A functional interface for the deserialization of packets from a binary stream.
 *
 * <p>
 *     Implementations of this interface take a {@link BinaryReader}, positioned at the beginning
 *     of a packet's data and returns a new {@link Packet} instance with the corresponding data to
 *     the given binary.
 * </p>
 * <p>
 *     This interface is designed to be used as a method reference/lambda, for example:
 *     <pre>
 *         {@code     public static final PacketDeserializer<MessagePacket> deserializer =
 *             reader -> new MessagePacket(
 *                     reader.readUTF8()
 *             );}
 *     </pre>
 * </p>
 *
 * @param <T> the type of {@link Packet} that this deserializer produces
 */

@FunctionalInterface
public interface PacketDeserializer<T extends Packet> {

    /**
     * Reads data from a given {@link BinaryReader} and constructs a packet of type {@code T}.
     *
     * @param reader the {@link BinaryReader} containing the serialized packet data
     * @return a new {@link Packet} instance of type {@code T}
     * @throws IOException if an I/O error occurs whilst reading from the stream, possibly due to
     * the given data being malformed
     */
    T deserialize(BinaryReader reader) throws IOException;
}
