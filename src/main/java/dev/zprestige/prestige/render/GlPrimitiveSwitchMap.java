package dev.zprestige.prestige.render;

import dev.zprestige.prestige.type.GlPrimitive;
import dev.zprestige.prestige.world.MeshBuilder;

public class GlPrimitiveSwitchMap {
   public static final boolean ASSERTIONS_DISABLED;
   public static final int[] SWITCH_MAP = new int[GlPrimitive.values().length];

   static {
      try {
         SWITCH_MAP[GlPrimitive.TRIANGLES.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         SWITCH_MAP[GlPrimitive.QUADS.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         SWITCH_MAP[GlPrimitive.TRIANGLES_FAN.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         SWITCH_MAP[GlPrimitive.DEBUG_LINE_STRIP.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         SWITCH_MAP[GlPrimitive.QUAD_STRIP.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         SWITCH_MAP[GlPrimitive.LINES.ordinal()] = 0;
      } catch (NoSuchFieldError var1) {
      }

      ASSERTIONS_DISABLED = !MeshBuilder.class.desiredAssertionStatus();
   }
}
