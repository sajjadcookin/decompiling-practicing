package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.ui.bridge.Bridge;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Data {
   static final Map<String, List<String[]>> SETTINGS = new HashMap<>();

   private Data() {
   }

   public static void load(InputStream modules, InputStream settings) throws IOException {
      ModulesPage.P.mods.clear();
      BufferedReader r = new BufferedReader(new InputStreamReader(modules, StandardCharsets.UTF_8));

      String l;
      try {
         while ((l = r.readLine()) != null) {
            String[] f = l.split("\t", 3);
            if (f.length >= 2) {
               ModulesPage.P.mods.add(new ModulesPage.Mod(f[0], f[1], f.length > 2 ? f[2] : ""));
            }
         }
      } catch (Throwable var8) {
         try {
            r.close();
         } catch (Throwable var6) {
            var8.addSuppressed(var6);
         }

         throw var8;
      }

      r.close();
      ModulesPage.P.mods.sort((a, b) -> a.name.compareTo(b.name));
      if (Bridge.bind()) {
         for (ModulesPage.Mod m : ModulesPage.P.mods) {
            m.live = Bridge.byName(m.name);
            if (m.live != null) {
               m.enabled = m.live.enabled();
            }
         }
      }

      SETTINGS.clear();

      try (BufferedReader rx = new BufferedReader(new InputStreamReader(settings, StandardCharsets.UTF_8))) {
         while ((l = rx.readLine()) != null) {
            String[] f = l.split("\t", -1);
            SETTINGS.computeIfAbsent(f[0], k -> new ArrayList<>()).add(f);
         }
      }
   }

   static String[] parseList(String v) {
      v = v.trim();
      if (v.startsWith("[")) {
         v = v.substring(1);
      }

      if (v.endsWith("]")) {
         v = v.substring(0, v.length() - 1);
      }

      return v.isEmpty() ? new String[0] : v.split(",\\s*");
   }

   public static List<DetailPage.Setting> settingsFor(String module) {
      ModulesPage.Mod mod = null;

      for (ModulesPage.Mod m : ModulesPage.P.mods) {
         if (m.name.equals(module)) {
            mod = m;
            break;
         }
      }

      List<DetailPage.Setting> out = new ArrayList<>();
      DetailPage.Setting bind = new DetailPage.Setting();
      bind.name = "Bind";
      bind.desc = "Keybind for " + module;
      bind.type = 0;
      if (mod != null && mod.live != null) {
         bind.live = mod.live.keybind();
         if (bind.live != null) {
            bind.key = bind.live.value() instanceof Number n ? n.intValue() : 0;
            bind.toggleMode = bind.live.toggleMode();
         }
      }

      out.add(bind);

      for (String[] f : SETTINGS.getOrDefault(module, List.of())) {
         if (f.length >= 4) {
            DetailPage.Setting s = new DetailPage.Setting();
            s.name = f[2];
            s.desc = f[3];

            try {
               String e = f[1];
               switch (e) {
                  case "dM":
                     s.type = 1;
                     s.bval = f[4].equals("true");
                     break;
                  case "dN":
                     s.type = 2;
                     break;
                  case "dO":
                     s.type = 3;
                     s.fval = Float.parseFloat(f[4]);
                     s.fmin = Float.parseFloat(f[5]);
                     s.fmax = Float.parseFloat(f[6]);
                     break;
                  case "dP":
                     s.type = 4;
                     s.ival = Integer.parseInt(f[4]);
                     s.imin = Integer.parseInt(f[5]);
                     s.imax = Integer.parseInt(f[6]);
                     break;
                  case "dQ":
                     s.type = 5;
                     s.rmin = Float.parseFloat(f[5]);
                     s.rmax = Float.parseFloat(f[6]);
                     s.lo = Float.parseFloat(f[7]);
                     s.hi = Float.parseFloat(f[8]);
                     break;
                  case "dR":
                     s.type = 6;
                     s.sval = f[4];
                     s.opts = parseList(f[5]);
                     break;
                  case "dS":
                     s.type = 7;
                     break;
                  case "dT":
                     s.type = 8;
                     s.sval = f[4];
                     break;
                  default:
                     s.type = 0;
               }
            } catch (RuntimeException var9) {
               s.type = 1;
            }

            if (mod != null && mod.live != null) {
               attach(s, mod.live.setting(s.name));
            }

            out.add(s);
         }
      }

      applyVisibility(out);
      return out;
   }

   static void attach(DetailPage.Setting s, Bridge.LiveSetting ls) {
      if (ls != null) {
         s.live = ls;

         try {
            switch (s.type) {
               case 0:
                  s.key = ls.value() instanceof Number n ? n.intValue() : s.key;
                  s.toggleMode = ls.toggleMode();
                  break;
               case 1:
                  s.bval = Boolean.TRUE.equals(ls.value());
                  break;
               case 2:
                  if (ls.value() instanceof Color c) {
                     s.color = new float[]{c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, c.getAlpha() / 255.0F};
                  }
                  break;
               case 3: {
                  if (ls.value() instanceof Number n) {
                     s.fval = n.floatValue();
                  }

                  float[] b = ls.bounds();
                  s.fmin = b[0];
                  s.fmax = b[1];
                  break;
               }
               case 4: {
                  if (ls.value() instanceof Number n) {
                     s.ival = n.intValue();
                  }

                  float[] b = ls.bounds();
                  s.imin = (int)b[0];
                  s.imax = (int)b[1];
                  break;
               }
               case 5: {
                  s.lo = ls.rangeLow();
                  s.hi = ls.rangeHigh();
                  float[] b = ls.bounds();
                  s.rmin = b[0];
                  s.rmax = b[1];
                  break;
               }
               case 6:
                  Object vx = ls.value();
                  if (vx != null) {
                     s.sval = String.valueOf(vx);
                  }

                  String[] o = ls.options();
                  if (o.length > 0) {
                     s.opts = o;
                  }
                  break;
               case 7:
                  String[] o = ls.options();
                  if (o.length > 0) {
                     s.opts = o;
                  }

                  s.live = ls;
                  break;
               case 8:
                  Object v = ls.value();
                  if (v != null) {
                     s.sval = String.valueOf(v);
                  }
            }
         } catch (Throwable var4) {
         }
      }
   }

   public static void push(DetailPage.Setting s) {
      if (s != null && s.live != null) {
         try {
            switch (s.type) {
               case 0:
                  s.live.set(s.key);
                  s.live.setToggleMode(s.toggleMode);
                  break;
               case 1:
                  s.live.set(s.bval);
                  break;
               case 2:
                  s.live.set(new Color(clamp(s.color[0]), clamp(s.color[1]), clamp(s.color[2]), clamp(s.color[3])));
                  break;
               case 3:
                  s.live.set(s.fval);
                  break;
               case 4:
                  s.live.set(s.ival);
                  break;
               case 5:
                  s.live.setRangeLow(s.lo);
                  s.live.setRangeHigh(s.hi);
                  break;
               case 6:
                  s.live.set(s.sval);
                  break;
               case 7:
                  boolean[] f = Input.multiFlags(s);
                  String[] o = s.opts;

                  for (int i = 0; i < o.length && i < f.length; i++) {
                     s.live.setFlag(o[i], f[i]);
                  }
                  break;
               case 8:
                  s.live.set(s.sval);
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static int clamp(float v) {
      return v <= 0.0F ? 0 : (v >= 1.0F ? 255 : Math.round(v * 255.0F));
   }

   public static void seedMulti(List<DetailPage.Setting> list) {
      for (DetailPage.Setting s : list) {
         if (s.type == 7 && s.live != null) {
            boolean[] live = s.live.flags();
            boolean[] f = Input.multiFlags(s);

            for (int i = 0; i < f.length && i < live.length; i++) {
               f[i] = live[i];
            }
         }
      }
   }

   public static void applyVisibility(List<DetailPage.Setting> list) {
      for (DetailPage.Setting s : list) {
         if (s.name.endsWith(" Swap Back")) {
            String base = s.name.substring(0, s.name.length() - " Back".length());
            s.visible = false;

            for (DetailPage.Setting o : list) {
               if (o.name.equals(base)) {
                  s.visible = !"None".equals(o.sval);
               }
            }
         }
      }
   }
}
