package io.github.bagu.connector.connection;

import io.github.bagu.connector.exception.connection.InvalidPacketLengthException;
import io.github.bagu.connector.exception.connection.PacketTooLargeException;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Objects;

/**
 * A {@link Connection} that transfers {@code byte[]} frames over a TCP socket using
 * length prefixing, by prefixing each payload with a {@code int} of that payload's length,
 * followed by the payload itself.
 * <p>
 * This class is not thread-safe and requires the usage to be in a thread-safe manner.
 *
 * @see Connection
 */
public final class TCPConnection implements Connection<byte[]> {
    private final Socket socket;
    private final DataOutputStream out;
    private final DataInputStream in;

    private final int maxPacketLength;

    /**
     * Constructs a {@link TCPConnection} over a pre-existing socket.
     *
     * @param socket the pre-existing socket
     * @param maxPacketLength the maximum allowed packet size in bytes, must be positive
     * @throws IOException if the socket's streams cannot be obtained
     * @throws IllegalArgumentException if {@code maxPacketLength} is negative
     * @throws NullPointerException if the socket is null
     */
    public TCPConnection(Socket socket, int maxPacketLength) throws IOException {
        this.socket = Objects.requireNonNull(socket);
        this.out = new DataOutputStream(socket.getOutputStream());
        this.in = new DataInputStream(socket.getInputStream());

        if (maxPacketLength < 0)
            throw new IllegalArgumentException("Max packet length < 0: " + maxPacketLength);
        this.maxPacketLength = maxPacketLength;
    }

    /**
     * Writes a length prefixed frame to the socket.
     *
     * @param data the payload to send
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void send(byte[] data) throws IOException {
        out.writeInt(data.length);
        out.write(data);
        out.flush();
    }

    /**
     * Reads the next length prefixed frame from the socket.
     * <p>
     * Blocks until a full frame is received.
     *
     * @return the received payload
     * @throws IOException if an I/O error occurs
     * @throws InvalidPacketLengthException if the length header is negative
     * @throws PacketTooLargeException if the length header exceeds the specified {@code maxPacketLength}
     */
    @Override
    public byte[] receive() throws IOException {
        int len = in.readInt();

        if (len < 0) {
            throw new InvalidPacketLengthException(len);
        } else if (len > maxPacketLength) {
            throw new PacketTooLargeException(len);
        }

        byte[] data = new byte[len];
        in.readFully(data);
        return data;
    }

    /**
     * Closes the underlying socket.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        socket.close();
    }

    /**
     * Returns whether the underlying socket has been closed.
     *
     * @return {@code true} if closed, otherwise {@code false}
     */
    @Override
    public boolean isClosed() {
        return socket.isClosed();
    }

    @Override
    public String toString() {
        return "TCPConnection{" +
                "remoteAddress=" + socket.getRemoteSocketAddress() +
                ", localAddress=" + socket.getLocalSocketAddress() +
                ", maxPacketLength=" + maxPacketLength +
                '}';
    }
}
