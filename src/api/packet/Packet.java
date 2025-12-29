package api.packet;

import api.binary.BinaryWriter;

import java.io.IOException;

/**
 * Represents a packet sent over a network.
 *
 * <p>
 *     Implementations must declare a {@code public static final PacketType<YourPacket> type}
 *     variable, in order for them to be correctly
 *     registered into {@link PacketFactory}s to allow for serialization and deserialization of {@link Packet}s.
 * </p>
 *
 * <p>
 *     An example of an implementation:
 *     <pre>
 *         {@code public class MessagePacket implements Packet {
 *     public static final PacketType<MessagePacket> type =
 *             new PacketType<>(
 *                     0,
 *                     reader -> new MessagePacket(
 *                             reader.readUTF8()
 *                     )
 *                     );
 *
 *     public final String message;
 *
 *     public MessagePacket(String message) {
 *         this.message = message;
 *     }
 *
 *     @Override
 *     public PacketType<MessagePacket> getType() {
 *         return type;
 *     }
 *
 *     @Override
 *     public byte[] serialize() throws IOException {
 *         BinaryWriter writer = new BinaryWriter();
 *         writer.writeInt(type.id());
 *         writer.writeUTF8(message);
 *         return writer.toByteArray();
 *     }
 * }}
 *     </pre>
 *     In this example, {@code 0} is the packet's id, and the {@link PacketDeserializer} is a lambda method
 *     to create a new {@link Packet} instance from the given data within the {@code reader}.
 * </p>
 *
 * <p>
 *     Packet ids must be unique to allow for differentiation within {@link PacketFactory}s.
 * </p>
 */

public interface Packet {

    /**
     * Returns the {@link PacketType} of the packet, allowing for access to the packet's {@code id} and its {@link PacketDeserializer}.
     *
     * @return the {@link PacketType} of the packet
     */
    PacketType<? extends Packet> getType();

    /**
     * Serializes the packet's data into a byte array.
     * <p>
     *     Implementations must return a byte array in the format {@code [id][data][data]...}, so that
     *     the receiving end can reconstruct the packet. This is done by writing the {@code int} id at the beginning
     *     of the byte array, and writing the rest of the data (fields) of the packet. The recommended way to do this is
     *     to use the {@link BinaryWriter} class, as it allows for symmetrical serialization and deserialization of
     *     primitive data types (and {@link String}s encoded in {@code UTF-8}), with automatic length-prefixing.
     * </p>
     * <p>
     *     An example implementation:
     *     <pre>
     *         {@code     @Override
     *     public byte[] serialize() throws IOException {
     *         BinaryWriter writer = new BinaryWriter();
     *         writer.writeInt(type.id());
     *         writer.writeUTF8(message);
     *         return writer.toByteArray();
     *     }}
     *     </pre>
     *     In this example, the packet's id is written first, then its field {@code message} is written, and the result
     *     is returned. This allows for the receiving end's {@link PacketFactory} to read the id, instantiate the correct
     *     {@link Packet} and read the correct data into the constructor.
     * </p>
     *
     * @return serialized byte array of the packet
     * @throws IOException if any I/O error occurs whilst serializing
     */
    byte[] serialize() throws IOException;
}
