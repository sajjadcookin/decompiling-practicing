package dev.zprestige.prestige.ui.bridge;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.awt.Color;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Bootstrap {
   static Map<String, Bootstrap.Mod> mods;
   static final Map<Class<?>, Map<String, Field>> FIELD_CACHE = new HashMap<>();

   public static synchronized Map<String, Bootstrap.Mod> mods() {
      if (mods != null) {
         return mods;
      } else {
         mods = new LinkedHashMap<>();

         try {
            Map var7;
            try (InputStream in = Bootstrap.class.getResourceAsStream("/prestige_ui/manifest_live.json")) {
               if (in != null) {
                  Bootstrap.Manifest m = (Bootstrap.Manifest)new Gson()
                     .fromJson(new String(in.readAllBytes(), StandardCharsets.UTF_8), Bootstrap.Manifest.class);
                  if (m != null && m.modules != null) {
                     for (Bootstrap.Mod x : m.modules) {
                        mods.put(x.clazz, x);
                     }
                  }

                  return mods;
               }

               var7 = mods;
            }

            return var7;
         } catch (Throwable var6) {
            return mods;
         }
      }
   }

   static Bootstrap.Mod modFor(Class<?> c) {
      String n = c.getName();

      Bootstrap.Mod m;
      for (m = mods().get(n); m == null && n.endsWith("_"); m = mods().get(n)) {
         n = n.substring(0, n.length() - 1);
      }

      return m;
   }

   static Class<?> loadModuleClass(String name, ClassLoader cl) throws ClassNotFoundException {
      Throwable first = null;
      String n = name;

      for (int i = 0; i < 3; n = n + "_") {
         try {
            Class<?> c = Class.forName(n, true, cl);
            if (c.getName().equals(n)) {
               return c;
            }
         } catch (ClassNotFoundException | LinkageError var6) {
            if (first == null) {
               first = var6;
            }
         }

         i++;
      }

      if (first instanceof ClassNotFoundException cnf) {
         throw cnf;
      } else {
         throw new ClassNotFoundException(name, first);
      }
   }

   public static void pre(Object module) {
      try {
         Bootstrap.Mod mod = modFor(module.getClass());
         if (mod == null) {
            return;
         }

         ClassLoader cl = module.getClass().getClassLoader();

         for (Bootstrap.Setting s : mod.settings) {
            try {
               Object setting = make(cl, s);
               if (setting != null) {
                  set(module, s.field, setting);
               }
            } catch (Throwable var6) {
            }
         }

         setMeta(module, mod);
      } catch (Throwable var7) {
      }
   }

   public static void post(Object module) {
      try {
         Bootstrap.Mod mod = modFor(module.getClass());
         if (mod == null) {
            return;
         }

         setMeta(module, mod);
         Field listField = null;

         for (Class<?> c = module.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals("dev.zprestige.prestige.SettingHolder")) {
               for (Field f : c.getDeclaredFields()) {
                  if (List.class.isAssignableFrom(f.getType())) {
                     listField = f;
                     break;
                  }
               }
            }
         }

         if (listField == null) {
            return;
         }

         listField.setAccessible(true);
         List<Object> list = (List<Object>)listField.get(module);
         if (list == null) {
            return;
         }

         for (Bootstrap.Setting s : mod.settings) {
            Object v = get(module, s.field);
            if (v != null && !list.contains(v)) {
               list.add(v);
            }
         }
      } catch (Throwable var8) {
      }
   }

   static Object get(Object obj, String field) {
      for (Class<?> c = obj.getClass(); c != null; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (f.getName().equals(field)) {
               try {
                  f.setAccessible(true);
                  return f.get(obj);
               } catch (Throwable var8) {
                  return null;
               }
            }
         }
      }

      return null;
   }

   static Object make(ClassLoader cl, Bootstrap.Setting s) throws Exception {
      if (s.setClass == null) {
         return null;
      } else {
         Class<?> sc = Class.forName(s.setClass, true, cl);
         String sn = sc.getSimpleName();
         Object obj;
         switch (sn) {
            case "BoolSetting":
               obj = ctor(sc, String.class, boolean.class).newInstance(s.name, Boolean.parseBoolean(s.value));
               break;
            case "FloatSetting":
               obj = ctor(sc, String.class, float.class, float.class, float.class)
                  .newInstance(s.name, f(s.value), f(s.props.get("min")), f(s.props.get("max")));
               break;
            case "IntSetting":
               obj = ctor(sc, String.class, int.class, int.class, int.class).newInstance(s.name, i(s.value), i(s.props.get("min")), i(s.props.get("max")));
               break;
            case "RangeSetting":
               obj = ctor(sc, String.class, float.class, float.class, float.class, float.class)
                  .newInstance(s.name, f(s.value), f(s.props.get("high")), f(s.props.get("min")), f(s.props.get("max")));
               break;
            case "EnumSetting":
               obj = ctor(sc, String.class, String.class, String[].class).newInstance(s.name, s.value, arr(s.props.get("options")));
               break;
            case "MultiSetting":
               String[] opts = arr(s.props.get("options"));
               boolean[] sel = boolArr(s.props.get("selected"), opts.length);
               obj = ctor(sc, String.class, String[].class, boolean[].class).newInstance(s.name, opts, sel);
               break;
            case "TextSetting":
               obj = ctor(sc, String.class, String.class, String.class).newInstance(s.name, s.value, s.props.getOrDefault("placeholder", ""));
               break;
            case "ColorSetting":
               obj = ctor(sc, String.class, Color.class).newInstance(s.name, color(s.value));
               break;
            case "KeybindSetting":
               obj = ctor(sc, String.class, int.class).newInstance(s.name, i(s.value));
               break;
            default:
               return null;
         }

         if (s.desc != null && !s.desc.isEmpty()) {
            try {
               sc.getMethod("setDescription", String.class).invoke(obj, s.desc);
            } catch (Throwable var9) {
            }
         }

         return obj;
      }
   }

   static void setMeta(Object m, Bootstrap.Mod mod) {
      for (Class<?> c = m.getClass(); c != null; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            try {
               if (!Modifier.isStatic(f.getModifiers())) {
                  if (f.getType() == String.class && f.getName().equals("name")) {
                     f.setAccessible(true);
                     f.set(m, mod.name);
                  } else if (f.getType() == String.class && f.getName().equals("description")) {
                     f.setAccessible(true);
                     f.set(m, mod.desc);
                  } else if (f.getType().getSimpleName().equals("Category") && f.getName().equals("category")) {
                     Object cat = category(m.getClass().getClassLoader(), mod.category);
                     if (cat != null) {
                        f.setAccessible(true);
                        f.set(m, cat);
                     }
                  }
               }
            } catch (Throwable var8) {
            }
         }
      }
   }

   static Object category(ClassLoader cl, String name) {
      try {
         Class<?> e = Class.forName("dev.zprestige.prestige.Category", true, cl);

         for (Object v : e.getEnumConstants()) {
            if (String.valueOf(v).equalsIgnoreCase(name)) {
               return v;
            }
         }
      } catch (Throwable var7) {
      }

      return null;
   }

   static void set(Object obj, String field, Object value) throws Exception {
      for (Class<?> c = obj.getClass(); c != null; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (f.getName().equals(field) && f.getType().isAssignableFrom(value.getClass())) {
               f.setAccessible(true);
               f.set(obj, value);
               return;
            }
         }
      }
   }

   static Constructor<?> ctor(Class<?> c, Class<?>... p) throws Exception {
      Constructor<?> k = c.getDeclaredConstructor(p);
      k.setAccessible(true);
      return k;
   }

   static float f(String s) {
      try {
         return Float.parseFloat(s);
      } catch (Exception var2) {
         return 0.0F;
      }
   }

   static int i(String s) {
      try {
         return Integer.parseInt(s);
      } catch (Exception var2) {
         return 0;
      }
   }

   static String[] arr(String s) {
      if (s != null && !s.isEmpty() && !s.equals("[]")) {
         String t = s;
         if (s.startsWith("[")) {
            t = s.substring(1);
         }

         if (t.endsWith("]")) {
            t = t.substring(0, t.length() - 1);
         }

         if (t.isEmpty()) {
            return new String[0];
         } else {
            String[] out = t.split(",");

            for (int k = 0; k < out.length; k++) {
               out[k] = out[k].trim();
            }

            return out;
         }
      } else {
         return new String[0];
      }
   }

   static boolean[] boolArr(String s, int n) {
      boolean[] out = new boolean[Math.max(n, 0)];
      String[] p = arr(s);

      for (int k = 0; k < out.length && k < p.length; k++) {
         out[k] = Boolean.parseBoolean(p[k]);
      }

      return out;
   }

   static Color color(String s) {
      try {
         Matcher m = Pattern.compile("r=(\\d+),g=(\\d+),b=(\\d+)(?:,a=(\\d+))?").matcher(s);
         if (m.find()) {
            int a = m.group(4) == null ? 255 : Integer.parseInt(m.group(4));
            return new Color(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), a);
         }
      } catch (Throwable var3) {
      }

      return Color.WHITE;
   }

   public static final class Manifest {
      public List<Bootstrap.Mod> modules = Collections.emptyList();
   }

   public static final class Mod {
      @SerializedName("class")
      public String clazz;
      public String name;
      public String desc;
      public String category;
      public boolean enabled;
      public List<Bootstrap.Setting> settings = Collections.emptyList();
   }

   public static final class Setting {
      public String field;
      public String setClass;
      public String name;
      public String desc;
      public String value;
      public Map<String, String> props = Collections.emptyMap();
   }
}
