package imgui.assertion;

public abstract class ImAssertCallback {
   public void imAssert(String assertion, int line, String file) {
      try {
         this.imAssertCallback(assertion, line, file);
      } catch (Exception var5) {
         System.err.println("WARNING: Exception thrown in Dear ImGui Assertion Callback!");
         System.err.println("Dear ImGui Assertion Failed: " + assertion);
         System.err.println("Assertion Located At: " + file + ":" + line);
         var5.printStackTrace();
      }

      System.exit(1);
   }

   public abstract void imAssertCallback(String var1, int var2, String var3);
}
