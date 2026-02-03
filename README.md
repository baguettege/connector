# Connector
 
A lightweight, low-level Java networking framework for building packet-based
TCP protocols with explicit control over serialization, threading, and connection
lifecycle.

---

## Features

- **Packet-based communication** - Strongly typed packet objects instead of raw byte arrays
- **Manual serialization** - Defne custom codecs for each packet type with explicit encoding/decoding
- **Dedicated per-connection threads** - Each connection has its own send and receive threads
- **Asynchronous sending** - Outgoing packets enqueued and transmitted in FIFO order
- **Explicit lifecycle management** - Start, stop, and close connections in a thread-safe manner
- **Minimal and standard API** - Lightweight, small API surface
- **Exception hierarchy** - Comprehensive set of exceptions for connection and codec errors

---

## Why Connector?

Connector is designed for applications that need:
- Type-safe network communication
- Explicit packet serialization and deserialization
- Thread-safe connection lifecycle management
- Minimal dependencies

---

## Installation

Download the latest release from the [releases page](https://github.com/baguettege/connector/releases)
and add it to your project's classpath.

Alternatively, you can include the `src` directory directly in your project.

---

## Non-Goals

Connector intentionally does **not** provide:
- Encryption or authentication
- Compression
- Protocol versioning
- Automatic reconnection

---

## Usage Guide

### 1. Defining Packets

All packets are plain data containers implementing the `Packet` interface.
Note that subclasses of implementations are not supported.

```java
public final class MessagePacket implements Packet {
    public final String message;
    
    public MessagePacket(String message) {
        this.message = message;
    }
}
```

It is also possible for an implementation to be a `Record`:

```java
public record MessagePacket(
        String message
) implements Packet {
}
```

### 2. Implementing Codecs

A `Codec<T>` serializes and deserializes packets. Every packet type needs a codec.

```java
Codec<MessagePacket> codec = new Codec<>() {
    @Override
    public void encode(MessagePacket packet, PacketWriter writer) throws IOException {
        writer.writeUTF8(packet.message());
    }

    @Override
    public MessagePacket decode(PacketReader reader) throws IOException {
        return new MessagePacket(reader.readUTF8());
    }
};
```

- `PacketWriter` writes fields to the byte stream
- `PacketReader` reads fields from the byte stream

### 3. Packet Registry

use `PacketRegistry` to map packet IDs to classes and codecs. This registry is used
by both client and server.

```java
PacketRegistry registry = PacketRegistry.builder()
        .register(1, MessagePacket.class, codec)
        .build();
```

- IDs must be the same of both endpoints
- The registry is immutable once built

### 4. Packet Dispatcher

Dispatch incoming packets to handlers using PacketDispatcher. Handlers are type-safe.

```java
PacketDispatcher dispatcher = PacketDispatcher.builder()
        .handler((packet, connection) -> {
            System.out.println("Received message: " + packet.message());
        }, MessagePacket.class)
        .build();
```

- Multiple handlers can be registered for different packet types
- Immutable after building

### 5. Connection Factory

`ConnectionFactory` wraps raw TCP sockets into `ConnectionContext`s. It handles packet
dispatching and connection lifecycle.

```java
ConnectionFactory factory = new ConnectionFactory(
        registry,
        (reason, session) -> System.out.println("Disconnected: " + reason),
        dispatcher,
        4 * 1024 * 1024 // max packet size in bytes
);
```

- Handles disconnect reasons and automatic cleanup
- Immutable after building

### 6. Connection Session

`ConnectionSession` represents an active connection. It provides:
- Thread-safe `send(Packet)` method
- Automatic packet dispatching
- Safe shutdown with optional disconnect reason

```java
ConnectionContext context = factory.create("localhost", 443);
context.session().start();
context.session().send(new MessagePacket("Hello world!"));
```

### 7. TCP Connections

`TCPConnection` uses length-prefixed frames for reliable transmission:
- Each packet starts with a 4-byte length header
- Maximum packet size is enforced
- Exceptions are thrown for invalid or oversized packets

```java
try {
    context.session().send(new MessagePacket("README.md"));
} catch (PacketTooLargeException e) {
    System.err.println(e.getMessage());
}
```

### 8. Listeners

`ConnectionListener` accepts incoming connections on a port:

```java
ListenerFactory factory = new ListenerFactory(
        connectionFactory,
        (exception, listener) -> System.err.println("Error whilst accepting connections: " + exception.getMessage()),
        (context, listener) -> {
            System.out.println("Connected: " + context.remoteAddress());
            context.session().start();
        }
);

ConnectionListener listener = factory.create();
listener.start(443);
```

---

## Exception Hierarchy

```
ConnectorException
├── ConnectionException
│   ├── InvalidPacketLengthException
│   └── PacketTooLargeException
└── CodecException
    ├── EncodingException
    └── DecodingException
```

---

## Thread Safety

- All classes are thread-safe.
- Lifecycle classes (`ConnectionListener`, `ConnectionSession`) use internal threads and perform graceful shutdowns

---

## Requirements

- Built for Java 17+, but may support lower levels. Check release information for specifics
- No external dependencies

---

## License

- This project is licensed under the MIT License.