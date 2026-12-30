package tech.sadnes.server.packet;

import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.ServerboundPacket;
import tech.sadnes.server.listener.ServerMainPacketListener;

public final class KeepAliveResponsePacket implements ServerboundPacket<ServerMainPacketListener> {
   private final long id;

   public KeepAliveResponsePacket(long l) {
      this.id = l;
   }

   public KeepAliveResponsePacket(PacketBuffer packetBuffer) {
      this.id = packetBuffer.readLong();
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeLong(this.id);
   }

   public void handle(ServerMainPacketListener serverMainPacketListener) {
}

   public long getId() {
      return this.id;
   }
}
