package io.github.bagu.connector.codec;

import io.github.bagu.connector.packet.Packet;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * An immutable registry mapping {@link Packet} classes to int ids to their {@link Codec} instances.
 * <p>
 * Used by both {@link PacketEncoder} and {@link PacketDecoder} to resolve packets during
 * serialization and deserialization. Constructed via {@link #builder()}.
 * <p>
 * Both endpoints of a connection must use identical registries, or a {@link io.github.bagu.connector.exception.codec.DecodingException}
 * will be thrown on the receiving end.
 *
 * @see PacketDecoder
 * @see PacketEncoder
 * @see Codec
 * @see Packet
 */
public final class PacketRegistry {
    private final Map<Integer, Codec<? extends Packet>> idToCodec;
    private final Map<Class<? extends Packet>, Integer> classToId;

    private PacketRegistry(
            Map<Integer, Codec<? extends Packet>> idToCodec,
            Map<Class<? extends Packet>, Integer> classToId
    ) {
        this.idToCodec = idToCodec;
        this.classToId = classToId;
    }

    /**
     * Returns the {@link Codec} registered for the given id, or null if none is
     * registered.
     *
     * @param id the id to look up
     * @return the codec, or null
     * @param <T> the {@link Packet} type
     */
    @SuppressWarnings("unchecked")
    public <T extends Packet> Codec<T> getCodec(int id) {
        return (Codec<T>) idToCodec.get(id);
    }

    /**
     * Returns the id registered for the given packet class, or null if none is
     * registered.
     *
     * @param clazz the packet class to look up
     * @return the id, or null
     * @param <T> the {@link Packet} type
     */
    public <T extends Packet> Integer getId(Class<T> clazz) {
        return classToId.get(clazz);
    }

    @Override
    public String toString() {
        return "PacketRegistry{" +
                "idToCodec=" + idToCodec +
                ", classToId=" + classToId +
                '}';
    }

    /**
     * Returns a new builder for building {@link PacketRegistry} instances.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for constructing {@link PacketRegistry} instances.
     */
    public static final class Builder {
        private Builder() {}

        private final Map<Integer, Codec<? extends Packet>> idToCodec = new HashMap<>();
        private final Map<Class<? extends Packet>, Integer> classToId = new HashMap<>();

        /**
         * Builds the {@link PacketRegistry}.
         *
         * @return a new {@link PacketRegistry}
         */
        public PacketRegistry build() {
            return new PacketRegistry(
                    Map.copyOf(idToCodec),
                    Map.copyOf(classToId)
            );
        }

        /**
         * Registers a packet type with a unique id and its codec.
         *
         * @param id the unique id for this packet type
         * @param clazz the packet class
         * @param codec the {@link Codec} handling this packet type
         * @return this builder
         * @param <T> the {@link Packet} type
         * @throws IllegalArgumentException if {@code id} or {@code clazz} has already been registered
         * @throws NullPointerException if {@code clazz} or {@code codec} is null
         */
        public <T extends Packet> Builder register(
                int id,
                Class<T> clazz,
                Codec<T> codec
        ) {
            Objects.requireNonNull(clazz);
            Objects.requireNonNull(codec);

            if (idToCodec.containsKey(id)) {
                throw new IllegalArgumentException("Id " + id + " has already been registered");
            } else if (classToId.containsKey(clazz)) {
                throw new IllegalArgumentException("Class " + clazz.getName() + " has already been registered");
            }

            idToCodec.put(id, codec);
            classToId.put(clazz, id);
            return this;
        }
    }
}
