package api.packet;

import exceptions.packet.PacketRegisterException;
import exceptions.packet.UnknownPacketException;
import api.binary.BinaryReader;

import java.io.IOException;
import java.util.HashMap;

/**
 * Factory used for the registration and deserialization of {@link Packet}s.
 */

public class PacketFactory {

    /**
     * Maps packet ids to their deserializer method.
     */
    private final HashMap<Integer, PacketDeserializer<? extends Packet>> registry = new HashMap<>();

    /**
     * Constructs a new {@link PacketFactory} with the specified {@link PacketType}s.
     * <p>
     *     An example:
     *     <pre>
     *         {@code         new PacketFactory(
     *                 new PacketType<YourPacket>(YourPacket.type.id(), YourPacket.type.deserializer())
     *         );}
     *     </pre>
     * </p>
     *
     * @param packetTypes packet types to register
     */
    @SafeVarargs
    public PacketFactory(PacketType<? extends Packet>... packetTypes) {
        for (PacketType<? extends Packet> type : packetTypes) {
            int id = type.id();
            if (registry.get(id) != null)
                throw new PacketRegisterException("Packet with id " + id + " already registered");
            registry.put(id, type.deserializer());
        }
    }

    /**
     * Creates a new {@link Packet} instance corresponding to the given serialized packet byte array.
     * <p>
     *     The serialized byte array must include the packet's id first, in the format {@code [id][data][data]...}.
     * </p>
     * <p>
     *     The given byte array should be the exact same one produced from calling {@link Packet}'s {@code .serialize()}
     *     method.
     * </p>
     *
     * @param serialized serialized packet byte array
     * @return a new {@link Packet} instance with the corresponding data to the byte array
     * @throws UnknownPacketException if the packet id is unregistered
     * @throws IOException if an I/O error occurs whilst reading from the stream, possibly due to
     * the given data being malformed
     */
    public Packet create(byte[] serialized) throws IOException {
        BinaryReader reader = new BinaryReader(serialized);
        int id = reader.readInt();

        PacketDeserializer<? extends Packet> deserializer = registry.get(id);
        if (deserializer == null)
            throw new UnknownPacketException(id);

        return deserializer.deserialize(reader);
    }
}
