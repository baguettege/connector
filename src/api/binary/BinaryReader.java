package api.binary;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Decorator object for a {@link ByteArrayInputStream}.
 * <p>
 *     Allows for the reading of primitive data types and arrays from a byte array, with support
 *     for {@link String} reading with {@code UTF-8} encoding.
 * </p>
 * <p>
 *     The data stored within the byte array must be length-prefixed for reconstruction.
 * </p>
 */

public class BinaryReader {
    private final DataInputStream dataInputStream;

    /**
     * Constructs a {@link BinaryReader} by wrapping around a byte array.
     *
     * @param b byte array to read from
     */
    public BinaryReader(byte[] b) {
        ByteArrayInputStream byteInputStream = new ByteArrayInputStream(b);
        dataInputStream = new DataInputStream(byteInputStream);
    }

    /**
     * Reads a single byte from the byte array.
     *
     * @return single byte from the array
     * @throws IOException if any I/O error occurs
     */
    public byte readByte() throws IOException {
        return dataInputStream.readByte();
    }

    /**
     * Reads an integer from the byte array.
     *
     * @return integer from the array
     * @throws IOException if any I/O error occurs
     */
    public int readInt() throws IOException {
        return dataInputStream.readInt();
    }

    /**
     * Reads a long from the byte array.
     *
     * @return long from the array
     * @throws IOException if any I/O error occurs
     */
    public long readLong() throws IOException {
        return dataInputStream.readLong();
    }

    /**
     * Reads a short from the byte array.
     *
     * @return short from the array
     * @throws IOException if any I/O error occurs
     */
    public short readShort() throws IOException {
        return dataInputStream.readShort();
    }

    /**
     * Reads a float from the byte array.
     *
     * @return float from the array
     * @throws IOException if any I/O error occurs
     */
    public float readFloat() throws IOException {
        return dataInputStream.readFloat();
    }

    /**
     * Reads a double from the byte array.
     *
     * @return double from the array
     * @throws IOException if any I/O error occurs
     */
    public double readDouble() throws IOException {
        return dataInputStream.readDouble();
    }

    /**
     * Reads a boolean from the byte array.
     *
     * @return boolean from the array
     * @throws IOException if any I/O error occurs
     */
    public boolean readBoolean() throws IOException {
        return dataInputStream.readBoolean();
    }

    /**
     * Reads a char from the byte array.
     *
     * @return char from the array
     * @throws IOException if any I/O error occurs
     */
    public char readChar() throws IOException {
        return dataInputStream.readChar();
    }

    /**
     * Reads a {@link String} from the byte array, encoded in {@code UTF-8}.
     *
     * @return {@link String} from the array
     * @throws IOException if any I/O error occurs
     */
    public String readUTF8() throws IOException {
        byte[] encoded = readBytes();
        return new String(encoded, StandardCharsets.UTF_8);
    }

    /**
     * Reads a length-prefixed byte array from the byte array.
     *
     * @return byte array from the array
     * @throws IOException if any I/O error occurs
     */
    public byte[] readBytes() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        byte[] payload = new byte[len];
        dataInputStream.readFully(payload);
        return payload;
    }

    /**
     * Reads a length-prefixed int array from the byte array.
     *
     * @return int array from the array
     * @throws IOException if any I/O error occurs
     */
    public int[] readInts() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        int[] payload = new int[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readInt();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed long array from the byte array.
     *
     * @return long array from the array
     * @throws IOException if any I/O error occurs
     */
    public long[] readLongs() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        long[] payload = new long[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readLong();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed short array from the byte array.
     *
     * @return short array from the array
     * @throws IOException if any I/O error occurs
     */
    public short[] readShorts() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        short[] payload = new short[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readShort();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed float array from the byte array.
     *
     * @return float array from the array
     * @throws IOException if any I/O error occurs
     */
    public float[] readFloats() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        float[] payload = new float[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readFloat();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed double array from the byte array.
     *
     * @return double array from the array
     * @throws IOException if any I/O error occurs
     */
    public double[] readDoubles() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        double[] payload = new double[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readDouble();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed boolean array from the byte array.
     *
     * @return boolean array from the array
     * @throws IOException if any I/O error occurs
     */
    public boolean[] readBooleans() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        boolean[] payload = new boolean[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readBoolean();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed char array from the byte array.
     *
     * @return char array from the array
     * @throws IOException if any I/O error occurs
     */
    public char[] readChars() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        char[] payload = new char[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readChar();
        }
        return payload;
    }

    /**
     * Reads a length-prefixed {@link String} array from the byte array, encoded in {@code UTF-8}.
     *
     * @return {@link String} array from the array
     * @throws IOException if any I/O error occurs
     */
    public String[] readUTF8s() throws IOException {
        int len = readInt();
        if (len < 0)
            throw new IOException("Negative length: " + len);
        String[] payload = new String[len];
        for (int i = 0; i < len; i++) {
            payload[i] = readUTF8();
        }
        return payload;
    }
}
