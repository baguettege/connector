package api.packet;

import exceptions.packet.PacketRegisterException;
import exceptions.packet.UnknownPacketException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Utility class for dispatching packets to their correct handler methods.
 */

public class PacketDispatcher {
    private final ConcurrentHashMap<Class<? extends Packet>, Consumer<? extends Packet>> registry = new ConcurrentHashMap<>();
    private final Object registerLock = new Object();

    public PacketDispatcher() {}

    /**
     * Registers a given packet class with the method that will be called once a packet is dispatched in this instance.
     *
     * @param packetClass class of the packet
     * @param packetHandleMethod method that should be called to handle this packet
     */
    public <T extends Packet> void register(Class<T> packetClass, Consumer<T> packetHandleMethod) {
        synchronized (registerLock) {
            if (registry.get(packetClass) != null)
                throw new PacketRegisterException("Packet already registered with class " + packetClass.getSimpleName());
            registry.put(packetClass, packetHandleMethod);
        }
    }

    /**
     * Dispatches a {@link Packet} instance to its registered handler method.
     * <p>
     *     Will throw {@link UnknownPacketException} if the packet's class is unregistered.
     * </p>
     *
     * @param packet the packet to dispatch
     */
    @SuppressWarnings("unchecked")
    public void dispatch(Packet packet) {
        Consumer<Packet> packetHandleMethod = (Consumer<Packet>) registry.get(packet.getClass());
        if (packetHandleMethod == null)
            throw new UnknownPacketException(packet.getType().id());
        packetHandleMethod.accept(packet);
    }
}
