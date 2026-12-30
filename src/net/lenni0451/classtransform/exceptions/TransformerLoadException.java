package net.lenni0451.classtransform.exceptions;

public class TransformerLoadException extends RuntimeException {
   public TransformerLoadException(String name, Throwable cause) {
      super("Failed to load transformer: " + name, cause);
   }
}
