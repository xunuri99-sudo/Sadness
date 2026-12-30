package tech.sadnes.server.packet;

public enum ModerationAction {
   BAN,
   MUTE,
   KICK,
   PARDON_BAN,
   PARDON_MUTE;

   private ModerationAction() {
   }
}
