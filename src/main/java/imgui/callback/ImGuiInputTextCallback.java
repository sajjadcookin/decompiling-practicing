package imgui.callback;

import imgui.ImGuiInputTextCallbackData;
import java.util.function.Consumer;

public abstract class ImGuiInputTextCallback implements Consumer<ImGuiInputTextCallbackData> {
   public final void accept(long ptr) {
      this.accept(new ImGuiInputTextCallbackData(ptr));
   }
}
