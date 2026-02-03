package io.github.bagu.connector.connection;

import io.github.bagu.connector.codec.PacketRegistry;

import java.io.IOException;
import java.net.Socket;
import java.util.Objects;

/**
 * Factory responsible for assembling fully configured {@link ConnectionContext}s from a raw {@link Socket}.
 * <p>
 * Instances are immutable after construction are safe to reuse across multiple threads.
 *
 * @see ConnectionContext
 * @see ConnectionSession
 * @see PacketRegistry
 * @see DisconnectHandler
 * @see PacketDispatcher
 */
public final class ConnectionFactory {
    private final PacketRegistry registry;
    private final DisconnectHandler disconnectHandler;
    private final PacketDispatcher dispatcher;
    private final int maxPacketLength;

    /**
     * Constructs a new {@link ConnectionFactory} with the specified properties to use per
     * connection created.
     *
     * @param registry the {@link PacketRegistry} to encode and decode packets
     * @param disconnectHandler the {@link DisconnectHandler} to handle closed connections
     * @param dispatcher the {@link PacketDispatcher} to route incoming packets
     * @param maxPacketLength the maximum allowed packet size in bytes, must be positive
     * @throws IllegalArgumentException if {@code maxPacketLength} is negative
     * @throws NullPointerException if any parameter is null
     */
    public ConnectionFactory(
            PacketRegistry registry,
            DisconnectHandler disconnectHandler,
            PacketDispatcher dispatcher,
            int maxPacketLength
    ) {
        this.registry = Objects.requireNonNull(registry);
        this.disconnectHandler = Objects.requireNonNull(disconnectHandler);
        this.dispatcher = Objects.requireNonNull(dispatcher);

        if (maxPacketLength < 0)
            throw new IllegalArgumentException("Max packet length < 0: " + maxPacketLength);
        this.maxPacketLength = maxPacketLength;
    }

    /**
     * Creates a new {@link ConnectionContext} using a pre-existing {@link Socket}.
     * <p>
     * The returned session is not started automatically.
     *
     * @param socket the pre-existing socket
     * @return a new {@link ConnectionContext}
     * @throws IOException if an I/O error occurs
     */
    public ConnectionContext create(Socket socket) throws IOException {
        TCPConnection tcpConn = new TCPConnection(socket, maxPacketLength);
        PacketConnection packetConn = new PacketConnection(registry, tcpConn, maxPacketLength);
        ConnectionSession connSession = new ConnectionSession(
                packetConn,
                disconnectHandler,
                dispatcher
        );

        return new ConnectionContext(
                connSession,
                socket.getRemoteSocketAddress(),
                socket.getLocalSocketAddress()
        );
    }

    /**
     * Opens a new {@link Socket} to the given host and port, and returns a {@link ConnectionContext} for it.
     * <p>
     * The returned session is not started automatically.
     *
     * @param host the host of the remote endpoint
     * @param port the port
     * @return a new {@link ConnectionContext}
     * @throws IOException if an I/O error occurs
     */
    public ConnectionContext create(String host, int port) throws IOException {
        return create(new Socket(host, port));
    }

    @Override
    public String toString() {
        return "ConnectionFactory{" +
                "registry=" + registry +
                ", dispatcher=" + dispatcher +
                ", maxPacketLength=" + maxPacketLength +
                '}';
    }
}
