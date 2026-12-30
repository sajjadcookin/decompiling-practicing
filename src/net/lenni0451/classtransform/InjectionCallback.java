package net.lenni0451.classtransform;

public class InjectionCallback {
   private static final int POOL_SIZE = 8;
   private static final ThreadLocal<InjectionCallback.Pool> POOL = ThreadLocal.withInitial(InjectionCallback.Pool::new);
   private boolean cancellable;
   private boolean cancelled;
   private Object returnValue;
   private boolean returnValueSet;

   public static InjectionCallback obtain(boolean cancellable) {
      return obtain(cancellable, null, false);
   }

   public static InjectionCallback obtain(boolean cancellable, Object returnValue) {
      return obtain(cancellable, returnValue, true);
   }

   private static InjectionCallback obtain(boolean cancellable, Object returnValue, boolean returnValueSet) {
      InjectionCallback.Pool pool = POOL.get();
      InjectionCallback cb;
      if (pool.depth < 8) {
         cb = pool.items[pool.depth];
         if (cb == null) {
            cb = pool.items[pool.depth] = new InjectionCallback(cancellable);
         }
      } else {
         cb = new InjectionCallback(cancellable);
      }

      pool.depth++;
      cb.cancellable = cancellable;
      cb.cancelled = false;
      cb.returnValue = returnValue;
      cb.returnValueSet = returnValueSet;
      return cb;
   }

   public static void release(InjectionCallback cb) {
      InjectionCallback.Pool pool = POOL.get();
      if (pool.depth > 0) {
         pool.depth--;
      }
   }

   public InjectionCallback(boolean cancellable) {
      this.cancellable = cancellable;
   }

   public InjectionCallback(boolean cancellable, Object returnValue) {
      this.cancellable = cancellable;
      this.returnValue = returnValue;
      this.returnValueSet = true;
   }

   public boolean isCancellable() {
      return this.cancellable;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean cancelled) {
      if (cancelled && !this.cancellable) {
         throw new IllegalArgumentException("Cannot cancel a non-cancellable callback");
      } else {
         this.cancelled = cancelled;
      }
   }

   public void cancel() {
      if (!this.cancellable) {
         throw new IllegalArgumentException("Cannot cancel a non-cancellable callback");
      } else {
         this.setCancelled(true);
      }
   }

   public Object getReturnValue() {
      if (!this.returnValueSet) {
         throw new IllegalStateException("Return value not set");
      } else {
         return this.returnValue;
      }
   }

   public <T> T castReturnValue() {
      return (T)this.getReturnValue();
   }

   public void setReturnValue(Object returnValue) {
      this.setCancelled(true);
      this.returnValue = returnValue;
      this.returnValueSet = true;
   }

   private static final class Pool {
      final InjectionCallback[] items = new InjectionCallback[8];
      int depth;
   }
}
