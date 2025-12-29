package api.packet;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Utility class provide global access to a {@link PacketFactory} instance.
 */

public final class PacketFactoryProvider {
    private PacketFactoryProvider() {}

    /**
     * Global {@link PacketFactory} instance.
     */
    private static final AtomicReference<PacketFactory> GLOBAL_PACKET_FACTORY = new AtomicReference<>();

    /**
     * Sets the given {@link PacketFactory} to the global factory instance.
     * <p>
     *     This must be set before any calls to {@link #get()}, otherwise an {@link IllegalStateException}
     *     will be thrown.
     * </p>
     * <p>
     *     Multiple calls to this method will result in an {@link IllegalStateException} being thrown.
     * </p>
     *
     * @param packetFactory the {@link PacketFactory} to set as the global instance
     */
    public static void set(PacketFactory packetFactory) {
        if (!GLOBAL_PACKET_FACTORY.compareAndSet(null, packetFactory))
            throw new IllegalStateException("Global packet factory has already been set");
    }

    /**
     * Gets the global {@link PacketFactory} instance.
     * <p>
     *     Will throw an {@link IllegalStateException} if none has been set.
     * </p>
     *
     * @return the global {@link PacketFactory} instance
     */
    public static PacketFactory get() {
        PacketFactory packetFactory = GLOBAL_PACKET_FACTORY.get();
        if (packetFactory == null)
            throw new IllegalStateException("Global packet factory has not been set");
        return packetFactory;
    }
}
