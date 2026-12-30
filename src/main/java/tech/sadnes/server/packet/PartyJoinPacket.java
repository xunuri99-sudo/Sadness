package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PartyJoinPacket implements ServerboundPacket<ServerMainPacketListener> {
   public static final int CODE_MAX = 16;
   private final String code;

   public PartyJoinPacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readString(16));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeString(this.code, 16);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public String getCode() {
      return this.code;
   }

   public PartyJoinPacket(String string) {
      this.code = string;
   }
}
