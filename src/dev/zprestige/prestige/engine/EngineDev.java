package dev.zprestige.prestige.engine;

import dev.zprestige.prestige.inject.SelfTest;
import dev.zprestige.prestige.ui.DevCmd;
import dev.zprestige.prestige.ui.bridge.Bridge;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1132;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4069;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_525;

public final class EngineDev implements ClientModInitializer {
   private static final String CMD = System.getProperty("prestige.engine.cmd");
   private static final List<String> QUEUE = new ArrayList<>();
   private static int waitTicks;
   private static int newWorldStage;
   private static String newWorldName;
   private static long reportEvery = Long.getLong("prestige.engine.report", 0L) * 20L;
   private static long ticks;
   private static int newWorldDelay;

   public void onInitializeClient() {
      if (CMD != null || reportEvery != 0L) {
         ClientTickEvents.END_CLIENT_TICK.register(EngineDev::tick);
         System.out.println("[Engine] dev driver active: " + CMD);
      }
   }

   private static void log(String s) {
      System.out.println("[Engine] " + s);
   }

   static void tick(class_310 mc) {
      try {
         ticks++;
         if (reportEvery > 0L && ticks % reportEvery == 0L) {
            log(EngineState.details());
         }

         if (CMD == null) {
            return;
         }

         Path p = Path.of(CMD);
         if (Files.exists(p)) {
            QUEUE.addAll(Files.readAllLines(p));
            Files.delete(p);
         }

         if (newWorldStage > 0) {
            newWorld(mc);
            return;
         }

         if (waitTicks > 0) {
            waitTicks--;
            return;
         }

         if (QUEUE.isEmpty()) {
            return;
         }

         String l = QUEUE.remove(0).trim();
         if (l.isEmpty() || l.startsWith("#")) {
            return;
         }

         run(mc, l);
      } catch (Throwable var3) {
         log("command failed: " + var3);
         var3.printStackTrace(System.out);
      }
   }

   private static void run(class_310 mc, String line) throws Exception {
      String cmd = line.contains(" ") ? line.substring(0, line.indexOf(32)) : line;
      String arg = line.length() > cmd.length() ? line.substring(cmd.length() + 1).trim() : "";
      switch (cmd) {
         case "wait":
            waitTicks = Integer.parseInt(arg);
            break;
         case "report":
            log(EngineState.details());
            break;
         case "injectselftest":
            log(SelfTest.run());
            break;
         case "listeners":
            String text = DevCmd.listeners();
            if (!arg.isEmpty()) {
               StringBuilder sb = new StringBuilder("LISTENERS owned by " + arg + ":");

               for (String sxx : text.split("\n")) {
                  if (sxx.contains(arg) && sxx.startsWith("  ")) {
                     sb.append("\n").append(sxx);
                  }
               }

               text = sb.toString();
            }

            log(text);
            break;
         case "loadtargets":
            ClassLoader cl = EngineDev.class.getClassLoader();
            List<String> missing = new ArrayList<>();
            InputStream in = EngineDev.class.getClassLoader().getResourceAsStream("prestige-engine/targets.named.list");

            for (String t : new String(in.readAllBytes()).split("\\R")) {
               if (!t.isBlank()) {
                  try {
                     Class.forName(t.trim(), false, cl);
                  } catch (Throwable var14) {
                     missing.add(t + " (" + var14 + ")");
                  }
               }
            }

            log("loadtargets: transformed=" + EngineState.transformed.size() + " failed=" + missing);
            break;
         case "enable":
         case "disable":
         case "toggle":
            Bridge.LiveModule mx = Bridge.byName(arg);
            if (mx == null) {
               log("no such module: " + arg);
               return;
            }

            boolean target = cmd.equals("toggle") ? !mx.enabled() : cmd.equals("enable");
            mx.setEnabled(target);
            log("module " + mx.name + " enabled=" + mx.enabled());
            break;
         case "set":
            String[] a = arg.split("\\|", 3);
            Bridge.LiveModule m = Bridge.byName(a[0]);
            Bridge.LiveSetting s = m == null ? null : m.setting(a[1]);
            if (s == null) {
               log("no such setting: " + arg);
               return;
            }

            Object cur = s.value();
            Object v;
            if (cur instanceof Boolean) {
               v = Boolean.parseBoolean(a[2]);
            } else if (cur instanceof Integer) {
               v = Integer.parseInt(a[2]);
            } else if (cur instanceof Float) {
               v = Float.parseFloat(a[2]);
            } else if (cur instanceof Double) {
               v = Double.parseDouble(a[2]);
            } else {
               v = a[2];
            }

            s.set(v);
            log("set " + a[0] + "." + a[1] + " " + cur + " -> " + s.value() + " (" + s.type + ")");
            break;
         case "get":
            String[] ax = arg.split("\\|", 2);
            Bridge.LiveModule mx = Bridge.byName(ax[0]);
            if (mx == null) {
               log("no such module: " + ax[0]);
               return;
            }

            if (ax.length == 1) {
               StringBuilder sb = new StringBuilder(mx.name + " enabled=" + mx.enabled() + " settings:");

               for (Bridge.LiveSetting sxx : mx.settings()) {
                  sb.append("\n    ").append(sxx.name).append(" = ").append(sxx.value()).append("  [").append(sxx.type).append("]");
               }

               log(sb.toString());
            } else {
               Bridge.LiveSetting sxx = mx.setting(ax[1]);
               log(ax[0] + "." + ax[1] + " = " + (sxx == null ? "<none>" : sxx.value()));
            }
            break;
         case "modstate":
            Bridge.LiveModule mx = Bridge.byName(arg);
            if (mx == null) {
               log("no such module: " + arg);
               return;
            }

            String owner = mx.handle.getClass().getSimpleName();
            int n = 0;

            for (String sx : DevCmd.listeners().split("\n")) {
               if (sx.startsWith("  ") && sx.contains(owner)) {
                  n++;
               }
            }

            log("modstate " + mx.name + " class=" + owner + " enabled=" + mx.enabled() + " eventTypesWithListener=" + n + " world=" + (mc.field_1687 != null));
            break;
         case "server":
            class_1132 server = mc.method_1576();
            if (server == null) {
               log("no integrated server");
               return;
            }

            server.execute(() -> server.method_3734().method_44252(server.method_3739(), arg));
            log("server command: " + arg);
            break;
         case "newworld":
            newWorldName = arg.isEmpty() ? "engine-test" : arg;
            newWorldStage = 1;
            break;
         case "world":
            mc.method_41735().method_57784(arg, () -> log("world load cancelled/failed"));
            log("loading world " + arg);
            break;
         case "screen":
            log(
               "screen="
                  + (mc.field_1755 == null ? null : mc.field_1755.getClass().getName())
                  + " world="
                  + (mc.field_1687 != null)
                  + " player="
                  + (mc.field_1724 != null)
            );
            break;
         case "shot":
            Path out = Path.of(arg).toAbsolutePath();
            Files.createDirectories(out.getParent());
            class_318.method_1663(mc.method_1522(), img -> {
               try {
                  img.method_4314(out);
                  log("shot written " + out);
               } catch (Exception var6x) {
                  log("shot failed " + var6x);
               } finally {
                  img.close();
               }
            });
            break;
         case "exit":
            log("final: " + EngineState.details());
            mc.method_1592();
            break;
         default:
            log("unknown command: " + line);
      }
   }

   private static void newWorld(class_310 mc) {
      class_437 s = mc.field_1755;
      switch (newWorldStage) {
         case 1:
            class_525.method_31130(mc, () -> {});
            newWorldStage = 2;
            waitTicks = 0;
            newWorldDelay = 40;
            break;
         case 2:
            if (newWorldDelay-- > 0) {
               return;
            }

            if (s instanceof class_525) {
               for (class_364 c : s.method_25396()) {
                  if (c instanceof class_4185 b && b.method_25369().getString().toLowerCase().contains("create new world")) {
                     try {
                        ((class_342)findName(s)).method_1852(newWorldName);
                     } catch (Throwable var6) {
                        log("name field: " + var6);
                     }

                     b.method_25306(null);
                     log("create world pressed: " + newWorldName);
                     newWorldStage = 3;
                     newWorldDelay = 2400;
                     return;
                  }
               }

               log("create button not found; screen children=" + s.method_25396().size());
               newWorldStage = 0;
            } else {
               log("expected CreateWorldScreen, got " + (s == null ? null : s.getClass().getName()));
               newWorldStage = 0;
            }
            break;
         case 3:
            if (mc.field_1687 != null && mc.field_1724 != null) {
               log("world ready (player in world)");
               newWorldStage = 0;
            } else if (newWorldDelay-- < 0) {
               log("world creation timed out");
               newWorldStage = 0;
            }
            break;
         default:
            newWorldStage = 0;
      }
   }

   private static Object findName(class_437 s) {
      List<Object> todo = new ArrayList<>(s.method_25396());

      for (int i = 0; i < todo.size(); i++) {
         Object o = todo.get(i);
         if (o instanceof class_342 t) {
            return t;
         }

         if (o instanceof class_4069 pe) {
            todo.addAll(pe.method_25396());
         }
      }

      throw new IllegalStateException("world name field not found");
   }
}
