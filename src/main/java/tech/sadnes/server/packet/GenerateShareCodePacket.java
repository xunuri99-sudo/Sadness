package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class GenerateShareCodePacket implements ServerboundPacket<ServerMainPacketListener> {
   private final int requestId;
   private final String configId;

   public GenerateShareCodePacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readVarInt(), packetBuffer.readString(32));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeVarInt(this.requestId);
      packetBuffer.writeString(this.configId, 32);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public int getRequestId() {
      return this.requestId;
   }

   public String getConfigId() {
      return this.configId;
   }

   public GenerateShareCodePacket(int i, String string) {
      this.requestId = i;
      this.configId = string;
   }
}
