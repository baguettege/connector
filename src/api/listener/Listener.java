package api.listener;

import api.connection.Connection;

import java.io.IOException;

/**
 * Represents a connection listener.
 *
 * @param <T> the type of connection that this listener accepts
 */

public interface Listener<T extends Connection<?>> extends AutoCloseable {

    /**
     * Waits until an incoming connection is made and returns an instance representing the connection of type {@code T}.
     * <p>
     *     May block indefinitely unless a timeout is set.
     * </p>
     *
     * @return the connection instance
     * @throws IOException if any I/O error occurs whilst accepting
     */
    T accept() throws IOException;

    /**
     * Closes the listener, so no more connections can be accepted.
     *
     * @throws IOException if any I/O error occurs whilst closing
     */
    @Override void close() throws IOException;
}
