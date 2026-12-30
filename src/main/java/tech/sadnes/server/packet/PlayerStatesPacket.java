package tech.sadnes.server.packet;

import java.util.List;
import tech.sadnes.server.ClientboundPacket;
import tech.sadnes.server.PacketBuffer;
import tech.sadnes.server.listener.ClientMainPacketListener;

public final class PlayerStatesPacket implements ClientboundPacket<ClientMainPacketListener> {
   public static final int MAX_ENTRIES = 64;
   private final List<PlayerStateEntry> entries;

   public PlayerStatesPacket(List<PlayerStateEntry> playerStateEntries) {
      this.entries = List.copyOf(playerStateEntries);
   }

   public PlayerStatesPacket(PacketBuffer packetBuffer) {
      this(packetBuffer.readList(64, PlayerStateEntry::read));
   }

   @Override
   public void write(PacketBuffer packetBuffer) {
      packetBuffer.writeList(this.entries, 64, (packetBuffer2, playerStateEntry) -> playerStateEntry.write(packetBuffer2));
   }

   public void handle(ClientMainPacketListener clientMainPacketListener) {
}

   public List<PlayerStateEntry> getEntries() {
      return this.entries;
   }
}
