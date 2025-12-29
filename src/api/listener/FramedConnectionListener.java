package api.listener;

import api.connection.FramedConnection;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;

/**
 * A {@link Listener} implementation that accepts incoming TCP connections and wraps them in
 * {@link FramedConnection} instances.
 *
 * <p>
 *     Internally, this class uses a {@link ServerSocket} bound to a specified port and blocks until
 *     a connection is made.
 * </p>
 */

public class FramedConnectionListener implements Listener<FramedConnection> {
    private final ServerSocket serverSocket;

    /**
     * Constructs a new {@link FramedConnectionListener} on a specified port.
     *
     * @param port port to listen on
     * @throws IOException if any I/O error occurs whilst opening the underlying {@link ServerSocket}
     */
    public FramedConnectionListener(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
    }

    /**
     * Waits until an incoming connection is made and returns a new {@link FramedConnection} representing the connection.
     * <p>
     *     May block indefinitely unless a timeout is set.
     * </p>
     *
     * @return the new {@link FramedConnection} wrapping the accepted {@link Socket}
     * @throws IOException if any I/O error occurs whilst waiting for a connection
     */
    @Override
    public FramedConnection accept() throws IOException {
        Socket socket = serverSocket.accept();
        return new FramedConnection(socket);
    }

    /**
     * Closes the listener, refusing any further connections.
     * <p>
     *     Internally, this closes the underlying {@link ServerSocket}.
     * </p>
     *
     * @throws IOException if an I/O error occurs whilst closing the {@link ServerSocket}
     */
    @Override
    public void close() throws IOException {
        serverSocket.close();
    }

    /**
     * Configures the underlying {@link ServerSocket} to timeout in a specified amount of milliseconds whilst
     * blocking on an {@link #accept()} call.
     * <p>
     *     A value of {@code 0} will disable timeouts.
     * </p>
     *
     * @param millis length of time before timeout in ms
     * @throws SocketException if an error occurs whilst setting the timeout
     */
    public void setAcceptTimeout(int millis) throws SocketException {
        serverSocket.setSoTimeout(millis);
    }

    /**
     * Returns the local {@link SocketAddress} that the underlying {@link ServerSocket} is bound to.
     *
     * @return the local {@link SocketAddress} of the {@link ServerSocket}
     */
    public SocketAddress getSocketAddress() {
        return serverSocket.getLocalSocketAddress();
    }
}
