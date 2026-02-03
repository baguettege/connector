package io.github.bagu.connector.connection;

import java.net.SocketAddress;
import java.util.Objects;

/**
 * An immutable record of the metadata associated with a session.
 * <p>
 * All three components are guaranteed to be non-null, and will throw a {@link NullPointerException} if
 * a component passed is null.
 *
 * @param session the {@link ConnectionSession} that manages the lifecycle for this session
 * @param remoteAddress the {@link SocketAddress} for the remote endpoint
 * @param localAddress the {@link SocketAddress} for the local endpoint
 *
 * @see ConnectionSession
 */
public record ConnectionContext(
        ConnectionSession session,
        SocketAddress remoteAddress,
        SocketAddress localAddress
) {
    /**
     * @param session the {@link ConnectionSession} that manages the lifecycle for this session
     * @param remoteAddress the {@link SocketAddress} for the remote endpoint
     * @param localAddress the {@link SocketAddress} for the local endpoint
     * @throws NullPointerException if any parameter is null
     */
    public ConnectionContext {
        Objects.requireNonNull(session);
        Objects.requireNonNull(remoteAddress);
        Objects.requireNonNull(localAddress);
    }
}