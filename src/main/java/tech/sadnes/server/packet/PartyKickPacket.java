package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PartyKickPacket implements ServerboundPacket<ServerMainPacketListener> {
   private final int uid;

   public PartyKickPacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readVarInt());
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeVarInt(this.uid);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public int getUid() {
      return this.uid;
   }

   public PartyKickPacket(int i) {
      this.uid = i;
   }
}
