package io.github.bagu.connector.connection;

import io.github.bagu.connector.packet.Packet;

/**
 * Callback that processes a received {@link Packet} of a specific type.
 * <p>
 * This functional interface is used so that the user can act upon a packet received.
 *
 * @param <T> the type of {@link Packet}
 */
@FunctionalInterface
public interface PacketHandler<T extends Packet> {
    /**
     * Handles a received packet. Called once a packet has been received from a connection.
     *
     * @param packet the received packet
     * @param session the {@link ConnectionSession} the packet was received from
     */
    void handle(T packet, ConnectionSession session);
}
