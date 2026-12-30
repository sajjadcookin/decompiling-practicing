package net.lenni0451.classtransform.exceptions;

public class SliceException extends IllegalArgumentException {
   public static SliceException unknown(String position, String target) {
      return new SliceException("Unknown " + position + " target in slice: " + target);
   }

   public static SliceException count(String position, String target, int count) {
      return count == 0
         ? new SliceException(position + " target in slice not found: " + target)
         : new SliceException(position + " target in slice has more than one match: " + target + " (" + count + " matches)");
   }

   private SliceException(String message) {
      super(message);
   }
}
