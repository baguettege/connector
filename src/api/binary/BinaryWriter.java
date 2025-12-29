package api.binary;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Decorator class for a {@link ByteArrayOutputStream}.
 * <p>
 *     Allows for the writing of primitive data types and arrays to a binary stream, with support
 *     for {@link String} writing with {@code UTF-8} encoding.
 * </p>
 */

public class BinaryWriter {
    private final ByteArrayOutputStream byteOutputStream;
    private final DataOutputStream dataOutputStream;

    /**
     * Constructs a {@link BinaryWriter}, generating a new binary stream.
     */
    public BinaryWriter() {
        this.byteOutputStream = new ByteArrayOutputStream();
        this.dataOutputStream = new DataOutputStream(byteOutputStream);
    }

    /**
     * Constructs a {@link BinaryWriter}, wrapping around a pre-existing binary stream.
     *
     * @param byteOutputStream pre-existing binary stream
     */
    public BinaryWriter(ByteArrayOutputStream byteOutputStream) {
        this.byteOutputStream = byteOutputStream;
        this.dataOutputStream = new DataOutputStream(byteOutputStream);
    }

    /**
     * Returns the current byte array for the underling binary stream.
     *
     * @return current byte array
     */
    public byte[] toByteArray() {
        return byteOutputStream.toByteArray();
    }

    /**
     * Writes a single byte to the binary stream.
     *
     * @param b byte to write
     * @throws IOException if an I/O error occurs
     */
    public void writeByte(byte b) throws IOException {
        dataOutputStream.write(b);
    }

    /**
     * Writes an integer to the binary stream.
     *
     * @param i integer to write
     * @throws IOException if an I/O error occurs
     */
    public void writeInt(int i) throws IOException {
        dataOutputStream.writeInt(i);
    }

    /**
     * Writes a long to the binary stream.
     *
     * @param l long to write
     * @throws IOException if an I/O error occurs
     */
    public void writeLong(long l) throws IOException {
        dataOutputStream.writeLong(l);
    }

    /**
     * Writes a short to the binary stream.
     *
     * @param s short to write
     * @throws IOException if an I/O error occurs
     */
    public void writeShort(short s) throws IOException {
        dataOutputStream.writeShort(s);
    }

    /**
     * Writes a float to the binary stream.
     *
     * @param f float to write
     * @throws IOException if an I/O error occurs
     */
    public void writeFloat(float f) throws IOException {
        dataOutputStream.writeFloat(f);
    }

    /**
     * Writes a double to the binary stream.
     *
     * @param d double to write
     * @throws IOException if an I/O error occurs
     */
    public void writeDouble(double d) throws IOException {
        dataOutputStream.writeDouble(d);
    }

    /**
     * Writes a boolean to the binary stream.
     *
     * @param b boolean to write
     * @throws IOException if an I/O error occurs
     */
    public void writeBoolean(boolean b) throws IOException {
        dataOutputStream.writeBoolean(b);
    }

    /**
     * Writes a char to the binary stream.
     *
     * @param c char to write
     * @throws IOException if an I/O error occurs
     */
    public void writeChar(char c) throws IOException {
        dataOutputStream.writeChar(c);
    }

    /**
     * Writes a {@link String} to the binary stream, encoded in {@code UTF-8}.
     *
     * @param s {@link String} to write
     * @throws IOException if an I/O error occurs
     */
    public void writeUTF8(String s) throws IOException {
        byte[] encoded = s.getBytes(StandardCharsets.UTF_8);
        writeBytes(encoded);
    }

    /**
     * Writes a length prefixed byte array to the binary stream.
     *
     * @param b byte array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeBytes(byte[] b) throws IOException {
        int len = b.length;
        dataOutputStream.writeInt(len);
        dataOutputStream.write(b);
    }

    /**
     * Writes a length prefixed int array to the binary stream.
     *
     * @param i int array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeInts(int[] i) throws IOException {
        writeInt(i.length);
        for (int in : i) {
            writeInt(in);
        }
    }

    /**
     * Writes a length prefixed long array to the binary stream.
     *
     * @param l long array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeLongs(long[] l) throws IOException {
        writeInt(l.length);
        for (long lo : l) {
            writeLong(lo);
        }
    }

    /**
     * Writes a length prefixed short array to the binary stream.
     *
     * @param s short array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeShorts(short[] s) throws IOException {
        writeInt(s.length);
        for (short sh : s) {
            writeShort(sh);
        }
    }

    /**
     * Writes a length prefixed float array to the binary stream.
     *
     * @param f float array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeFloats(float[] f) throws IOException {
        writeInt(f.length);
        for (float fl : f) {
            writeFloat(fl);
        }
    }

    /**
     * Writes a length prefixed double array to the binary stream.
     *
     * @param d double array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeDoubles(double[] d) throws IOException {
        writeInt(d.length);
        for (double dou : d) {
            writeDouble(dou);
        }
    }

    /**
     * Writes a length prefixed boolean array to the binary stream.
     *
     * @param b boolean array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeBooleans(boolean[] b) throws IOException {
        writeInt(b.length);
        for (boolean bo : b) {
            writeBoolean(bo);
        }
    }

    /**
     * Writes a length prefixed char array to the binary stream.
     *
     * @param c char array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeChars(char[] c) throws IOException {
        writeInt(c.length);
        for (char ch : c) {
            writeChar(ch);
        }
    }

    /**
     * Writes a length prefixed {@link String} array to the binary stream, encoded in {@code UTF-8}.
     *
     * @param s {@code String} array to write
     * @throws IOException if an I/O error occurs
     */
    public void writeUTF8s(String[] s) throws IOException {
        writeInt(s.length);
        for (String str : s) {
            writeUTF8(str);
        }
    }
}
