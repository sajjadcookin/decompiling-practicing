package net.lenni0451.classtransform.utils;

import java.util.function.Function;
import java.util.function.Supplier;

public class Sneaky {
   public static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
      throw t;
   }

   public static <T> Supplier<T> sneakySupply(Sneaky.ThrowingSupplier<T> supplier) {
      return () -> {
         try {
            return supplier.get();
         } catch (Throwable var2) {
            sneakyThrow(var2);
            return null;
         }
      };
   }

   public static <T, R> Function<T, R> sneakyFunction(Sneaky.ThrowingFunction<T, R> function) {
      return t -> {
         try {
            return function.apply(t);
         } catch (Throwable var3) {
            sneakyThrow(var3);
            return null;
         }
      };
   }

   @FunctionalInterface
   public interface ThrowingFunction<T, R> {
      R apply(T var1) throws Throwable;
   }

   @FunctionalInterface
   public interface ThrowingSupplier<T> {
      T get() throws Throwable;
   }
}
