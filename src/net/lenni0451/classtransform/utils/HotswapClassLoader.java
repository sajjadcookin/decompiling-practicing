package net.lenni0451.classtransform.utils;

import java.util.HashMap;
import java.util.Map;
import net.lenni0451.classtransform.utils.log.Logger;

public class HotswapClassLoader extends ClassLoader {
   private final Map<String, byte[]> hotswapClasses;

   public HotswapClassLoader() {
      ClassLoader.registerAsParallelCapable();
      this.hotswapClasses = new HashMap<>();
   }

   public byte[] getHotswapClass(String name) {
      return this.hotswapClasses.computeIfAbsent(name, n -> ASMUtils.toStacklessBytes(ASMUtils.createEmptyClass(n)));
   }

   public void defineHotswapClass(String name) {
      if (!this.hotswapClasses.containsKey(name)) {
         try {
            byte[] classBytes = this.getHotswapClass(name);
            Class<?> clazz = this.defineClass(name, classBytes, 0, classBytes.length);
            clazz.getDeclaredConstructor().newInstance();
         } catch (Throwable var4) {
            Logger.warn("Failed to define hotswap class '{}'. Hotswapping will not work for this transformer", name, var4);
         }
      }
   }
}
