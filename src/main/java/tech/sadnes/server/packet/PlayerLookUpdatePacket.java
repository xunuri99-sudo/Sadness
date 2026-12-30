package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PlayerLookUpdatePacket implements ServerboundPacket<ServerMainPacketListener> {
   private final PlayerLook look;

   public PlayerLookUpdatePacket(PacketBuffer packetBuffer) {
      this(PlayerLook.read(packetBuffer));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      this.look.write(packetBuffer);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public PlayerLook getLook() {
      return this.look;
   }

   public PlayerLookUpdatePacket(PlayerLook playerLook) {
      this.look = playerLook;
   }
}
