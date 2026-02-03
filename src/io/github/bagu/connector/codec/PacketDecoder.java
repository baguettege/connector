package io.github.bagu.connector.codec;

import io.github.bagu.connector.exception.codec.DecodingException;
import io.github.bagu.connector.packet.Packet;
import io.github.bagu.connector.packet.PacketReader;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Decodes a {@code byte[]} payload into a {@link Packet} by reading the id and delegating
 * to the registered {@link Codec}.
 *
 * @see Packet
 * @see PacketRegistry
 * @see Codec
 * @see PacketEncoder
 */
public final class PacketDecoder {
    private final PacketRegistry registry;
    private final int maxPacketLength;

    /**
     * Constructs a {@link PacketDecoder} using the specified packet registry.
     *
     * @param registry the {@link PacketRegistry} used to resolve packet ids to codecs
     * @param maxPacketLength the maximum allowed packet size in bytes, must be positive
     * @throws IllegalArgumentException if {@code maxPacketLength} is negative
     * @throws NullPointerException if the registry is null
     */
    public PacketDecoder(PacketRegistry registry, int maxPacketLength) {
        this.registry = Objects.requireNonNull(registry);
        if (maxPacketLength < 0)
            throw new IllegalArgumentException("Max packet length < 0: " + maxPacketLength);
        this.maxPacketLength = maxPacketLength;
    }

    /**
     * Decodes a byte array into a {@link Packet}.
     *
     * @param data the byte array
     * @return the decoded packet
     * @throws IOException if an I/O error occurs, or the data is malformed
     * @throws DecodingException if no codec is registered for the id obtained in the given byte array
     * @throws NullPointerException if the data is null
     */
    public Packet decode(byte[] data) throws IOException {
        Objects.requireNonNull(data);
        PacketReader reader = new PacketReader(new ByteArrayInputStream(data), maxPacketLength);
        int id = reader.readInt();

        Codec<Packet> codec = registry.getCodec(id);
        if (codec == null) {
            throw new DecodingException("No codec exists for packet with id " + id + " in registry " + registry);
        }

        return codec.decode(reader);
    }

    @Override
    public String toString() {
        return "PacketDecoder{" +
                "registry=" + registry +
                ", maxPacketLength=" + maxPacketLength +
                '}';
    }
}
