package dev.zprestige.prestige.inject;

public final class NativeBridge {
   private NativeBridge() {
   }

   public static native byte[] classBytes(Class<?> var0);

   public static native byte[][] classBytesBatch(Class<?>[] var0);

   public static native int redefineBatch(Class<?>[] var0, byte[][] var1);

   public static native void log(String var0);

   public static native void release();

   public static native int redefine(Class<?> var0, byte[] var1);
}
