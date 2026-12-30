package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PartyInvitePacket implements ServerboundPacket<ServerMainPacketListener> {
   private final String username;

   public PartyInvitePacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readString(48));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeString(this.username, 48);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public String getUsername() {
      return this.username;
   }

   public PartyInvitePacket(String string) {
      this.username = string;
   }
}
