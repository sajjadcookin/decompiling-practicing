package net.lenni0451.classtransform.debugger.timings;

public class TimedTransformer {
   private final TimedGroup group;
   private final String name;

   public TimedTransformer(TimedGroup group, String name) {
      this.group = group;
      this.name = name;
   }

   public TimedGroup getGroup() {
      return this.group;
   }

   public String getName() {
      return this.name;
   }
}
