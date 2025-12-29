# Connector

---

## Description

A lightweight, extensible framework for creating and handling network packets in Java applications.
Supports binary serialization, framed TCP connections, and connection listeners for client-server applications.

---

## Features

- Define strongly-typed packets with unique integer IDs
- Automatic serialization and deserialization of packets using `BinaryWriter` and `BinaryReader`
- Thread-safe, length-prefixed TCP blocking connections (`FramedConnection`)
- Packet-oriented connections (`PacketConnection`) for integration with `Packet` implementations
- `Listener` utilities for accepting connections in a configurable way
- Protection against malformed data and invalid packet sizes
- Decoupled layers: packets, connections, listeners, binary I/O

---

## Installation

Requires Java 16+

You can use Connector in one of two ways:
- **Include in the source code:** copy the `src` folder into your project
- **Include the JAR as an external library:** build Connector as a JAR and add it to your project

---

## Core Concepts

### `Packet`

The `Packet` interface represents a single unit of data sent over a network.
Each implementation must define:
- A unique integer ID
- A deserializer lambda method for reconstruction
- A `serialize()` method
- ID and deserializer methods stored within a `public static final PacketType<YourPacket> type` variable

An example implementation:
```java
public class MessagePacket implements Packet {
    public static final PacketType<MessagePacket> type = new PacketType<>(
        0, // integer ID
        reader -> new MessagePacket(reader.readUTF8()) // lambda deserializer method
    );

    public final String message;

    public MessagePacket(String message) {
        this.message = message;
    }

    @Override
    public PacketType<MessagePacket> getType() {
        return type;
    }

    @Override
    public byte[] serialize() throws IOException { // creates byte array in format [id][message]
        BinaryWriter writer = new BinaryWriter();
        writer.writeInt(type.id());
        writer.writeUTF8(message);
        return writer.toByteArray();
    }
}
```

Subclasses of `Packet` implementations are not supported.

### `PacketType`

Used to store the integer ID and lambda deserializer method within a `Packet`
```java
public static final PacketType<MessagePacket> type = new PacketType<>(
    0, // integer ID
    reader -> new MessagePacket(reader.readUTF8()) // lambda deserializer method
);
```

### `PacketFactory`

Used for the registration of packets using `PacketType` and the reconstruction of `Packet` instances from byte arrays.

```java
PacketFactory packetFactory = new PacketFactory(MessagePacket.type);
Packet packet = packetFactory.create(serializedPacket);
```

### `Connection`

`FramedConnection`

Thread-safe, length-prefixed TCP connection.
```java
FramedConnection conn = new FramedConnection("localhost", 25565);
conn.write(data);
byte[] received = conn.read();
```

`PacketConnection`

Wraps a given `Connection` implementation to convert byte arrays to `Packet` instances, using a specified `PacketFactory`.
```java
PacketConnection packetConn = new PacketConnection(conn, factory);
packetConn.write(new MessagePacket("Hello world!"));
Packet receivedPacket = packetConn.read();
```

### `Listener`

`FramedConnectionListener`
Accepts raw TCP connections and wraps them in a `FramedConnection`.

```java
FramedConnectionListener listener = new FramedConnectionListener(25565);
listener.setAcceptTimeout(60 * 1000);
FramedConnection conn = listener.accept();
```

`PacketConnectionListener`
Accepts and autoconfigures `PacketConnections` with socket timeout lengths and maximum packet lengths

```java
PacketConnectionListener listener = new PacketConnectionListener(
        new FramedConnectionListener(25565),
        packetFactory
).setAcceptTimeout(60 * 1000)
        .withReadTimeout(10000)
        .withMaxPacketLength(4 * 1024 * 1024);

PacketConnection packetConn = listener.accept();
```

### `PacketDispatcher`

Used once a packet has been received to dispatch it to the appropriate method for handling.

```java
PacketDispatcher dispatcher = new PacketDispatcher();
dispatcher.register(MessagePacket.class, ExampleHandlerClass::handleMessagePacket);

Packet packet = connection.read();
dispatcher.dispatch(packet);
```


## Exception Handling
- `InvalidPacketLengthException`: thrown by `FramedConnection` when a negative packet length is received
- `UnknownPacketException`: thrown by `PacketFactory` or `PacketDispatcher` for unregistered packets
- `PacketTooLargeException`: thrown when a packet exceeds the maximum allowed length
- `PacketRegisterException`: thrown when a packet is registered twice in `PacketFactory` or `PacketDispatcher`


## Example Usage

### Server-side

```java
public class Server {
    public static void main(String[] args) {
        PacketFactory factory = new PacketFactory(MessagePacket.type);

        try (PacketConnectionListener listener = new PacketConnectionListener(
                new FramedConnectionListener(25565),
                factory
        )) {
            PacketConnection packetConnection = listener.accept();
            System.out.println("Client connected: " + packetConnection.getRemoteSocketAddress());

            Packet packet = packetConnection.read();
            System.out.println("Received packet with id: " + packet.getType().id());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

### Client-side

```java
public class Client {
    public static void main(String[] args) {
        PacketFactory factory = new PacketFactory(MessagePacket.type);

        try {
            PacketConnection packetConnection = new PacketConnection(
                    new FramedConnection("localhost", 25565),
                    factory
            );
            packetConnection.write(new MessagePacket("Hello world!"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

---

## Notes
- Always set a maximum packet length to avoid ridiculously large packets (default is 4MiB)
- Use `PacketFactoryProvider` to maintain global access to a `PacketFactory` instance
- Use `PacketConnectionListener` and `PacketConnection`s for high level code
- `PacketConnectionListener`'s `setAcceptTimeout()` method affects the timeout for `accept()`, and `withReadTimeout()` affects the timeout for the `PacketConnection`'s `read()`

---

## License

This project is licensed under the MIT License.