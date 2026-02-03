package io.github.bagu.connector.connection;

/**
 * Callback invoked when a {@link ConnectionSession} is closed.
 * <p>
 * This functional interface is used so that the user can act upon a session's closure.
 */
@FunctionalInterface
public interface DisconnectHandler {
    /**
     * Handles a disconnect. Called after the session has been fully shut down.
     *
     * @param reason a human-readable explanation for the disconnection
     * @param session the {@link ConnectionSession} that was closed
     */
    void handle(String reason, ConnectionSession session);
}
