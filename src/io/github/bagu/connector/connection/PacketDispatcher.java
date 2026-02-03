package io.github.bagu.connector.connection;

import io.github.bagu.connector.packet.Packet;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Routes incoming {@link Packet} objects to the correct {@link PacketHandler} based
 * on the packet's runtime class.
 * <p>
 * Constructed via {@link #builder()}. Once built, the dispatcher is immutable and thread-safe.
 *
 * @see Packet
 * @see PacketHandler
 */
public final class PacketDispatcher {
    private final Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlers;

    private PacketDispatcher(
            Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlers
    ) {
        this.handlers = handlers;
    }

    /**
     * Dispatches a packet to its registered handler.
     * <p>
     * Lookup is by exact runtime class, so subclasses are not considered.
     *
     * @param packet the {@link Packet} to dispatch
     * @param session the session that received the packet
     * @throws IllegalStateException if no handler is registered for the packet's class
     */
    public void dispatch(Packet packet, ConnectionSession session) {
        @SuppressWarnings("unchecked")
        PacketHandler<Packet> handler = (PacketHandler<Packet>) handlers.get(packet.getClass());
        if (handler == null)
            throw new IllegalStateException("No packet handler exists for packet with class \"" + packet.getClass().getName() + "\"");
        handler.handle(packet, session);
    }

    @Override
    public String toString() {
        return "PacketDispatcher{" +
                "handlers=" + handlers +
                '}';
    }

    /**
     * Returns a new builder for constructing {@link PacketDispatcher} instances.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for constructing {@link PacketDispatcher} instances. Each packet class may be registered at most once.
     */
    public static final class Builder {
        private Builder() {}

        private final Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlers = new HashMap<>();

        /**
         * Builds the {@link PacketDispatcher}.
         *
         * @return a new {@link PacketDispatcher}
         */
        public PacketDispatcher build() {
            return new PacketDispatcher(
                    Map.copyOf(handlers)
            );
        }

        /**
         * Registers a handler for a specific packet type.
         *
         * @param handler the handler to invoke for packets of the specified class
         * @param clazz the packet class to handle
         * @return this builder
         * @param <T> the {@link Packet} type
         * @throws IllegalArgumentException if a handler for the given class is already registered
         * @throws NullPointerException if any parameter is null
         */
        public <T extends Packet> Builder handler(PacketHandler<T> handler, Class<T> clazz) {
            Objects.requireNonNull(handler);
            Objects.requireNonNull(clazz);

            if (handlers.containsKey(clazz))
                throw new IllegalArgumentException("Packet handler already exists for class \"" + clazz.getName() + "\"");

            handlers.put(clazz, handler);
            return this;
        }
    }
}
