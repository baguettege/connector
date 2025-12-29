package api.connection;

import exceptions.connection.InvalidPacketLengthException;
import exceptions.connection.PacketTooLargeException;

import java.io.*;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Represents a connection over a TCP socket, providing methods to read and write length-prefixed byte arrays in a thread-safe
 * way. This class wraps a {@link Socket} and provides additional functionality, such as setting maximum
 * packet lengths and socket timeouts.
 */

public class FramedConnection implements Connection<byte[]> {
    private final Socket socket;
    private final DataOutputStream dataOutputStream;
    private final DataInputStream dataInputStream;

    private final Object readLock = new Object();
    private final Object writeLock = new Object();

    private final AtomicBoolean running = new AtomicBoolean(true);

    private volatile int maxPacketLen = 4 * 1024 * 1024; // 4MiB by default

    /**
     * Constructs a {@link FramedConnection} by wrapping around a pre-existing socket.
     *
     * @param socket pre-existing socket
     * @throws IOException if any I/O error occurs whilst getting the {@link OutputStream} and {@link InputStream}
     */
    public FramedConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.dataOutputStream = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream()));
        this.dataInputStream = new DataInputStream(
                new BufferedInputStream(socket.getInputStream()));
    }

    /**
     * Constructs a {@link FramedConnection} by creating a {@link Socket} to a specified host and port.
     *
     * @param host remote host
     * @param port remote port
     * @throws IOException if any I/O error occurs whilst getting the {@link OutputStream} and {@link InputStream}, or
     * the creation of the {@link Socket}
     */
    public FramedConnection(String host, int port) throws IOException {
        this(new Socket(host, port));
    }

    /**
     * Reads a length-prefixed byte array from the connection and returns the result.
     * <p>
     *     This method is thread-safe, however may block indefinitely unless a timeout has been set.
     * </p>
     *
     * @return received byte array
     * @throws InvalidPacketLengthException if the received packet length is less than {@code 0}
     * @throws PacketTooLargeException if the received packet is larger than the maximum set packet length
     * @throws IOException if any I/O error occurs whilst reading
     */
    @Override
    public byte[] read() throws IOException {
        if (!isRunning())
            throw new IllegalStateException("Connection is closed");

        synchronized (readLock) {
            int len = dataInputStream.readInt();

            if (len < 0)
                throw new InvalidPacketLengthException(len);
            else if (maxPacketLen != -1 && len > maxPacketLen)
                throw new PacketTooLargeException(len);

            byte[] payload = new byte[len];
            dataInputStream.readFully(payload);
            return payload;
        }
    }

    /**
     * Writes a byte array to the connection by length-prefixing it.
     * <p>
     *     This method is thread-safe.
     * </p>
     *
     * @param data the byte array to write
     * @throws PacketTooLargeException if the data to write is larger than the maximum set packet length
     * @throws IOException if any I/O error occurs whilst writing
     */
    @Override
    public void write(byte[] data) throws IOException {
        if (!isRunning())
            throw new IllegalStateException("Connection is closed");

        if (maxPacketLen != -1 && data.length > maxPacketLen)
            throw new PacketTooLargeException(data.length);

        synchronized (writeLock) {
            dataOutputStream.writeInt(data.length);
            dataOutputStream.write(data);
            dataOutputStream.flush();
        }
    }

    /**
     * Closes the connection.
     * <p>
     *     This method is thread-safe, and multiple calls will result them being ignored.
     * </p>
     *
     * @throws IOException if any I/O error occurs whilst closing
     */
    @Override
    public void close() throws IOException {
        if (!running.compareAndSet(true, false)) return;
        dataOutputStream.close();
        dataInputStream.close();
        socket.close();
    }

    /**
     * Returns whether the connection is open or closed.
     *
     * @return {@code true} if opened, otherwise {@code false}
     */
    @Override
    public boolean isRunning() {
        return running.get() && !socket.isClosed();
    }

    /**
     * Returns the local {@link SocketAddress} of the underlying {@link Socket}.
     *
     * @return local {@link SocketAddress} of the socket
     */
    @Override
    public SocketAddress getLocalSocketAddress() {
        return socket.getLocalSocketAddress();
    }

    /**
     * Returns the remote {@link SocketAddress} of the underlying {@link Socket}.
     *
     * @return remote {@link SocketAddress} of the socket
     */
    @Override
    public SocketAddress getRemoteSocketAddress() {
        return socket.getRemoteSocketAddress();
    }

    /**
     * Sets the maximum packet length that can be received from and written to the connection, in bytes.
     * <p>
     *     A value of {@code -1} sets no limit.
     * </p>
     * <p>
     *     The default value set is 4MiB.
     * </p>
     *
     * @param len max packet length in bytes
     * @return the current instance
     */
    public FramedConnection setMaxPacketLength(int len) {
        if (len < -1)
            throw new IllegalArgumentException("Max packet length cannot be less than -1");
        this.maxPacketLen = len;
        return this;
    }

    /**
     * Sets the underlying {@link Socket} to timeout in a specified number of milliseconds.
     * <p>
     *     A value of {@code 0} sets no timeout.
     * </p>
     *
     * @param millis length of time in ms before timeout
     * @throws SocketException if the timeout cannot be set
     * @return the current instance
     */
    public FramedConnection setSoTimeout(int millis) throws SocketException {
        this.socket.setSoTimeout(millis);
        return this;
    }
}
