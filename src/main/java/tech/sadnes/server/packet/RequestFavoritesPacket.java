package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class RequestFavoritesPacket implements ServerboundPacket<ServerMainPacketListener> {
   private final int requestId;

   public RequestFavoritesPacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readVarInt());
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeVarInt(this.requestId);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public int getRequestId() {
      return this.requestId;
   }

   public RequestFavoritesPacket(int i) {
      this.requestId = i;
   }
}
