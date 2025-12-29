package api.connection;

import java.io.IOException;
import java.net.SocketAddress;

/**
 * Represents a connection to something, usually a socket.
 *
 * @param <T> the type of data that is read and written to the connection
 */

public interface Connection<T> extends AutoCloseable {

    /**
     * Reads data from the connection and returns the result.
     *
     * @return read data
     * @throws IOException if an I/O error occurs
     */
    T read() throws IOException;

    /**
     * Writes data to the connection.
     *
     * @param data data to write
     * @throws IOException if an I/O error occurs
     */
    void write(T data) throws IOException;

    /**
     * Closes the connection, indicated by {@link AutoCloseable}.
     */
    @Override void close() throws IOException;

    /**
     * Returns whether the connection is open or closed.
     *
     * @return {@code true} if opened, otherwise {@code false}
     */
    boolean isRunning();

    /**
     * Returns the local address of the connection, or null if unknown.
     */
    default SocketAddress getLocalSocketAddress() {
        return null;
    }

    /**
     * Returns the remote address of the connection, or null if unknown.
     */
    default SocketAddress getRemoteSocketAddress() {
        return null;
    }
}
