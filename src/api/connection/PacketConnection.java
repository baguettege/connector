package api.connection;

import api.packet.Packet;
import api.packet.PacketFactory;

import java.io.IOException;
import java.net.SocketAddress;

/**
 * Decorator class for a {@link Connection} that handles byte arrays.
 * <p>
 *     Provides methods for reading and writing {@link Packet} instances to and from the connection.
 * </p>
 */

public class PacketConnection implements Connection<Packet> {
    private final Connection<byte[]> byteConnection;
    private final PacketFactory packetFactory;

    /**
     * Constructs a {@link PacketConnection} by wrapping around a pre-existing {@link Connection} and
     * uses a specified {@link PacketFactory} for the reconstruction of packets.
     * <p>
     *     Ensure that the connection uses a symmetrical {@link PacketFactory}, otherwise exceptions will
     *     be thrown due to the mismatch of registered {@link Packet} instances.
     * </p>
     *
     * @param byteConnection connection that handles byte arrays
     * @param packetFactory factory to use for reconstructing packets
     */
    public PacketConnection(
            Connection<byte[]> byteConnection,
            PacketFactory packetFactory
    ) {
        this.byteConnection = byteConnection;
        this.packetFactory = packetFactory;
    }

    /**
     * Reads a byte array from the connection, deserializes it into a {@link Packet} instance
     * and returns the result.
     *
     * @return received {@link Packet}
     * @throws IOException if any I/O error occurs whilst reading, the received packet id is not registered within the
     * given {@link PacketFactory}, or the received byte array is malformed for the expected {@link Packet} instance.
     */
    @Override
    public Packet read() throws IOException {
        byte[] serialized = byteConnection.read();
        return packetFactory.create(serialized);
    }

    /**
     * Serializes a given {@link Packet} instance into a byte array and writes it to the connection.
     *
     * @param packet packet to write
     * @throws IOException if any I/O error occurs whilst writing
     */
    @Override
    public void write(Packet packet) throws IOException {
        byte[] serialized = packet.serialize();
        byteConnection.write(serialized);
    }

    /**
     * Closes the connection.
     * <p>
     *     This method is thread-safe, and multiple calls will result them being ignored.
     * </p>
     *
     * @throws IOException if any I/O error occurs whilst closing
     */
    @Override
    public void close() throws IOException {
        byteConnection.close();
    }

    /**
     * Returns whether the connection is open or closed.
     *
     * @return {@code true} if opened, otherwise {@code false}
     */
    @Override
    public boolean isRunning() {
        return byteConnection.isRunning();
    }

    /**
     * Returns the local address of the underlying {@link Connection}, or null if unknown.
     *
     * @return remote address of the {@link Connection}
     */
    @Override
    public SocketAddress getLocalSocketAddress() {
        return byteConnection.getLocalSocketAddress();
    }

    /**
     * Returns the remote address of the underlying {@link Connection}, or null if unknown.
     *
     * @return remote address of the {@link Connection}
     */
    @Override
    public SocketAddress getRemoteSocketAddress() {
        return byteConnection.getRemoteSocketAddress();
    }
}
