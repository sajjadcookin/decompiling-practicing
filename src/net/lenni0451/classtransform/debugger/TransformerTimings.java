package net.lenni0451.classtransform.debugger;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.lenni0451.classtransform.debugger.timings.TimedGroup;
import net.lenni0451.classtransform.debugger.timings.TimedTransformer;

public class TransformerTimings {
   private final Map<TimedTransformer, Integer> timings = new LinkedHashMap<>();
   private TimedGroup currentGroup;
   private String currentTransformer;
   private long currentStart;

   public Map<TimedTransformer, Integer> getTimings() {
      return Collections.unmodifiableMap(this.timings);
   }

   public void start(TimedGroup group, String transformer) {
      this.currentGroup = group;
      this.currentTransformer = transformer;
      this.currentStart = System.currentTimeMillis();
   }

   public void end() {
      long end = System.currentTimeMillis();
      this.timings.put(new TimedTransformer(this.currentGroup, this.currentTransformer), (int)(end - this.currentStart));
   }
}
