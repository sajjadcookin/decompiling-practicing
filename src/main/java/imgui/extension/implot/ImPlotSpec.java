package imgui.extension.implot;

import imgui.ImVec4;
import imgui.binding.ImGuiStructDestroyable;

public final class ImPlotSpec extends ImGuiStructDestroyable {
   public ImPlotSpec() {
   }

   public ImPlotSpec(long ptr) {
      super(ptr);
   }

   @Override
   protected long create() {
      return this.nCreate();
   }

   @Override
   public void destroy() {
      this.nFreeArrays(this.ptr);
      super.destroy();
   }

   private native long nCreate();

   private native void nFreeArrays(long var1);

   public ImVec4 getLineColor() {
      ImVec4 dst = new ImVec4();
      this.nGetLineColor(dst);
      return dst;
   }

   public float getLineColorX() {
      return this.nGetLineColorX();
   }

   public float getLineColorY() {
      return this.nGetLineColorY();
   }

   public float getLineColorZ() {
      return this.nGetLineColorZ();
   }

   public float getLineColorW() {
      return this.nGetLineColorW();
   }

   public void getLineColor(ImVec4 dst) {
      this.nGetLineColor(dst);
   }

   public void setLineColor(ImVec4 value) {
      this.nSetLineColor(value.x, value.y, value.z, value.w);
   }

   public void setLineColor(float valueX, float valueY, float valueZ, float valueW) {
      this.nSetLineColor(valueX, valueY, valueZ, valueW);
   }

   private native void nGetLineColor(ImVec4 var1);

   private native float nGetLineColorX();

   private native float nGetLineColorY();

   private native float nGetLineColorZ();

   private native float nGetLineColorW();

   private native void nSetLineColor(float var1, float var2, float var3, float var4);

   public float getLineWeight() {
      return this.nGetLineWeight();
   }

   public void setLineWeight(float value) {
      this.nSetLineWeight(value);
   }

   private native float nGetLineWeight();

   private native void nSetLineWeight(float var1);

   public ImVec4 getFillColor() {
      ImVec4 dst = new ImVec4();
      this.nGetFillColor(dst);
      return dst;
   }

   public float getFillColorX() {
      return this.nGetFillColorX();
   }

   public float getFillColorY() {
      return this.nGetFillColorY();
   }

   public float getFillColorZ() {
      return this.nGetFillColorZ();
   }

   public float getFillColorW() {
      return this.nGetFillColorW();
   }

   public void getFillColor(ImVec4 dst) {
      this.nGetFillColor(dst);
   }

   public void setFillColor(ImVec4 value) {
      this.nSetFillColor(value.x, value.y, value.z, value.w);
   }

   public void setFillColor(float valueX, float valueY, float valueZ, float valueW) {
      this.nSetFillColor(valueX, valueY, valueZ, valueW);
   }

   private native void nGetFillColor(ImVec4 var1);

   private native float nGetFillColorX();

   private native float nGetFillColorY();

   private native float nGetFillColorZ();

   private native float nGetFillColorW();

   private native void nSetFillColor(float var1, float var2, float var3, float var4);

   public float getFillAlpha() {
      return this.nGetFillAlpha();
   }

   public void setFillAlpha(float value) {
      this.nSetFillAlpha(value);
   }

   private native float nGetFillAlpha();

   private native void nSetFillAlpha(float var1);

   public int getMarker() {
      return this.nGetMarker();
   }

   public void setMarker(int value) {
      this.nSetMarker(value);
   }

   private native int nGetMarker();

   private native void nSetMarker(int var1);

   public float getMarkerSize() {
      return this.nGetMarkerSize();
   }

   public void setMarkerSize(float value) {
      this.nSetMarkerSize(value);
   }

   private native float nGetMarkerSize();

   private native void nSetMarkerSize(float var1);

   public ImVec4 getMarkerLineColor() {
      ImVec4 dst = new ImVec4();
      this.nGetMarkerLineColor(dst);
      return dst;
   }

   public float getMarkerLineColorX() {
      return this.nGetMarkerLineColorX();
   }

   public float getMarkerLineColorY() {
      return this.nGetMarkerLineColorY();
   }

   public float getMarkerLineColorZ() {
      return this.nGetMarkerLineColorZ();
   }

   public float getMarkerLineColorW() {
      return this.nGetMarkerLineColorW();
   }

   public void getMarkerLineColor(ImVec4 dst) {
      this.nGetMarkerLineColor(dst);
   }

   public void setMarkerLineColor(ImVec4 value) {
      this.nSetMarkerLineColor(value.x, value.y, value.z, value.w);
   }

   public void setMarkerLineColor(float valueX, float valueY, float valueZ, float valueW) {
      this.nSetMarkerLineColor(valueX, valueY, valueZ, valueW);
   }

   private native void nGetMarkerLineColor(ImVec4 var1);

   private native float nGetMarkerLineColorX();

   private native float nGetMarkerLineColorY();

   private native float nGetMarkerLineColorZ();

   private native float nGetMarkerLineColorW();

   private native void nSetMarkerLineColor(float var1, float var2, float var3, float var4);

   public ImVec4 getMarkerFillColor() {
      ImVec4 dst = new ImVec4();
      this.nGetMarkerFillColor(dst);
      return dst;
   }

   public float getMarkerFillColorX() {
      return this.nGetMarkerFillColorX();
   }

   public float getMarkerFillColorY() {
      return this.nGetMarkerFillColorY();
   }

   public float getMarkerFillColorZ() {
      return this.nGetMarkerFillColorZ();
   }

   public float getMarkerFillColorW() {
      return this.nGetMarkerFillColorW();
   }

   public void getMarkerFillColor(ImVec4 dst) {
      this.nGetMarkerFillColor(dst);
   }

   public void setMarkerFillColor(ImVec4 value) {
      this.nSetMarkerFillColor(value.x, value.y, value.z, value.w);
   }

   public void setMarkerFillColor(float valueX, float valueY, float valueZ, float valueW) {
      this.nSetMarkerFillColor(valueX, valueY, valueZ, valueW);
   }

   private native void nGetMarkerFillColor(ImVec4 var1);

   private native float nGetMarkerFillColorX();

   private native float nGetMarkerFillColorY();

   private native float nGetMarkerFillColorZ();

   private native float nGetMarkerFillColorW();

   private native void nSetMarkerFillColor(float var1, float var2, float var3, float var4);

   public float getSize() {
      return this.nGetSize();
   }

   public void setSize(float value) {
      this.nSetSize(value);
   }

   private native float nGetSize();

   private native void nSetSize(float var1);

   public int getOffset() {
      return this.nGetOffset();
   }

   public void setOffset(int value) {
      this.nSetOffset(value);
   }

   private native int nGetOffset();

   private native void nSetOffset(int var1);

   public int getStride() {
      return this.nGetStride();
   }

   public void setStride(int value) {
      this.nSetStride(value);
   }

   private native int nGetStride();

   private native void nSetStride(int var1);

   public int getFlags() {
      return this.nGetFlags();
   }

   public void setFlags(int value) {
      this.nSetFlags(value);
   }

   private native int nGetFlags();

   private native void nSetFlags(int var1);

   public void setLineColors(int[] colors) {
      this.nSetLineColors(colors, colors != null ? colors.length : 0);
   }

   public void setLineColors(int[] colors, int len) {
      this.nSetLineColors(colors, len);
   }

   private native void nSetLineColors(int[] var1, int var2);

   public void setFillColors(int[] colors) {
      this.nSetFillColors(colors, colors != null ? colors.length : 0);
   }

   public void setFillColors(int[] colors, int len) {
      this.nSetFillColors(colors, len);
   }

   private native void nSetFillColors(int[] var1, int var2);

   public void setMarkerSizes(float[] sizes) {
      this.nSetMarkerSizes(sizes, sizes != null ? sizes.length : 0);
   }

   public void setMarkerSizes(float[] sizes, int len) {
      this.nSetMarkerSizes(sizes, len);
   }

   private native void nSetMarkerSizes(float[] var1, int var2);

   public void setMarkerLineColors(int[] colors) {
      this.nSetMarkerLineColors(colors, colors != null ? colors.length : 0);
   }

   public void setMarkerLineColors(int[] colors, int len) {
      this.nSetMarkerLineColors(colors, len);
   }

   private native void nSetMarkerLineColors(int[] var1, int var2);

   public void setMarkerFillColors(int[] colors) {
      this.nSetMarkerFillColors(colors, colors != null ? colors.length : 0);
   }

   public void setMarkerFillColors(int[] colors, int len) {
      this.nSetMarkerFillColors(colors, len);
   }

   private native void nSetMarkerFillColors(int[] var1, int var2);
}
