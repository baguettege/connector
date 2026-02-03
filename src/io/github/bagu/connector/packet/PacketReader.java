package io.github.bagu.connector.packet;

import io.github.bagu.connector.exception.connection.InvalidPacketLengthException;
import io.github.bagu.connector.exception.connection.PacketTooLargeException;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Utility class for reading typed data from an underlying {@link InputStream} in a length
 * prefixed format, suitable for packet deserialization.
 * <p>
 * This class provides convenience methods for reading primitive types, byte arrays, and
 * UTF-8 encoded strings. For arrays, the length is read first as an {@code int}.
 *
 * @see PacketWriter
 */
public final class PacketReader {
    private final DataInputStream in;
    private final int maxPacketLength;

    /**
     * Constructs a new {@link PacketReader} that reads from the specified {@link InputStream}.
     *
     * @param inputStream the underlying stream to read from
     * @param maxPacketLength the maximum allowed length in bytes for any array or string, must be positive
     * @throws IllegalArgumentException if maxPacketLength is negative
     * @throws NullPointerException if the stream is null
     */
    public PacketReader(InputStream inputStream, int maxPacketLength) {
        if (maxPacketLength < 0)
            throw new IllegalArgumentException("Max packet length < 0: " + maxPacketLength);
        this.maxPacketLength = maxPacketLength;
        this.in = new DataInputStream(Objects.requireNonNull(inputStream));
    }

    /**
     * Reads a byte array from the stream. The array is prefixed by its length as an {@code int}.
     *
     * @return the byte array read
     * @throws IOException if an I/O error occurs
     * @throws InvalidPacketLengthException if the length header is negative
     * @throws PacketTooLargeException if the length header exceeds the specified {@code maxPacketLength}
     */
    public byte[] readBytes() throws IOException {
        int len = in.readInt();

        if (len < 0) {
            throw new InvalidPacketLengthException(len);
        } else if (len > maxPacketLength) {
            throw new PacketTooLargeException(len);
        }

        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return bytes;
    }

    /**
     * Reads a single byte from the stream.
     *
     * @return the byte read
     * @throws IOException if an I/O error occurs
     */
    public byte readByte() throws IOException {
        return in.readByte();
    }

    /**
     * Reads an int value from the stream.
     *
     * @return the int read
     * @throws IOException if an I/O error occurs
     */
    public int readInt() throws IOException {
        return in.readInt();
    }

    /**
     * Reads a long value from the stream.
     *
     * @return the long read
     * @throws IOException if an I/O error occurs
     */
    public long readLong() throws IOException {
        return in.readLong();
    }

    /**
     * Reads a short value from the stream.
     *
     * @return the short read
     * @throws IOException if an I/O error occurs
     */
    public short readShort() throws IOException {
        return in.readShort();
    }

    /**
     * Reads a double value from the stream.
     *
     * @return the double read
     * @throws IOException if an I/O error occurs
     */
    public double readDouble() throws IOException {
        return in.readDouble();
    }

    /**
     * Reads a float value from the stream.
     *
     * @return the float read
     * @throws IOException if an I/O error occurs
     */
    public float readFloat() throws IOException {
        return in.readFloat();
    }

    /**
     * Reads a boolean value from the stream.
     *
     * @return the boolean read
     * @throws IOException if an I/O error occurs
     */
    public boolean readBoolean() throws IOException {
        return in.readBoolean();
    }

    /**
     * Reads a char value from the stream.
     *
     * @return the char read
     * @throws IOException if an I/O error occurs
     */
    public char readChar() throws IOException {
        return in.readChar();
    }

    /**
     * Reads a UTF-8 encoded string from the stream, prefixed by its length as an {@code int}.
     *
     * @return the string read
     * @throws IOException if an I/O error occurs
     * @throws InvalidPacketLengthException if the length header is negative
     * @throws PacketTooLargeException if the length header exceeds the specified {@code maxPacketLength}
     */
    public String readUTF8() throws IOException {
        byte[] bytes = this.readBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return "PacketReader{" +
                "maxPacketLength=" + maxPacketLength +
                '}';
    }
}
