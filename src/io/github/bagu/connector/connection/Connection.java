package io.github.bagu.connector.connection;

import java.io.Closeable;
import java.io.IOException;

/**
 * Generic, bidirectional transport abstraction for sending and receiving values of type {@code T}.
 *
 * @param <T> the type of data transferred by this connection.
 */
public interface Connection<T> extends Closeable {
    /**
     * Sends a unit of data to the remote endpoint.
     *
     * @param data the value to send
     * @throws IOException if an I/O error occurs
     */
    void send(T data) throws IOException;

    /**
     * Receives a unit of data from the remote endpoint.
     *
     * @return the received value
     * @throws IOException if an I/O error occurs
     */
    T receive() throws IOException;

    /**
     * Closes this connection.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override void close() throws IOException;

    /**
     * Returns whether this connection has been closed.
     *
     * @return {@code true} if closed, otherwise {@code false}
     */
    boolean isClosed();
}
