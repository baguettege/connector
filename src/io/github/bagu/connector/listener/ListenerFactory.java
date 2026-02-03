package io.github.bagu.connector.listener;

import io.github.bagu.connector.connection.ConnectionFactory;

import java.util.Objects;

/**
 * Factory that produces pre-configured {@link ConnectionListener} instances, sharing the
 * same set of handlers and connection factories.
 *
 * @see ConnectionHandler
 * @see ConnectionListener
 * @see ListenerExceptionHandler
 * @see ConnectionFactory
 */
public final class ListenerFactory {
    private final ConnectionFactory connectionFactory;
    private final ListenerExceptionHandler exceptionHandler;
    private final ConnectionHandler connectionHandler;

    /**
     * Constructs a {@link ListenerFactory} with the specified properties to use per
     * listener created.
     *
     * @param connectionFactory the {@link ConnectionFactory} to create connection instances
     * @param exceptionHandler the {@link ListenerExceptionHandler} to handle exceptions
     * @param connectionHandler the {@link ConnectionHandler} to handle accepted connections
     * @throws NullPointerException if any parameter is null
     */
    public ListenerFactory(
            ConnectionFactory connectionFactory,
            ListenerExceptionHandler exceptionHandler,
            ConnectionHandler connectionHandler
    ) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
        this.exceptionHandler = Objects.requireNonNull(exceptionHandler);
        this.connectionHandler = Objects.requireNonNull(connectionHandler);
    }

    /**
     * Creates a new {@link ConnectionListener}.
     * <p>
     * The returned listener is not started automatically.
     *
     * @return a new {@link ConnectionListener}
     */
    public ConnectionListener create() {
        return new ConnectionListener(
                connectionFactory,
                exceptionHandler,
                connectionHandler
        );
    }

    @Override
    public String toString() {
        return "ListenerFactory{" +
                "connectionFactory=" + connectionFactory +
                '}';
    }
}
