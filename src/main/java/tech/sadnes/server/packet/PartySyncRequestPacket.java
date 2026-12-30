package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PartySyncRequestPacket implements ServerboundPacket<ServerMainPacketListener> {
   public PartySyncRequestPacket() {
   }

   public PartySyncRequestPacket(PacketBuffer packetBuffer) {
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}
}
