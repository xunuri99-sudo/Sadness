package tech.sadnes.server;

import tech.sadnes.server.listener.ServerPacketListener;

public interface ServerboundPacket<H extends ServerPacketListener> extends Packet<H> {
}
