package net.lenni0451.classtransform.utils;

import java.util.Arrays;

public class CArgs {
   private static final int POOL_SIZE = 8;
   private static final ThreadLocal<CArgs.Pool> POOL = ThreadLocal.withInitial(CArgs.Pool::new);
   private Object[] args;

   public static CArgs obtain(int size) {
      CArgs.Pool pool = POOL.get();
      CArgs cArgs;
      if (pool.depth < 8) {
         cArgs = pool.items[pool.depth];
         if (cArgs == null) {
            cArgs = pool.items[pool.depth] = new CArgs(size);
         } else if (cArgs.args.length < size) {
            cArgs.args = new Object[size];
         }
      } else {
         cArgs = new CArgs(size);
      }

      pool.depth++;
      return cArgs;
   }

   public static void release(CArgs cArgs) {
      CArgs.Pool pool = POOL.get();
      if (pool.depth > 0) {
         pool.depth--;
      }

      Arrays.fill(cArgs.args, null);
   }

   private CArgs(int size) {
      this.args = new Object[size];
   }

   public CArgs(Object... object) {
      this.args = object;
   }

   public Object[] getArgs() {
      return this.args;
   }

   public Object get(int index) {
      return this.args[index];
   }

   public void set(int index, Object value) {
      this.args[index] = value;
   }

   private static final class Pool {
      final CArgs[] items = new CArgs[8];
      int depth;
   }
}
