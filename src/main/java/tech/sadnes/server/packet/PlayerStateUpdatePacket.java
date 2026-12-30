package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class PlayerStateUpdatePacket implements ServerboundPacket<ServerMainPacketListener> {
   private final PlayerState state;

   public PlayerStateUpdatePacket(PacketBuffer packetBuffer) {
      this(PlayerState.read(packetBuffer));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      this.state.write(packetBuffer);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public PlayerState getState() {
      return this.state;
   }

   public PlayerStateUpdatePacket(PlayerState playerState) {
      this.state = playerState;
   }
}
