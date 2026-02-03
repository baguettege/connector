package io.github.bagu.connector.connection;

import io.github.bagu.connector.codec.PacketDecoder;
import io.github.bagu.connector.codec.PacketEncoder;
import io.github.bagu.connector.codec.PacketRegistry;
import io.github.bagu.connector.packet.Packet;

import java.io.IOException;
import java.util.Objects;

/**
 * A {@link Connection} that encodes and decodes {@link Packet} objects over an underlying
 * {@code byte[]} {@link Connection}.
 * <p>
 * This class is not thread-safe and requires the underlying connection to be thread-safe,
 * or this class to be used in a thread-safe manner.
 *
 * @see Packet
 * @see PacketRegistry
 * @see Connection
 */
public final class PacketConnection implements Connection<Packet> {
    private final Connection<byte[]> connection;
    private final PacketEncoder encoder;
    private final PacketDecoder decoder;

    /**
     * Constructs a new {@link PacketConnection} with the specified properties.
     *
     * @param registry the {@link PacketRegistry} to use for encoding and decoding
     * @param connection the underlying {@code byte[]} {@link Connection}
     * @param maxPacketLength the maximum allowed packet size in bytes, must be positive
     * @throws IllegalArgumentException if {@code maxPacketLength} is negative
     * @throws NullPointerException if any parameter is null
     */
    public PacketConnection(
            PacketRegistry registry,
            Connection<byte[]> connection,
            int maxPacketLength
    ) {
        this.connection = Objects.requireNonNull(connection);
        Objects.requireNonNull(registry);
        this.encoder = new PacketEncoder(registry);
        this.decoder = new PacketDecoder(registry, maxPacketLength);
    }

    /**
     * Encodes and sends a packet over the underlying connection.
     *
     * @param data the {@link Packet} to send
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void send(Packet data) throws IOException {
        byte[] encoded = encoder.encode(data);
        connection.send(encoded);
    }

    /**
     * Receives and decodes a packet from the underlying connection.
     * <p>
     * Will block until a full packet is available.
     *
     * @return the decoded {@link Packet}
     * @throws IOException if an I/O error occurs
     */
    @Override
    public Packet receive() throws IOException {
        byte[] encoded = connection.receive();
        return decoder.decode(encoded);
    }

    /**
     * Closes the underlying connection.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        connection.close();
    }

    /**
     * Returns whether the underlying connection has been closed.
     *
     * @return {@code true} if closed, otherwise {@code false}
     */
    @Override
    public boolean isClosed() {
        return connection.isClosed();
    }

    @Override
    public String toString() {
        return "PacketConnection{" +
                "connection=" + connection +
                '}';
    }
}
