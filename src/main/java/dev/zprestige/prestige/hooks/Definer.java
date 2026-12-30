package dev.zprestige.prestige.hooks;

import java.lang.invoke.MethodHandles;

public final class Definer {
   private Definer() {
   }

   public static Class<?> define(byte[] bytes) throws IllegalAccessException {
      return MethodHandles.lookup().defineClass(bytes);
   }
}
