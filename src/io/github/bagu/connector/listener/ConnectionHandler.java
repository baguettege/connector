package io.github.bagu.connector.listener;

import io.github.bagu.connector.connection.ConnectionContext;

/**
 * Callback invoked by a {@link ConnectionListener} for each newly accepted connection.
 * <p>
 * This functional interface exists so that a user can act upon a new connection made.
 */
@FunctionalInterface
public interface ConnectionHandler {
    /**
     * Handles a new connection made. Called when a new connection has been accepted.
     *
     * @param context the {@link ConnectionContext} for the new connection
     * @param listener the {@link ConnectionListener} that accepted this connection
     */
    void handle(ConnectionContext context, ConnectionListener listener);
}
