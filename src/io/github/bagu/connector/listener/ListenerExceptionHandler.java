package io.github.bagu.connector.listener;

import java.io.IOException;

/**
 * Callback invoked by a {@link ConnectionListener} when an {@link IOException} occurs whilst
 * accepting a connection. Exceptions handled here do not terminate the listener's
 * accept loop.
 */
@FunctionalInterface
public interface ListenerExceptionHandler {
    /**
     * Handles an {@link IOException} thrown. Called when an {@link IOException} occurs in the listener's accept loop.
     *
     * @param exception the exception that was caught
     * @param listener the listener that caught the exception
     */
    void handle(IOException exception, ConnectionListener listener);
}
