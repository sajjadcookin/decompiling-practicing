package dev.zprestige.prestige.ui.bridge;

import java.lang.reflect.Array;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

public final class DumpHook {
   private static final Set<String> SEEN = Collections.synchronizedSet(new HashSet<>());
   private static final IdentityHashMap<Object, Integer> IDS = new IdentityHashMap<>();

   private DumpHook() {
   }

   public static void log(Object arr, int idx, String cls) {
      try {
         int id;
         synchronized (IDS) {
            id = IDS.computeIfAbsent(arr, k -> IDS.size());
         }

         String key = cls + "#" + id + "#" + idx;
         if (!SEEN.add(key)) {
            return;
         }

         Object v = Array.get(arr, idx);
         String t = arr.getClass().getComponentType().getSimpleName();
         System.out
            .println(
               "[dump] "
                  + cls
                  + "\tarr"
                  + id
                  + "\t"
                  + Array.getLength(arr)
                  + "\t"
                  + idx
                  + "\t"
                  + t
                  + "\t"
                  + (v == null ? "null" : v.getClass().getSimpleName() + ":" + String.valueOf(v).replace("\n", "\n"))
            );
      } catch (Throwable var8) {
         System.out.println("[dump] error " + var8);
      }
   }

   public static void init(String list, ClassLoader cl) {
      for (String n : list.split(",")) {
         n = n.trim();
         if (!n.isEmpty()) {
            try {
               Class.forName("dev.zprestige.prestige." + n, true, cl);
               System.out.println("[dump] init ok " + n);
            } catch (Throwable var7) {
               System.out.println("[dump] init " + n + " failed: " + var7 + " / " + var7.getCause());
            }
         }
      }
   }
}
