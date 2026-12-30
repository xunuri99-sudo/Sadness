package tech.sadnes.server;

import tech.sadnes.server.listener.ClientPacketListener;

public interface ClientboundPacket<H extends ClientPacketListener> extends Packet<H> {
}
