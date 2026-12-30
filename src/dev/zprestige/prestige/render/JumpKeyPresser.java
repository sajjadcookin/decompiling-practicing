package dev.zprestige.prestige.render;

import dev.zprestige.prestige.client.Prestige;
import net.minecraft.class_3675;

public final class JumpKeyPresser implements MinecraftAccess {
   public static int ticksRemaining = 0;
   private static boolean listenerRegistered = false;

   private JumpKeyPresser() {
   }

   public static void pressJump() {
      if (!listenerRegistered) {
         listenerRegistered = true;
         Prestige.eventBus.register(new JumpKeyReleaser());
      }

      mc.field_1690.field_1903.method_23481(true);
      ticksRemaining = 2;
   }

   public static void cancelPress() {
      if (ticksRemaining > 0) {
         ticksRemaining = 0;
         releaseJumpKey();
      }
   }

   public static void releaseJumpKey() {
      if (!class_3675.method_15987(mc.method_22683(), mc.field_1690.field_1903.method_1429().method_1444())) {
         mc.field_1690.field_1903.method_23481(false);
      }
   }
}
