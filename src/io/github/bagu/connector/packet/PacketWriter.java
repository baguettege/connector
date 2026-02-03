package io.github.bagu.connector.packet;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Utility class for writing typed data to an underlying {@link OutputStream} in a length
 * prefixed format, suitable for packet serialization.
 * <p>
 * This class provides convenience methods for writing primitive types, byte arrays, and
 * UTF-8 encoded strings. For arrays, the length is written first as an {@code int}.
 * <p>
 * All methods return {@code this} to allow for builder-style method chaining.
 *
 * @see PacketReader
 */
public final class PacketWriter {
    private final DataOutputStream out;

    /**
     * Constructs a new {@link PacketWriter} that writes to the specified {@link OutputStream}.
     *
     * @param outputStream the stream to write to
     * @throws NullPointerException if the stream is null
     */
    public PacketWriter(OutputStream outputStream) {
        Objects.requireNonNull(outputStream);
        this.out = new DataOutputStream(outputStream);
    }

    /**
     * Writes a byte array to the stream, prefixed by its length as an {@code int}.
     *
     * @param value the byte array to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     * @throws NullPointerException if the array is null
     */
    public PacketWriter writeBytes(byte[] value) throws IOException {
        Objects.requireNonNull(value);
        this.writeInt(value.length);
        out.write(value);
        return this;
    }

    /**
     * Writes a single byte to the stream.
     *
     * @param value the byte to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeByte(byte value) throws IOException {
        out.writeByte(value);
        return this;
    }

    /**
     * Writes an int value to the stream.
     *
     * @param value the int to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeInt(int value) throws IOException {
        out.writeInt(value);
        return this;
    }

    /**
     * Writes a long value to the stream.
     *
     * @param value the long to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeLong(long value) throws IOException {
        out.writeLong(value);
        return this;
    }

    /**
     * Writes a short value to the stream.
     *
     * @param value the short to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeShort(short value) throws IOException {
        out.writeShort(value);
        return this;
    }

    /**
     * Writes a double value to the stream.
     *
     * @param value the double to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeDouble(double value) throws IOException {
        out.writeDouble(value);
        return this;
    }

    /**
     * Writes a float value to the stream.
     *
     * @param value the float to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeFloat(float value) throws IOException {
        out.writeFloat(value);
        return this;
    }

    /**
     * Writes a boolean value to the stream.
     *
     * @param value the boolean to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeBoolean(boolean value) throws IOException {
        out.writeBoolean(value);
        return this;
    }

    /**
     * Writes a char value to the stream.
     *
     * @param value the char to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     */
    public PacketWriter writeChar(char value) throws IOException {
        out.writeChar(value);
        return this;
    }

    /**
     * Writes a UTF-8 encoded string to the stream, prefixed by its length as an {@code int}.
     *
     * @param value the string to write
     * @return this writer
     * @throws IOException if an I/O error occurs
     * @throws NullPointerException if the string is null
     */
    public PacketWriter writeUTF8(String value) throws IOException {
        Objects.requireNonNull(value);
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        this.writeBytes(bytes);
        return this;
    }

    @Override
    public String toString() {
        return "PacketWriter{}";
    }
}
