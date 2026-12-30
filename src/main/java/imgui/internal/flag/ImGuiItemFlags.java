package imgui.internal.flag;

public final class ImGuiItemFlags {
   public static final int None = 0;
   public static final int NoTabStop = 1;
   public static final int NoNav = 2;
   public static final int NoNavDefaultFocus = 4;
   public static final int ButtonRepeat = 8;
   public static final int AutoClosePopups = 16;
   public static final int AllowDuplicateId = 32;
   public static final int Disabled = 64;

   private ImGuiItemFlags() {
   }
}
