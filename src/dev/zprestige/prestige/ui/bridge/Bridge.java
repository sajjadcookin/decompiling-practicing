package dev.zprestige.prestige.ui.bridge;

import dev.zprestige.prestige.engine.EngineState;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Bridge {
   private static boolean tried;
   private static boolean bound;
   private static Object manager;
   private static final List<Bridge.LiveModule> MODULES = new ArrayList<>();

   private Bridge() {
   }

   public static boolean available() {
      return bound;
   }

   public static List<Bridge.LiveModule> modules() {
      return MODULES;
   }

   public static synchronized boolean bind() {
      if (tried) {
         return bound;
      } else {
         tried = true;

         try {
            Class<?> prestige = load("dev.zprestige.prestige.client.Prestige");
            if (prestige == null) {
               return false;
            } else {
               Field f = field(prestige, "moduleManager");
               if (f == null) {
                  return false;
               } else {
                  Object mgr = f.get(null);
                  if (mgr == null) {
                     return false;
                  } else {
                     List<?> list = moduleList(mgr);
                     if (list == null) {
                        System.out.println("[prestige-ui] bridge: manager has no module-list accessor");
                        return false;
                     } else {
                        if (list.isEmpty()) {
                           list = buildModules(prestige, mgr);
                        }

                        for (Object o : list) {
                           Bridge.LiveModule m = Bridge.LiveModule.of(o);
                           if (m != null) {
                              MODULES.add(m);
                           }
                        }

                        manager = mgr;
                        bound = !MODULES.isEmpty();
                        if (bound) {
                           EngineState.markReady("bridge bound " + MODULES.size() + " modules");
                        }

                        String dump = System.getProperty("prestige.dump");
                        if (dump != null) {
                           DumpHook.init(dump, prestige.getClassLoader());
                        }

                        System.out.println("[prestige-ui] bridge " + (bound ? "bound: " + MODULES.size() + " modules" : "found no modules"));
                        return bound;
                     }
                  }
               }
            }
         } catch (Throwable var7) {
            System.out.println("[prestige-ui] bridge bind failed: " + var7);
            return false;
         }
      }
   }

   private static List<?> buildModules(Class<?> prestige, Object mgr) {
      ClassLoader cl = prestige.getClassLoader();
      List<Object> built = new ArrayList<>();
      int fail = 0;

      for (Bootstrap.Mod mod : Bootstrap.mods().values()) {
         try {
            Class<?> c = Bootstrap.loadModuleClass(mod.clazz, cl);
            Constructor<?> k = c.getDeclaredConstructor();
            k.setAccessible(true);
            Object m = k.newInstance();
            Bootstrap.post(m);
            built.add(m);
         } catch (Throwable var11) {
            fail++;
            Throwable r = var11 instanceof InvocationTargetException && var11.getCause() != null ? var11.getCause() : var11;
            System.out.println("[prestige-ui] bridge: module " + mod.clazz + " (" + mod.name + ") failed: " + r);
            if (fail <= 3) {
               r.printStackTrace(System.out);
            }
         }
      }

      System.out.println("[prestige-ui] bridge: built " + built.size() + " modules from manifest, failed " + fail);
      if (!built.isEmpty()) {
         for (Method m : mgr.getClass().getDeclaredMethods()) {
            if (m.getName().equals("setModules") && m.getParameterCount() == 1 && m.getParameterTypes()[0] == List.class) {
               try {
                  m.setAccessible(true);
                  m.invoke(mgr, built);
                  break;
               } catch (Throwable var10) {
               }
            }
         }
      }

      return built;
   }

   public static Bridge.LiveModule byName(String name) {
      for (Bridge.LiveModule m : MODULES) {
         if (m.name.equalsIgnoreCase(name)) {
            return m;
         }
      }

      return null;
   }

   static Class<?> load(String name) {
      ClassLoader[] cs = new ClassLoader[]{Thread.currentThread().getContextClassLoader(), Bridge.class.getClassLoader(), ClassLoader.getSystemClassLoader()};

      for (ClassLoader cl : cs) {
         if (cl != null) {
            try {
               return Class.forName(name, false, cl);
            } catch (Throwable var8) {
            }
         }
      }

      try {
         return Class.forName(name);
      } catch (Throwable var7) {
         return null;
      }
   }

   static Field field(Class<?> c, String name) {
      for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
         for (Field f : k.getDeclaredFields()) {
            if (f.getName().equals(name)) {
               f.setAccessible(true);
               return f;
            }
         }
      }

      return null;
   }

   static Field fieldOfType(Class<?> c, String type, String preferred) {
      Field fallback = null;

      for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
         for (Field f : k.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType().getName().equals(type)) {
               if (f.getName().equals(preferred)) {
                  f.setAccessible(true);
                  return f;
               }

               if (fallback == null) {
                  f.setAccessible(true);
                  fallback = f;
               }
            }
         }
      }

      return fallback;
   }

   static Method method(Class<?> c, String name, int args, Class<?> ret) {
      for (Method m : c.getMethods()) {
         if (m.getName().equals(name) && m.getParameterCount() == args && (ret == null || m.getReturnType() == ret)) {
            m.setAccessible(true);
            return m;
         }
      }

      return null;
   }

   static Object call(Object o, Method m, Object... args) {
      if (o != null && m != null) {
         try {
            return m.invoke(o, args);
         } catch (Throwable var4) {
            return null;
         }
      } else {
         return null;
      }
   }

   static List<?> moduleList(Object mgr) {
      return call(mgr, method(mgr.getClass(), "getModules", 0, List.class)) instanceof List<?> l ? l : null;
   }

   static boolean isFalse(Boolean b) {
      return b == null || !b;
   }

   private static String str(Object o) {
      return o == null ? "" : String.valueOf(o);
   }

   public static final class LiveModule {
      public final Object handle;
      public final String name;
      public final String desc;
      public final String category;
      private final Object enabledSetting;
      private final Object keybindSetting;
      private final Method enabledGet;
      private final List<Bridge.LiveSetting> settings = new ArrayList<>();

      private LiveModule(Object o, Object enabled, Object keybind, Method get) {
         this.handle = o;
         this.enabledSetting = enabled;
         this.keybindSetting = keybind;
         this.enabledGet = get;
         this.name = Bridge.str(Bridge.call(o, Bridge.method(o.getClass(), "getName", 0, String.class)));
         this.desc = Bridge.str(Bridge.call(o, Bridge.method(o.getClass(), "getDescription", 0, String.class)));
         Object cat = Bridge.call(o, Bridge.method(o.getClass(), "getCategory", 0, Bridge.load("dev.zprestige.prestige.Category")));
         this.category = cat == null ? "Misc" : String.valueOf(cat);

         for (Object s : list(o)) {
            Bridge.LiveSetting ls = Bridge.LiveSetting.of(s);
            if (ls != null) {
               this.settings.add(ls);
            }
         }
      }

      static Bridge.LiveModule of(Object o) {
         if (o == null) {
            return null;
         } else {
            try {
               Object enabled = get(Bridge.fieldOfType(o.getClass(), "dev.zprestige.prestige.BoolSetting", "enabledSetting"), o);
               Object keybind = get(Bridge.fieldOfType(o.getClass(), "dev.zprestige.prestige.KeybindSetting", "keybind"), o);
               Method get = Bridge.method(o.getClass(), "isEnabled", 0, boolean.class);
               return new Bridge.LiveModule(o, enabled, keybind, get);
            } catch (Throwable var4) {
               return null;
            }
         }
      }

      private static List<?> list(Object o) {
         return get(Bridge.field(o.getClass(), "settings"), o) instanceof List<?> l ? l : Collections.emptyList();
      }

      static Object get(Field f, Object o) {
         if (f == null) {
            return null;
         } else {
            try {
               return f.get(o);
            } catch (Throwable var3) {
               return null;
            }
         }
      }

      public boolean enabled() {
         return Bridge.call(this.handle, this.enabledGet) instanceof Boolean b
            ? b
            : this.enabledSetting != null && Boolean.TRUE.equals(Bridge.LiveSetting.of(this.enabledSetting).value());
      }

      public void setEnabled(boolean value) {
         if (value != this.enabled()) {
            Method toggle = Bridge.method(this.handle.getClass(), "toggle", 0, void.class);
            if (toggle != null) {
               try {
                  toggle.setAccessible(true);
                  toggle.invoke(this.handle);
                  return;
               } catch (Throwable var4) {
                  System.out.println("[prestige-ui] toggle failed for " + this.name + ": " + (var4.getCause() != null ? var4.getCause() : var4));
               }
            }

            if (this.enabledSetting != null) {
               Bridge.LiveSetting.of(this.enabledSetting).set(value);
            }
         }
      }

      public Bridge.LiveSetting enabledSettingForTest() {
         return this.enabledSetting == null ? null : Bridge.LiveSetting.of(this.enabledSetting);
      }

      public Bridge.LiveSetting keybind() {
         return this.keybindSetting == null ? null : Bridge.LiveSetting.of(this.keybindSetting);
      }

      public List<Bridge.LiveSetting> settings() {
         return this.settings;
      }

      public Bridge.LiveSetting setting(String name) {
         for (Bridge.LiveSetting s : this.settings) {
            if (s.name.equalsIgnoreCase(name)) {
               return s;
            }
         }

         return null;
      }
   }

   public static final class LiveSetting {
      public final Object handle;
      public final String type;
      public final String name;
      public final String desc;

      private LiveSetting(Object o) {
         this.handle = o;
         this.type = o.getClass().getSimpleName();
         this.name = Bridge.str(Bridge.call(o, Bridge.method(o.getClass(), "getName", 0, String.class)));
         String d = Bridge.str(Bridge.call(o, Bridge.method(o.getClass(), "getDescription", 0, String.class)));
         this.desc = d;
      }

      static Bridge.LiveSetting of(Object o) {
         return o == null ? null : new Bridge.LiveSetting(o);
      }

      public Object value() {
         return Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "getValue", 0, Object.class));
      }

      public void set(Object v) {
         for (Method m : this.handle.getClass().getMethods()) {
            if (m.getName().equals("setValue")
               && m.getParameterCount() == 1
               && m.getReturnType() == void.class
               && m.getParameterTypes()[0].isAssignableFrom(v.getClass())) {
               try {
                  m.setAccessible(true);
                  m.invoke(this.handle, v);
               } catch (Throwable var7) {
               }

               return;
            }
         }
      }

      public float[] bounds() {
         Method a = Bridge.method(this.handle.getClass(), "getMin", 0, float.class);
         Method b = Bridge.method(this.handle.getClass(), "getMax", 0, float.class);
         if (a != null && b != null) {
            return new float[]{(Float)Bridge.call(this.handle, a), (Float)Bridge.call(this.handle, b)};
         } else {
            Method ai = Bridge.method(this.handle.getClass(), "getMin", 0, int.class);
            Method bi = Bridge.method(this.handle.getClass(), "getMax", 0, int.class);
            return ai != null && bi != null
               ? new float[]{((Integer)Bridge.call(this.handle, ai)).intValue(), ((Integer)Bridge.call(this.handle, bi)).intValue()}
               : new float[]{0.0F, 0.0F};
         }
      }

      public String[] options() {
         return Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "getOptions", 0, String[].class)) instanceof String[] a ? a : new String[0];
      }

      public boolean[] flags() {
         return Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "getSelected", 0, boolean[].class)) instanceof boolean[] a ? a : new boolean[0];
      }

      public void setFlag(String option, boolean on) {
         Method m = Bridge.method(this.handle.getClass(), "setSelected", 2, void.class);
         if (m != null) {
            Bridge.call(this.handle, m, option, on);
         }
      }

      public void setRangeLow(float v) {
         Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "setLow", 1, void.class), v);
      }

      public void setRangeHigh(float v) {
         Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "setHigh", 1, void.class), v);
      }

      public float rangeLow() {
         return Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "getLow", 0, float.class)) instanceof Float f ? f : 0.0F;
      }

      public float rangeHigh() {
         return Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "getHigh", 0, float.class)) instanceof Float f ? f : 0.0F;
      }

      public boolean toggleMode() {
         Boolean hold = (Boolean)Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "isHoldMode", 0, boolean.class));
         return hold == null || !hold;
      }

      public void setToggleMode(boolean toggle) {
         Bridge.call(this.handle, Bridge.method(this.handle.getClass(), "setHoldMode", 1, void.class), !toggle);
      }
   }
}
