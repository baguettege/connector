package io.github.bagu.connector.listener;

import io.github.bagu.connector.connection.ConnectionContext;
import io.github.bagu.connector.connection.ConnectionFactory;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Objects;

/**
 * A TCP server that listens on a port and produces a {@link ConnectionContext} for each incoming
 * connection.
 * <p>
 * Each accepted connection is handled to the configured {@link ConnectionHandler}. Any {@link IOException}
 * during accept or context creation is forwarded to the {@link ListenerExceptionHandler} without
 * terminating the accept loop. Exceptions thrown during shutdown are ignored and not handled.
 * <p>
 * A listener can only be started once. All methods are thread-safe.
 *
 * @see ConnectionFactory
 * @see ListenerExceptionHandler
 * @see ConnectionHandler
 */
public final class ConnectionListener implements Closeable {
    private final ConnectionFactory connectionFactory;
    private final ListenerExceptionHandler exceptionHandler;
    private final ConnectionHandler connectionHandler;

    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private Thread listenThread;

    /**
     * Constructs a new {@link ConnectionListener} with the specified properties.
     *
     * @param connectionFactory the factory used to wrap each accepted socket
     * @param exceptionHandler the handler invoked on I/O errors during accept
     * @param connectionHandler the handler invoked for each new connection
     * @throws NullPointerException if any parameter is null
     */
    public ConnectionListener(
            ConnectionFactory connectionFactory,
            ListenerExceptionHandler exceptionHandler,
            ConnectionHandler connectionHandler
    ) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
        this.exceptionHandler = Objects.requireNonNull(exceptionHandler);
        this.connectionHandler = Objects.requireNonNull(connectionHandler);
    }

    /**
     * Method ran on a designated thread, constantly accepting new connections and wrapping them in
     * a context. Exceptions thrown during shutdown are swallowed.
     */
    private void loop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                ConnectionContext context = connectionFactory.create(socket);
                connectionHandler.handle(context, this);
            } catch (SocketException e) {
                if (running) {
                    exceptionHandler.handle(e, this);
                } else {
                    // ignore when closing
                    break;
                }
            } catch (IOException e) {
                exceptionHandler.handle(e, this);
            }
        }
    }

    /**
     * Binds to the specific port and starts accepting connections.
     * <p>
     * This method is idempotent whilst running, but will throw a {@link IllegalStateException}
     * if called once the listener has been closed.
     *
     * @param port the TCP port to listen on, if 0 will set to any valid port
     * @throws IOException if the server socket cannot be bound
     * @throws IllegalStateException if the listener has previously been closed
     * @throws IllegalArgumentException if the port is out of range
     */
    public void start(int port) throws IOException {
        if (port < 0 || port > 0xFFFF)
            throw new IllegalArgumentException("Port out of range: " + port);

        synchronized (this) {
            if (running) {
                return;
            } else if (serverSocket != null || listenThread != null) {
                throw new IllegalStateException("Unable to start listener more than once");
            }
            running = true;

            serverSocket = new ServerSocket(port);
            listenThread = new Thread(this::loop, "Connection-listener-" + System.identityHashCode(this));
            listenThread.start();
        }
    }

    /**
     * Stops the listener and releases the server socket. Joins the listener thread
     * before returning.
     * <p>
     * This method is idempotent and thread-safe.
     *
     * @throws IOException if an I/O error occurs whilst closing the server socket
     */
    @Override
    public void close() throws IOException {
        synchronized (this) {
            if (!running) return;
            running = false;

            serverSocket.close();

            try {
                listenThread.join();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Returns whether the listener is currently accepting connections.
     *
     * @return {@code true} if started and not yet closed, otherwise {@code false}
     */
    public boolean isRunning() {
        return running;
    }

    @Override
    public String toString() {
        return "ConnectionListener{" +
                "running=" + running +
                ", connectionFactory=" + connectionFactory +
                ", localPort=" + serverSocket.getLocalPort() +
                '}';
    }
}
