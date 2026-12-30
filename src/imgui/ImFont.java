package imgui;

import imgui.binding.ImGuiStructDestroyable;

public final class ImFont extends ImGuiStructDestroyable {
   public ImFont() {
   }

   public ImFont(long ptr) {
      super(ptr);
   }

   @Override
   protected long create() {
      return this.nCreate();
   }

   private native long nCreate();

   public float getLegacySize() {
      return this.nGetLegacySize();
   }

   public void setLegacySize(float value) {
      this.nSetLegacySize(value);
   }

   private native float nGetLegacySize();

   private native void nSetLegacySize(float var1);

   public short getEllipsisChar() {
      return this.nGetEllipsisChar();
   }

   public void setEllipsisChar(short value) {
      this.nSetEllipsisChar(value);
   }

   private native short nGetEllipsisChar();

   private native void nSetEllipsisChar(short var1);

   public short getFallbackChar() {
      return this.nGetFallbackChar();
   }

   public void setFallbackChar(short value) {
      this.nSetFallbackChar(value);
   }

   private native short nGetFallbackChar();

   private native void nSetFallbackChar(short var1);

   public float getScale() {
      return this.nGetScale();
   }

   public void setScale(float value) {
      this.nSetScale(value);
   }

   private native float nGetScale();

   private native void nSetScale(float var1);

   public boolean isLoaded() {
      return this.nIsLoaded();
   }

   private native boolean nIsLoaded();

   public String getDebugName() {
      return this.nGetDebugName();
   }

   private native String nGetDebugName();

   public ImVec2 calcTextSizeA(float size, float maxWidth, float wrapWidth, String textBegin) {
      ImVec2 dst = new ImVec2();
      this.nCalcTextSizeA(dst, size, maxWidth, wrapWidth, textBegin);
      return dst;
   }

   public float calcTextSizeAX(float size, float maxWidth, float wrapWidth, String textBegin) {
      return this.nCalcTextSizeAX(size, maxWidth, wrapWidth, textBegin);
   }

   public float calcTextSizeAY(float size, float maxWidth, float wrapWidth, String textBegin) {
      return this.nCalcTextSizeAY(size, maxWidth, wrapWidth, textBegin);
   }

   public void calcTextSizeA(ImVec2 dst, float size, float maxWidth, float wrapWidth, String textBegin) {
      this.nCalcTextSizeA(dst, size, maxWidth, wrapWidth, textBegin);
   }

   public ImVec2 calcTextSizeA(float size, float maxWidth, float wrapWidth, String textBegin, String textEnd) {
      ImVec2 dst = new ImVec2();
      this.nCalcTextSizeA(dst, size, maxWidth, wrapWidth, textBegin, textEnd);
      return dst;
   }

   public float calcTextSizeAX(float size, float maxWidth, float wrapWidth, String textBegin, String textEnd) {
      return this.nCalcTextSizeAX(size, maxWidth, wrapWidth, textBegin, textEnd);
   }

   public float calcTextSizeAY(float size, float maxWidth, float wrapWidth, String textBegin, String textEnd) {
      return this.nCalcTextSizeAY(size, maxWidth, wrapWidth, textBegin, textEnd);
   }

   public void calcTextSizeA(ImVec2 dst, float size, float maxWidth, float wrapWidth, String textBegin, String textEnd) {
      this.nCalcTextSizeA(dst, size, maxWidth, wrapWidth, textBegin, textEnd);
   }

   private native void nCalcTextSizeA(ImVec2 var1, float var2, float var3, float var4, String var5);

   private native float nCalcTextSizeAX(float var1, float var2, float var3, String var4);

   private native float nCalcTextSizeAY(float var1, float var2, float var3, String var4);

   private native void nCalcTextSizeA(ImVec2 var1, float var2, float var3, float var4, String var5, String var6);

   private native float nCalcTextSizeAX(float var1, float var2, float var3, String var4, String var5);

   private native float nCalcTextSizeAY(float var1, float var2, float var3, String var4, String var5);

   @Deprecated
   public String calcWordWrapPositionA(float scale, String text, String textEnd, float wrapWidth) {
      return this.nCalcWordWrapPositionA(scale, text, textEnd, wrapWidth);
   }

   private native String nCalcWordWrapPositionA(float var1, String var2, String var3, float var4);

   public void renderChar(ImDrawList drawList, float size, ImVec2 pos, int col, int c) {
      this.nRenderChar(drawList.ptr, size, pos.x, pos.y, col, c);
   }

   public void renderChar(ImDrawList drawList, float size, float posX, float posY, int col, int c) {
      this.nRenderChar(drawList.ptr, size, posX, posY, col, c);
   }

   private native void nRenderChar(long var1, float var3, float var4, float var5, int var6, int var7);

   public void renderText(ImDrawList drawList, float size, ImVec2 pos, int col, ImVec4 clipRect, String textBegin, String textEnd) {
      this.nRenderText(drawList.ptr, size, pos.x, pos.y, col, clipRect.x, clipRect.y, clipRect.z, clipRect.w, textBegin, textEnd);
   }

   public void renderText(
      ImDrawList drawList,
      float size,
      float posX,
      float posY,
      int col,
      float clipRectX,
      float clipRectY,
      float clipRectZ,
      float clipRectW,
      String textBegin,
      String textEnd
   ) {
      this.nRenderText(drawList.ptr, size, posX, posY, col, clipRectX, clipRectY, clipRectZ, clipRectW, textBegin, textEnd);
   }

   public void renderText(ImDrawList drawList, float size, ImVec2 pos, int col, ImVec4 clipRect, String textBegin, String textEnd, float wrapWidth) {
      this.nRenderText(drawList.ptr, size, pos.x, pos.y, col, clipRect.x, clipRect.y, clipRect.z, clipRect.w, textBegin, textEnd, wrapWidth);
   }

   public void renderText(
      ImDrawList drawList,
      float size,
      float posX,
      float posY,
      int col,
      float clipRectX,
      float clipRectY,
      float clipRectZ,
      float clipRectW,
      String textBegin,
      String textEnd,
      float wrapWidth
   ) {
      this.nRenderText(drawList.ptr, size, posX, posY, col, clipRectX, clipRectY, clipRectZ, clipRectW, textBegin, textEnd, wrapWidth);
   }

   public void renderText(ImDrawList drawList, float size, ImVec2 pos, int col, ImVec4 clipRect, String textBegin, String textEnd, float wrapWidth, int flags) {
      this.nRenderText(drawList.ptr, size, pos.x, pos.y, col, clipRect.x, clipRect.y, clipRect.z, clipRect.w, textBegin, textEnd, wrapWidth, flags);
   }

   public void renderText(
      ImDrawList drawList,
      float size,
      float posX,
      float posY,
      int col,
      float clipRectX,
      float clipRectY,
      float clipRectZ,
      float clipRectW,
      String textBegin,
      String textEnd,
      float wrapWidth,
      int flags
   ) {
      this.nRenderText(drawList.ptr, size, posX, posY, col, clipRectX, clipRectY, clipRectZ, clipRectW, textBegin, textEnd, wrapWidth, flags);
   }

   public void renderText(ImDrawList drawList, float size, ImVec2 pos, int col, ImVec4 clipRect, String textBegin, String textEnd, int flags) {
      this.nRenderText(drawList.ptr, size, pos.x, pos.y, col, clipRect.x, clipRect.y, clipRect.z, clipRect.w, textBegin, textEnd, flags);
   }

   public void renderText(
      ImDrawList drawList,
      float size,
      float posX,
      float posY,
      int col,
      float clipRectX,
      float clipRectY,
      float clipRectZ,
      float clipRectW,
      String textBegin,
      String textEnd,
      int flags
   ) {
      this.nRenderText(drawList.ptr, size, posX, posY, col, clipRectX, clipRectY, clipRectZ, clipRectW, textBegin, textEnd, flags);
   }

   private native void nRenderText(
      long var1, float var3, float var4, float var5, int var6, float var7, float var8, float var9, float var10, String var11, String var12
   );

   private native void nRenderText(
      long var1, float var3, float var4, float var5, int var6, float var7, float var8, float var9, float var10, String var11, String var12, float var13
   );

   private native void nRenderText(
      long var1,
      float var3,
      float var4,
      float var5,
      int var6,
      float var7,
      float var8,
      float var9,
      float var10,
      String var11,
      String var12,
      float var13,
      int var14
   );

   private native void nRenderText(
      long var1, float var3, float var4, float var5, int var6, float var7, float var8, float var9, float var10, String var11, String var12, int var13
   );
}
