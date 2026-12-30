package imgui.internal;

import imgui.binding.ImGuiStruct;

public class ImGuiWindow extends ImGuiStruct {
   public ImGuiWindow(long ptr) {
      super(ptr);
      ImGui.init();
   }

   public boolean getScrollbarX() {
      return this.nGetScrollbarX();
   }

   private native boolean nGetScrollbarX();

   public boolean getScrollbarY() {
      return this.nGetScrollbarY();
   }

   private native boolean nGetScrollbarY();
}
