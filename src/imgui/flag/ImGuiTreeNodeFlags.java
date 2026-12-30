package imgui.flag;

public final class ImGuiTreeNodeFlags {
   public static final int None = 0;
   public static final int Selected = 1;
   public static final int Framed = 2;
   public static final int AllowOverlap = 4;
   public static final int NoTreePushOnOpen = 8;
   public static final int NoAutoOpenOnLog = 16;
   public static final int DefaultOpen = 32;
   public static final int OpenOnDoubleClick = 64;
   public static final int OpenOnArrow = 128;
   public static final int Leaf = 256;
   public static final int Bullet = 512;
   public static final int FramePadding = 1024;
   public static final int SpanAvailWidth = 2048;
   public static final int SpanFullWidth = 4096;
   public static final int SpanLabelWidth = 8192;
   public static final int SpanAllColumns = 16384;
   public static final int LabelSpanAllColumns = 32768;
   public static final int NavLeftJumpsToParent = 131072;
   public static final int CollapsingHeader = 26;
   public static final int DrawLinesNone = 262144;
   public static final int DrawLinesFull = 524288;
   public static final int DrawLinesToNodes = 1048576;
   public static final int NavLeftJumpsBackHere = 131072;
   public static final int SpanTextWidth = 8192;

   private ImGuiTreeNodeFlags() {
   }
}
