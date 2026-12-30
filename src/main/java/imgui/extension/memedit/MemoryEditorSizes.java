package imgui.extension.memedit;

import imgui.binding.ImGuiStructDestroyable;

public final class MemoryEditorSizes extends ImGuiStructDestroyable {
   public MemoryEditorSizes() {
   }

   public MemoryEditorSizes(long ptr) {
      super(ptr);
   }

   @Override
   protected long create() {
      return this.nCreate();
   }

   private native long nCreate();

   public int getAddrDigitsCount() {
      return this.nGetAddrDigitsCount();
   }

   public void setAddrDigitsCount(int value) {
      this.nSetAddrDigitsCount(value);
   }

   private native int nGetAddrDigitsCount();

   private native void nSetAddrDigitsCount(int var1);

   public float getLineHeight() {
      return this.nGetLineHeight();
   }

   public void setLineHeight(float value) {
      this.nSetLineHeight(value);
   }

   private native float nGetLineHeight();

   private native void nSetLineHeight(float var1);

   public float getGlyphWidth() {
      return this.nGetGlyphWidth();
   }

   public void setGlyphWidth(float value) {
      this.nSetGlyphWidth(value);
   }

   private native float nGetGlyphWidth();

   private native void nSetGlyphWidth(float var1);

   public float getHexCellWidth() {
      return this.nGetHexCellWidth();
   }

   public void setHexCellWidth(float value) {
      this.nSetHexCellWidth(value);
   }

   private native float nGetHexCellWidth();

   private native void nSetHexCellWidth(float var1);

   public float getSpacingBetweenMidCols() {
      return this.nGetSpacingBetweenMidCols();
   }

   public void setSpacingBetweenMidCols(float value) {
      this.nSetSpacingBetweenMidCols(value);
   }

   private native float nGetSpacingBetweenMidCols();

   private native void nSetSpacingBetweenMidCols(float var1);

   public float getOffsetHexMinX() {
      return this.nGetOffsetHexMinX();
   }

   public void setOffsetHexMinX(float value) {
      this.nSetOffsetHexMinX(value);
   }

   private native float nGetOffsetHexMinX();

   private native void nSetOffsetHexMinX(float var1);

   public float getOffsetHexMaxX() {
      return this.nGetOffsetHexMaxX();
   }

   public void setOffsetHexMaxX(float value) {
      this.nSetOffsetHexMaxX(value);
   }

   private native float nGetOffsetHexMaxX();

   private native void nSetOffsetHexMaxX(float var1);

   public float getOffsetAsciiMinX() {
      return this.nGetOffsetAsciiMinX();
   }

   public void setOffsetAsciiMinX(float value) {
      this.nSetOffsetAsciiMinX(value);
   }

   private native float nGetOffsetAsciiMinX();

   private native void nSetOffsetAsciiMinX(float var1);

   public float getOffsetAsciiMaxX() {
      return this.nGetOffsetAsciiMaxX();
   }

   public void setOffsetAsciiMaxX(float value) {
      this.nSetOffsetAsciiMaxX(value);
   }

   private native float nGetOffsetAsciiMaxX();

   private native void nSetOffsetAsciiMaxX(float var1);

   public float getWindowWidth() {
      return this.nGetWindowWidth();
   }

   public void setWindowWidth(float value) {
      this.nSetWindowWidth(value);
   }

   private native float nGetWindowWidth();

   private native void nSetWindowWidth(float var1);
}
