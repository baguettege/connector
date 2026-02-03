package io.github.bagu.connector.codec;

import io.github.bagu.connector.packet.Packet;
import io.github.bagu.connector.packet.PacketReader;
import io.github.bagu.connector.packet.PacketWriter;

import java.io.IOException;

/**
 * Defines the serialization and deserialization logic for a single {@link Packet} type.
 * <p>
 * Each concrete packet class needs a corresponding {@link Codec}, registered in a {@link PacketRegistry}
 * alongside a unique integer id. Implementations must read and write fields in the
 * <strong>same order</strong>.
 *
 * @param <T> the {@link Packet} type this codec handles
 */
public interface Codec<T extends Packet> {
    /**
     * Serializes a packet into a given {@link PacketWriter}. The packet id is written by the
     * framework before the method is called, so only the packet's own fields should be written.
     *
     * @param packet the packet to encode
     * @param writer the {@link PacketWriter} to serialize this packet to
     * @throws IOException if an I/O error occurs
     */
    void encode(T packet, PacketWriter writer) throws IOException;

    /**
     * Deserializes a packet from a given {@link PacketReader}. The packet id has already been consumed
     * by the framework, so only the packet's own fields should be read, in the <strong>same order</strong>
     * as {@link #encode(Packet, PacketWriter)}.
     *
     * @param reader the {@link PacketReader} to deserialize this packet from
     * @return the reconstructed packet
     * @throws IOException if an I/O error occurs, or the payload is malformed
     */
    T decode(PacketReader reader) throws IOException;
}
