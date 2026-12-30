package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.EventBus;
import dev.zprestige.prestige.ListenerEntry;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.engine.EngineState;
import dev.zprestige.prestige.gui.HudEditorScreen;
import dev.zprestige.prestige.hud.HudElement;
import dev.zprestige.prestige.module.combat.CobwebPlacer;
import dev.zprestige.prestige.render.QueuedSlotSelect;
import dev.zprestige.prestige.ui.bridge.Bridge;
import dev.zprestige.prestige.world.CobwebSwitchBackTask;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import org.joml.Matrix4f;

public final class DevCmd {
   private DevCmd() {
   }

   public static float[] toggleCenter(String name) {
      for (ModulesPage.Mod m : ModulesPage.P.mods) {
         if (m.name.equals(name)) {
            int cat = Input.catOf(m);
            if (cat < 0) {
               return null;
            }

            Ui.S.page = cat;
            ModulesPage.P.cat = cat;
            List<int[]> e = Input.entries();
            Input.Layout L = Input.layout(e);
            int idx = Input.modIdx(m);

            for (int i = 0; i < e.size(); i++) {
               if (e.get(i)[0] == cat && e.get(i)[1] == idx) {
                  float[] r = L.r[i];
                  return new float[]{r[0] + r[2] - 60.0F + 22.0F, r[1] + (ModulesPage.P.grid ? 14.0F : 30.0F) + 12.0F};
               }
            }
         }
      }

      return null;
   }

   public static String state(String name) {
      if (name.equals("hudsmoke")) {
         return hudSmoke();
      } else if (name.equals("cfgtest")) {
         return LocalConfigs.selfTest();
      } else if (name.equals("engine")) {
         return EngineState.details();
      } else if (name.equals("listeners")) {
         return listeners();
      } else {
         for (ModulesPage.Mod m : ModulesPage.P.mods) {
            if (m.name.equals(name)) {
               Bridge.LiveModule l = m.live;
               if (l == null) {
                  return name + " ui=" + m.enabled + " live=<none>";
               }

               Bridge.LiveSetting es = l.enabledSettingForTest();
               return name + " ui=" + m.enabled + " live.a()=" + l.enabled() + " enabledSetting.value=" + (es == null ? null : es.value());
            }
         }

         return name + " <unknown module>";
      }
   }

   public static String listeners() {
      try {
         Map<?, ?> map = (Map<?, ?>)fieldOfType(EventBus.class, Map.class).get(Prestige.eventBus);
         int total = 0;
         StringBuilder sb = new StringBuilder();
         TreeMap<String, String> sorted = new TreeMap<>();

         for (Entry<?, ?> e : map.entrySet()) {
            Object[] arr = (Object[])e.getValue();
            total += arr.length;
            TreeSet<String> owners = new TreeSet<>();

            for (Object le : arr) {
               owners.add(((ListenerEntry)le).getTarget().getClass().getSimpleName());
            }

            sorted.put(((Class)e.getKey()).getSimpleName(), owners.toString());
         }

         sb.append("LISTENERS types=").append(map.size()).append(" entries=").append(total);
         sorted.forEach((k, v) -> sb.append(System.lineSeparator()).append("  ").append(k).append(" <- ").append(v));
         return sb.toString();
      } catch (Throwable var12) {
         Throwable r = var12;

         while (r.getCause() != null) {
            r = r.getCause();
         }

         return "LISTENERS failed " + r;
      }
   }

   private static String hudSmoke() {
      StringBuilder sb = new StringBuilder("HUDSMOKE");

      try {
         HudElement[] els = (HudElement[])fieldOfType(HudEditorScreen.class, HudElement[].class).get(Prestige.hudEditorScreen);
         sb.append(" elements=").append(els.length);
         Matrix4f mat = new Matrix4f();

         for (HudElement el : els) {
            String n = el.getClass().getSimpleName();

            try {
               el.x = 20.0F;
               el.y = 20.0F;
               el.width = 80.0F;
               el.height = 24.0F;
               el.renderEditorOutline(mat);
               sb.append(" [").append(n).append(".renderEditorOutline ok]");
            } catch (Throwable var10) {
               Throwable r = var10;

               while (r.getCause() != null) {
                  r = r.getCause();
               }

               sb.append(" [").append(n).append(".renderEditorOutline FAIL ").append(r).append("]");
            }
         }

         new QueuedSlotSelect(Prestige.silentRotationManager, 0).run();
         sb.append(" [QueuedSlotSelect.run ok]");
         Bridge.LiveModule cw = Bridge.byName("Cobweb Placer");
         if (cw != null) {
            new CobwebSwitchBackTask((CobwebPlacer)cw.handle).run();
            sb.append(" [CobwebSwitchBackTask.run ok]");
         } else {
            sb.append(" [CobwebSwitchBackTask: module not found]");
         }
      } catch (Throwable var11) {
         Throwable r = var11;

         while (r.getCause() != null) {
            r = r.getCause();
         }

         sb.append(" ABORT ").append(r);
      }

      return sb.toString();
   }

   private static Field fieldOfType(Class<?> owner, Class<?> type) throws NoSuchFieldException {
      for (Field f : owner.getDeclaredFields()) {
         if (!Modifier.isStatic(f.getModifiers()) && type.isAssignableFrom(f.getType())) {
            f.setAccessible(true);
            return f;
         }
      }

      throw new NoSuchFieldException(type.getSimpleName() + " in " + owner.getSimpleName());
   }
}
