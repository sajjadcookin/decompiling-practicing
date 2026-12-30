package dev.zprestige.prestige.engine;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class EngineState {
   public static volatile boolean installed;
   public static volatile boolean ready;
   public static final Set<String> transformed = ConcurrentHashMap.newKeySet();
   public static final ConcurrentHashMap<String, LongAdder> callbacks = new ConcurrentHashMap<>();
   public static final ConcurrentHashMap<String, LongAdder> events = new ConcurrentHashMap<>();

   private EngineState() {
   }

   public static void onCallback(String name) {
      LongAdder a = callbacks.get(name);
      if (a == null) {
         a = callbacks.computeIfAbsent(name, k -> {
            System.out.println("[Engine] FIRST_CALLBACK=" + k);
            return new LongAdder();
         });
      }

      a.increment();
   }

   public static void onEvent(Class<?> type) {
      String n = type.getSimpleName();
      LongAdder a = events.get(n);
      if (a == null) {
         a = events.computeIfAbsent(n, k -> new LongAdder());
      }

      a.increment();
   }

   public static void markReady(String why) {
      if (!ready) {
         ready = true;
         System.out.println("[Engine] READY (" + why + ") targets transformed=" + transformed.size());
      }
   }

   public static String summary() {
      StringBuilder sb = new StringBuilder("ENGINE installed=")
         .append(installed)
         .append(" ready=")
         .append(ready)
         .append(" transformed=")
         .append(transformed.size())
         .append(" callbacksSeen=")
         .append(callbacks.size())
         .append(" eventTypesSeen=")
         .append(events.size());
      long cb = 0L;
      long ev = 0L;

      for (LongAdder a : callbacks.values()) {
         cb += a.sum();
      }

      for (LongAdder a : events.values()) {
         ev += a.sum();
      }

      sb.append(" callbackTotal=").append(cb).append(" eventTotal=").append(ev);
      return sb.toString();
   }

   public static String details() {
      StringBuilder sb = new StringBuilder(summary());
      Map<String, Long> c = new TreeMap<>();
      callbacks.forEach((k, v) -> c.put(k, v.sum()));
      sb.append("\n  callbacks: ").append(c);
      Map<String, Long> e = new TreeMap<>();
      events.forEach((k, v) -> e.put(k, v.sum()));
      sb.append("\n  events: ").append(e);
      return sb.toString();
   }
}
