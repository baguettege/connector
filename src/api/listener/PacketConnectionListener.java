package api.listener;

import api.connection.PacketConnection;
import api.connection.FramedConnection;
import api.packet.PacketFactory;

import java.io.IOException;
import java.net.SocketException;

/**
 * A {@link Listener} implementation that decorates {@link FramedConnectionListener} to produce fully configured {@link PacketConnection} instances.
 * <p>
 *     This listener blocks until an incoming {@link FramedConnection} is made by the underlying
 *     {@link FramedConnectionListener}. Once accepted, the connection is automatically configured with:
 *     <li>a socket read timeout (default {@code 0})</li>
 *     <li>a maximum packet length (default 4MiB)</li>
 * </p>
 *
 * The {@link FramedConnection} is then wrapped in a {@link PacketConnection} using a provided {@link PacketFactory}.
 */

public class PacketConnectionListener implements Listener<PacketConnection> {
    private final FramedConnectionListener framedConnectionListener;
    private final PacketFactory packetFactory;

    private volatile int timeout = 0;
    private volatile int maxPacketLen = 4 * 1024 * 1024;

    /**
     * Constructs a {@link PacketConnectionListener} that wraps a {@link FramedConnectionListener} and produces
     * {@link PacketConnection}s using a given {@link PacketFactory}.
     *
     * @param framedConnectionListener pre-existing listener
     * @param packetFactory factory to configure {@link PacketConnection}s with
     */
    public PacketConnectionListener(
            FramedConnectionListener framedConnectionListener,
            PacketFactory packetFactory
    ) {
        this.framedConnectionListener = framedConnectionListener;
        this.packetFactory = packetFactory;
    }

    /**
     * Waits until an incoming connection is made, configures the underlying {@link FramedConnection} with the specified
     * socket timeout and maximum packet length (0 and 4MiB by default), and returns a new
     * {@link PacketConnection} instance.
     * <p>
     *     This may block indefinitely unless a timeout has been set.
     * </p>
     *
     * @return new {@link PacketConnection} instance
     * @throws IOException if any I/O error occurs whilst accepting
     */
    @Override
    public PacketConnection accept() throws IOException {
        FramedConnection framedConnection = framedConnectionListener.accept();

        framedConnection.setSoTimeout(timeout);
        framedConnection.setMaxPacketLength(maxPacketLen);

        return new PacketConnection(
                framedConnection,
                packetFactory
        );
    }

    /**
     * Closes the listener, refusing any further connections.
     *
     * @throws IOException if any I/O error occurs whilst closing
     */
    @Override
    public void close() throws IOException {
        framedConnectionListener.close();
    }

    /**
     * Configures the underlying {@link FramedConnectionListener} to timeout after a specified amount of time
     * whilst blocking on an {@code accept()} call.
     * <p>
     *     This does not affect accepted {@link PacketConnection}s.
     * </p>
     *
     * @param millis time in ms before timeout
     * @return the current instance
     * @throws SocketException if the timeout cannot be set
     */
    public PacketConnectionListener setAcceptTimeout(int millis) throws SocketException {
        framedConnectionListener.setAcceptTimeout(millis);
        return this;
    }

    /**
     * Configures {@link PacketConnection}s created by this listener to timeout after a specified length of time whilst
     * blocking on a {@code read()} call.
     * <p>
     *     {@code 0} by default.
     * </p>
     * <p>
     *     This does not affect the underlying {@link FramedConnectionListener}, only accepted {@link PacketConnection}s.
     * </p>
     *
     * @param millis time in ms, {@code 0} for no timeout
     * @return the current instance
     */
    public PacketConnectionListener withReadTimeout(int millis) {
        if (millis < 0)
            throw new IllegalArgumentException("Timeout cannot be < 0");
        this.timeout = millis;
        return this;
    }

    /**
     * Configures {@link PacketConnection}s created by this listener made to reject {@code read()} and {@code write()} operations involving
     * a byte array larger than the specified length.
     * <p>
     *     4MiB by default.
     * </p>
     *
     * @param len maximum packet size in bytes, {@code -1} for none
     * @return the current instance
     */
    public PacketConnectionListener withMaxPacketLength(int len) {
        if (len < -1)
            throw new IllegalArgumentException("Max packet length cannot be less than -1");
        this.maxPacketLen = len;
       return this;
    }
}
