package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PartyDisbandPacket implements ServerboundPacket<ServerMainPacketListener> {
   public PartyDisbandPacket() {
   }

   public PartyDisbandPacket(PacketBuffer packetBuffer) {
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}
}
