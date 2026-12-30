package tech.sadnes.server;

public enum ProtocolState {
   HANDSHAKE,
   AUTH,
   MAIN;

   private ProtocolState() {
   }
}
