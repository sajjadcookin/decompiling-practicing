package imgui.type;

public final class ImFloat extends Number implements Cloneable, Comparable<ImFloat> {
   private final float[] data = new float[]{0.0F};

   public ImFloat() {
   }

   public ImFloat(ImFloat imFloat) {
      this.data[0] = imFloat.data[0];
   }

   public ImFloat(float value) {
      this.set(value);
   }

   public float get() {
      return this.data[0];
   }

   public float[] getData() {
      return this.data;
   }

   public void set(float value) {
      this.data[0] = value;
   }

   public void set(ImFloat value) {
      this.set(value.get());
   }

   @Override
   public String toString() {
      return String.valueOf(this.get());
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         ImFloat imFloat = (ImFloat)o;
         return this.data[0] == imFloat.data[0];
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Float.hashCode(this.data[0]);
   }

   public ImFloat clone() {
      return new ImFloat(this);
   }

   public int compareTo(ImFloat o) {
      return Float.compare(this.get(), o.get());
   }

   @Override
   public int intValue() {
      return (int)this.get();
   }

   @Override
   public long longValue() {
      return (long)this.get();
   }

   @Override
   public float floatValue() {
      return this.get();
   }

   @Override
   public double doubleValue() {
      return this.get();
   }
}
