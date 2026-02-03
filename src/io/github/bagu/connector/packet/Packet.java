package io.github.bagu.connector.packet;

/**
 * Marker interface representing a network packet.
 * <p>
 * All packet types transmitted via this framework must implement this interface, and all
 * implementations must be final (no subclasses).
 * <p>
 * Implementations are typically simple data containers with fields representing
 * the packet's payload, and they are serialized via {@link io.github.bagu.connector.codec.Codec}
 *
 * @see PacketWriter
 * @see PacketReader
 * @see io.github.bagu.connector.codec.Codec
 */
public interface Packet {
}
