package io.github.bagu.connector.connection;

import io.github.bagu.connector.packet.Packet;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Manages the lifecycle of a single {@link Packet} {@link Connection}, including its background
 * send and receive threads, packet dispatching, and orderly shutdown.
 * <p>
 * This session will close automatically on any {@link IOException} thrown during its lifecycle,
 * with the reason {@code exception.toString()}, and the specified {@link DisconnectHandler} will be
 * invoked on session close.
 * <p>
 * All methods are thread-safe.
 *
 * @see Connection
 * @see DisconnectHandler
 * @see PacketDispatcher
 */
public final class ConnectionSession implements AutoCloseable {
    private final Connection<Packet> connection;
    private final DisconnectHandler disconnectHandler;
    private final PacketDispatcher dispatcher;

    private final BlockingQueue<Packet> sendQueue = new LinkedBlockingQueue<>();
    private Thread sendThread;
    private Thread receiveThread;

    private volatile boolean running = false;

    /**
     * Constructs a new {@link ConnectionSession} with the specified properties.
     *
     * @param connection the {@link Packet} {@link Connection} used for I/O
     * @param disconnectHandler the {@link DisconnectHandler} invoked on session close
     * @param dispatcher the {@link PacketDispatcher} to route received packets
     * @throws NullPointerException if any parameter is null
     */
    public ConnectionSession(
            Connection<Packet> connection,
            DisconnectHandler disconnectHandler,
            PacketDispatcher dispatcher
    ) {
        this.connection = Objects.requireNonNull(connection);
        this.disconnectHandler = Objects.requireNonNull(disconnectHandler);
        this.dispatcher = Objects.requireNonNull(dispatcher);
    }

    /**
     * Enqueues a packet for asynchronous transmission, which will be written in FIFO order.
     * <p>
     * This method returns immediately and is thread-safe.
     *
     * @param packet the {@link Packet} to send
     * @throws IllegalStateException if the session is not running
     * @throws NullPointerException if the packet is null
     */
    public void send(Packet packet) {
        Objects.requireNonNull(packet);
        synchronized (this) {
            if (running) {
                sendQueue.add(packet);
            } else {
                throw new IllegalStateException("Session is not running");
            }
        }
    }

    /**
     * Send method ran on a designated thread. Constantly takes enqueued packets and writes them
     * to the connection.
     */
    private void sendLoop() {
        try {
            while (running) {
                Packet packet = sendQueue.take();
                connection.send(packet);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            close(e.toString());
        }
    }

    /**
     * Receive method ran on a designated thread. Constantly reads packets from the connection
     * and dispatches them.
     */
    private void receiveLoop() {
        try {
            while (running) {
                Packet packet = connection.receive();
                dispatcher.dispatch(packet, this);
            }
        } catch (IOException e) {
            close(e.toString());
        }
    }

    /**
     * Starts the send and receive background threads, activating the session.
     * <p>
     * This method is idempotent whilst the session is running, however will throw a {@link IllegalStateException}
     * if the session is not running and has previously been closed.
     *
     * @throws IllegalStateException if the session has previously been closed.
     */
    public void start() {
        synchronized (this) {
            if (running) {
                return;
            } else if (sendThread != null || receiveThread != null) {
                throw new IllegalStateException("Unable to start session more than once");
            }

            running = true;

            sendThread = new Thread(this::sendLoop, "Send-thread-" + System.identityHashCode(this));
            receiveThread = new Thread(this::receiveLoop, "Receive-thread-" + System.identityHashCode(this));

            sendThread.start();
            receiveThread.start();
        }
    }

    /**
     * Shuts down the session with an explicit reason. Closes the underlying connection, joins both I/O
     * threads, clears the send queue, and invokes the {@link DisconnectHandler}.
     * <p>
     * This method is thread-safe and idempotent.
     *
     * @param reason a human-readable description of why the session was closed, which is passed
     *               to the {@link DisconnectHandler}
     * @throws NullPointerException if the reason is null
     */
    public void close(String reason) {
        Objects.requireNonNull(reason);
        synchronized (this) {
            if (!running) return;
            running = false;
        }

        try {
            connection.close();
        } catch (IOException ignored) {}

        if (Thread.currentThread() != sendThread) {
            try {
                sendThread.interrupt();
                sendThread.join();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        if (Thread.currentThread() != receiveThread) {
            try {
                receiveThread.join();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        sendQueue.clear();
        disconnectHandler.handle(reason, this);
    }

    /**
     * Shuts down the session with no reason provided.
     */
    @Override
    public void close() {
        close("No reason provided");
    }

    /**
     * Returns whether the session is currently active.
     *
     * @return {@code true} if running and not yet closed
     */
    public boolean isRunning() {
        return running;
    }

    @Override
    public String toString() {
        return "ConnectionSession{" +
                "running=" + running +
                ", dispatcher=" + dispatcher +
                ", connection=" + connection +
                '}';
    }
}
