package api.packet;

/**
 * Data container used to store information about a given {@link Packet} for serialization and deserialization.
 *
 * @param id unique id of the packet
 * @param deserializer a static method/lambda within the {@link Packet} implementation, which takes a {@link api.binary.BinaryReader}
 *                     and produces a packet of type {@code T} corresponding to the serialized packet data within the reader
 * @param <T> the packet implementation
 */

public record PacketType<T extends Packet>(
        int id,
        PacketDeserializer<T> deserializer
) {
}
