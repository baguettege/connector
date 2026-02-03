package io.github.bagu.connector.codec;

import io.github.bagu.connector.exception.codec.EncodingException;
import io.github.bagu.connector.packet.Packet;
import io.github.bagu.connector.packet.PacketWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Encodes {@link Packet} objects into {@code byte[]} payloads by writing the
 * packet's id followed by its fields, via the registered {@link Codec}.
 *
 * @see Packet
 * @see PacketRegistry
 * @see Codec
 * @see PacketDecoder
 */
public final class PacketEncoder {
    private final PacketRegistry registry;

    /**
     * Constructs a {@link PacketEncoder} using the specified packet registry.
     *
     * @param registry the {@link PacketRegistry} used to resolve packet ids and codecs
     * @throws NullPointerException if the registry is null
     */
    public PacketEncoder(PacketRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    /**
     * Encodes a packet into a byte array (id + payload).
     *
     * @param packet the {@link Packet} to encode
     * @return the encoded byte array
     * @throws IOException if an I/O error occurs
     * @throws EncodingException if the packet's class is not registered
     * @throws NullPointerException if the packet is null
     */
    public byte[] encode(Packet packet) throws IOException {
        Objects.requireNonNull(packet);
        Integer id = registry.getId(packet.getClass());
        if (id == null) {
            throw new EncodingException("No id exists for packet with class \"" +
                    packet.getClass().getName() + "\" in registry " + registry);
        }

        Codec<Packet> codec = registry.getCodec(id);
        if (codec == null) {
            throw new AssertionError("No codec exists for packet with class \"" +
                    packet.getClass().getName() + " and id " + id + " in registry " + registry);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketWriter writer = new PacketWriter(out);

        writer.writeInt(id);
        codec.encode(packet, writer);

        return out.toByteArray();
    }

    @Override
    public String toString() {
        return "PacketEncoder{" +
                "registry=" + registry +
                '}';
    }
}
