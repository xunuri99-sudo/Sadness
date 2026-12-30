package tech.sadnes.server;

import tech.sadnes.server.listener.PacketListener;

public interface Packet<H extends PacketListener> {
   void write(PacketBuffer var1);

   void handle(H var1);
}
