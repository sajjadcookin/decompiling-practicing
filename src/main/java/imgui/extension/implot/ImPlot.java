package imgui.extension.implot;

import imgui.ImDrawList;
import imgui.ImVec2;
import imgui.ImVec4;
import imgui.internal.ImGuiContext;
import imgui.type.ImBoolean;
import imgui.type.ImDouble;
import imgui.type.ImFloat;

public final class ImPlot {
   private static final ImPlotStyle _GETSTYLE_1 = new ImPlotStyle(0L);
   private static final ImPlotInputMap _GETINPUTMAP_1 = new ImPlotInputMap(0L);

   private ImPlot() {
   }

   public static ImPlotContext createContext() {
      return new ImPlotContext(nCreateContext());
   }

   private static native long nCreateContext();

   public static void destroyContext() {
      nDestroyContext();
   }

   public static void destroyContext(ImPlotContext ctx) {
      nDestroyContext(ctx.ptr);
   }

   private static native void nDestroyContext();

   private static native void nDestroyContext(long var0);

   public static ImPlotContext getCurrentContext() {
      return new ImPlotContext(nGetCurrentContext());
   }

   private static native long nGetCurrentContext();

   public static void setCurrentContext(ImPlotContext ctx) {
      nSetCurrentContext(ctx.ptr);
   }

   private static native void nSetCurrentContext(long var0);

   public static void setImGuiContext(ImGuiContext ctx) {
      nSetImGuiContext(ctx.ptr);
   }

   private static native void nSetImGuiContext(long var0);

   public static boolean beginPlot(String titleId) {
      return nBeginPlot(titleId);
   }

   public static boolean beginPlot(String titleId, ImVec2 size) {
      return nBeginPlot(titleId, size.x, size.y);
   }

   public static boolean beginPlot(String titleId, float sizeX, float sizeY) {
      return nBeginPlot(titleId, sizeX, sizeY);
   }

   public static boolean beginPlot(String titleId, ImVec2 size, int flags) {
      return nBeginPlot(titleId, size.x, size.y, flags);
   }

   public static boolean beginPlot(String titleId, float sizeX, float sizeY, int flags) {
      return nBeginPlot(titleId, sizeX, sizeY, flags);
   }

   public static boolean beginPlot(String titleId, int flags) {
      return nBeginPlot(titleId, flags);
   }

   private static native boolean nBeginPlot(String var0);

   private static native boolean nBeginPlot(String var0, float var1, float var2);

   private static native boolean nBeginPlot(String var0, float var1, float var2, int var3);

   private static native boolean nBeginPlot(String var0, int var1);

   public static void endPlot() {
      nEndPlot();
   }

   private static native void nEndPlot();

   public static boolean beginSubplots(String titleID, int rows, int cols, ImVec2 size) {
      return nBeginSubplots(titleID, rows, cols, size.x, size.y);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, float sizeX, float sizeY) {
      return nBeginSubplots(titleID, rows, cols, sizeX, sizeY);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, ImVec2 size, int flags) {
      return nBeginSubplots(titleID, rows, cols, size.x, size.y, flags);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, float sizeX, float sizeY, int flags) {
      return nBeginSubplots(titleID, rows, cols, sizeX, sizeY, flags);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, ImVec2 size, int flags, float[] rowRatios) {
      return nBeginSubplots(titleID, rows, cols, size.x, size.y, flags, rowRatios);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, float sizeX, float sizeY, int flags, float[] rowRatios) {
      return nBeginSubplots(titleID, rows, cols, sizeX, sizeY, flags, rowRatios);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, ImVec2 size, int flags, float[] rowRatios, float[] colRatios) {
      return nBeginSubplots(titleID, rows, cols, size.x, size.y, flags, rowRatios, colRatios);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, float sizeX, float sizeY, int flags, float[] rowRatios, float[] colRatios) {
      return nBeginSubplots(titleID, rows, cols, sizeX, sizeY, flags, rowRatios, colRatios);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, ImVec2 size, float[] rowRatios, float[] colRatios) {
      return nBeginSubplots(titleID, rows, cols, size.x, size.y, rowRatios, colRatios);
   }

   public static boolean beginSubplots(String titleID, int rows, int cols, float sizeX, float sizeY, float[] rowRatios, float[] colRatios) {
      return nBeginSubplots(titleID, rows, cols, sizeX, sizeY, rowRatios, colRatios);
   }

   private static native boolean nBeginSubplots(String var0, int var1, int var2, float var3, float var4);

   private static native boolean nBeginSubplots(String var0, int var1, int var2, float var3, float var4, int var5);

   private static native boolean nBeginSubplots(String var0, int var1, int var2, float var3, float var4, int var5, float[] var6);

   private static native boolean nBeginSubplots(String var0, int var1, int var2, float var3, float var4, int var5, float[] var6, float[] var7);

   private static native boolean nBeginSubplots(String var0, int var1, int var2, float var3, float var4, float[] var5, float[] var6);

   public static void endSubplots() {
      nEndSubplots();
   }

   private static native void nEndSubplots();

   public static void setupAxis(int axis) {
      nSetupAxis(axis);
   }

   public static void setupAxis(int axis, String label) {
      nSetupAxis(axis, label);
   }

   public static void setupAxis(int axis, String label, int flags) {
      nSetupAxis(axis, label, flags);
   }

   public static void setupAxis(int axis, int flags) {
      nSetupAxis(axis, flags);
   }

   private static native void nSetupAxis(int var0);

   private static native void nSetupAxis(int var0, String var1);

   private static native void nSetupAxis(int var0, String var1, int var2);

   private static native void nSetupAxis(int var0, int var1);

   public static void setupAxisLimits(int axis, double vMin, double vMax) {
      nSetupAxisLimits(axis, vMin, vMax);
   }

   public static void setupAxisLimits(int axis, double vMin, double vMax, int cond) {
      nSetupAxisLimits(axis, vMin, vMax, cond);
   }

   private static native void nSetupAxisLimits(int var0, double var1, double var3);

   private static native void nSetupAxisLimits(int var0, double var1, double var3, int var5);

   public static void setupAxisLinks(int axis, ImDouble linkMin, ImDouble linkMax) {
      nSetupAxisLinks(axis, linkMin != null ? linkMin.getData() : null, linkMax != null ? linkMax.getData() : null);
   }

   private static native void nSetupAxisLinks(int var0, double[] var1, double[] var2);

   public static void setupAxisFormat(int axis, String fmt) {
      nSetupAxisFormat(axis, fmt);
   }

   private static native void nSetupAxisFormat(int var0, String var1);

   public static void setupAxisTicks(int axis, double[] values, int nTicks) {
      nSetupAxisTicks(axis, values, nTicks);
   }

   public static void setupAxisTicks(int axis, double[] values, int nTicks, String[] labels) {
      nSetupAxisTicks(axis, values, nTicks, labels, labels.length);
   }

   public static void setupAxisTicks(int axis, double[] values, int nTicks, String[] labels, boolean keepDefault) {
      nSetupAxisTicks(axis, values, nTicks, labels, labels.length, keepDefault);
   }

   public static void setupAxisTicks(int axis, double[] values, int nTicks, boolean keepDefault) {
      nSetupAxisTicks(axis, values, nTicks, keepDefault);
   }

   private static native void nSetupAxisTicks(int var0, double[] var1, int var2);

   private static native void nSetupAxisTicks(int var0, double[] var1, int var2, String[] var3, int var4);

   private static native void nSetupAxisTicks(int var0, double[] var1, int var2, String[] var3, int var4, boolean var5);

   private static native void nSetupAxisTicks(int var0, double[] var1, int var2, boolean var3);

   public static void setupAxisTicks(int axis, double vMin, double vMax, int nTicks) {
      nSetupAxisTicks(axis, vMin, vMax, nTicks);
   }

   public static void setupAxisTicks(int axis, double vMin, double vMax, int nTicks, String[] labels) {
      nSetupAxisTicks(axis, vMin, vMax, nTicks, labels, labels.length);
   }

   public static void setupAxisTicks(int axis, double vMin, double vMax, int nTicks, String[] labels, boolean keepDefault) {
      nSetupAxisTicks(axis, vMin, vMax, nTicks, labels, labels.length, keepDefault);
   }

   public static void setupAxisTicks(int axis, double vMin, double vMax, int nTicks, boolean keepDefault) {
      nSetupAxisTicks(axis, vMin, vMax, nTicks, keepDefault);
   }

   private static native void nSetupAxisTicks(int var0, double var1, double var3, int var5);

   private static native void nSetupAxisTicks(int var0, double var1, double var3, int var5, String[] var6, int var7);

   private static native void nSetupAxisTicks(int var0, double var1, double var3, int var5, String[] var6, int var7, boolean var8);

   private static native void nSetupAxisTicks(int var0, double var1, double var3, int var5, boolean var6);

   public static void setupAxisScale(int axis, int scale) {
      nSetupAxisScale(axis, scale);
   }

   private static native void nSetupAxisScale(int var0, int var1);

   public static void setupAxisLimitsConstraints(int axis, double vMin, double vMax) {
      nSetupAxisLimitsConstraints(axis, vMin, vMax);
   }

   private static native void nSetupAxisLimitsConstraints(int var0, double var1, double var3);

   public static void setupAxisZoomConstraints(int axis, double vMin, double vMax) {
      nSetupAxisZoomConstraints(axis, vMin, vMax);
   }

   private static native void nSetupAxisZoomConstraints(int var0, double var1, double var3);

   public static void setupAxes(String xLabel, String yLabel) {
      nSetupAxes(xLabel, yLabel);
   }

   public static void setupAxes(String xLabel, String yLabel, int xFlags) {
      nSetupAxes(xLabel, yLabel, xFlags);
   }

   public static void setupAxes(String xLabel, String yLabel, int xFlags, int yFlags) {
      nSetupAxes(xLabel, yLabel, xFlags, yFlags);
   }

   private static native void nSetupAxes(String var0, String var1);

   private static native void nSetupAxes(String var0, String var1, int var2);

   private static native void nSetupAxes(String var0, String var1, int var2, int var3);

   public static void setupAxesLimits(double xMin, double xMax, double yMin, double yMax) {
      nSetupAxesLimits(xMin, xMax, yMin, yMax);
   }

   public static void setupAxesLimits(double xMin, double xMax, double yMin, double yMax, int cond) {
      nSetupAxesLimits(xMin, xMax, yMin, yMax, cond);
   }

   private static native void nSetupAxesLimits(double var0, double var2, double var4, double var6);

   private static native void nSetupAxesLimits(double var0, double var2, double var4, double var6, int var8);

   public static void setupLegend(int location) {
      nSetupLegend(location);
   }

   public static void setupLegend(int location, int flags) {
      nSetupLegend(location, flags);
   }

   private static native void nSetupLegend(int var0);

   private static native void nSetupLegend(int var0, int var1);

   public static void setupMouseText(int location) {
      nSetupMouseText(location);
   }

   public static void setupMouseText(int location, int flags) {
      nSetupMouseText(location, flags);
   }

   private static native void nSetupMouseText(int var0);

   private static native void nSetupMouseText(int var0, int var1);

   public static void setupFinish() {
      nSetupFinish();
   }

   private static native void nSetupFinish();

   public static void setNextAxisLimits(int axis, double vMin, double vMax) {
      nSetNextAxisLimits(axis, vMin, vMax);
   }

   public static void setNextAxisLimits(int axis, double vMin, double vMax, int cond) {
      nSetNextAxisLimits(axis, vMin, vMax, cond);
   }

   private static native void nSetNextAxisLimits(int var0, double var1, double var3);

   private static native void nSetNextAxisLimits(int var0, double var1, double var3, int var5);

   public static void setNextAxisLinks(int axis, ImDouble linkMin, ImDouble linkMax) {
      nSetNextAxisLinks(axis, linkMin != null ? linkMin.getData() : null, linkMax != null ? linkMax.getData() : null);
   }

   private static native void nSetNextAxisLinks(int var0, double[] var1, double[] var2);

   public static void setNextAxisToFit(int axis) {
      nSetNextAxisToFit(axis);
   }

   private static native void nSetNextAxisToFit(int var0);

   public static void setNextAxesLimits(double xMin, double xMax, double yMin, double yMax) {
      nSetNextAxesLimits(xMin, xMax, yMin, yMax);
   }

   public static void setNextAxesLimits(double xMin, double xMax, double yMin, double yMax, int cond) {
      nSetNextAxesLimits(xMin, xMax, yMin, yMax, cond);
   }

   private static native void nSetNextAxesLimits(double var0, double var2, double var4, double var6);

   private static native void nSetNextAxesLimits(double var0, double var2, double var4, double var6, int var8);

   public static void setNextAxesToFit() {
      nSetNextAxesToFit();
   }

   private static native void nSetNextAxesToFit();

   public static void plotLine(String labelId, short[] values) {
      nPlotLine(labelId, values);
   }

   public static void plotLine(String labelId, short[] values, double xscale) {
      nPlotLine(labelId, values, xscale);
   }

   public static void plotLine(String labelId, short[] values, double xscale, double xstart) {
      nPlotLine(labelId, values, xscale, xstart);
   }

   public static void plotLine(String labelId, short[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLine(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLine(String var0, short[] var1);

   private static native void nPlotLine(String var0, short[] var1, double var2);

   private static native void nPlotLine(String var0, short[] var1, double var2, double var4);

   private static native void nPlotLine(String var0, short[] var1, double var2, double var4, long var6);

   public static void plotLine(String labelId, int[] values) {
      nPlotLine(labelId, values);
   }

   public static void plotLine(String labelId, int[] values, double xscale) {
      nPlotLine(labelId, values, xscale);
   }

   public static void plotLine(String labelId, int[] values, double xscale, double xstart) {
      nPlotLine(labelId, values, xscale, xstart);
   }

   public static void plotLine(String labelId, int[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLine(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLine(String var0, int[] var1);

   private static native void nPlotLine(String var0, int[] var1, double var2);

   private static native void nPlotLine(String var0, int[] var1, double var2, double var4);

   private static native void nPlotLine(String var0, int[] var1, double var2, double var4, long var6);

   public static void plotLine(String labelId, long[] values) {
      nPlotLine(labelId, values);
   }

   public static void plotLine(String labelId, long[] values, double xscale) {
      nPlotLine(labelId, values, xscale);
   }

   public static void plotLine(String labelId, long[] values, double xscale, double xstart) {
      nPlotLine(labelId, values, xscale, xstart);
   }

   public static void plotLine(String labelId, long[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLine(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLine(String var0, long[] var1);

   private static native void nPlotLine(String var0, long[] var1, double var2);

   private static native void nPlotLine(String var0, long[] var1, double var2, double var4);

   private static native void nPlotLine(String var0, long[] var1, double var2, double var4, long var6);

   public static void plotLine(String labelId, float[] values) {
      nPlotLine(labelId, values);
   }

   public static void plotLine(String labelId, float[] values, double xscale) {
      nPlotLine(labelId, values, xscale);
   }

   public static void plotLine(String labelId, float[] values, double xscale, double xstart) {
      nPlotLine(labelId, values, xscale, xstart);
   }

   public static void plotLine(String labelId, float[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLine(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLine(String var0, float[] var1);

   private static native void nPlotLine(String var0, float[] var1, double var2);

   private static native void nPlotLine(String var0, float[] var1, double var2, double var4);

   private static native void nPlotLine(String var0, float[] var1, double var2, double var4, long var6);

   public static void plotLine(String labelId, double[] values) {
      nPlotLine(labelId, values);
   }

   public static void plotLine(String labelId, double[] values, double xscale) {
      nPlotLine(labelId, values, xscale);
   }

   public static void plotLine(String labelId, double[] values, double xscale, double xstart) {
      nPlotLine(labelId, values, xscale, xstart);
   }

   public static void plotLine(String labelId, double[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLine(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLine(String var0, double[] var1);

   private static native void nPlotLine(String var0, double[] var1, double var2);

   private static native void nPlotLine(String var0, double[] var1, double var2, double var4);

   private static native void nPlotLine(String var0, double[] var1, double var2, double var4, long var6);

   public static void plotLineV(String labelId, short[] values, int count) {
      nPlotLineV(labelId, values, count);
   }

   public static void plotLineV(String labelId, short[] values, int count, double xscale) {
      nPlotLineV(labelId, values, count, xscale);
   }

   public static void plotLineV(String labelId, short[] values, int count, double xscale, double xstart) {
      nPlotLineV(labelId, values, count, xscale, xstart);
   }

   public static void plotLineV(String labelId, short[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLineV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLineV(String var0, short[] var1, int var2);

   private static native void nPlotLineV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotLineV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotLineV(String var0, short[] var1, int var2, double var3, double var5, long var7);

   public static void plotLineV(String labelId, int[] values, int count) {
      nPlotLineV(labelId, values, count);
   }

   public static void plotLineV(String labelId, int[] values, int count, double xscale) {
      nPlotLineV(labelId, values, count, xscale);
   }

   public static void plotLineV(String labelId, int[] values, int count, double xscale, double xstart) {
      nPlotLineV(labelId, values, count, xscale, xstart);
   }

   public static void plotLineV(String labelId, int[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLineV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLineV(String var0, int[] var1, int var2);

   private static native void nPlotLineV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotLineV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotLineV(String var0, int[] var1, int var2, double var3, double var5, long var7);

   public static void plotLineV(String labelId, long[] values, int count) {
      nPlotLineV(labelId, values, count);
   }

   public static void plotLineV(String labelId, long[] values, int count, double xscale) {
      nPlotLineV(labelId, values, count, xscale);
   }

   public static void plotLineV(String labelId, long[] values, int count, double xscale, double xstart) {
      nPlotLineV(labelId, values, count, xscale, xstart);
   }

   public static void plotLineV(String labelId, long[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLineV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLineV(String var0, long[] var1, int var2);

   private static native void nPlotLineV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotLineV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotLineV(String var0, long[] var1, int var2, double var3, double var5, long var7);

   public static void plotLineV(String labelId, float[] values, int count) {
      nPlotLineV(labelId, values, count);
   }

   public static void plotLineV(String labelId, float[] values, int count, double xscale) {
      nPlotLineV(labelId, values, count, xscale);
   }

   public static void plotLineV(String labelId, float[] values, int count, double xscale, double xstart) {
      nPlotLineV(labelId, values, count, xscale, xstart);
   }

   public static void plotLineV(String labelId, float[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLineV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLineV(String var0, float[] var1, int var2);

   private static native void nPlotLineV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotLineV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotLineV(String var0, float[] var1, int var2, double var3, double var5, long var7);

   public static void plotLineV(String labelId, double[] values, int count) {
      nPlotLineV(labelId, values, count);
   }

   public static void plotLineV(String labelId, double[] values, int count, double xscale) {
      nPlotLineV(labelId, values, count, xscale);
   }

   public static void plotLineV(String labelId, double[] values, int count, double xscale, double xstart) {
      nPlotLineV(labelId, values, count, xscale, xstart);
   }

   public static void plotLineV(String labelId, double[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotLineV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotLineV(String var0, double[] var1, int var2);

   private static native void nPlotLineV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotLineV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotLineV(String var0, double[] var1, int var2, double var3, double var5, long var7);

   public static void plotLine(String labelId, short[] xs, short[] ys) {
      nPlotLine(labelId, xs, ys);
   }

   public static void plotLine(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotLine(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotLine(String var0, short[] var1, short[] var2);

   private static native void nPlotLine(String var0, short[] var1, short[] var2, long var3);

   public static void plotLine(String labelId, int[] xs, int[] ys) {
      nPlotLine(labelId, xs, ys);
   }

   public static void plotLine(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotLine(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotLine(String var0, int[] var1, int[] var2);

   private static native void nPlotLine(String var0, int[] var1, int[] var2, long var3);

   public static void plotLine(String labelId, long[] xs, long[] ys) {
      nPlotLine(labelId, xs, ys);
   }

   public static void plotLine(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotLine(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotLine(String var0, long[] var1, long[] var2);

   private static native void nPlotLine(String var0, long[] var1, long[] var2, long var3);

   public static void plotLine(String labelId, float[] xs, float[] ys) {
      nPlotLine(labelId, xs, ys);
   }

   public static void plotLine(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotLine(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotLine(String var0, float[] var1, float[] var2);

   private static native void nPlotLine(String var0, float[] var1, float[] var2, long var3);

   public static void plotLine(String labelId, double[] xs, double[] ys) {
      nPlotLine(labelId, xs, ys);
   }

   public static void plotLine(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotLine(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotLine(String var0, double[] var1, double[] var2);

   private static native void nPlotLine(String var0, double[] var1, double[] var2, long var3);

   public static void plotLineV(String labelId, short[] xs, short[] ys, int count) {
      nPlotLineV(labelId, xs, ys, count);
   }

   public static void plotLineV(String labelId, short[] xs, short[] ys, int count, ImPlotSpec spec) {
      nPlotLineV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotLineV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotLineV(String var0, short[] var1, short[] var2, int var3, long var4);

   public static void plotLineV(String labelId, int[] xs, int[] ys, int count) {
      nPlotLineV(labelId, xs, ys, count);
   }

   public static void plotLineV(String labelId, int[] xs, int[] ys, int count, ImPlotSpec spec) {
      nPlotLineV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotLineV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotLineV(String var0, int[] var1, int[] var2, int var3, long var4);

   public static void plotLineV(String labelId, long[] xs, long[] ys, int count) {
      nPlotLineV(labelId, xs, ys, count);
   }

   public static void plotLineV(String labelId, long[] xs, long[] ys, int count, ImPlotSpec spec) {
      nPlotLineV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotLineV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotLineV(String var0, long[] var1, long[] var2, int var3, long var4);

   public static void plotLineV(String labelId, float[] xs, float[] ys, int count) {
      nPlotLineV(labelId, xs, ys, count);
   }

   public static void plotLineV(String labelId, float[] xs, float[] ys, int count, ImPlotSpec spec) {
      nPlotLineV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotLineV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotLineV(String var0, float[] var1, float[] var2, int var3, long var4);

   public static void plotLineV(String labelId, double[] xs, double[] ys, int count) {
      nPlotLineV(labelId, xs, ys, count);
   }

   public static void plotLineV(String labelId, double[] xs, double[] ys, int count, ImPlotSpec spec) {
      nPlotLineV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotLineV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotLineV(String var0, double[] var1, double[] var2, int var3, long var4);

   public static void plotScatter(String labelId, short[] values) {
      nPlotScatter(labelId, values);
   }

   public static void plotScatter(String labelId, short[] values, double xscale) {
      nPlotScatter(labelId, values, xscale);
   }

   public static void plotScatter(String labelId, short[] values, double xscale, double xstart) {
      nPlotScatter(labelId, values, xscale, xstart);
   }

   public static void plotScatter(String labelId, short[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatter(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatter(String var0, short[] var1);

   private static native void nPlotScatter(String var0, short[] var1, double var2);

   private static native void nPlotScatter(String var0, short[] var1, double var2, double var4);

   private static native void nPlotScatter(String var0, short[] var1, double var2, double var4, long var6);

   public static void plotScatter(String labelId, int[] values) {
      nPlotScatter(labelId, values);
   }

   public static void plotScatter(String labelId, int[] values, double xscale) {
      nPlotScatter(labelId, values, xscale);
   }

   public static void plotScatter(String labelId, int[] values, double xscale, double xstart) {
      nPlotScatter(labelId, values, xscale, xstart);
   }

   public static void plotScatter(String labelId, int[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatter(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatter(String var0, int[] var1);

   private static native void nPlotScatter(String var0, int[] var1, double var2);

   private static native void nPlotScatter(String var0, int[] var1, double var2, double var4);

   private static native void nPlotScatter(String var0, int[] var1, double var2, double var4, long var6);

   public static void plotScatter(String labelId, long[] values) {
      nPlotScatter(labelId, values);
   }

   public static void plotScatter(String labelId, long[] values, double xscale) {
      nPlotScatter(labelId, values, xscale);
   }

   public static void plotScatter(String labelId, long[] values, double xscale, double xstart) {
      nPlotScatter(labelId, values, xscale, xstart);
   }

   public static void plotScatter(String labelId, long[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatter(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatter(String var0, long[] var1);

   private static native void nPlotScatter(String var0, long[] var1, double var2);

   private static native void nPlotScatter(String var0, long[] var1, double var2, double var4);

   private static native void nPlotScatter(String var0, long[] var1, double var2, double var4, long var6);

   public static void plotScatter(String labelId, float[] values) {
      nPlotScatter(labelId, values);
   }

   public static void plotScatter(String labelId, float[] values, double xscale) {
      nPlotScatter(labelId, values, xscale);
   }

   public static void plotScatter(String labelId, float[] values, double xscale, double xstart) {
      nPlotScatter(labelId, values, xscale, xstart);
   }

   public static void plotScatter(String labelId, float[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatter(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatter(String var0, float[] var1);

   private static native void nPlotScatter(String var0, float[] var1, double var2);

   private static native void nPlotScatter(String var0, float[] var1, double var2, double var4);

   private static native void nPlotScatter(String var0, float[] var1, double var2, double var4, long var6);

   public static void plotScatter(String labelId, double[] values) {
      nPlotScatter(labelId, values);
   }

   public static void plotScatter(String labelId, double[] values, double xscale) {
      nPlotScatter(labelId, values, xscale);
   }

   public static void plotScatter(String labelId, double[] values, double xscale, double xstart) {
      nPlotScatter(labelId, values, xscale, xstart);
   }

   public static void plotScatter(String labelId, double[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatter(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatter(String var0, double[] var1);

   private static native void nPlotScatter(String var0, double[] var1, double var2);

   private static native void nPlotScatter(String var0, double[] var1, double var2, double var4);

   private static native void nPlotScatter(String var0, double[] var1, double var2, double var4, long var6);

   public static void plotScatterV(String labelId, short[] values, int count) {
      nPlotScatterV(labelId, values, count);
   }

   public static void plotScatterV(String labelId, short[] values, int count, double xscale) {
      nPlotScatterV(labelId, values, count, xscale);
   }

   public static void plotScatterV(String labelId, short[] values, int count, double xscale, double xstart) {
      nPlotScatterV(labelId, values, count, xscale, xstart);
   }

   public static void plotScatterV(String labelId, short[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatterV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, short[] var1, int var2);

   private static native void nPlotScatterV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotScatterV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotScatterV(String var0, short[] var1, int var2, double var3, double var5, long var7);

   public static void plotScatterV(String labelId, int[] values, int count) {
      nPlotScatterV(labelId, values, count);
   }

   public static void plotScatterV(String labelId, int[] values, int count, double xscale) {
      nPlotScatterV(labelId, values, count, xscale);
   }

   public static void plotScatterV(String labelId, int[] values, int count, double xscale, double xstart) {
      nPlotScatterV(labelId, values, count, xscale, xstart);
   }

   public static void plotScatterV(String labelId, int[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatterV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, int[] var1, int var2);

   private static native void nPlotScatterV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotScatterV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotScatterV(String var0, int[] var1, int var2, double var3, double var5, long var7);

   public static void plotScatterV(String labelId, long[] values, int count) {
      nPlotScatterV(labelId, values, count);
   }

   public static void plotScatterV(String labelId, long[] values, int count, double xscale) {
      nPlotScatterV(labelId, values, count, xscale);
   }

   public static void plotScatterV(String labelId, long[] values, int count, double xscale, double xstart) {
      nPlotScatterV(labelId, values, count, xscale, xstart);
   }

   public static void plotScatterV(String labelId, long[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatterV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, long[] var1, int var2);

   private static native void nPlotScatterV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotScatterV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotScatterV(String var0, long[] var1, int var2, double var3, double var5, long var7);

   public static void plotScatterV(String labelId, float[] values, int count) {
      nPlotScatterV(labelId, values, count);
   }

   public static void plotScatterV(String labelId, float[] values, int count, double xscale) {
      nPlotScatterV(labelId, values, count, xscale);
   }

   public static void plotScatterV(String labelId, float[] values, int count, double xscale, double xstart) {
      nPlotScatterV(labelId, values, count, xscale, xstart);
   }

   public static void plotScatterV(String labelId, float[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatterV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, float[] var1, int var2);

   private static native void nPlotScatterV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotScatterV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotScatterV(String var0, float[] var1, int var2, double var3, double var5, long var7);

   public static void plotScatterV(String labelId, double[] values, int count) {
      nPlotScatterV(labelId, values, count);
   }

   public static void plotScatterV(String labelId, double[] values, int count, double xscale) {
      nPlotScatterV(labelId, values, count, xscale);
   }

   public static void plotScatterV(String labelId, double[] values, int count, double xscale, double xstart) {
      nPlotScatterV(labelId, values, count, xscale, xstart);
   }

   public static void plotScatterV(String labelId, double[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotScatterV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, double[] var1, int var2);

   private static native void nPlotScatterV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotScatterV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotScatterV(String var0, double[] var1, int var2, double var3, double var5, long var7);

   public static void plotScatter(String labelId, short[] xs, short[] ys) {
      nPlotScatter(labelId, xs, ys);
   }

   public static void plotScatter(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotScatter(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotScatter(String var0, short[] var1, short[] var2);

   private static native void nPlotScatter(String var0, short[] var1, short[] var2, long var3);

   public static void plotScatter(String labelId, int[] xs, int[] ys) {
      nPlotScatter(labelId, xs, ys);
   }

   public static void plotScatter(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotScatter(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotScatter(String var0, int[] var1, int[] var2);

   private static native void nPlotScatter(String var0, int[] var1, int[] var2, long var3);

   public static void plotScatter(String labelId, long[] xs, long[] ys) {
      nPlotScatter(labelId, xs, ys);
   }

   public static void plotScatter(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotScatter(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotScatter(String var0, long[] var1, long[] var2);

   private static native void nPlotScatter(String var0, long[] var1, long[] var2, long var3);

   public static void plotScatter(String labelId, float[] xs, float[] ys) {
      nPlotScatter(labelId, xs, ys);
   }

   public static void plotScatter(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotScatter(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotScatter(String var0, float[] var1, float[] var2);

   private static native void nPlotScatter(String var0, float[] var1, float[] var2, long var3);

   public static void plotScatter(String labelId, double[] xs, double[] ys) {
      nPlotScatter(labelId, xs, ys);
   }

   public static void plotScatter(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotScatter(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotScatter(String var0, double[] var1, double[] var2);

   private static native void nPlotScatter(String var0, double[] var1, double[] var2, long var3);

   public static void plotScatterV(String labelId, short[] xs, short[] ys, int count) {
      nPlotScatterV(labelId, xs, ys, count);
   }

   public static void plotScatterV(String labelId, short[] xs, short[] ys, int count, ImPlotSpec spec) {
      nPlotScatterV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotScatterV(String var0, short[] var1, short[] var2, int var3, long var4);

   public static void plotScatterV(String labelId, int[] xs, int[] ys, int count) {
      nPlotScatterV(labelId, xs, ys, count);
   }

   public static void plotScatterV(String labelId, int[] xs, int[] ys, int count, ImPlotSpec spec) {
      nPlotScatterV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotScatterV(String var0, int[] var1, int[] var2, int var3, long var4);

   public static void plotScatterV(String labelId, long[] xs, long[] ys, int count) {
      nPlotScatterV(labelId, xs, ys, count);
   }

   public static void plotScatterV(String labelId, long[] xs, long[] ys, int count, ImPlotSpec spec) {
      nPlotScatterV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotScatterV(String var0, long[] var1, long[] var2, int var3, long var4);

   public static void plotScatterV(String labelId, float[] xs, float[] ys, int count) {
      nPlotScatterV(labelId, xs, ys, count);
   }

   public static void plotScatterV(String labelId, float[] xs, float[] ys, int count, ImPlotSpec spec) {
      nPlotScatterV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotScatterV(String var0, float[] var1, float[] var2, int var3, long var4);

   public static void plotScatterV(String labelId, double[] xs, double[] ys, int count) {
      nPlotScatterV(labelId, xs, ys, count);
   }

   public static void plotScatterV(String labelId, double[] xs, double[] ys, int count, ImPlotSpec spec) {
      nPlotScatterV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotScatterV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotScatterV(String var0, double[] var1, double[] var2, int var3, long var4);

   public static void plotStairs(String labelId, short[] values) {
      nPlotStairs(labelId, values);
   }

   public static void plotStairs(String labelId, short[] values, double xscale) {
      nPlotStairs(labelId, values, xscale);
   }

   public static void plotStairs(String labelId, short[] values, double xscale, double xstart) {
      nPlotStairs(labelId, values, xscale, xstart);
   }

   public static void plotStairs(String labelId, short[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairs(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairs(String var0, short[] var1);

   private static native void nPlotStairs(String var0, short[] var1, double var2);

   private static native void nPlotStairs(String var0, short[] var1, double var2, double var4);

   private static native void nPlotStairs(String var0, short[] var1, double var2, double var4, long var6);

   public static void plotStairs(String labelId, int[] values) {
      nPlotStairs(labelId, values);
   }

   public static void plotStairs(String labelId, int[] values, double xscale) {
      nPlotStairs(labelId, values, xscale);
   }

   public static void plotStairs(String labelId, int[] values, double xscale, double xstart) {
      nPlotStairs(labelId, values, xscale, xstart);
   }

   public static void plotStairs(String labelId, int[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairs(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairs(String var0, int[] var1);

   private static native void nPlotStairs(String var0, int[] var1, double var2);

   private static native void nPlotStairs(String var0, int[] var1, double var2, double var4);

   private static native void nPlotStairs(String var0, int[] var1, double var2, double var4, long var6);

   public static void plotStairs(String labelId, long[] values) {
      nPlotStairs(labelId, values);
   }

   public static void plotStairs(String labelId, long[] values, double xscale) {
      nPlotStairs(labelId, values, xscale);
   }

   public static void plotStairs(String labelId, long[] values, double xscale, double xstart) {
      nPlotStairs(labelId, values, xscale, xstart);
   }

   public static void plotStairs(String labelId, long[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairs(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairs(String var0, long[] var1);

   private static native void nPlotStairs(String var0, long[] var1, double var2);

   private static native void nPlotStairs(String var0, long[] var1, double var2, double var4);

   private static native void nPlotStairs(String var0, long[] var1, double var2, double var4, long var6);

   public static void plotStairs(String labelId, float[] values) {
      nPlotStairs(labelId, values);
   }

   public static void plotStairs(String labelId, float[] values, double xscale) {
      nPlotStairs(labelId, values, xscale);
   }

   public static void plotStairs(String labelId, float[] values, double xscale, double xstart) {
      nPlotStairs(labelId, values, xscale, xstart);
   }

   public static void plotStairs(String labelId, float[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairs(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairs(String var0, float[] var1);

   private static native void nPlotStairs(String var0, float[] var1, double var2);

   private static native void nPlotStairs(String var0, float[] var1, double var2, double var4);

   private static native void nPlotStairs(String var0, float[] var1, double var2, double var4, long var6);

   public static void plotStairs(String labelId, double[] values) {
      nPlotStairs(labelId, values);
   }

   public static void plotStairs(String labelId, double[] values, double xscale) {
      nPlotStairs(labelId, values, xscale);
   }

   public static void plotStairs(String labelId, double[] values, double xscale, double xstart) {
      nPlotStairs(labelId, values, xscale, xstart);
   }

   public static void plotStairs(String labelId, double[] values, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairs(labelId, values, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairs(String var0, double[] var1);

   private static native void nPlotStairs(String var0, double[] var1, double var2);

   private static native void nPlotStairs(String var0, double[] var1, double var2, double var4);

   private static native void nPlotStairs(String var0, double[] var1, double var2, double var4, long var6);

   public static void plotStairsV(String labelId, short[] values, int count) {
      nPlotStairsV(labelId, values, count);
   }

   public static void plotStairsV(String labelId, short[] values, int count, double xscale) {
      nPlotStairsV(labelId, values, count, xscale);
   }

   public static void plotStairsV(String labelId, short[] values, int count, double xscale, double xstart) {
      nPlotStairsV(labelId, values, count, xscale, xstart);
   }

   public static void plotStairsV(String labelId, short[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairsV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, short[] var1, int var2);

   private static native void nPlotStairsV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotStairsV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotStairsV(String var0, short[] var1, int var2, double var3, double var5, long var7);

   public static void plotStairsV(String labelId, int[] values, int count) {
      nPlotStairsV(labelId, values, count);
   }

   public static void plotStairsV(String labelId, int[] values, int count, double xscale) {
      nPlotStairsV(labelId, values, count, xscale);
   }

   public static void plotStairsV(String labelId, int[] values, int count, double xscale, double xstart) {
      nPlotStairsV(labelId, values, count, xscale, xstart);
   }

   public static void plotStairsV(String labelId, int[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairsV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, int[] var1, int var2);

   private static native void nPlotStairsV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotStairsV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotStairsV(String var0, int[] var1, int var2, double var3, double var5, long var7);

   public static void plotStairsV(String labelId, long[] values, int count) {
      nPlotStairsV(labelId, values, count);
   }

   public static void plotStairsV(String labelId, long[] values, int count, double xscale) {
      nPlotStairsV(labelId, values, count, xscale);
   }

   public static void plotStairsV(String labelId, long[] values, int count, double xscale, double xstart) {
      nPlotStairsV(labelId, values, count, xscale, xstart);
   }

   public static void plotStairsV(String labelId, long[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairsV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, long[] var1, int var2);

   private static native void nPlotStairsV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotStairsV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotStairsV(String var0, long[] var1, int var2, double var3, double var5, long var7);

   public static void plotStairsV(String labelId, float[] values, int count) {
      nPlotStairsV(labelId, values, count);
   }

   public static void plotStairsV(String labelId, float[] values, int count, double xscale) {
      nPlotStairsV(labelId, values, count, xscale);
   }

   public static void plotStairsV(String labelId, float[] values, int count, double xscale, double xstart) {
      nPlotStairsV(labelId, values, count, xscale, xstart);
   }

   public static void plotStairsV(String labelId, float[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairsV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, float[] var1, int var2);

   private static native void nPlotStairsV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotStairsV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotStairsV(String var0, float[] var1, int var2, double var3, double var5, long var7);

   public static void plotStairsV(String labelId, double[] values, int count) {
      nPlotStairsV(labelId, values, count);
   }

   public static void plotStairsV(String labelId, double[] values, int count, double xscale) {
      nPlotStairsV(labelId, values, count, xscale);
   }

   public static void plotStairsV(String labelId, double[] values, int count, double xscale, double xstart) {
      nPlotStairsV(labelId, values, count, xscale, xstart);
   }

   public static void plotStairsV(String labelId, double[] values, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotStairsV(labelId, values, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, double[] var1, int var2);

   private static native void nPlotStairsV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotStairsV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotStairsV(String var0, double[] var1, int var2, double var3, double var5, long var7);

   public static void plotStairs(String labelId, short[] xs, short[] ys) {
      nPlotStairs(labelId, xs, ys);
   }

   public static void plotStairs(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotStairs(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotStairs(String var0, short[] var1, short[] var2);

   private static native void nPlotStairs(String var0, short[] var1, short[] var2, long var3);

   public static void plotStairs(String labelId, int[] xs, int[] ys) {
      nPlotStairs(labelId, xs, ys);
   }

   public static void plotStairs(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotStairs(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotStairs(String var0, int[] var1, int[] var2);

   private static native void nPlotStairs(String var0, int[] var1, int[] var2, long var3);

   public static void plotStairs(String labelId, long[] xs, long[] ys) {
      nPlotStairs(labelId, xs, ys);
   }

   public static void plotStairs(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotStairs(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotStairs(String var0, long[] var1, long[] var2);

   private static native void nPlotStairs(String var0, long[] var1, long[] var2, long var3);

   public static void plotStairs(String labelId, float[] xs, float[] ys) {
      nPlotStairs(labelId, xs, ys);
   }

   public static void plotStairs(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotStairs(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotStairs(String var0, float[] var1, float[] var2);

   private static native void nPlotStairs(String var0, float[] var1, float[] var2, long var3);

   public static void plotStairs(String labelId, double[] xs, double[] ys) {
      nPlotStairs(labelId, xs, ys);
   }

   public static void plotStairs(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotStairs(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotStairs(String var0, double[] var1, double[] var2);

   private static native void nPlotStairs(String var0, double[] var1, double[] var2, long var3);

   public static void plotStairsV(String labelId, short[] xs, short[] ys, int count) {
      nPlotStairsV(labelId, xs, ys, count);
   }

   public static void plotStairsV(String labelId, short[] xs, short[] ys, int count, ImPlotSpec spec) {
      nPlotStairsV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotStairsV(String var0, short[] var1, short[] var2, int var3, long var4);

   public static void plotStairsV(String labelId, int[] xs, int[] ys, int count) {
      nPlotStairsV(labelId, xs, ys, count);
   }

   public static void plotStairsV(String labelId, int[] xs, int[] ys, int count, ImPlotSpec spec) {
      nPlotStairsV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotStairsV(String var0, int[] var1, int[] var2, int var3, long var4);

   public static void plotStairsV(String labelId, long[] xs, long[] ys, int count) {
      nPlotStairsV(labelId, xs, ys, count);
   }

   public static void plotStairsV(String labelId, long[] xs, long[] ys, int count, ImPlotSpec spec) {
      nPlotStairsV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotStairsV(String var0, long[] var1, long[] var2, int var3, long var4);

   public static void plotStairsV(String labelId, float[] xs, float[] ys, int count) {
      nPlotStairsV(labelId, xs, ys, count);
   }

   public static void plotStairsV(String labelId, float[] xs, float[] ys, int count, ImPlotSpec spec) {
      nPlotStairsV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotStairsV(String var0, float[] var1, float[] var2, int var3, long var4);

   public static void plotStairsV(String labelId, double[] xs, double[] ys, int count) {
      nPlotStairsV(labelId, xs, ys, count);
   }

   public static void plotStairsV(String labelId, double[] xs, double[] ys, int count, ImPlotSpec spec) {
      nPlotStairsV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotStairsV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotStairsV(String var0, double[] var1, double[] var2, int var3, long var4);

   public static void plotShaded(String labelId, short[] values) {
      nPlotShaded(labelId, values);
   }

   public static void plotShaded(String labelId, short[] values, double yRef) {
      nPlotShaded(labelId, values, yRef);
   }

   public static void plotShaded(String labelId, short[] values, double yRef, double xscale) {
      nPlotShaded(labelId, values, yRef, xscale);
   }

   public static void plotShaded(String labelId, short[] values, double yRef, double xscale, double xstart) {
      nPlotShaded(labelId, values, yRef, xscale, xstart);
   }

   public static void plotShaded(String labelId, short[] values, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShaded(labelId, values, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShaded(String var0, short[] var1);

   private static native void nPlotShaded(String var0, short[] var1, double var2);

   private static native void nPlotShaded(String var0, short[] var1, double var2, double var4);

   private static native void nPlotShaded(String var0, short[] var1, double var2, double var4, double var6);

   private static native void nPlotShaded(String var0, short[] var1, double var2, double var4, double var6, long var8);

   public static void plotShaded(String labelId, int[] values) {
      nPlotShaded(labelId, values);
   }

   public static void plotShaded(String labelId, int[] values, double yRef) {
      nPlotShaded(labelId, values, yRef);
   }

   public static void plotShaded(String labelId, int[] values, double yRef, double xscale) {
      nPlotShaded(labelId, values, yRef, xscale);
   }

   public static void plotShaded(String labelId, int[] values, double yRef, double xscale, double xstart) {
      nPlotShaded(labelId, values, yRef, xscale, xstart);
   }

   public static void plotShaded(String labelId, int[] values, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShaded(labelId, values, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShaded(String var0, int[] var1);

   private static native void nPlotShaded(String var0, int[] var1, double var2);

   private static native void nPlotShaded(String var0, int[] var1, double var2, double var4);

   private static native void nPlotShaded(String var0, int[] var1, double var2, double var4, double var6);

   private static native void nPlotShaded(String var0, int[] var1, double var2, double var4, double var6, long var8);

   public static void plotShaded(String labelId, long[] values) {
      nPlotShaded(labelId, values);
   }

   public static void plotShaded(String labelId, long[] values, double yRef) {
      nPlotShaded(labelId, values, yRef);
   }

   public static void plotShaded(String labelId, long[] values, double yRef, double xscale) {
      nPlotShaded(labelId, values, yRef, xscale);
   }

   public static void plotShaded(String labelId, long[] values, double yRef, double xscale, double xstart) {
      nPlotShaded(labelId, values, yRef, xscale, xstart);
   }

   public static void plotShaded(String labelId, long[] values, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShaded(labelId, values, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShaded(String var0, long[] var1);

   private static native void nPlotShaded(String var0, long[] var1, double var2);

   private static native void nPlotShaded(String var0, long[] var1, double var2, double var4);

   private static native void nPlotShaded(String var0, long[] var1, double var2, double var4, double var6);

   private static native void nPlotShaded(String var0, long[] var1, double var2, double var4, double var6, long var8);

   public static void plotShaded(String labelId, float[] values) {
      nPlotShaded(labelId, values);
   }

   public static void plotShaded(String labelId, float[] values, double yRef) {
      nPlotShaded(labelId, values, yRef);
   }

   public static void plotShaded(String labelId, float[] values, double yRef, double xscale) {
      nPlotShaded(labelId, values, yRef, xscale);
   }

   public static void plotShaded(String labelId, float[] values, double yRef, double xscale, double xstart) {
      nPlotShaded(labelId, values, yRef, xscale, xstart);
   }

   public static void plotShaded(String labelId, float[] values, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShaded(labelId, values, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShaded(String var0, float[] var1);

   private static native void nPlotShaded(String var0, float[] var1, double var2);

   private static native void nPlotShaded(String var0, float[] var1, double var2, double var4);

   private static native void nPlotShaded(String var0, float[] var1, double var2, double var4, double var6);

   private static native void nPlotShaded(String var0, float[] var1, double var2, double var4, double var6, long var8);

   public static void plotShaded(String labelId, double[] values) {
      nPlotShaded(labelId, values);
   }

   public static void plotShaded(String labelId, double[] values, double yRef) {
      nPlotShaded(labelId, values, yRef);
   }

   public static void plotShaded(String labelId, double[] values, double yRef, double xscale) {
      nPlotShaded(labelId, values, yRef, xscale);
   }

   public static void plotShaded(String labelId, double[] values, double yRef, double xscale, double xstart) {
      nPlotShaded(labelId, values, yRef, xscale, xstart);
   }

   public static void plotShaded(String labelId, double[] values, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShaded(labelId, values, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShaded(String var0, double[] var1);

   private static native void nPlotShaded(String var0, double[] var1, double var2);

   private static native void nPlotShaded(String var0, double[] var1, double var2, double var4);

   private static native void nPlotShaded(String var0, double[] var1, double var2, double var4, double var6);

   private static native void nPlotShaded(String var0, double[] var1, double var2, double var4, double var6, long var8);

   public static void plotShadedV(String labelId, short[] values, int count) {
      nPlotShadedV(labelId, values, count);
   }

   public static void plotShadedV(String labelId, short[] values, int count, double yRef) {
      nPlotShadedV(labelId, values, count, yRef);
   }

   public static void plotShadedV(String labelId, short[] values, int count, double yRef, double xscale) {
      nPlotShadedV(labelId, values, count, yRef, xscale);
   }

   public static void plotShadedV(String labelId, short[] values, int count, double yRef, double xscale, double xstart) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart);
   }

   public static void plotShadedV(String labelId, short[] values, int count, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, short[] var1, int var2);

   private static native void nPlotShadedV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotShadedV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotShadedV(String var0, short[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotShadedV(String var0, short[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotShadedV(String labelId, int[] values, int count) {
      nPlotShadedV(labelId, values, count);
   }

   public static void plotShadedV(String labelId, int[] values, int count, double yRef) {
      nPlotShadedV(labelId, values, count, yRef);
   }

   public static void plotShadedV(String labelId, int[] values, int count, double yRef, double xscale) {
      nPlotShadedV(labelId, values, count, yRef, xscale);
   }

   public static void plotShadedV(String labelId, int[] values, int count, double yRef, double xscale, double xstart) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart);
   }

   public static void plotShadedV(String labelId, int[] values, int count, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, int[] var1, int var2);

   private static native void nPlotShadedV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotShadedV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotShadedV(String var0, int[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotShadedV(String var0, int[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotShadedV(String labelId, long[] values, int count) {
      nPlotShadedV(labelId, values, count);
   }

   public static void plotShadedV(String labelId, long[] values, int count, double yRef) {
      nPlotShadedV(labelId, values, count, yRef);
   }

   public static void plotShadedV(String labelId, long[] values, int count, double yRef, double xscale) {
      nPlotShadedV(labelId, values, count, yRef, xscale);
   }

   public static void plotShadedV(String labelId, long[] values, int count, double yRef, double xscale, double xstart) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart);
   }

   public static void plotShadedV(String labelId, long[] values, int count, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, long[] var1, int var2);

   private static native void nPlotShadedV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotShadedV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotShadedV(String var0, long[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotShadedV(String var0, long[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotShadedV(String labelId, float[] values, int count) {
      nPlotShadedV(labelId, values, count);
   }

   public static void plotShadedV(String labelId, float[] values, int count, double yRef) {
      nPlotShadedV(labelId, values, count, yRef);
   }

   public static void plotShadedV(String labelId, float[] values, int count, double yRef, double xscale) {
      nPlotShadedV(labelId, values, count, yRef, xscale);
   }

   public static void plotShadedV(String labelId, float[] values, int count, double yRef, double xscale, double xstart) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart);
   }

   public static void plotShadedV(String labelId, float[] values, int count, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, float[] var1, int var2);

   private static native void nPlotShadedV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotShadedV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotShadedV(String var0, float[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotShadedV(String var0, float[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotShadedV(String labelId, double[] values, int count) {
      nPlotShadedV(labelId, values, count);
   }

   public static void plotShadedV(String labelId, double[] values, int count, double yRef) {
      nPlotShadedV(labelId, values, count, yRef);
   }

   public static void plotShadedV(String labelId, double[] values, int count, double yRef, double xscale) {
      nPlotShadedV(labelId, values, count, yRef, xscale);
   }

   public static void plotShadedV(String labelId, double[] values, int count, double yRef, double xscale, double xstart) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart);
   }

   public static void plotShadedV(String labelId, double[] values, int count, double yRef, double xscale, double xstart, ImPlotSpec spec) {
      nPlotShadedV(labelId, values, count, yRef, xscale, xstart, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, double[] var1, int var2);

   private static native void nPlotShadedV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotShadedV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotShadedV(String var0, double[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotShadedV(String var0, double[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotShaded(String labelId, short[] xs, short[] ys) {
      nPlotShaded(labelId, xs, ys);
   }

   public static void plotShaded(String labelId, short[] xs, short[] ys, double yRef) {
      nPlotShaded(labelId, xs, ys, yRef);
   }

   public static void plotShaded(String labelId, short[] xs, short[] ys, double yRef, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys, yRef, spec.ptr);
   }

   private static native void nPlotShaded(String var0, short[] var1, short[] var2);

   private static native void nPlotShaded(String var0, short[] var1, short[] var2, double var3);

   private static native void nPlotShaded(String var0, short[] var1, short[] var2, double var3, long var5);

   public static void plotShaded(String labelId, int[] xs, int[] ys) {
      nPlotShaded(labelId, xs, ys);
   }

   public static void plotShaded(String labelId, int[] xs, int[] ys, double yRef) {
      nPlotShaded(labelId, xs, ys, yRef);
   }

   public static void plotShaded(String labelId, int[] xs, int[] ys, double yRef, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys, yRef, spec.ptr);
   }

   private static native void nPlotShaded(String var0, int[] var1, int[] var2);

   private static native void nPlotShaded(String var0, int[] var1, int[] var2, double var3);

   private static native void nPlotShaded(String var0, int[] var1, int[] var2, double var3, long var5);

   public static void plotShaded(String labelId, long[] xs, long[] ys) {
      nPlotShaded(labelId, xs, ys);
   }

   public static void plotShaded(String labelId, long[] xs, long[] ys, double yRef) {
      nPlotShaded(labelId, xs, ys, yRef);
   }

   public static void plotShaded(String labelId, long[] xs, long[] ys, double yRef, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys, yRef, spec.ptr);
   }

   private static native void nPlotShaded(String var0, long[] var1, long[] var2);

   private static native void nPlotShaded(String var0, long[] var1, long[] var2, double var3);

   private static native void nPlotShaded(String var0, long[] var1, long[] var2, double var3, long var5);

   public static void plotShaded(String labelId, float[] xs, float[] ys) {
      nPlotShaded(labelId, xs, ys);
   }

   public static void plotShaded(String labelId, float[] xs, float[] ys, double yRef) {
      nPlotShaded(labelId, xs, ys, yRef);
   }

   public static void plotShaded(String labelId, float[] xs, float[] ys, double yRef, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys, yRef, spec.ptr);
   }

   private static native void nPlotShaded(String var0, float[] var1, float[] var2);

   private static native void nPlotShaded(String var0, float[] var1, float[] var2, double var3);

   private static native void nPlotShaded(String var0, float[] var1, float[] var2, double var3, long var5);

   public static void plotShaded(String labelId, double[] xs, double[] ys) {
      nPlotShaded(labelId, xs, ys);
   }

   public static void plotShaded(String labelId, double[] xs, double[] ys, double yRef) {
      nPlotShaded(labelId, xs, ys, yRef);
   }

   public static void plotShaded(String labelId, double[] xs, double[] ys, double yRef, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys, yRef, spec.ptr);
   }

   private static native void nPlotShaded(String var0, double[] var1, double[] var2);

   private static native void nPlotShaded(String var0, double[] var1, double[] var2, double var3);

   private static native void nPlotShaded(String var0, double[] var1, double[] var2, double var3, long var5);

   public static void plotShadedV(String labelId, short[] xs, short[] ys, int count) {
      nPlotShadedV(labelId, xs, ys, count);
   }

   public static void plotShadedV(String labelId, short[] xs, short[] ys, int count, double yRef) {
      nPlotShadedV(labelId, xs, ys, count, yRef);
   }

   public static void plotShadedV(String labelId, short[] xs, short[] ys, int count, double yRef, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys, count, yRef, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotShadedV(String var0, short[] var1, short[] var2, int var3, double var4);

   private static native void nPlotShadedV(String var0, short[] var1, short[] var2, int var3, double var4, long var6);

   public static void plotShadedV(String labelId, int[] xs, int[] ys, int count) {
      nPlotShadedV(labelId, xs, ys, count);
   }

   public static void plotShadedV(String labelId, int[] xs, int[] ys, int count, double yRef) {
      nPlotShadedV(labelId, xs, ys, count, yRef);
   }

   public static void plotShadedV(String labelId, int[] xs, int[] ys, int count, double yRef, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys, count, yRef, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotShadedV(String var0, int[] var1, int[] var2, int var3, double var4);

   private static native void nPlotShadedV(String var0, int[] var1, int[] var2, int var3, double var4, long var6);

   public static void plotShadedV(String labelId, long[] xs, long[] ys, int count) {
      nPlotShadedV(labelId, xs, ys, count);
   }

   public static void plotShadedV(String labelId, long[] xs, long[] ys, int count, double yRef) {
      nPlotShadedV(labelId, xs, ys, count, yRef);
   }

   public static void plotShadedV(String labelId, long[] xs, long[] ys, int count, double yRef, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys, count, yRef, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotShadedV(String var0, long[] var1, long[] var2, int var3, double var4);

   private static native void nPlotShadedV(String var0, long[] var1, long[] var2, int var3, double var4, long var6);

   public static void plotShadedV(String labelId, float[] xs, float[] ys, int count) {
      nPlotShadedV(labelId, xs, ys, count);
   }

   public static void plotShadedV(String labelId, float[] xs, float[] ys, int count, double yRef) {
      nPlotShadedV(labelId, xs, ys, count, yRef);
   }

   public static void plotShadedV(String labelId, float[] xs, float[] ys, int count, double yRef, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys, count, yRef, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotShadedV(String var0, float[] var1, float[] var2, int var3, double var4);

   private static native void nPlotShadedV(String var0, float[] var1, float[] var2, int var3, double var4, long var6);

   public static void plotShadedV(String labelId, double[] xs, double[] ys, int count) {
      nPlotShadedV(labelId, xs, ys, count);
   }

   public static void plotShadedV(String labelId, double[] xs, double[] ys, int count, double yRef) {
      nPlotShadedV(labelId, xs, ys, count, yRef);
   }

   public static void plotShadedV(String labelId, double[] xs, double[] ys, int count, double yRef, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys, count, yRef, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotShadedV(String var0, double[] var1, double[] var2, int var3, double var4);

   private static native void nPlotShadedV(String var0, double[] var1, double[] var2, int var3, double var4, long var6);

   public static void plotShaded(String labelId, short[] xs, short[] ys1, short[] ys2) {
      nPlotShaded(labelId, xs, ys1, ys2);
   }

   public static void plotShaded(String labelId, short[] xs, short[] ys1, short[] ys2, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys1, ys2, spec.ptr);
   }

   private static native void nPlotShaded(String var0, short[] var1, short[] var2, short[] var3);

   private static native void nPlotShaded(String var0, short[] var1, short[] var2, short[] var3, long var4);

   public static void plotShaded(String labelId, int[] xs, int[] ys1, int[] ys2) {
      nPlotShaded(labelId, xs, ys1, ys2);
   }

   public static void plotShaded(String labelId, int[] xs, int[] ys1, int[] ys2, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys1, ys2, spec.ptr);
   }

   private static native void nPlotShaded(String var0, int[] var1, int[] var2, int[] var3);

   private static native void nPlotShaded(String var0, int[] var1, int[] var2, int[] var3, long var4);

   public static void plotShaded(String labelId, long[] xs, long[] ys1, long[] ys2) {
      nPlotShaded(labelId, xs, ys1, ys2);
   }

   public static void plotShaded(String labelId, long[] xs, long[] ys1, long[] ys2, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys1, ys2, spec.ptr);
   }

   private static native void nPlotShaded(String var0, long[] var1, long[] var2, long[] var3);

   private static native void nPlotShaded(String var0, long[] var1, long[] var2, long[] var3, long var4);

   public static void plotShaded(String labelId, float[] xs, float[] ys1, float[] ys2) {
      nPlotShaded(labelId, xs, ys1, ys2);
   }

   public static void plotShaded(String labelId, float[] xs, float[] ys1, float[] ys2, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys1, ys2, spec.ptr);
   }

   private static native void nPlotShaded(String var0, float[] var1, float[] var2, float[] var3);

   private static native void nPlotShaded(String var0, float[] var1, float[] var2, float[] var3, long var4);

   public static void plotShaded(String labelId, double[] xs, double[] ys1, double[] ys2) {
      nPlotShaded(labelId, xs, ys1, ys2);
   }

   public static void plotShaded(String labelId, double[] xs, double[] ys1, double[] ys2, ImPlotSpec spec) {
      nPlotShaded(labelId, xs, ys1, ys2, spec.ptr);
   }

   private static native void nPlotShaded(String var0, double[] var1, double[] var2, double[] var3);

   private static native void nPlotShaded(String var0, double[] var1, double[] var2, double[] var3, long var4);

   public static void plotShadedV(String labelId, short[] xs, short[] ys1, short[] ys2, int count) {
      nPlotShadedV(labelId, xs, ys1, ys2, count);
   }

   public static void plotShadedV(String labelId, short[] xs, short[] ys1, short[] ys2, int count, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys1, ys2, count, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, short[] var1, short[] var2, short[] var3, int var4);

   private static native void nPlotShadedV(String var0, short[] var1, short[] var2, short[] var3, int var4, long var5);

   public static void plotShadedV(String labelId, int[] xs, int[] ys1, int[] ys2, int count) {
      nPlotShadedV(labelId, xs, ys1, ys2, count);
   }

   public static void plotShadedV(String labelId, int[] xs, int[] ys1, int[] ys2, int count, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys1, ys2, count, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, int[] var1, int[] var2, int[] var3, int var4);

   private static native void nPlotShadedV(String var0, int[] var1, int[] var2, int[] var3, int var4, long var5);

   public static void plotShadedV(String labelId, long[] xs, long[] ys1, long[] ys2, int count) {
      nPlotShadedV(labelId, xs, ys1, ys2, count);
   }

   public static void plotShadedV(String labelId, long[] xs, long[] ys1, long[] ys2, int count, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys1, ys2, count, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, long[] var1, long[] var2, long[] var3, int var4);

   private static native void nPlotShadedV(String var0, long[] var1, long[] var2, long[] var3, int var4, long var5);

   public static void plotShadedV(String labelId, float[] xs, float[] ys1, float[] ys2, int count) {
      nPlotShadedV(labelId, xs, ys1, ys2, count);
   }

   public static void plotShadedV(String labelId, float[] xs, float[] ys1, float[] ys2, int count, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys1, ys2, count, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, float[] var1, float[] var2, float[] var3, int var4);

   private static native void nPlotShadedV(String var0, float[] var1, float[] var2, float[] var3, int var4, long var5);

   public static void plotShadedV(String labelId, double[] xs, double[] ys1, double[] ys2, int count) {
      nPlotShadedV(labelId, xs, ys1, ys2, count);
   }

   public static void plotShadedV(String labelId, double[] xs, double[] ys1, double[] ys2, int count, ImPlotSpec spec) {
      nPlotShadedV(labelId, xs, ys1, ys2, count, spec.ptr);
   }

   private static native void nPlotShadedV(String var0, double[] var1, double[] var2, double[] var3, int var4);

   private static native void nPlotShadedV(String var0, double[] var1, double[] var2, double[] var3, int var4, long var5);

   public static void plotBars(String labelId, short[] values) {
      nPlotBars(labelId, values);
   }

   public static void plotBars(String labelId, short[] values, double barSize) {
      nPlotBars(labelId, values, barSize);
   }

   public static void plotBars(String labelId, short[] values, double barSize, double shift) {
      nPlotBars(labelId, values, barSize, shift);
   }

   public static void plotBars(String labelId, short[] values, double barSize, double shift, ImPlotSpec spec) {
      nPlotBars(labelId, values, barSize, shift, spec.ptr);
   }

   private static native void nPlotBars(String var0, short[] var1);

   private static native void nPlotBars(String var0, short[] var1, double var2);

   private static native void nPlotBars(String var0, short[] var1, double var2, double var4);

   private static native void nPlotBars(String var0, short[] var1, double var2, double var4, long var6);

   public static void plotBars(String labelId, int[] values) {
      nPlotBars(labelId, values);
   }

   public static void plotBars(String labelId, int[] values, double barSize) {
      nPlotBars(labelId, values, barSize);
   }

   public static void plotBars(String labelId, int[] values, double barSize, double shift) {
      nPlotBars(labelId, values, barSize, shift);
   }

   public static void plotBars(String labelId, int[] values, double barSize, double shift, ImPlotSpec spec) {
      nPlotBars(labelId, values, barSize, shift, spec.ptr);
   }

   private static native void nPlotBars(String var0, int[] var1);

   private static native void nPlotBars(String var0, int[] var1, double var2);

   private static native void nPlotBars(String var0, int[] var1, double var2, double var4);

   private static native void nPlotBars(String var0, int[] var1, double var2, double var4, long var6);

   public static void plotBars(String labelId, long[] values) {
      nPlotBars(labelId, values);
   }

   public static void plotBars(String labelId, long[] values, double barSize) {
      nPlotBars(labelId, values, barSize);
   }

   public static void plotBars(String labelId, long[] values, double barSize, double shift) {
      nPlotBars(labelId, values, barSize, shift);
   }

   public static void plotBars(String labelId, long[] values, double barSize, double shift, ImPlotSpec spec) {
      nPlotBars(labelId, values, barSize, shift, spec.ptr);
   }

   private static native void nPlotBars(String var0, long[] var1);

   private static native void nPlotBars(String var0, long[] var1, double var2);

   private static native void nPlotBars(String var0, long[] var1, double var2, double var4);

   private static native void nPlotBars(String var0, long[] var1, double var2, double var4, long var6);

   public static void plotBars(String labelId, float[] values) {
      nPlotBars(labelId, values);
   }

   public static void plotBars(String labelId, float[] values, double barSize) {
      nPlotBars(labelId, values, barSize);
   }

   public static void plotBars(String labelId, float[] values, double barSize, double shift) {
      nPlotBars(labelId, values, barSize, shift);
   }

   public static void plotBars(String labelId, float[] values, double barSize, double shift, ImPlotSpec spec) {
      nPlotBars(labelId, values, barSize, shift, spec.ptr);
   }

   private static native void nPlotBars(String var0, float[] var1);

   private static native void nPlotBars(String var0, float[] var1, double var2);

   private static native void nPlotBars(String var0, float[] var1, double var2, double var4);

   private static native void nPlotBars(String var0, float[] var1, double var2, double var4, long var6);

   public static void plotBars(String labelId, double[] values) {
      nPlotBars(labelId, values);
   }

   public static void plotBars(String labelId, double[] values, double barSize) {
      nPlotBars(labelId, values, barSize);
   }

   public static void plotBars(String labelId, double[] values, double barSize, double shift) {
      nPlotBars(labelId, values, barSize, shift);
   }

   public static void plotBars(String labelId, double[] values, double barSize, double shift, ImPlotSpec spec) {
      nPlotBars(labelId, values, barSize, shift, spec.ptr);
   }

   private static native void nPlotBars(String var0, double[] var1);

   private static native void nPlotBars(String var0, double[] var1, double var2);

   private static native void nPlotBars(String var0, double[] var1, double var2, double var4);

   private static native void nPlotBars(String var0, double[] var1, double var2, double var4, long var6);

   public static void plotBarsV(String labelId, short[] values, int count) {
      nPlotBarsV(labelId, values, count);
   }

   public static void plotBarsV(String labelId, short[] values, int count, double barSize) {
      nPlotBarsV(labelId, values, count, barSize);
   }

   public static void plotBarsV(String labelId, short[] values, int count, double barSize, double shift) {
      nPlotBarsV(labelId, values, count, barSize, shift);
   }

   public static void plotBarsV(String labelId, short[] values, int count, double barSize, double shift, ImPlotSpec spec) {
      nPlotBarsV(labelId, values, count, barSize, shift, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, short[] var1, int var2);

   private static native void nPlotBarsV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotBarsV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotBarsV(String var0, short[] var1, int var2, double var3, double var5, long var7);

   public static void plotBarsV(String labelId, int[] values, int count) {
      nPlotBarsV(labelId, values, count);
   }

   public static void plotBarsV(String labelId, int[] values, int count, double barSize) {
      nPlotBarsV(labelId, values, count, barSize);
   }

   public static void plotBarsV(String labelId, int[] values, int count, double barSize, double shift) {
      nPlotBarsV(labelId, values, count, barSize, shift);
   }

   public static void plotBarsV(String labelId, int[] values, int count, double barSize, double shift, ImPlotSpec spec) {
      nPlotBarsV(labelId, values, count, barSize, shift, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, int[] var1, int var2);

   private static native void nPlotBarsV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotBarsV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotBarsV(String var0, int[] var1, int var2, double var3, double var5, long var7);

   public static void plotBarsV(String labelId, long[] values, int count) {
      nPlotBarsV(labelId, values, count);
   }

   public static void plotBarsV(String labelId, long[] values, int count, double barSize) {
      nPlotBarsV(labelId, values, count, barSize);
   }

   public static void plotBarsV(String labelId, long[] values, int count, double barSize, double shift) {
      nPlotBarsV(labelId, values, count, barSize, shift);
   }

   public static void plotBarsV(String labelId, long[] values, int count, double barSize, double shift, ImPlotSpec spec) {
      nPlotBarsV(labelId, values, count, barSize, shift, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, long[] var1, int var2);

   private static native void nPlotBarsV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotBarsV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotBarsV(String var0, long[] var1, int var2, double var3, double var5, long var7);

   public static void plotBarsV(String labelId, float[] values, int count) {
      nPlotBarsV(labelId, values, count);
   }

   public static void plotBarsV(String labelId, float[] values, int count, double barSize) {
      nPlotBarsV(labelId, values, count, barSize);
   }

   public static void plotBarsV(String labelId, float[] values, int count, double barSize, double shift) {
      nPlotBarsV(labelId, values, count, barSize, shift);
   }

   public static void plotBarsV(String labelId, float[] values, int count, double barSize, double shift, ImPlotSpec spec) {
      nPlotBarsV(labelId, values, count, barSize, shift, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, float[] var1, int var2);

   private static native void nPlotBarsV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotBarsV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotBarsV(String var0, float[] var1, int var2, double var3, double var5, long var7);

   public static void plotBarsV(String labelId, double[] values, int count) {
      nPlotBarsV(labelId, values, count);
   }

   public static void plotBarsV(String labelId, double[] values, int count, double barSize) {
      nPlotBarsV(labelId, values, count, barSize);
   }

   public static void plotBarsV(String labelId, double[] values, int count, double barSize, double shift) {
      nPlotBarsV(labelId, values, count, barSize, shift);
   }

   public static void plotBarsV(String labelId, double[] values, int count, double barSize, double shift, ImPlotSpec spec) {
      nPlotBarsV(labelId, values, count, barSize, shift, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, double[] var1, int var2);

   private static native void nPlotBarsV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotBarsV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotBarsV(String var0, double[] var1, int var2, double var3, double var5, long var7);

   public static void plotBars(String labelId, short[] xs, short[] ys) {
      nPlotBars(labelId, xs, ys);
   }

   public static void plotBars(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotBars(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotBars(String var0, short[] var1, short[] var2);

   private static native void nPlotBars(String var0, short[] var1, short[] var2, long var3);

   public static void plotBars(String labelId, int[] xs, int[] ys) {
      nPlotBars(labelId, xs, ys);
   }

   public static void plotBars(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotBars(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotBars(String var0, int[] var1, int[] var2);

   private static native void nPlotBars(String var0, int[] var1, int[] var2, long var3);

   public static void plotBars(String labelId, long[] xs, long[] ys) {
      nPlotBars(labelId, xs, ys);
   }

   public static void plotBars(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotBars(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotBars(String var0, long[] var1, long[] var2);

   private static native void nPlotBars(String var0, long[] var1, long[] var2, long var3);

   public static void plotBars(String labelId, float[] xs, float[] ys) {
      nPlotBars(labelId, xs, ys);
   }

   public static void plotBars(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotBars(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotBars(String var0, float[] var1, float[] var2);

   private static native void nPlotBars(String var0, float[] var1, float[] var2, long var3);

   public static void plotBars(String labelId, double[] xs, double[] ys) {
      nPlotBars(labelId, xs, ys);
   }

   public static void plotBars(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotBars(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotBars(String var0, double[] var1, double[] var2);

   private static native void nPlotBars(String var0, double[] var1, double[] var2, long var3);

   public static void plotBarsV(String labelId, short[] xs, short[] ys, double barSize) {
      nPlotBarsV(labelId, xs, ys, barSize);
   }

   public static void plotBarsV(String labelId, short[] xs, short[] ys, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, short[] var1, short[] var2, double var3);

   private static native void nPlotBarsV(String var0, short[] var1, short[] var2, double var3, long var5);

   public static void plotBarsV(String labelId, int[] xs, int[] ys, double barSize) {
      nPlotBarsV(labelId, xs, ys, barSize);
   }

   public static void plotBarsV(String labelId, int[] xs, int[] ys, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, int[] var1, int[] var2, double var3);

   private static native void nPlotBarsV(String var0, int[] var1, int[] var2, double var3, long var5);

   public static void plotBarsV(String labelId, long[] xs, long[] ys, double barSize) {
      nPlotBarsV(labelId, xs, ys, barSize);
   }

   public static void plotBarsV(String labelId, long[] xs, long[] ys, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, long[] var1, long[] var2, double var3);

   private static native void nPlotBarsV(String var0, long[] var1, long[] var2, double var3, long var5);

   public static void plotBarsV(String labelId, float[] xs, float[] ys, double barSize) {
      nPlotBarsV(labelId, xs, ys, barSize);
   }

   public static void plotBarsV(String labelId, float[] xs, float[] ys, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, float[] var1, float[] var2, double var3);

   private static native void nPlotBarsV(String var0, float[] var1, float[] var2, double var3, long var5);

   public static void plotBarsV(String labelId, double[] xs, double[] ys, double barSize) {
      nPlotBarsV(labelId, xs, ys, barSize);
   }

   public static void plotBarsV(String labelId, double[] xs, double[] ys, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, double[] var1, double[] var2, double var3);

   private static native void nPlotBarsV(String var0, double[] var1, double[] var2, double var3, long var5);

   public static void plotBarsV(String labelId, short[] xs, short[] ys, int count, double barSize) {
      nPlotBarsV(labelId, xs, ys, count, barSize);
   }

   public static void plotBarsV(String labelId, short[] xs, short[] ys, int count, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, count, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, short[] var1, short[] var2, int var3, double var4);

   private static native void nPlotBarsV(String var0, short[] var1, short[] var2, int var3, double var4, long var6);

   public static void plotBarsV(String labelId, int[] xs, int[] ys, int count, double barSize) {
      nPlotBarsV(labelId, xs, ys, count, barSize);
   }

   public static void plotBarsV(String labelId, int[] xs, int[] ys, int count, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, count, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, int[] var1, int[] var2, int var3, double var4);

   private static native void nPlotBarsV(String var0, int[] var1, int[] var2, int var3, double var4, long var6);

   public static void plotBarsV(String labelId, long[] xs, long[] ys, int count, double barSize) {
      nPlotBarsV(labelId, xs, ys, count, barSize);
   }

   public static void plotBarsV(String labelId, long[] xs, long[] ys, int count, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, count, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, long[] var1, long[] var2, int var3, double var4);

   private static native void nPlotBarsV(String var0, long[] var1, long[] var2, int var3, double var4, long var6);

   public static void plotBarsV(String labelId, float[] xs, float[] ys, int count, double barSize) {
      nPlotBarsV(labelId, xs, ys, count, barSize);
   }

   public static void plotBarsV(String labelId, float[] xs, float[] ys, int count, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, count, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, float[] var1, float[] var2, int var3, double var4);

   private static native void nPlotBarsV(String var0, float[] var1, float[] var2, int var3, double var4, long var6);

   public static void plotBarsV(String labelId, double[] xs, double[] ys, int count, double barSize) {
      nPlotBarsV(labelId, xs, ys, count, barSize);
   }

   public static void plotBarsV(String labelId, double[] xs, double[] ys, int count, double barSize, ImPlotSpec spec) {
      nPlotBarsV(labelId, xs, ys, count, barSize, spec.ptr);
   }

   private static native void nPlotBarsV(String var0, double[] var1, double[] var2, int var3, double var4);

   private static native void nPlotBarsV(String var0, double[] var1, double[] var2, int var3, double var4, long var6);

   public static void plotBarGroups(String[] labelIds, short[] values, int groupCount) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount);
   }

   public static void plotBarGroups(String[] labelIds, short[] values, int groupCount, double groupSize) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize);
   }

   public static void plotBarGroups(String[] labelIds, short[] values, int groupCount, double groupSize, double shift) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift);
   }

   public static void plotBarGroups(String[] labelIds, short[] values, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroups(String[] var0, int var1, short[] var2, int var3);

   private static native void nPlotBarGroups(String[] var0, int var1, short[] var2, int var3, double var4);

   private static native void nPlotBarGroups(String[] var0, int var1, short[] var2, int var3, double var4, double var6);

   private static native void nPlotBarGroups(String[] var0, int var1, short[] var2, int var3, double var4, double var6, long var8);

   public static void plotBarGroups(String[] labelIds, int[] values, int groupCount) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount);
   }

   public static void plotBarGroups(String[] labelIds, int[] values, int groupCount, double groupSize) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize);
   }

   public static void plotBarGroups(String[] labelIds, int[] values, int groupCount, double groupSize, double shift) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift);
   }

   public static void plotBarGroups(String[] labelIds, int[] values, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroups(String[] var0, int var1, int[] var2, int var3);

   private static native void nPlotBarGroups(String[] var0, int var1, int[] var2, int var3, double var4);

   private static native void nPlotBarGroups(String[] var0, int var1, int[] var2, int var3, double var4, double var6);

   private static native void nPlotBarGroups(String[] var0, int var1, int[] var2, int var3, double var4, double var6, long var8);

   public static void plotBarGroups(String[] labelIds, long[] values, int groupCount) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount);
   }

   public static void plotBarGroups(String[] labelIds, long[] values, int groupCount, double groupSize) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize);
   }

   public static void plotBarGroups(String[] labelIds, long[] values, int groupCount, double groupSize, double shift) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift);
   }

   public static void plotBarGroups(String[] labelIds, long[] values, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroups(String[] var0, int var1, long[] var2, int var3);

   private static native void nPlotBarGroups(String[] var0, int var1, long[] var2, int var3, double var4);

   private static native void nPlotBarGroups(String[] var0, int var1, long[] var2, int var3, double var4, double var6);

   private static native void nPlotBarGroups(String[] var0, int var1, long[] var2, int var3, double var4, double var6, long var8);

   public static void plotBarGroups(String[] labelIds, float[] values, int groupCount) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount);
   }

   public static void plotBarGroups(String[] labelIds, float[] values, int groupCount, double groupSize) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize);
   }

   public static void plotBarGroups(String[] labelIds, float[] values, int groupCount, double groupSize, double shift) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift);
   }

   public static void plotBarGroups(String[] labelIds, float[] values, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroups(String[] var0, int var1, float[] var2, int var3);

   private static native void nPlotBarGroups(String[] var0, int var1, float[] var2, int var3, double var4);

   private static native void nPlotBarGroups(String[] var0, int var1, float[] var2, int var3, double var4, double var6);

   private static native void nPlotBarGroups(String[] var0, int var1, float[] var2, int var3, double var4, double var6, long var8);

   public static void plotBarGroups(String[] labelIds, double[] values, int groupCount) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount);
   }

   public static void plotBarGroups(String[] labelIds, double[] values, int groupCount, double groupSize) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize);
   }

   public static void plotBarGroups(String[] labelIds, double[] values, int groupCount, double groupSize, double shift) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift);
   }

   public static void plotBarGroups(String[] labelIds, double[] values, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroups(labelIds, labelIds.length, values, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroups(String[] var0, int var1, double[] var2, int var3);

   private static native void nPlotBarGroups(String[] var0, int var1, double[] var2, int var3, double var4);

   private static native void nPlotBarGroups(String[] var0, int var1, double[] var2, int var3, double var4, double var6);

   private static native void nPlotBarGroups(String[] var0, int var1, double[] var2, int var3, double var4, double var6, long var8);

   public static void plotBarGroupsV(String[] labelIds, short[] values, int itemCount, int groupCount) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount);
   }

   public static void plotBarGroupsV(String[] labelIds, short[] values, int itemCount, int groupCount, double groupSize) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize);
   }

   public static void plotBarGroupsV(String[] labelIds, short[] values, int itemCount, int groupCount, double groupSize, double shift) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift);
   }

   public static void plotBarGroupsV(String[] labelIds, short[] values, int itemCount, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroupsV(String[] var0, int var1, short[] var2, int var3, int var4);

   private static native void nPlotBarGroupsV(String[] var0, int var1, short[] var2, int var3, int var4, double var5);

   private static native void nPlotBarGroupsV(String[] var0, int var1, short[] var2, int var3, int var4, double var5, double var7);

   private static native void nPlotBarGroupsV(String[] var0, int var1, short[] var2, int var3, int var4, double var5, double var7, long var9);

   public static void plotBarGroupsV(String[] labelIds, int[] values, int itemCount, int groupCount) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount);
   }

   public static void plotBarGroupsV(String[] labelIds, int[] values, int itemCount, int groupCount, double groupSize) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize);
   }

   public static void plotBarGroupsV(String[] labelIds, int[] values, int itemCount, int groupCount, double groupSize, double shift) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift);
   }

   public static void plotBarGroupsV(String[] labelIds, int[] values, int itemCount, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroupsV(String[] var0, int var1, int[] var2, int var3, int var4);

   private static native void nPlotBarGroupsV(String[] var0, int var1, int[] var2, int var3, int var4, double var5);

   private static native void nPlotBarGroupsV(String[] var0, int var1, int[] var2, int var3, int var4, double var5, double var7);

   private static native void nPlotBarGroupsV(String[] var0, int var1, int[] var2, int var3, int var4, double var5, double var7, long var9);

   public static void plotBarGroupsV(String[] labelIds, long[] values, int itemCount, int groupCount) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount);
   }

   public static void plotBarGroupsV(String[] labelIds, long[] values, int itemCount, int groupCount, double groupSize) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize);
   }

   public static void plotBarGroupsV(String[] labelIds, long[] values, int itemCount, int groupCount, double groupSize, double shift) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift);
   }

   public static void plotBarGroupsV(String[] labelIds, long[] values, int itemCount, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroupsV(String[] var0, int var1, long[] var2, int var3, int var4);

   private static native void nPlotBarGroupsV(String[] var0, int var1, long[] var2, int var3, int var4, double var5);

   private static native void nPlotBarGroupsV(String[] var0, int var1, long[] var2, int var3, int var4, double var5, double var7);

   private static native void nPlotBarGroupsV(String[] var0, int var1, long[] var2, int var3, int var4, double var5, double var7, long var9);

   public static void plotBarGroupsV(String[] labelIds, float[] values, int itemCount, int groupCount) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount);
   }

   public static void plotBarGroupsV(String[] labelIds, float[] values, int itemCount, int groupCount, double groupSize) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize);
   }

   public static void plotBarGroupsV(String[] labelIds, float[] values, int itemCount, int groupCount, double groupSize, double shift) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift);
   }

   public static void plotBarGroupsV(String[] labelIds, float[] values, int itemCount, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroupsV(String[] var0, int var1, float[] var2, int var3, int var4);

   private static native void nPlotBarGroupsV(String[] var0, int var1, float[] var2, int var3, int var4, double var5);

   private static native void nPlotBarGroupsV(String[] var0, int var1, float[] var2, int var3, int var4, double var5, double var7);

   private static native void nPlotBarGroupsV(String[] var0, int var1, float[] var2, int var3, int var4, double var5, double var7, long var9);

   public static void plotBarGroupsV(String[] labelIds, double[] values, int itemCount, int groupCount) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount);
   }

   public static void plotBarGroupsV(String[] labelIds, double[] values, int itemCount, int groupCount, double groupSize) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize);
   }

   public static void plotBarGroupsV(String[] labelIds, double[] values, int itemCount, int groupCount, double groupSize, double shift) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift);
   }

   public static void plotBarGroupsV(String[] labelIds, double[] values, int itemCount, int groupCount, double groupSize, double shift, ImPlotSpec spec) {
      nPlotBarGroupsV(labelIds, labelIds.length, values, itemCount, groupCount, groupSize, shift, spec.ptr);
   }

   private static native void nPlotBarGroupsV(String[] var0, int var1, double[] var2, int var3, int var4);

   private static native void nPlotBarGroupsV(String[] var0, int var1, double[] var2, int var3, int var4, double var5);

   private static native void nPlotBarGroupsV(String[] var0, int var1, double[] var2, int var3, int var4, double var5, double var7);

   private static native void nPlotBarGroupsV(String[] var0, int var1, double[] var2, int var3, int var4, double var5, double var7, long var9);

   public static void plotErrorBars(String labelId, short[] xs, short[] ys, short[] err) {
      nPlotErrorBars(labelId, xs, ys, err);
   }

   public static void plotErrorBars(String labelId, short[] xs, short[] ys, short[] err, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, err, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, short[] var1, short[] var2, short[] var3);

   private static native void nPlotErrorBars(String var0, short[] var1, short[] var2, short[] var3, long var4);

   public static void plotErrorBars(String labelId, int[] xs, int[] ys, int[] err) {
      nPlotErrorBars(labelId, xs, ys, err);
   }

   public static void plotErrorBars(String labelId, int[] xs, int[] ys, int[] err, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, err, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, int[] var1, int[] var2, int[] var3);

   private static native void nPlotErrorBars(String var0, int[] var1, int[] var2, int[] var3, long var4);

   public static void plotErrorBars(String labelId, long[] xs, long[] ys, long[] err) {
      nPlotErrorBars(labelId, xs, ys, err);
   }

   public static void plotErrorBars(String labelId, long[] xs, long[] ys, long[] err, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, err, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, long[] var1, long[] var2, long[] var3);

   private static native void nPlotErrorBars(String var0, long[] var1, long[] var2, long[] var3, long var4);

   public static void plotErrorBars(String labelId, float[] xs, float[] ys, float[] err) {
      nPlotErrorBars(labelId, xs, ys, err);
   }

   public static void plotErrorBars(String labelId, float[] xs, float[] ys, float[] err, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, err, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, float[] var1, float[] var2, float[] var3);

   private static native void nPlotErrorBars(String var0, float[] var1, float[] var2, float[] var3, long var4);

   public static void plotErrorBars(String labelId, double[] xs, double[] ys, double[] err) {
      nPlotErrorBars(labelId, xs, ys, err);
   }

   public static void plotErrorBars(String labelId, double[] xs, double[] ys, double[] err, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, err, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, double[] var1, double[] var2, double[] var3);

   private static native void nPlotErrorBars(String var0, double[] var1, double[] var2, double[] var3, long var4);

   public static void plotErrorBarsV(String labelId, short[] xs, short[] ys, short[] err, int count) {
      nPlotErrorBarsV(labelId, xs, ys, err, count);
   }

   public static void plotErrorBarsV(String labelId, short[] xs, short[] ys, short[] err, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, err, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, short[] var1, short[] var2, short[] var3, int var4);

   private static native void nPlotErrorBarsV(String var0, short[] var1, short[] var2, short[] var3, int var4, long var5);

   public static void plotErrorBarsV(String labelId, int[] xs, int[] ys, int[] err, int count) {
      nPlotErrorBarsV(labelId, xs, ys, err, count);
   }

   public static void plotErrorBarsV(String labelId, int[] xs, int[] ys, int[] err, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, err, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, int[] var1, int[] var2, int[] var3, int var4);

   private static native void nPlotErrorBarsV(String var0, int[] var1, int[] var2, int[] var3, int var4, long var5);

   public static void plotErrorBarsV(String labelId, long[] xs, long[] ys, long[] err, int count) {
      nPlotErrorBarsV(labelId, xs, ys, err, count);
   }

   public static void plotErrorBarsV(String labelId, long[] xs, long[] ys, long[] err, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, err, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, long[] var1, long[] var2, long[] var3, int var4);

   private static native void nPlotErrorBarsV(String var0, long[] var1, long[] var2, long[] var3, int var4, long var5);

   public static void plotErrorBarsV(String labelId, float[] xs, float[] ys, float[] err, int count) {
      nPlotErrorBarsV(labelId, xs, ys, err, count);
   }

   public static void plotErrorBarsV(String labelId, float[] xs, float[] ys, float[] err, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, err, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, float[] var1, float[] var2, float[] var3, int var4);

   private static native void nPlotErrorBarsV(String var0, float[] var1, float[] var2, float[] var3, int var4, long var5);

   public static void plotErrorBarsV(String labelId, double[] xs, double[] ys, double[] err, int count) {
      nPlotErrorBarsV(labelId, xs, ys, err, count);
   }

   public static void plotErrorBarsV(String labelId, double[] xs, double[] ys, double[] err, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, err, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, double[] var1, double[] var2, double[] var3, int var4);

   private static native void nPlotErrorBarsV(String var0, double[] var1, double[] var2, double[] var3, int var4, long var5);

   public static void plotErrorBars(String labelId, short[] xs, short[] ys, short[] neg, short[] pos) {
      nPlotErrorBars(labelId, xs, ys, neg, pos);
   }

   public static void plotErrorBars(String labelId, short[] xs, short[] ys, short[] neg, short[] pos, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, neg, pos, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, short[] var1, short[] var2, short[] var3, short[] var4);

   private static native void nPlotErrorBars(String var0, short[] var1, short[] var2, short[] var3, short[] var4, long var5);

   public static void plotErrorBars(String labelId, int[] xs, int[] ys, int[] neg, int[] pos) {
      nPlotErrorBars(labelId, xs, ys, neg, pos);
   }

   public static void plotErrorBars(String labelId, int[] xs, int[] ys, int[] neg, int[] pos, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, neg, pos, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, int[] var1, int[] var2, int[] var3, int[] var4);

   private static native void nPlotErrorBars(String var0, int[] var1, int[] var2, int[] var3, int[] var4, long var5);

   public static void plotErrorBars(String labelId, long[] xs, long[] ys, long[] neg, long[] pos) {
      nPlotErrorBars(labelId, xs, ys, neg, pos);
   }

   public static void plotErrorBars(String labelId, long[] xs, long[] ys, long[] neg, long[] pos, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, neg, pos, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, long[] var1, long[] var2, long[] var3, long[] var4);

   private static native void nPlotErrorBars(String var0, long[] var1, long[] var2, long[] var3, long[] var4, long var5);

   public static void plotErrorBars(String labelId, float[] xs, float[] ys, float[] neg, float[] pos) {
      nPlotErrorBars(labelId, xs, ys, neg, pos);
   }

   public static void plotErrorBars(String labelId, float[] xs, float[] ys, float[] neg, float[] pos, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, neg, pos, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, float[] var1, float[] var2, float[] var3, float[] var4);

   private static native void nPlotErrorBars(String var0, float[] var1, float[] var2, float[] var3, float[] var4, long var5);

   public static void plotErrorBars(String labelId, double[] xs, double[] ys, double[] neg, double[] pos) {
      nPlotErrorBars(labelId, xs, ys, neg, pos);
   }

   public static void plotErrorBars(String labelId, double[] xs, double[] ys, double[] neg, double[] pos, ImPlotSpec spec) {
      nPlotErrorBars(labelId, xs, ys, neg, pos, spec.ptr);
   }

   private static native void nPlotErrorBars(String var0, double[] var1, double[] var2, double[] var3, double[] var4);

   private static native void nPlotErrorBars(String var0, double[] var1, double[] var2, double[] var3, double[] var4, long var5);

   public static void plotErrorBarsV(String labelId, short[] xs, short[] ys, short[] neg, short[] pos, int count) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count);
   }

   public static void plotErrorBarsV(String labelId, short[] xs, short[] ys, short[] neg, short[] pos, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, short[] var1, short[] var2, short[] var3, short[] var4, int var5);

   private static native void nPlotErrorBarsV(String var0, short[] var1, short[] var2, short[] var3, short[] var4, int var5, long var6);

   public static void plotErrorBarsV(String labelId, int[] xs, int[] ys, int[] neg, int[] pos, int count) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count);
   }

   public static void plotErrorBarsV(String labelId, int[] xs, int[] ys, int[] neg, int[] pos, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, int[] var1, int[] var2, int[] var3, int[] var4, int var5);

   private static native void nPlotErrorBarsV(String var0, int[] var1, int[] var2, int[] var3, int[] var4, int var5, long var6);

   public static void plotErrorBarsV(String labelId, long[] xs, long[] ys, long[] neg, long[] pos, int count) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count);
   }

   public static void plotErrorBarsV(String labelId, long[] xs, long[] ys, long[] neg, long[] pos, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, long[] var1, long[] var2, long[] var3, long[] var4, int var5);

   private static native void nPlotErrorBarsV(String var0, long[] var1, long[] var2, long[] var3, long[] var4, int var5, long var6);

   public static void plotErrorBarsV(String labelId, float[] xs, float[] ys, float[] neg, float[] pos, int count) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count);
   }

   public static void plotErrorBarsV(String labelId, float[] xs, float[] ys, float[] neg, float[] pos, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, float[] var1, float[] var2, float[] var3, float[] var4, int var5);

   private static native void nPlotErrorBarsV(String var0, float[] var1, float[] var2, float[] var3, float[] var4, int var5, long var6);

   public static void plotErrorBarsV(String labelId, double[] xs, double[] ys, double[] neg, double[] pos, int count) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count);
   }

   public static void plotErrorBarsV(String labelId, double[] xs, double[] ys, double[] neg, double[] pos, int count, ImPlotSpec spec) {
      nPlotErrorBarsV(labelId, xs, ys, neg, pos, count, spec.ptr);
   }

   private static native void nPlotErrorBarsV(String var0, double[] var1, double[] var2, double[] var3, double[] var4, int var5);

   private static native void nPlotErrorBarsV(String var0, double[] var1, double[] var2, double[] var3, double[] var4, int var5, long var6);

   public static void plotStems(String labelId, short[] values) {
      nPlotStems(labelId, values);
   }

   public static void plotStems(String labelId, short[] values, double ref) {
      nPlotStems(labelId, values, ref);
   }

   public static void plotStems(String labelId, short[] values, double ref, double scale) {
      nPlotStems(labelId, values, ref, scale);
   }

   public static void plotStems(String labelId, short[] values, double ref, double scale, double start) {
      nPlotStems(labelId, values, ref, scale, start);
   }

   public static void plotStems(String labelId, short[] values, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStems(labelId, values, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStems(String var0, short[] var1);

   private static native void nPlotStems(String var0, short[] var1, double var2);

   private static native void nPlotStems(String var0, short[] var1, double var2, double var4);

   private static native void nPlotStems(String var0, short[] var1, double var2, double var4, double var6);

   private static native void nPlotStems(String var0, short[] var1, double var2, double var4, double var6, long var8);

   public static void plotStems(String labelId, int[] values) {
      nPlotStems(labelId, values);
   }

   public static void plotStems(String labelId, int[] values, double ref) {
      nPlotStems(labelId, values, ref);
   }

   public static void plotStems(String labelId, int[] values, double ref, double scale) {
      nPlotStems(labelId, values, ref, scale);
   }

   public static void plotStems(String labelId, int[] values, double ref, double scale, double start) {
      nPlotStems(labelId, values, ref, scale, start);
   }

   public static void plotStems(String labelId, int[] values, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStems(labelId, values, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStems(String var0, int[] var1);

   private static native void nPlotStems(String var0, int[] var1, double var2);

   private static native void nPlotStems(String var0, int[] var1, double var2, double var4);

   private static native void nPlotStems(String var0, int[] var1, double var2, double var4, double var6);

   private static native void nPlotStems(String var0, int[] var1, double var2, double var4, double var6, long var8);

   public static void plotStems(String labelId, long[] values) {
      nPlotStems(labelId, values);
   }

   public static void plotStems(String labelId, long[] values, double ref) {
      nPlotStems(labelId, values, ref);
   }

   public static void plotStems(String labelId, long[] values, double ref, double scale) {
      nPlotStems(labelId, values, ref, scale);
   }

   public static void plotStems(String labelId, long[] values, double ref, double scale, double start) {
      nPlotStems(labelId, values, ref, scale, start);
   }

   public static void plotStems(String labelId, long[] values, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStems(labelId, values, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStems(String var0, long[] var1);

   private static native void nPlotStems(String var0, long[] var1, double var2);

   private static native void nPlotStems(String var0, long[] var1, double var2, double var4);

   private static native void nPlotStems(String var0, long[] var1, double var2, double var4, double var6);

   private static native void nPlotStems(String var0, long[] var1, double var2, double var4, double var6, long var8);

   public static void plotStems(String labelId, float[] values) {
      nPlotStems(labelId, values);
   }

   public static void plotStems(String labelId, float[] values, double ref) {
      nPlotStems(labelId, values, ref);
   }

   public static void plotStems(String labelId, float[] values, double ref, double scale) {
      nPlotStems(labelId, values, ref, scale);
   }

   public static void plotStems(String labelId, float[] values, double ref, double scale, double start) {
      nPlotStems(labelId, values, ref, scale, start);
   }

   public static void plotStems(String labelId, float[] values, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStems(labelId, values, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStems(String var0, float[] var1);

   private static native void nPlotStems(String var0, float[] var1, double var2);

   private static native void nPlotStems(String var0, float[] var1, double var2, double var4);

   private static native void nPlotStems(String var0, float[] var1, double var2, double var4, double var6);

   private static native void nPlotStems(String var0, float[] var1, double var2, double var4, double var6, long var8);

   public static void plotStems(String labelId, double[] values) {
      nPlotStems(labelId, values);
   }

   public static void plotStems(String labelId, double[] values, double ref) {
      nPlotStems(labelId, values, ref);
   }

   public static void plotStems(String labelId, double[] values, double ref, double scale) {
      nPlotStems(labelId, values, ref, scale);
   }

   public static void plotStems(String labelId, double[] values, double ref, double scale, double start) {
      nPlotStems(labelId, values, ref, scale, start);
   }

   public static void plotStems(String labelId, double[] values, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStems(labelId, values, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStems(String var0, double[] var1);

   private static native void nPlotStems(String var0, double[] var1, double var2);

   private static native void nPlotStems(String var0, double[] var1, double var2, double var4);

   private static native void nPlotStems(String var0, double[] var1, double var2, double var4, double var6);

   private static native void nPlotStems(String var0, double[] var1, double var2, double var4, double var6, long var8);

   public static void plotStemsV(String labelId, short[] values, int count) {
      nPlotStemsV(labelId, values, count);
   }

   public static void plotStemsV(String labelId, short[] values, int count, double ref) {
      nPlotStemsV(labelId, values, count, ref);
   }

   public static void plotStemsV(String labelId, short[] values, int count, double ref, double scale) {
      nPlotStemsV(labelId, values, count, ref, scale);
   }

   public static void plotStemsV(String labelId, short[] values, int count, double ref, double scale, double start) {
      nPlotStemsV(labelId, values, count, ref, scale, start);
   }

   public static void plotStemsV(String labelId, short[] values, int count, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStemsV(labelId, values, count, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, short[] var1, int var2);

   private static native void nPlotStemsV(String var0, short[] var1, int var2, double var3);

   private static native void nPlotStemsV(String var0, short[] var1, int var2, double var3, double var5);

   private static native void nPlotStemsV(String var0, short[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotStemsV(String var0, short[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotStemsV(String labelId, int[] values, int count) {
      nPlotStemsV(labelId, values, count);
   }

   public static void plotStemsV(String labelId, int[] values, int count, double ref) {
      nPlotStemsV(labelId, values, count, ref);
   }

   public static void plotStemsV(String labelId, int[] values, int count, double ref, double scale) {
      nPlotStemsV(labelId, values, count, ref, scale);
   }

   public static void plotStemsV(String labelId, int[] values, int count, double ref, double scale, double start) {
      nPlotStemsV(labelId, values, count, ref, scale, start);
   }

   public static void plotStemsV(String labelId, int[] values, int count, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStemsV(labelId, values, count, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, int[] var1, int var2);

   private static native void nPlotStemsV(String var0, int[] var1, int var2, double var3);

   private static native void nPlotStemsV(String var0, int[] var1, int var2, double var3, double var5);

   private static native void nPlotStemsV(String var0, int[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotStemsV(String var0, int[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotStemsV(String labelId, long[] values, int count) {
      nPlotStemsV(labelId, values, count);
   }

   public static void plotStemsV(String labelId, long[] values, int count, double ref) {
      nPlotStemsV(labelId, values, count, ref);
   }

   public static void plotStemsV(String labelId, long[] values, int count, double ref, double scale) {
      nPlotStemsV(labelId, values, count, ref, scale);
   }

   public static void plotStemsV(String labelId, long[] values, int count, double ref, double scale, double start) {
      nPlotStemsV(labelId, values, count, ref, scale, start);
   }

   public static void plotStemsV(String labelId, long[] values, int count, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStemsV(labelId, values, count, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, long[] var1, int var2);

   private static native void nPlotStemsV(String var0, long[] var1, int var2, double var3);

   private static native void nPlotStemsV(String var0, long[] var1, int var2, double var3, double var5);

   private static native void nPlotStemsV(String var0, long[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotStemsV(String var0, long[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotStemsV(String labelId, float[] values, int count) {
      nPlotStemsV(labelId, values, count);
   }

   public static void plotStemsV(String labelId, float[] values, int count, double ref) {
      nPlotStemsV(labelId, values, count, ref);
   }

   public static void plotStemsV(String labelId, float[] values, int count, double ref, double scale) {
      nPlotStemsV(labelId, values, count, ref, scale);
   }

   public static void plotStemsV(String labelId, float[] values, int count, double ref, double scale, double start) {
      nPlotStemsV(labelId, values, count, ref, scale, start);
   }

   public static void plotStemsV(String labelId, float[] values, int count, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStemsV(labelId, values, count, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, float[] var1, int var2);

   private static native void nPlotStemsV(String var0, float[] var1, int var2, double var3);

   private static native void nPlotStemsV(String var0, float[] var1, int var2, double var3, double var5);

   private static native void nPlotStemsV(String var0, float[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotStemsV(String var0, float[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotStemsV(String labelId, double[] values, int count) {
      nPlotStemsV(labelId, values, count);
   }

   public static void plotStemsV(String labelId, double[] values, int count, double ref) {
      nPlotStemsV(labelId, values, count, ref);
   }

   public static void plotStemsV(String labelId, double[] values, int count, double ref, double scale) {
      nPlotStemsV(labelId, values, count, ref, scale);
   }

   public static void plotStemsV(String labelId, double[] values, int count, double ref, double scale, double start) {
      nPlotStemsV(labelId, values, count, ref, scale, start);
   }

   public static void plotStemsV(String labelId, double[] values, int count, double ref, double scale, double start, ImPlotSpec spec) {
      nPlotStemsV(labelId, values, count, ref, scale, start, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, double[] var1, int var2);

   private static native void nPlotStemsV(String var0, double[] var1, int var2, double var3);

   private static native void nPlotStemsV(String var0, double[] var1, int var2, double var3, double var5);

   private static native void nPlotStemsV(String var0, double[] var1, int var2, double var3, double var5, double var7);

   private static native void nPlotStemsV(String var0, double[] var1, int var2, double var3, double var5, double var7, long var9);

   public static void plotStems(String labelId, short[] xs, short[] ys) {
      nPlotStems(labelId, xs, ys);
   }

   public static void plotStems(String labelId, short[] xs, short[] ys, double ref) {
      nPlotStems(labelId, xs, ys, ref);
   }

   public static void plotStems(String labelId, short[] xs, short[] ys, double ref, ImPlotSpec spec) {
      nPlotStems(labelId, xs, ys, ref, spec.ptr);
   }

   private static native void nPlotStems(String var0, short[] var1, short[] var2);

   private static native void nPlotStems(String var0, short[] var1, short[] var2, double var3);

   private static native void nPlotStems(String var0, short[] var1, short[] var2, double var3, long var5);

   public static void plotStems(String labelId, int[] xs, int[] ys) {
      nPlotStems(labelId, xs, ys);
   }

   public static void plotStems(String labelId, int[] xs, int[] ys, double ref) {
      nPlotStems(labelId, xs, ys, ref);
   }

   public static void plotStems(String labelId, int[] xs, int[] ys, double ref, ImPlotSpec spec) {
      nPlotStems(labelId, xs, ys, ref, spec.ptr);
   }

   private static native void nPlotStems(String var0, int[] var1, int[] var2);

   private static native void nPlotStems(String var0, int[] var1, int[] var2, double var3);

   private static native void nPlotStems(String var0, int[] var1, int[] var2, double var3, long var5);

   public static void plotStems(String labelId, long[] xs, long[] ys) {
      nPlotStems(labelId, xs, ys);
   }

   public static void plotStems(String labelId, long[] xs, long[] ys, double ref) {
      nPlotStems(labelId, xs, ys, ref);
   }

   public static void plotStems(String labelId, long[] xs, long[] ys, double ref, ImPlotSpec spec) {
      nPlotStems(labelId, xs, ys, ref, spec.ptr);
   }

   private static native void nPlotStems(String var0, long[] var1, long[] var2);

   private static native void nPlotStems(String var0, long[] var1, long[] var2, double var3);

   private static native void nPlotStems(String var0, long[] var1, long[] var2, double var3, long var5);

   public static void plotStems(String labelId, float[] xs, float[] ys) {
      nPlotStems(labelId, xs, ys);
   }

   public static void plotStems(String labelId, float[] xs, float[] ys, double ref) {
      nPlotStems(labelId, xs, ys, ref);
   }

   public static void plotStems(String labelId, float[] xs, float[] ys, double ref, ImPlotSpec spec) {
      nPlotStems(labelId, xs, ys, ref, spec.ptr);
   }

   private static native void nPlotStems(String var0, float[] var1, float[] var2);

   private static native void nPlotStems(String var0, float[] var1, float[] var2, double var3);

   private static native void nPlotStems(String var0, float[] var1, float[] var2, double var3, long var5);

   public static void plotStems(String labelId, double[] xs, double[] ys) {
      nPlotStems(labelId, xs, ys);
   }

   public static void plotStems(String labelId, double[] xs, double[] ys, double ref) {
      nPlotStems(labelId, xs, ys, ref);
   }

   public static void plotStems(String labelId, double[] xs, double[] ys, double ref, ImPlotSpec spec) {
      nPlotStems(labelId, xs, ys, ref, spec.ptr);
   }

   private static native void nPlotStems(String var0, double[] var1, double[] var2);

   private static native void nPlotStems(String var0, double[] var1, double[] var2, double var3);

   private static native void nPlotStems(String var0, double[] var1, double[] var2, double var3, long var5);

   public static void plotStemsV(String labelId, short[] xs, short[] ys, int count) {
      nPlotStemsV(labelId, xs, ys, count);
   }

   public static void plotStemsV(String labelId, short[] xs, short[] ys, int count, double ref) {
      nPlotStemsV(labelId, xs, ys, count, ref);
   }

   public static void plotStemsV(String labelId, short[] xs, short[] ys, int count, double ref, ImPlotSpec spec) {
      nPlotStemsV(labelId, xs, ys, count, ref, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotStemsV(String var0, short[] var1, short[] var2, int var3, double var4);

   private static native void nPlotStemsV(String var0, short[] var1, short[] var2, int var3, double var4, long var6);

   public static void plotStemsV(String labelId, int[] xs, int[] ys, int count) {
      nPlotStemsV(labelId, xs, ys, count);
   }

   public static void plotStemsV(String labelId, int[] xs, int[] ys, int count, double ref) {
      nPlotStemsV(labelId, xs, ys, count, ref);
   }

   public static void plotStemsV(String labelId, int[] xs, int[] ys, int count, double ref, ImPlotSpec spec) {
      nPlotStemsV(labelId, xs, ys, count, ref, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotStemsV(String var0, int[] var1, int[] var2, int var3, double var4);

   private static native void nPlotStemsV(String var0, int[] var1, int[] var2, int var3, double var4, long var6);

   public static void plotStemsV(String labelId, long[] xs, long[] ys, int count) {
      nPlotStemsV(labelId, xs, ys, count);
   }

   public static void plotStemsV(String labelId, long[] xs, long[] ys, int count, double ref) {
      nPlotStemsV(labelId, xs, ys, count, ref);
   }

   public static void plotStemsV(String labelId, long[] xs, long[] ys, int count, double ref, ImPlotSpec spec) {
      nPlotStemsV(labelId, xs, ys, count, ref, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotStemsV(String var0, long[] var1, long[] var2, int var3, double var4);

   private static native void nPlotStemsV(String var0, long[] var1, long[] var2, int var3, double var4, long var6);

   public static void plotStemsV(String labelId, float[] xs, float[] ys, int count) {
      nPlotStemsV(labelId, xs, ys, count);
   }

   public static void plotStemsV(String labelId, float[] xs, float[] ys, int count, double ref) {
      nPlotStemsV(labelId, xs, ys, count, ref);
   }

   public static void plotStemsV(String labelId, float[] xs, float[] ys, int count, double ref, ImPlotSpec spec) {
      nPlotStemsV(labelId, xs, ys, count, ref, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotStemsV(String var0, float[] var1, float[] var2, int var3, double var4);

   private static native void nPlotStemsV(String var0, float[] var1, float[] var2, int var3, double var4, long var6);

   public static void plotStemsV(String labelId, double[] xs, double[] ys, int count) {
      nPlotStemsV(labelId, xs, ys, count);
   }

   public static void plotStemsV(String labelId, double[] xs, double[] ys, int count, double ref) {
      nPlotStemsV(labelId, xs, ys, count, ref);
   }

   public static void plotStemsV(String labelId, double[] xs, double[] ys, int count, double ref, ImPlotSpec spec) {
      nPlotStemsV(labelId, xs, ys, count, ref, spec.ptr);
   }

   private static native void nPlotStemsV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotStemsV(String var0, double[] var1, double[] var2, int var3, double var4);

   private static native void nPlotStemsV(String var0, double[] var1, double[] var2, int var3, double var4, long var6);

   public static void plotInfLines(String labelId, short[] values) {
      nPlotInfLines(labelId, values);
   }

   public static void plotInfLines(String labelId, short[] values, ImPlotSpec spec) {
      nPlotInfLines(labelId, values, spec.ptr);
   }

   private static native void nPlotInfLines(String var0, short[] var1);

   private static native void nPlotInfLines(String var0, short[] var1, long var2);

   public static void plotInfLines(String labelId, int[] values) {
      nPlotInfLines(labelId, values);
   }

   public static void plotInfLines(String labelId, int[] values, ImPlotSpec spec) {
      nPlotInfLines(labelId, values, spec.ptr);
   }

   private static native void nPlotInfLines(String var0, int[] var1);

   private static native void nPlotInfLines(String var0, int[] var1, long var2);

   public static void plotInfLines(String labelId, long[] values) {
      nPlotInfLines(labelId, values);
   }

   public static void plotInfLines(String labelId, long[] values, ImPlotSpec spec) {
      nPlotInfLines(labelId, values, spec.ptr);
   }

   private static native void nPlotInfLines(String var0, long[] var1);

   private static native void nPlotInfLines(String var0, long[] var1, long var2);

   public static void plotInfLines(String labelId, float[] values) {
      nPlotInfLines(labelId, values);
   }

   public static void plotInfLines(String labelId, float[] values, ImPlotSpec spec) {
      nPlotInfLines(labelId, values, spec.ptr);
   }

   private static native void nPlotInfLines(String var0, float[] var1);

   private static native void nPlotInfLines(String var0, float[] var1, long var2);

   public static void plotInfLines(String labelId, double[] values) {
      nPlotInfLines(labelId, values);
   }

   public static void plotInfLines(String labelId, double[] values, ImPlotSpec spec) {
      nPlotInfLines(labelId, values, spec.ptr);
   }

   private static native void nPlotInfLines(String var0, double[] var1);

   private static native void nPlotInfLines(String var0, double[] var1, long var2);

   public static void plotInfLinesV(String labelId, short[] values, int count) {
      nPlotInfLinesV(labelId, values, count);
   }

   public static void plotInfLinesV(String labelId, short[] values, int count, ImPlotSpec spec) {
      nPlotInfLinesV(labelId, values, count, spec.ptr);
   }

   private static native void nPlotInfLinesV(String var0, short[] var1, int var2);

   private static native void nPlotInfLinesV(String var0, short[] var1, int var2, long var3);

   public static void plotInfLinesV(String labelId, int[] values, int count) {
      nPlotInfLinesV(labelId, values, count);
   }

   public static void plotInfLinesV(String labelId, int[] values, int count, ImPlotSpec spec) {
      nPlotInfLinesV(labelId, values, count, spec.ptr);
   }

   private static native void nPlotInfLinesV(String var0, int[] var1, int var2);

   private static native void nPlotInfLinesV(String var0, int[] var1, int var2, long var3);

   public static void plotInfLinesV(String labelId, long[] values, int count) {
      nPlotInfLinesV(labelId, values, count);
   }

   public static void plotInfLinesV(String labelId, long[] values, int count, ImPlotSpec spec) {
      nPlotInfLinesV(labelId, values, count, spec.ptr);
   }

   private static native void nPlotInfLinesV(String var0, long[] var1, int var2);

   private static native void nPlotInfLinesV(String var0, long[] var1, int var2, long var3);

   public static void plotInfLinesV(String labelId, float[] values, int count) {
      nPlotInfLinesV(labelId, values, count);
   }

   public static void plotInfLinesV(String labelId, float[] values, int count, ImPlotSpec spec) {
      nPlotInfLinesV(labelId, values, count, spec.ptr);
   }

   private static native void nPlotInfLinesV(String var0, float[] var1, int var2);

   private static native void nPlotInfLinesV(String var0, float[] var1, int var2, long var3);

   public static void plotInfLinesV(String labelId, double[] values, int count) {
      nPlotInfLinesV(labelId, values, count);
   }

   public static void plotInfLinesV(String labelId, double[] values, int count, ImPlotSpec spec) {
      nPlotInfLinesV(labelId, values, count, spec.ptr);
   }

   private static native void nPlotInfLinesV(String var0, double[] var1, int var2);

   private static native void nPlotInfLinesV(String var0, double[] var1, int var2, long var3);

   public static void plotPieChart(String[] labelIds, short[] values, double x, double y, double radius) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius);
   }

   public static void plotPieChart(String[] labelIds, short[] values, double x, double y, double radius, String labelFmt) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt);
   }

   public static void plotPieChart(String[] labelIds, short[] values, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChart(String[] labelIds, short[] values, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChart(String[] labelIds, short[] values, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChart(String[] var0, int var1, short[] var2, double var3, double var5, double var7);

   private static native void nPlotPieChart(String[] var0, int var1, short[] var2, double var3, double var5, double var7, String var9);

   private static native void nPlotPieChart(String[] var0, int var1, short[] var2, double var3, double var5, double var7, String var9, double var10);

   private static native void nPlotPieChart(String[] var0, int var1, short[] var2, double var3, double var5, double var7, String var9, double var10, long var12);

   private static native void nPlotPieChart(String[] var0, int var1, short[] var2, double var3, double var5, double var7, double var9, long var11);

   public static void plotPieChart(String[] labelIds, int[] values, double x, double y, double radius) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius);
   }

   public static void plotPieChart(String[] labelIds, int[] values, double x, double y, double radius, String labelFmt) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt);
   }

   public static void plotPieChart(String[] labelIds, int[] values, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChart(String[] labelIds, int[] values, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChart(String[] labelIds, int[] values, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChart(String[] var0, int var1, int[] var2, double var3, double var5, double var7);

   private static native void nPlotPieChart(String[] var0, int var1, int[] var2, double var3, double var5, double var7, String var9);

   private static native void nPlotPieChart(String[] var0, int var1, int[] var2, double var3, double var5, double var7, String var9, double var10);

   private static native void nPlotPieChart(String[] var0, int var1, int[] var2, double var3, double var5, double var7, String var9, double var10, long var12);

   private static native void nPlotPieChart(String[] var0, int var1, int[] var2, double var3, double var5, double var7, double var9, long var11);

   public static void plotPieChart(String[] labelIds, long[] values, double x, double y, double radius) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius);
   }

   public static void plotPieChart(String[] labelIds, long[] values, double x, double y, double radius, String labelFmt) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt);
   }

   public static void plotPieChart(String[] labelIds, long[] values, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChart(String[] labelIds, long[] values, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChart(String[] labelIds, long[] values, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChart(String[] var0, int var1, long[] var2, double var3, double var5, double var7);

   private static native void nPlotPieChart(String[] var0, int var1, long[] var2, double var3, double var5, double var7, String var9);

   private static native void nPlotPieChart(String[] var0, int var1, long[] var2, double var3, double var5, double var7, String var9, double var10);

   private static native void nPlotPieChart(String[] var0, int var1, long[] var2, double var3, double var5, double var7, String var9, double var10, long var12);

   private static native void nPlotPieChart(String[] var0, int var1, long[] var2, double var3, double var5, double var7, double var9, long var11);

   public static void plotPieChart(String[] labelIds, float[] values, double x, double y, double radius) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius);
   }

   public static void plotPieChart(String[] labelIds, float[] values, double x, double y, double radius, String labelFmt) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt);
   }

   public static void plotPieChart(String[] labelIds, float[] values, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChart(String[] labelIds, float[] values, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChart(String[] labelIds, float[] values, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChart(String[] var0, int var1, float[] var2, double var3, double var5, double var7);

   private static native void nPlotPieChart(String[] var0, int var1, float[] var2, double var3, double var5, double var7, String var9);

   private static native void nPlotPieChart(String[] var0, int var1, float[] var2, double var3, double var5, double var7, String var9, double var10);

   private static native void nPlotPieChart(String[] var0, int var1, float[] var2, double var3, double var5, double var7, String var9, double var10, long var12);

   private static native void nPlotPieChart(String[] var0, int var1, float[] var2, double var3, double var5, double var7, double var9, long var11);

   public static void plotPieChart(String[] labelIds, double[] values, double x, double y, double radius) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius);
   }

   public static void plotPieChart(String[] labelIds, double[] values, double x, double y, double radius, String labelFmt) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt);
   }

   public static void plotPieChart(String[] labelIds, double[] values, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChart(String[] labelIds, double[] values, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChart(String[] labelIds, double[] values, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChart(labelIds, labelIds.length, values, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChart(String[] var0, int var1, double[] var2, double var3, double var5, double var7);

   private static native void nPlotPieChart(String[] var0, int var1, double[] var2, double var3, double var5, double var7, String var9);

   private static native void nPlotPieChart(String[] var0, int var1, double[] var2, double var3, double var5, double var7, String var9, double var10);

   private static native void nPlotPieChart(
      String[] var0, int var1, double[] var2, double var3, double var5, double var7, String var9, double var10, long var12
   );

   private static native void nPlotPieChart(String[] var0, int var1, double[] var2, double var3, double var5, double var7, double var9, long var11);

   public static void plotPieChartV(String[] labelIds, short[] values, int count, double x, double y, double radius) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius);
   }

   public static void plotPieChartV(String[] labelIds, short[] values, int count, double x, double y, double radius, String labelFmt) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt);
   }

   public static void plotPieChartV(String[] labelIds, short[] values, int count, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChartV(
      String[] labelIds, short[] values, int count, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec
   ) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChartV(String[] labelIds, short[] values, int count, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChartV(String[] var0, int var1, short[] var2, int var3, double var4, double var6, double var8);

   private static native void nPlotPieChartV(String[] var0, int var1, short[] var2, int var3, double var4, double var6, double var8, String var10);

   private static native void nPlotPieChartV(String[] var0, int var1, short[] var2, int var3, double var4, double var6, double var8, String var10, double var11);

   private static native void nPlotPieChartV(
      String[] var0, int var1, short[] var2, int var3, double var4, double var6, double var8, String var10, double var11, long var13
   );

   private static native void nPlotPieChartV(String[] var0, int var1, short[] var2, int var3, double var4, double var6, double var8, double var10, long var12);

   public static void plotPieChartV(String[] labelIds, int[] values, int count, double x, double y, double radius) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius);
   }

   public static void plotPieChartV(String[] labelIds, int[] values, int count, double x, double y, double radius, String labelFmt) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt);
   }

   public static void plotPieChartV(String[] labelIds, int[] values, int count, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChartV(
      String[] labelIds, int[] values, int count, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec
   ) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChartV(String[] labelIds, int[] values, int count, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChartV(String[] var0, int var1, int[] var2, int var3, double var4, double var6, double var8);

   private static native void nPlotPieChartV(String[] var0, int var1, int[] var2, int var3, double var4, double var6, double var8, String var10);

   private static native void nPlotPieChartV(String[] var0, int var1, int[] var2, int var3, double var4, double var6, double var8, String var10, double var11);

   private static native void nPlotPieChartV(
      String[] var0, int var1, int[] var2, int var3, double var4, double var6, double var8, String var10, double var11, long var13
   );

   private static native void nPlotPieChartV(String[] var0, int var1, int[] var2, int var3, double var4, double var6, double var8, double var10, long var12);

   public static void plotPieChartV(String[] labelIds, long[] values, int count, double x, double y, double radius) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius);
   }

   public static void plotPieChartV(String[] labelIds, long[] values, int count, double x, double y, double radius, String labelFmt) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt);
   }

   public static void plotPieChartV(String[] labelIds, long[] values, int count, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChartV(
      String[] labelIds, long[] values, int count, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec
   ) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChartV(String[] labelIds, long[] values, int count, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChartV(String[] var0, int var1, long[] var2, int var3, double var4, double var6, double var8);

   private static native void nPlotPieChartV(String[] var0, int var1, long[] var2, int var3, double var4, double var6, double var8, String var10);

   private static native void nPlotPieChartV(String[] var0, int var1, long[] var2, int var3, double var4, double var6, double var8, String var10, double var11);

   private static native void nPlotPieChartV(
      String[] var0, int var1, long[] var2, int var3, double var4, double var6, double var8, String var10, double var11, long var13
   );

   private static native void nPlotPieChartV(String[] var0, int var1, long[] var2, int var3, double var4, double var6, double var8, double var10, long var12);

   public static void plotPieChartV(String[] labelIds, float[] values, int count, double x, double y, double radius) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius);
   }

   public static void plotPieChartV(String[] labelIds, float[] values, int count, double x, double y, double radius, String labelFmt) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt);
   }

   public static void plotPieChartV(String[] labelIds, float[] values, int count, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChartV(
      String[] labelIds, float[] values, int count, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec
   ) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChartV(String[] labelIds, float[] values, int count, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChartV(String[] var0, int var1, float[] var2, int var3, double var4, double var6, double var8);

   private static native void nPlotPieChartV(String[] var0, int var1, float[] var2, int var3, double var4, double var6, double var8, String var10);

   private static native void nPlotPieChartV(String[] var0, int var1, float[] var2, int var3, double var4, double var6, double var8, String var10, double var11);

   private static native void nPlotPieChartV(
      String[] var0, int var1, float[] var2, int var3, double var4, double var6, double var8, String var10, double var11, long var13
   );

   private static native void nPlotPieChartV(String[] var0, int var1, float[] var2, int var3, double var4, double var6, double var8, double var10, long var12);

   public static void plotPieChartV(String[] labelIds, double[] values, int count, double x, double y, double radius) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius);
   }

   public static void plotPieChartV(String[] labelIds, double[] values, int count, double x, double y, double radius, String labelFmt) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt);
   }

   public static void plotPieChartV(String[] labelIds, double[] values, int count, double x, double y, double radius, String labelFmt, double angle0) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0);
   }

   public static void plotPieChartV(
      String[] labelIds, double[] values, int count, double x, double y, double radius, String labelFmt, double angle0, ImPlotSpec spec
   ) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, labelFmt, angle0, spec.ptr);
   }

   public static void plotPieChartV(String[] labelIds, double[] values, int count, double x, double y, double radius, double angle0, ImPlotSpec spec) {
      nPlotPieChartV(labelIds, labelIds.length, values, count, x, y, radius, angle0, spec.ptr);
   }

   private static native void nPlotPieChartV(String[] var0, int var1, double[] var2, int var3, double var4, double var6, double var8);

   private static native void nPlotPieChartV(String[] var0, int var1, double[] var2, int var3, double var4, double var6, double var8, String var10);

   private static native void nPlotPieChartV(
      String[] var0, int var1, double[] var2, int var3, double var4, double var6, double var8, String var10, double var11
   );

   private static native void nPlotPieChartV(
      String[] var0, int var1, double[] var2, int var3, double var4, double var6, double var8, String var10, double var11, long var13
   );

   private static native void nPlotPieChartV(String[] var0, int var1, double[] var2, int var3, double var4, double var6, double var8, double var10, long var12);

   public static void plotHeatmap(String labelId, short[] values, int rows, int cols) {
      nPlotHeatmap(labelId, values, rows, cols);
   }

   public static void plotHeatmap(String labelId, short[] values, int rows, int cols, double scaleMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin);
   }

   public static void plotHeatmap(String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax);
   }

   public static void plotHeatmap(String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt);
   }

   public static void plotHeatmap(String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y);
   }

   public static void plotHeatmap(
      String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, double boundsMinX, double boundsMinY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY);
   }

   public static void plotHeatmap(
      String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin, ImPlotPoint boundsMax
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotHeatmap(
      String labelId,
      short[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotHeatmap(
      String labelId,
      short[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      short[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId, short[] values, int rows, int cols, double scaleMin, double scaleMax, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      short[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   private static native void nPlotHeatmap(String var0, short[] var1, int var2, int var3);

   private static native void nPlotHeatmap(String var0, short[] var1, int var2, int var3, double var4);

   private static native void nPlotHeatmap(String var0, short[] var1, int var2, int var3, double var4, double var6);

   private static native void nPlotHeatmap(String var0, short[] var1, int var2, int var3, double var4, double var6, String var8);

   private static native void nPlotHeatmap(String var0, short[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11);

   private static native void nPlotHeatmap(
      String var0, short[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15
   );

   private static native void nPlotHeatmap(
      String var0, short[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15, long var17
   );

   private static native void nPlotHeatmap(
      String var0, short[] var1, int var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, long var16
   );

   public static void plotHeatmap(String labelId, int[] values, int rows, int cols) {
      nPlotHeatmap(labelId, values, rows, cols);
   }

   public static void plotHeatmap(String labelId, int[] values, int rows, int cols, double scaleMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin);
   }

   public static void plotHeatmap(String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax);
   }

   public static void plotHeatmap(String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt);
   }

   public static void plotHeatmap(String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y);
   }

   public static void plotHeatmap(
      String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, double boundsMinX, double boundsMinY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY);
   }

   public static void plotHeatmap(
      String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin, ImPlotPoint boundsMax
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotHeatmap(
      String labelId,
      int[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotHeatmap(
      String labelId,
      int[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      int[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId, int[] values, int rows, int cols, double scaleMin, double scaleMax, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      int[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   private static native void nPlotHeatmap(String var0, int[] var1, int var2, int var3);

   private static native void nPlotHeatmap(String var0, int[] var1, int var2, int var3, double var4);

   private static native void nPlotHeatmap(String var0, int[] var1, int var2, int var3, double var4, double var6);

   private static native void nPlotHeatmap(String var0, int[] var1, int var2, int var3, double var4, double var6, String var8);

   private static native void nPlotHeatmap(String var0, int[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11);

   private static native void nPlotHeatmap(
      String var0, int[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15
   );

   private static native void nPlotHeatmap(
      String var0, int[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15, long var17
   );

   private static native void nPlotHeatmap(
      String var0, int[] var1, int var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, long var16
   );

   public static void plotHeatmap(String labelId, long[] values, int rows, int cols) {
      nPlotHeatmap(labelId, values, rows, cols);
   }

   public static void plotHeatmap(String labelId, long[] values, int rows, int cols, double scaleMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin);
   }

   public static void plotHeatmap(String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax);
   }

   public static void plotHeatmap(String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt);
   }

   public static void plotHeatmap(String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y);
   }

   public static void plotHeatmap(
      String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, double boundsMinX, double boundsMinY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY);
   }

   public static void plotHeatmap(
      String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin, ImPlotPoint boundsMax
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotHeatmap(
      String labelId,
      long[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotHeatmap(
      String labelId,
      long[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      long[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId, long[] values, int rows, int cols, double scaleMin, double scaleMax, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      long[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   private static native void nPlotHeatmap(String var0, long[] var1, int var2, int var3);

   private static native void nPlotHeatmap(String var0, long[] var1, int var2, int var3, double var4);

   private static native void nPlotHeatmap(String var0, long[] var1, int var2, int var3, double var4, double var6);

   private static native void nPlotHeatmap(String var0, long[] var1, int var2, int var3, double var4, double var6, String var8);

   private static native void nPlotHeatmap(String var0, long[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11);

   private static native void nPlotHeatmap(
      String var0, long[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15
   );

   private static native void nPlotHeatmap(
      String var0, long[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15, long var17
   );

   private static native void nPlotHeatmap(
      String var0, long[] var1, int var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, long var16
   );

   public static void plotHeatmap(String labelId, float[] values, int rows, int cols) {
      nPlotHeatmap(labelId, values, rows, cols);
   }

   public static void plotHeatmap(String labelId, float[] values, int rows, int cols, double scaleMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin);
   }

   public static void plotHeatmap(String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax);
   }

   public static void plotHeatmap(String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt);
   }

   public static void plotHeatmap(String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y);
   }

   public static void plotHeatmap(
      String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, double boundsMinX, double boundsMinY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY);
   }

   public static void plotHeatmap(
      String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin, ImPlotPoint boundsMax
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotHeatmap(
      String labelId,
      float[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotHeatmap(
      String labelId,
      float[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      float[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId, float[] values, int rows, int cols, double scaleMin, double scaleMax, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      float[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   private static native void nPlotHeatmap(String var0, float[] var1, int var2, int var3);

   private static native void nPlotHeatmap(String var0, float[] var1, int var2, int var3, double var4);

   private static native void nPlotHeatmap(String var0, float[] var1, int var2, int var3, double var4, double var6);

   private static native void nPlotHeatmap(String var0, float[] var1, int var2, int var3, double var4, double var6, String var8);

   private static native void nPlotHeatmap(String var0, float[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11);

   private static native void nPlotHeatmap(
      String var0, float[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15
   );

   private static native void nPlotHeatmap(
      String var0, float[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15, long var17
   );

   private static native void nPlotHeatmap(
      String var0, float[] var1, int var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, long var16
   );

   public static void plotHeatmap(String labelId, double[] values, int rows, int cols) {
      nPlotHeatmap(labelId, values, rows, cols);
   }

   public static void plotHeatmap(String labelId, double[] values, int rows, int cols, double scaleMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin);
   }

   public static void plotHeatmap(String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax);
   }

   public static void plotHeatmap(String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt);
   }

   public static void plotHeatmap(String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y);
   }

   public static void plotHeatmap(
      String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, double boundsMinX, double boundsMinY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY);
   }

   public static void plotHeatmap(
      String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax, String labelFmt, ImPlotPoint boundsMin, ImPlotPoint boundsMax
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotHeatmap(
      String labelId,
      double[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotHeatmap(
      String labelId,
      double[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      double[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      String labelFmt,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, labelFmt, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId, double[] values, int rows, int cols, double scaleMin, double scaleMax, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, spec.ptr);
   }

   public static void plotHeatmap(
      String labelId,
      double[] values,
      int rows,
      int cols,
      double scaleMin,
      double scaleMax,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImPlotSpec spec
   ) {
      nPlotHeatmap(labelId, values, rows, cols, scaleMin, scaleMax, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, spec.ptr);
   }

   private static native void nPlotHeatmap(String var0, double[] var1, int var2, int var3);

   private static native void nPlotHeatmap(String var0, double[] var1, int var2, int var3, double var4);

   private static native void nPlotHeatmap(String var0, double[] var1, int var2, int var3, double var4, double var6);

   private static native void nPlotHeatmap(String var0, double[] var1, int var2, int var3, double var4, double var6, String var8);

   private static native void nPlotHeatmap(String var0, double[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11);

   private static native void nPlotHeatmap(
      String var0, double[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15
   );

   private static native void nPlotHeatmap(
      String var0, double[] var1, int var2, int var3, double var4, double var6, String var8, double var9, double var11, double var13, double var15, long var17
   );

   private static native void nPlotHeatmap(
      String var0, double[] var1, int var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, long var16
   );

   public static double plotHistogram(String labelId, short[] values) {
      return nPlotHistogram(labelId, values);
   }

   public static double plotHistogram(String labelId, short[] values, int bins) {
      return nPlotHistogram(labelId, values, bins);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale) {
      return nPlotHistogram(labelId, values, bins, barScale);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, short[] values, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, short[] values, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, short[] values, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogram(String var0, short[] var1);

   private static native double nPlotHistogram(String var0, short[] var1, int var2);

   private static native double nPlotHistogram(String var0, short[] var1, int var2, double var3);

   private static native double nPlotHistogram(String var0, short[] var1, int var2, double var3, double var5, double var7);

   private static native double nPlotHistogram(String var0, short[] var1, int var2, double var3, double var5, double var7, long var9);

   private static native double nPlotHistogram(String var0, short[] var1, double var2, double var4, double var6, long var8);

   private static native double nPlotHistogram(String var0, short[] var1, int var2, double var3, long var5);

   public static double plotHistogram(String labelId, int[] values) {
      return nPlotHistogram(labelId, values);
   }

   public static double plotHistogram(String labelId, int[] values, int bins) {
      return nPlotHistogram(labelId, values, bins);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale) {
      return nPlotHistogram(labelId, values, bins, barScale);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, int[] values, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, int[] values, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, int[] values, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogram(String var0, int[] var1);

   private static native double nPlotHistogram(String var0, int[] var1, int var2);

   private static native double nPlotHistogram(String var0, int[] var1, int var2, double var3);

   private static native double nPlotHistogram(String var0, int[] var1, int var2, double var3, double var5, double var7);

   private static native double nPlotHistogram(String var0, int[] var1, int var2, double var3, double var5, double var7, long var9);

   private static native double nPlotHistogram(String var0, int[] var1, double var2, double var4, double var6, long var8);

   private static native double nPlotHistogram(String var0, int[] var1, int var2, double var3, long var5);

   public static double plotHistogram(String labelId, long[] values) {
      return nPlotHistogram(labelId, values);
   }

   public static double plotHistogram(String labelId, long[] values, int bins) {
      return nPlotHistogram(labelId, values, bins);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale) {
      return nPlotHistogram(labelId, values, bins, barScale);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, long[] values, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, long[] values, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, long[] values, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogram(String var0, long[] var1);

   private static native double nPlotHistogram(String var0, long[] var1, int var2);

   private static native double nPlotHistogram(String var0, long[] var1, int var2, double var3);

   private static native double nPlotHistogram(String var0, long[] var1, int var2, double var3, double var5, double var7);

   private static native double nPlotHistogram(String var0, long[] var1, int var2, double var3, double var5, double var7, long var9);

   private static native double nPlotHistogram(String var0, long[] var1, double var2, double var4, double var6, long var8);

   private static native double nPlotHistogram(String var0, long[] var1, int var2, double var3, long var5);

   public static double plotHistogram(String labelId, float[] values) {
      return nPlotHistogram(labelId, values);
   }

   public static double plotHistogram(String labelId, float[] values, int bins) {
      return nPlotHistogram(labelId, values, bins);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale) {
      return nPlotHistogram(labelId, values, bins, barScale);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, float[] values, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, float[] values, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, float[] values, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogram(String var0, float[] var1);

   private static native double nPlotHistogram(String var0, float[] var1, int var2);

   private static native double nPlotHistogram(String var0, float[] var1, int var2, double var3);

   private static native double nPlotHistogram(String var0, float[] var1, int var2, double var3, double var5, double var7);

   private static native double nPlotHistogram(String var0, float[] var1, int var2, double var3, double var5, double var7, long var9);

   private static native double nPlotHistogram(String var0, float[] var1, double var2, double var4, double var6, long var8);

   private static native double nPlotHistogram(String var0, float[] var1, int var2, double var3, long var5);

   public static double plotHistogram(String labelId, double[] values) {
      return nPlotHistogram(labelId, values);
   }

   public static double plotHistogram(String labelId, double[] values, int bins) {
      return nPlotHistogram(labelId, values, bins);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale) {
      return nPlotHistogram(labelId, values, bins, barScale);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, double[] values, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogram(String labelId, double[] values, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogram(String labelId, double[] values, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogram(labelId, values, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogram(String var0, double[] var1);

   private static native double nPlotHistogram(String var0, double[] var1, int var2);

   private static native double nPlotHistogram(String var0, double[] var1, int var2, double var3);

   private static native double nPlotHistogram(String var0, double[] var1, int var2, double var3, double var5, double var7);

   private static native double nPlotHistogram(String var0, double[] var1, int var2, double var3, double var5, double var7, long var9);

   private static native double nPlotHistogram(String var0, double[] var1, double var2, double var4, double var6, long var8);

   private static native double nPlotHistogram(String var0, double[] var1, int var2, double var3, long var5);

   public static double plotHistogramV(String labelId, short[] values, int count) {
      return nPlotHistogramV(labelId, values, count);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins) {
      return nPlotHistogramV(labelId, values, count, bins);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale) {
      return nPlotHistogramV(labelId, values, count, bins, barScale);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogramV(String labelId, short[] values, int count, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogramV(String var0, short[] var1, int var2);

   private static native double nPlotHistogramV(String var0, short[] var1, int var2, int var3);

   private static native double nPlotHistogramV(String var0, short[] var1, int var2, int var3, double var4);

   private static native double nPlotHistogramV(String var0, short[] var1, int var2, int var3, double var4, double var6, double var8);

   private static native double nPlotHistogramV(String var0, short[] var1, int var2, int var3, double var4, double var6, double var8, long var10);

   private static native double nPlotHistogramV(String var0, short[] var1, int var2, int var3, double var4, long var6);

   public static double plotHistogramV(String labelId, int[] values, int count) {
      return nPlotHistogramV(labelId, values, count);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins) {
      return nPlotHistogramV(labelId, values, count, bins);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale) {
      return nPlotHistogramV(labelId, values, count, bins, barScale);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogramV(String labelId, int[] values, int count, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogramV(String var0, int[] var1, int var2);

   private static native double nPlotHistogramV(String var0, int[] var1, int var2, int var3);

   private static native double nPlotHistogramV(String var0, int[] var1, int var2, int var3, double var4);

   private static native double nPlotHistogramV(String var0, int[] var1, int var2, int var3, double var4, double var6, double var8);

   private static native double nPlotHistogramV(String var0, int[] var1, int var2, int var3, double var4, double var6, double var8, long var10);

   private static native double nPlotHistogramV(String var0, int[] var1, int var2, int var3, double var4, long var6);

   public static double plotHistogramV(String labelId, long[] values, int count) {
      return nPlotHistogramV(labelId, values, count);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins) {
      return nPlotHistogramV(labelId, values, count, bins);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale) {
      return nPlotHistogramV(labelId, values, count, bins, barScale);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogramV(String labelId, long[] values, int count, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogramV(String var0, long[] var1, int var2);

   private static native double nPlotHistogramV(String var0, long[] var1, int var2, int var3);

   private static native double nPlotHistogramV(String var0, long[] var1, int var2, int var3, double var4);

   private static native double nPlotHistogramV(String var0, long[] var1, int var2, int var3, double var4, double var6, double var8);

   private static native double nPlotHistogramV(String var0, long[] var1, int var2, int var3, double var4, double var6, double var8, long var10);

   private static native double nPlotHistogramV(String var0, long[] var1, int var2, int var3, double var4, long var6);

   public static double plotHistogramV(String labelId, float[] values, int count) {
      return nPlotHistogramV(labelId, values, count);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins) {
      return nPlotHistogramV(labelId, values, count, bins);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale) {
      return nPlotHistogramV(labelId, values, count, bins, barScale);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogramV(String labelId, float[] values, int count, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogramV(String var0, float[] var1, int var2);

   private static native double nPlotHistogramV(String var0, float[] var1, int var2, int var3);

   private static native double nPlotHistogramV(String var0, float[] var1, int var2, int var3, double var4);

   private static native double nPlotHistogramV(String var0, float[] var1, int var2, int var3, double var4, double var6, double var8);

   private static native double nPlotHistogramV(String var0, float[] var1, int var2, int var3, double var4, double var6, double var8, long var10);

   private static native double nPlotHistogramV(String var0, float[] var1, int var2, int var3, double var4, long var6);

   public static double plotHistogramV(String labelId, double[] values, int count) {
      return nPlotHistogramV(labelId, values, count);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins) {
      return nPlotHistogramV(labelId, values, count, bins);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale) {
      return nPlotHistogramV(labelId, values, count, bins, barScale);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale, ImPlotRange range) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale, double rangeMin, double rangeMax) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale, ImPlotRange range, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, range.min, range.max, spec.ptr);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale, double rangeMin, double rangeMax, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, rangeMin, rangeMax, spec.ptr);
   }

   public static double plotHistogramV(String labelId, double[] values, int count, int bins, double barScale, ImPlotSpec spec) {
      return nPlotHistogramV(labelId, values, count, bins, barScale, spec.ptr);
   }

   private static native double nPlotHistogramV(String var0, double[] var1, int var2);

   private static native double nPlotHistogramV(String var0, double[] var1, int var2, int var3);

   private static native double nPlotHistogramV(String var0, double[] var1, int var2, int var3, double var4);

   private static native double nPlotHistogramV(String var0, double[] var1, int var2, int var3, double var4, double var6, double var8);

   private static native double nPlotHistogramV(String var0, double[] var1, int var2, int var3, double var4, double var6, double var8, long var10);

   private static native double nPlotHistogramV(String var0, double[] var1, int var2, int var3, double var4, long var6);

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys) {
      return nPlotHistogram2D(labelId, xs, ys);
   }

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys, int xBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins);
   }

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys, int xBins, int yBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins);
   }

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2D(
      String labelId, short[] xs, short[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2D(
      String labelId, short[] xs, short[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY, ImPlotSpec spec
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2D(String labelId, short[] xs, short[] ys, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2D(String var0, short[] var1, short[] var2);

   private static native double nPlotHistogram2D(String var0, short[] var1, short[] var2, int var3);

   private static native double nPlotHistogram2D(String var0, short[] var1, short[] var2, int var3, int var4);

   private static native double nPlotHistogram2D(
      String var0, short[] var1, short[] var2, int var3, int var4, double var5, double var7, double var9, double var11
   );

   private static native double nPlotHistogram2D(
      String var0, short[] var1, short[] var2, int var3, int var4, double var5, double var7, double var9, double var11, long var13
   );

   private static native double nPlotHistogram2D(String var0, short[] var1, short[] var2, int var3, int var4, long var5);

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys) {
      return nPlotHistogram2D(labelId, xs, ys);
   }

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys, int xBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins);
   }

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys, int xBins, int yBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins);
   }

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2D(
      String labelId, int[] xs, int[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2D(
      String labelId, int[] xs, int[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY, ImPlotSpec spec
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2D(String labelId, int[] xs, int[] ys, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2D(String var0, int[] var1, int[] var2);

   private static native double nPlotHistogram2D(String var0, int[] var1, int[] var2, int var3);

   private static native double nPlotHistogram2D(String var0, int[] var1, int[] var2, int var3, int var4);

   private static native double nPlotHistogram2D(String var0, int[] var1, int[] var2, int var3, int var4, double var5, double var7, double var9, double var11);

   private static native double nPlotHistogram2D(
      String var0, int[] var1, int[] var2, int var3, int var4, double var5, double var7, double var9, double var11, long var13
   );

   private static native double nPlotHistogram2D(String var0, int[] var1, int[] var2, int var3, int var4, long var5);

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys) {
      return nPlotHistogram2D(labelId, xs, ys);
   }

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys, int xBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins);
   }

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys, int xBins, int yBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins);
   }

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2D(
      String labelId, long[] xs, long[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2D(
      String labelId, long[] xs, long[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY, ImPlotSpec spec
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2D(String labelId, long[] xs, long[] ys, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2D(String var0, long[] var1, long[] var2);

   private static native double nPlotHistogram2D(String var0, long[] var1, long[] var2, int var3);

   private static native double nPlotHistogram2D(String var0, long[] var1, long[] var2, int var3, int var4);

   private static native double nPlotHistogram2D(String var0, long[] var1, long[] var2, int var3, int var4, double var5, double var7, double var9, double var11);

   private static native double nPlotHistogram2D(
      String var0, long[] var1, long[] var2, int var3, int var4, double var5, double var7, double var9, double var11, long var13
   );

   private static native double nPlotHistogram2D(String var0, long[] var1, long[] var2, int var3, int var4, long var5);

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys) {
      return nPlotHistogram2D(labelId, xs, ys);
   }

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys, int xBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins);
   }

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys, int xBins, int yBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins);
   }

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2D(
      String labelId, float[] xs, float[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2D(
      String labelId, float[] xs, float[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY, ImPlotSpec spec
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2D(String labelId, float[] xs, float[] ys, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2D(String var0, float[] var1, float[] var2);

   private static native double nPlotHistogram2D(String var0, float[] var1, float[] var2, int var3);

   private static native double nPlotHistogram2D(String var0, float[] var1, float[] var2, int var3, int var4);

   private static native double nPlotHistogram2D(
      String var0, float[] var1, float[] var2, int var3, int var4, double var5, double var7, double var9, double var11
   );

   private static native double nPlotHistogram2D(
      String var0, float[] var1, float[] var2, int var3, int var4, double var5, double var7, double var9, double var11, long var13
   );

   private static native double nPlotHistogram2D(String var0, float[] var1, float[] var2, int var3, int var4, long var5);

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys) {
      return nPlotHistogram2D(labelId, xs, ys);
   }

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys, int xBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins);
   }

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys, int xBins, int yBins) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins);
   }

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2D(
      String labelId, double[] xs, double[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2D(
      String labelId, double[] xs, double[] ys, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY, ImPlotSpec spec
   ) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2D(String labelId, double[] xs, double[] ys, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2D(labelId, xs, ys, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2D(String var0, double[] var1, double[] var2);

   private static native double nPlotHistogram2D(String var0, double[] var1, double[] var2, int var3);

   private static native double nPlotHistogram2D(String var0, double[] var1, double[] var2, int var3, int var4);

   private static native double nPlotHistogram2D(
      String var0, double[] var1, double[] var2, int var3, int var4, double var5, double var7, double var9, double var11
   );

   private static native double nPlotHistogram2D(
      String var0, double[] var1, double[] var2, int var3, int var4, double var5, double var7, double var9, double var11, long var13
   );

   private static native double nPlotHistogram2D(String var0, double[] var1, double[] var2, int var3, int var4, long var5);

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count) {
      return nPlotHistogram2DV(labelId, xs, ys, count);
   }

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count, int xBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins);
   }

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count, int xBins, int yBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins);
   }

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2DV(
      String labelId, short[] xs, short[] ys, int count, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2DV(
      String labelId,
      short[] xs,
      short[] ys,
      int count,
      int xBins,
      int yBins,
      double rangeMinX,
      double rangeMinY,
      double rangeMaxX,
      double rangeMaxY,
      ImPlotSpec spec
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2DV(String labelId, short[] xs, short[] ys, int count, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2DV(String var0, short[] var1, short[] var2, int var3);

   private static native double nPlotHistogram2DV(String var0, short[] var1, short[] var2, int var3, int var4);

   private static native double nPlotHistogram2DV(String var0, short[] var1, short[] var2, int var3, int var4, int var5);

   private static native double nPlotHistogram2DV(
      String var0, short[] var1, short[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12
   );

   private static native double nPlotHistogram2DV(
      String var0, short[] var1, short[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, long var14
   );

   private static native double nPlotHistogram2DV(String var0, short[] var1, short[] var2, int var3, int var4, int var5, long var6);

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count) {
      return nPlotHistogram2DV(labelId, xs, ys, count);
   }

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count, int xBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins);
   }

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count, int xBins, int yBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins);
   }

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2DV(
      String labelId, int[] xs, int[] ys, int count, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2DV(
      String labelId,
      int[] xs,
      int[] ys,
      int count,
      int xBins,
      int yBins,
      double rangeMinX,
      double rangeMinY,
      double rangeMaxX,
      double rangeMaxY,
      ImPlotSpec spec
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2DV(String labelId, int[] xs, int[] ys, int count, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2DV(String var0, int[] var1, int[] var2, int var3);

   private static native double nPlotHistogram2DV(String var0, int[] var1, int[] var2, int var3, int var4);

   private static native double nPlotHistogram2DV(String var0, int[] var1, int[] var2, int var3, int var4, int var5);

   private static native double nPlotHistogram2DV(
      String var0, int[] var1, int[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12
   );

   private static native double nPlotHistogram2DV(
      String var0, int[] var1, int[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, long var14
   );

   private static native double nPlotHistogram2DV(String var0, int[] var1, int[] var2, int var3, int var4, int var5, long var6);

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count) {
      return nPlotHistogram2DV(labelId, xs, ys, count);
   }

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count, int xBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins);
   }

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count, int xBins, int yBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins);
   }

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2DV(
      String labelId, long[] xs, long[] ys, int count, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2DV(
      String labelId,
      long[] xs,
      long[] ys,
      int count,
      int xBins,
      int yBins,
      double rangeMinX,
      double rangeMinY,
      double rangeMaxX,
      double rangeMaxY,
      ImPlotSpec spec
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2DV(String labelId, long[] xs, long[] ys, int count, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2DV(String var0, long[] var1, long[] var2, int var3);

   private static native double nPlotHistogram2DV(String var0, long[] var1, long[] var2, int var3, int var4);

   private static native double nPlotHistogram2DV(String var0, long[] var1, long[] var2, int var3, int var4, int var5);

   private static native double nPlotHistogram2DV(
      String var0, long[] var1, long[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12
   );

   private static native double nPlotHistogram2DV(
      String var0, long[] var1, long[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, long var14
   );

   private static native double nPlotHistogram2DV(String var0, long[] var1, long[] var2, int var3, int var4, int var5, long var6);

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count) {
      return nPlotHistogram2DV(labelId, xs, ys, count);
   }

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count, int xBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins);
   }

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count, int xBins, int yBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins);
   }

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2DV(
      String labelId, float[] xs, float[] ys, int count, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2DV(
      String labelId,
      float[] xs,
      float[] ys,
      int count,
      int xBins,
      int yBins,
      double rangeMinX,
      double rangeMinY,
      double rangeMaxX,
      double rangeMaxY,
      ImPlotSpec spec
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2DV(String labelId, float[] xs, float[] ys, int count, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2DV(String var0, float[] var1, float[] var2, int var3);

   private static native double nPlotHistogram2DV(String var0, float[] var1, float[] var2, int var3, int var4);

   private static native double nPlotHistogram2DV(String var0, float[] var1, float[] var2, int var3, int var4, int var5);

   private static native double nPlotHistogram2DV(
      String var0, float[] var1, float[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12
   );

   private static native double nPlotHistogram2DV(
      String var0, float[] var1, float[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, long var14
   );

   private static native double nPlotHistogram2DV(String var0, float[] var1, float[] var2, int var3, int var4, int var5, long var6);

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count) {
      return nPlotHistogram2DV(labelId, xs, ys, count);
   }

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count, int xBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins);
   }

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count, int xBins, int yBins) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins);
   }

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count, int xBins, int yBins, ImPlotRect range) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max);
   }

   public static double plotHistogram2DV(
      String labelId, double[] xs, double[] ys, int count, int xBins, int yBins, double rangeMinX, double rangeMinY, double rangeMaxX, double rangeMaxY
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY);
   }

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count, int xBins, int yBins, ImPlotRect range, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, range.x.min, range.y.min, range.x.max, range.y.max, spec.ptr);
   }

   public static double plotHistogram2DV(
      String labelId,
      double[] xs,
      double[] ys,
      int count,
      int xBins,
      int yBins,
      double rangeMinX,
      double rangeMinY,
      double rangeMaxX,
      double rangeMaxY,
      ImPlotSpec spec
   ) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, rangeMinX, rangeMinY, rangeMaxX, rangeMaxY, spec.ptr);
   }

   public static double plotHistogram2DV(String labelId, double[] xs, double[] ys, int count, int xBins, int yBins, ImPlotSpec spec) {
      return nPlotHistogram2DV(labelId, xs, ys, count, xBins, yBins, spec.ptr);
   }

   private static native double nPlotHistogram2DV(String var0, double[] var1, double[] var2, int var3);

   private static native double nPlotHistogram2DV(String var0, double[] var1, double[] var2, int var3, int var4);

   private static native double nPlotHistogram2DV(String var0, double[] var1, double[] var2, int var3, int var4, int var5);

   private static native double nPlotHistogram2DV(
      String var0, double[] var1, double[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12
   );

   private static native double nPlotHistogram2DV(
      String var0, double[] var1, double[] var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, long var14
   );

   private static native double nPlotHistogram2DV(String var0, double[] var1, double[] var2, int var3, int var4, int var5, long var6);

   public static void plotDigital(String labelId, short[] xs, short[] ys) {
      nPlotDigital(labelId, xs, ys);
   }

   public static void plotDigital(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotDigital(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotDigital(String var0, short[] var1, short[] var2);

   private static native void nPlotDigital(String var0, short[] var1, short[] var2, long var3);

   public static void plotDigital(String labelId, int[] xs, int[] ys) {
      nPlotDigital(labelId, xs, ys);
   }

   public static void plotDigital(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotDigital(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotDigital(String var0, int[] var1, int[] var2);

   private static native void nPlotDigital(String var0, int[] var1, int[] var2, long var3);

   public static void plotDigital(String labelId, long[] xs, long[] ys) {
      nPlotDigital(labelId, xs, ys);
   }

   public static void plotDigital(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotDigital(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotDigital(String var0, long[] var1, long[] var2);

   private static native void nPlotDigital(String var0, long[] var1, long[] var2, long var3);

   public static void plotDigital(String labelId, float[] xs, float[] ys) {
      nPlotDigital(labelId, xs, ys);
   }

   public static void plotDigital(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotDigital(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotDigital(String var0, float[] var1, float[] var2);

   private static native void nPlotDigital(String var0, float[] var1, float[] var2, long var3);

   public static void plotDigital(String labelId, double[] xs, double[] ys) {
      nPlotDigital(labelId, xs, ys);
   }

   public static void plotDigital(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotDigital(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotDigital(String var0, double[] var1, double[] var2);

   private static native void nPlotDigital(String var0, double[] var1, double[] var2, long var3);

   public static void plotDigitalV(String labelId, short[] xs, short[] ys, int count) {
      nPlotDigitalV(labelId, xs, ys, count);
   }

   public static void plotDigitalV(String labelId, short[] xs, short[] ys, int count, ImPlotSpec spec) {
      nPlotDigitalV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotDigitalV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotDigitalV(String var0, short[] var1, short[] var2, int var3, long var4);

   public static void plotDigitalV(String labelId, int[] xs, int[] ys, int count) {
      nPlotDigitalV(labelId, xs, ys, count);
   }

   public static void plotDigitalV(String labelId, int[] xs, int[] ys, int count, ImPlotSpec spec) {
      nPlotDigitalV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotDigitalV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotDigitalV(String var0, int[] var1, int[] var2, int var3, long var4);

   public static void plotDigitalV(String labelId, long[] xs, long[] ys, int count) {
      nPlotDigitalV(labelId, xs, ys, count);
   }

   public static void plotDigitalV(String labelId, long[] xs, long[] ys, int count, ImPlotSpec spec) {
      nPlotDigitalV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotDigitalV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotDigitalV(String var0, long[] var1, long[] var2, int var3, long var4);

   public static void plotDigitalV(String labelId, float[] xs, float[] ys, int count) {
      nPlotDigitalV(labelId, xs, ys, count);
   }

   public static void plotDigitalV(String labelId, float[] xs, float[] ys, int count, ImPlotSpec spec) {
      nPlotDigitalV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotDigitalV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotDigitalV(String var0, float[] var1, float[] var2, int var3, long var4);

   public static void plotDigitalV(String labelId, double[] xs, double[] ys, int count) {
      nPlotDigitalV(labelId, xs, ys, count);
   }

   public static void plotDigitalV(String labelId, double[] xs, double[] ys, int count, ImPlotSpec spec) {
      nPlotDigitalV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotDigitalV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotDigitalV(String var0, double[] var1, double[] var2, int var3, long var4);

   public static void plotImage(String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y);
   }

   public static void plotImage(String labelId, long userTextureId, double boundsMinX, double boundsMinY, double boundsMaxX, double boundsMaxY) {
      nPlotImage(labelId, userTextureId, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY);
   }

   public static void plotImage(String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImVec2 uv0) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0.x, uv0.y);
   }

   public static void plotImage(String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, float uv0X, float uv0Y) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0X, uv0Y);
   }

   public static void plotImage(String labelId, long userTextureId, double boundsMinX, double boundsMinY, double boundsMaxX, double boundsMaxY, ImVec2 uv0) {
      nPlotImage(labelId, userTextureId, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, uv0.x, uv0.y);
   }

   public static void plotImage(String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImVec2 uv0, ImVec2 uv1) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0.x, uv0.y, uv1.x, uv1.y);
   }

   public static void plotImage(
      String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, float uv0X, float uv0Y, float uv1X, float uv1Y
   ) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0X, uv0Y, uv1X, uv1Y);
   }

   public static void plotImage(
      String labelId, long userTextureId, double boundsMinX, double boundsMinY, double boundsMaxX, double boundsMaxY, ImVec2 uv0, ImVec2 uv1
   ) {
      nPlotImage(labelId, userTextureId, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, uv0.x, uv0.y, uv1.x, uv1.y);
   }

   public static void plotImage(String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImVec2 uv0, ImVec2 uv1, ImVec4 tintCol) {
      nPlotImage(
         labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0.x, uv0.y, uv1.x, uv1.y, tintCol.x, tintCol.y, tintCol.z, tintCol.w
      );
   }

   public static void plotImage(
      String labelId,
      long userTextureId,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      float uv0X,
      float uv0Y,
      float uv1X,
      float uv1Y,
      float tintColX,
      float tintColY,
      float tintColZ,
      float tintColW
   ) {
      nPlotImage(labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0X, uv0Y, uv1X, uv1Y, tintColX, tintColY, tintColZ, tintColW);
   }

   public static void plotImage(
      String labelId, long userTextureId, double boundsMinX, double boundsMinY, double boundsMaxX, double boundsMaxY, ImVec2 uv0, ImVec2 uv1, ImVec4 tintCol
   ) {
      nPlotImage(labelId, userTextureId, boundsMinX, boundsMinY, boundsMaxX, boundsMaxY, uv0.x, uv0.y, uv1.x, uv1.y, tintCol.x, tintCol.y, tintCol.z, tintCol.w);
   }

   public static void plotImage(
      String labelId, long userTextureId, ImPlotPoint boundsMin, ImPlotPoint boundsMax, ImVec2 uv0, ImVec2 uv1, ImVec4 tintCol, ImPlotSpec spec
   ) {
      nPlotImage(
         labelId,
         userTextureId,
         boundsMin.x,
         boundsMin.y,
         boundsMax.x,
         boundsMax.y,
         uv0.x,
         uv0.y,
         uv1.x,
         uv1.y,
         tintCol.x,
         tintCol.y,
         tintCol.z,
         tintCol.w,
         spec.ptr
      );
   }

   public static void plotImage(
      String labelId,
      long userTextureId,
      ImPlotPoint boundsMin,
      ImPlotPoint boundsMax,
      float uv0X,
      float uv0Y,
      float uv1X,
      float uv1Y,
      float tintColX,
      float tintColY,
      float tintColZ,
      float tintColW,
      ImPlotSpec spec
   ) {
      nPlotImage(
         labelId, userTextureId, boundsMin.x, boundsMin.y, boundsMax.x, boundsMax.y, uv0X, uv0Y, uv1X, uv1Y, tintColX, tintColY, tintColZ, tintColW, spec.ptr
      );
   }

   public static void plotImage(
      String labelId,
      long userTextureId,
      double boundsMinX,
      double boundsMinY,
      double boundsMaxX,
      double boundsMaxY,
      ImVec2 uv0,
      ImVec2 uv1,
      ImVec4 tintCol,
      ImPlotSpec spec
   ) {
      nPlotImage(
         labelId,
         userTextureId,
         boundsMinX,
         boundsMinY,
         boundsMaxX,
         boundsMaxY,
         uv0.x,
         uv0.y,
         uv1.x,
         uv1.y,
         tintCol.x,
         tintCol.y,
         tintCol.z,
         tintCol.w,
         spec.ptr
      );
   }

   private static native void nPlotImage(String var0, long var1, double var3, double var5, double var7, double var9);

   private static native void nPlotImage(String var0, long var1, double var3, double var5, double var7, double var9, float var11, float var12);

   private static native void nPlotImage(
      String var0, long var1, double var3, double var5, double var7, double var9, float var11, float var12, float var13, float var14
   );

   private static native void nPlotImage(
      String var0,
      long var1,
      double var3,
      double var5,
      double var7,
      double var9,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18
   );

   private static native void nPlotImage(
      String var0,
      long var1,
      double var3,
      double var5,
      double var7,
      double var9,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      long var19
   );

   public static void plotText(String text, double x, double y) {
      nPlotText(text, x, y);
   }

   public static void plotText(String text, double x, double y, ImVec2 pixOffset) {
      nPlotText(text, x, y, pixOffset.x, pixOffset.y);
   }

   public static void plotText(String text, double x, double y, float pixOffsetX, float pixOffsetY) {
      nPlotText(text, x, y, pixOffsetX, pixOffsetY);
   }

   public static void plotText(String text, double x, double y, ImVec2 pixOffset, ImPlotSpec spec) {
      nPlotText(text, x, y, pixOffset.x, pixOffset.y, spec.ptr);
   }

   public static void plotText(String text, double x, double y, float pixOffsetX, float pixOffsetY, ImPlotSpec spec) {
      nPlotText(text, x, y, pixOffsetX, pixOffsetY, spec.ptr);
   }

   public static void plotText(String text, double x, double y, ImPlotSpec spec) {
      nPlotText(text, x, y, spec.ptr);
   }

   private static native void nPlotText(String var0, double var1, double var3);

   private static native void nPlotText(String var0, double var1, double var3, float var5, float var6);

   private static native void nPlotText(String var0, double var1, double var3, float var5, float var6, long var7);

   private static native void nPlotText(String var0, double var1, double var3, long var5);

   public static void plotDummy(String labelID) {
      nPlotDummy(labelID);
   }

   public static void plotDummy(String labelID, ImPlotSpec spec) {
      nPlotDummy(labelID, spec.ptr);
   }

   private static native void nPlotDummy(String var0);

   private static native void nPlotDummy(String var0, long var1);

   public static void plotBubbles(String labelId, short[] values, short[] szs) {
      nPlotBubbles(labelId, values, szs);
   }

   public static void plotBubbles(String labelId, short[] values, short[] szs, double xscale) {
      nPlotBubbles(labelId, values, szs, xscale);
   }

   public static void plotBubbles(String labelId, short[] values, short[] szs, double xscale, double xstart) {
      nPlotBubbles(labelId, values, szs, xscale, xstart);
   }

   public static void plotBubbles(String labelId, short[] values, short[] szs, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubbles(labelId, values, szs, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2);

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2, double var3);

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2, double var3, double var5);

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2, double var3, double var5, long var7);

   public static void plotBubbles(String labelId, int[] values, int[] szs) {
      nPlotBubbles(labelId, values, szs);
   }

   public static void plotBubbles(String labelId, int[] values, int[] szs, double xscale) {
      nPlotBubbles(labelId, values, szs, xscale);
   }

   public static void plotBubbles(String labelId, int[] values, int[] szs, double xscale, double xstart) {
      nPlotBubbles(labelId, values, szs, xscale, xstart);
   }

   public static void plotBubbles(String labelId, int[] values, int[] szs, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubbles(labelId, values, szs, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2);

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2, double var3);

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2, double var3, double var5);

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2, double var3, double var5, long var7);

   public static void plotBubbles(String labelId, long[] values, long[] szs) {
      nPlotBubbles(labelId, values, szs);
   }

   public static void plotBubbles(String labelId, long[] values, long[] szs, double xscale) {
      nPlotBubbles(labelId, values, szs, xscale);
   }

   public static void plotBubbles(String labelId, long[] values, long[] szs, double xscale, double xstart) {
      nPlotBubbles(labelId, values, szs, xscale, xstart);
   }

   public static void plotBubbles(String labelId, long[] values, long[] szs, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubbles(labelId, values, szs, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2);

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2, double var3);

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2, double var3, double var5);

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2, double var3, double var5, long var7);

   public static void plotBubbles(String labelId, float[] values, float[] szs) {
      nPlotBubbles(labelId, values, szs);
   }

   public static void plotBubbles(String labelId, float[] values, float[] szs, double xscale) {
      nPlotBubbles(labelId, values, szs, xscale);
   }

   public static void plotBubbles(String labelId, float[] values, float[] szs, double xscale, double xstart) {
      nPlotBubbles(labelId, values, szs, xscale, xstart);
   }

   public static void plotBubbles(String labelId, float[] values, float[] szs, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubbles(labelId, values, szs, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2);

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2, double var3);

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2, double var3, double var5);

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2, double var3, double var5, long var7);

   public static void plotBubbles(String labelId, double[] values, double[] szs) {
      nPlotBubbles(labelId, values, szs);
   }

   public static void plotBubbles(String labelId, double[] values, double[] szs, double xscale) {
      nPlotBubbles(labelId, values, szs, xscale);
   }

   public static void plotBubbles(String labelId, double[] values, double[] szs, double xscale, double xstart) {
      nPlotBubbles(labelId, values, szs, xscale, xstart);
   }

   public static void plotBubbles(String labelId, double[] values, double[] szs, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubbles(labelId, values, szs, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2);

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2, double var3);

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2, double var3, double var5);

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2, double var3, double var5, long var7);

   public static void plotBubblesV(String labelId, short[] values, short[] szs, int count) {
      nPlotBubblesV(labelId, values, szs, count);
   }

   public static void plotBubblesV(String labelId, short[] values, short[] szs, int count, double xscale) {
      nPlotBubblesV(labelId, values, szs, count, xscale);
   }

   public static void plotBubblesV(String labelId, short[] values, short[] szs, int count, double xscale, double xstart) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart);
   }

   public static void plotBubblesV(String labelId, short[] values, short[] szs, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, int var3, double var4);

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, int var3, double var4, double var6);

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, int var3, double var4, double var6, long var8);

   public static void plotBubblesV(String labelId, int[] values, int[] szs, int count) {
      nPlotBubblesV(labelId, values, szs, count);
   }

   public static void plotBubblesV(String labelId, int[] values, int[] szs, int count, double xscale) {
      nPlotBubblesV(labelId, values, szs, count, xscale);
   }

   public static void plotBubblesV(String labelId, int[] values, int[] szs, int count, double xscale, double xstart) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart);
   }

   public static void plotBubblesV(String labelId, int[] values, int[] szs, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int var3, double var4);

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int var3, double var4, double var6);

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int var3, double var4, double var6, long var8);

   public static void plotBubblesV(String labelId, long[] values, long[] szs, int count) {
      nPlotBubblesV(labelId, values, szs, count);
   }

   public static void plotBubblesV(String labelId, long[] values, long[] szs, int count, double xscale) {
      nPlotBubblesV(labelId, values, szs, count, xscale);
   }

   public static void plotBubblesV(String labelId, long[] values, long[] szs, int count, double xscale, double xstart) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart);
   }

   public static void plotBubblesV(String labelId, long[] values, long[] szs, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, int var3, double var4);

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, int var3, double var4, double var6);

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, int var3, double var4, double var6, long var8);

   public static void plotBubblesV(String labelId, float[] values, float[] szs, int count) {
      nPlotBubblesV(labelId, values, szs, count);
   }

   public static void plotBubblesV(String labelId, float[] values, float[] szs, int count, double xscale) {
      nPlotBubblesV(labelId, values, szs, count, xscale);
   }

   public static void plotBubblesV(String labelId, float[] values, float[] szs, int count, double xscale, double xstart) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart);
   }

   public static void plotBubblesV(String labelId, float[] values, float[] szs, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, int var3, double var4);

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, int var3, double var4, double var6);

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, int var3, double var4, double var6, long var8);

   public static void plotBubblesV(String labelId, double[] values, double[] szs, int count) {
      nPlotBubblesV(labelId, values, szs, count);
   }

   public static void plotBubblesV(String labelId, double[] values, double[] szs, int count, double xscale) {
      nPlotBubblesV(labelId, values, szs, count, xscale);
   }

   public static void plotBubblesV(String labelId, double[] values, double[] szs, int count, double xscale, double xstart) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart);
   }

   public static void plotBubblesV(String labelId, double[] values, double[] szs, int count, double xscale, double xstart, ImPlotSpec spec) {
      nPlotBubblesV(labelId, values, szs, count, xscale, xstart, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, int var3, double var4);

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, int var3, double var4, double var6);

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, int var3, double var4, double var6, long var8);

   public static void plotBubbles(String labelId, short[] xs, short[] ys, short[] szs) {
      nPlotBubbles(labelId, xs, ys, szs);
   }

   public static void plotBubbles(String labelId, short[] xs, short[] ys, short[] szs, ImPlotSpec spec) {
      nPlotBubbles(labelId, xs, ys, szs, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2, short[] var3);

   private static native void nPlotBubbles(String var0, short[] var1, short[] var2, short[] var3, long var4);

   public static void plotBubbles(String labelId, int[] xs, int[] ys, int[] szs) {
      nPlotBubbles(labelId, xs, ys, szs);
   }

   public static void plotBubbles(String labelId, int[] xs, int[] ys, int[] szs, ImPlotSpec spec) {
      nPlotBubbles(labelId, xs, ys, szs, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2, int[] var3);

   private static native void nPlotBubbles(String var0, int[] var1, int[] var2, int[] var3, long var4);

   public static void plotBubbles(String labelId, long[] xs, long[] ys, long[] szs) {
      nPlotBubbles(labelId, xs, ys, szs);
   }

   public static void plotBubbles(String labelId, long[] xs, long[] ys, long[] szs, ImPlotSpec spec) {
      nPlotBubbles(labelId, xs, ys, szs, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2, long[] var3);

   private static native void nPlotBubbles(String var0, long[] var1, long[] var2, long[] var3, long var4);

   public static void plotBubbles(String labelId, float[] xs, float[] ys, float[] szs) {
      nPlotBubbles(labelId, xs, ys, szs);
   }

   public static void plotBubbles(String labelId, float[] xs, float[] ys, float[] szs, ImPlotSpec spec) {
      nPlotBubbles(labelId, xs, ys, szs, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2, float[] var3);

   private static native void nPlotBubbles(String var0, float[] var1, float[] var2, float[] var3, long var4);

   public static void plotBubbles(String labelId, double[] xs, double[] ys, double[] szs) {
      nPlotBubbles(labelId, xs, ys, szs);
   }

   public static void plotBubbles(String labelId, double[] xs, double[] ys, double[] szs, ImPlotSpec spec) {
      nPlotBubbles(labelId, xs, ys, szs, spec.ptr);
   }

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2, double[] var3);

   private static native void nPlotBubbles(String var0, double[] var1, double[] var2, double[] var3, long var4);

   public static void plotBubblesV(String labelId, short[] xs, short[] ys, short[] szs, int count) {
      nPlotBubblesV(labelId, xs, ys, szs, count);
   }

   public static void plotBubblesV(String labelId, short[] xs, short[] ys, short[] szs, int count, ImPlotSpec spec) {
      nPlotBubblesV(labelId, xs, ys, szs, count, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, short[] var3, int var4);

   private static native void nPlotBubblesV(String var0, short[] var1, short[] var2, short[] var3, int var4, long var5);

   public static void plotBubblesV(String labelId, int[] xs, int[] ys, int[] szs, int count) {
      nPlotBubblesV(labelId, xs, ys, szs, count);
   }

   public static void plotBubblesV(String labelId, int[] xs, int[] ys, int[] szs, int count, ImPlotSpec spec) {
      nPlotBubblesV(labelId, xs, ys, szs, count, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int[] var3, int var4);

   private static native void nPlotBubblesV(String var0, int[] var1, int[] var2, int[] var3, int var4, long var5);

   public static void plotBubblesV(String labelId, long[] xs, long[] ys, long[] szs, int count) {
      nPlotBubblesV(labelId, xs, ys, szs, count);
   }

   public static void plotBubblesV(String labelId, long[] xs, long[] ys, long[] szs, int count, ImPlotSpec spec) {
      nPlotBubblesV(labelId, xs, ys, szs, count, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, long[] var3, int var4);

   private static native void nPlotBubblesV(String var0, long[] var1, long[] var2, long[] var3, int var4, long var5);

   public static void plotBubblesV(String labelId, float[] xs, float[] ys, float[] szs, int count) {
      nPlotBubblesV(labelId, xs, ys, szs, count);
   }

   public static void plotBubblesV(String labelId, float[] xs, float[] ys, float[] szs, int count, ImPlotSpec spec) {
      nPlotBubblesV(labelId, xs, ys, szs, count, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, float[] var3, int var4);

   private static native void nPlotBubblesV(String var0, float[] var1, float[] var2, float[] var3, int var4, long var5);

   public static void plotBubblesV(String labelId, double[] xs, double[] ys, double[] szs, int count) {
      nPlotBubblesV(labelId, xs, ys, szs, count);
   }

   public static void plotBubblesV(String labelId, double[] xs, double[] ys, double[] szs, int count, ImPlotSpec spec) {
      nPlotBubblesV(labelId, xs, ys, szs, count, spec.ptr);
   }

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, double[] var3, int var4);

   private static native void nPlotBubblesV(String var0, double[] var1, double[] var2, double[] var3, int var4, long var5);

   public static void plotPolygon(String labelId, short[] xs, short[] ys) {
      nPlotPolygon(labelId, xs, ys);
   }

   public static void plotPolygon(String labelId, short[] xs, short[] ys, ImPlotSpec spec) {
      nPlotPolygon(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotPolygon(String var0, short[] var1, short[] var2);

   private static native void nPlotPolygon(String var0, short[] var1, short[] var2, long var3);

   public static void plotPolygon(String labelId, int[] xs, int[] ys) {
      nPlotPolygon(labelId, xs, ys);
   }

   public static void plotPolygon(String labelId, int[] xs, int[] ys, ImPlotSpec spec) {
      nPlotPolygon(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotPolygon(String var0, int[] var1, int[] var2);

   private static native void nPlotPolygon(String var0, int[] var1, int[] var2, long var3);

   public static void plotPolygon(String labelId, long[] xs, long[] ys) {
      nPlotPolygon(labelId, xs, ys);
   }

   public static void plotPolygon(String labelId, long[] xs, long[] ys, ImPlotSpec spec) {
      nPlotPolygon(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotPolygon(String var0, long[] var1, long[] var2);

   private static native void nPlotPolygon(String var0, long[] var1, long[] var2, long var3);

   public static void plotPolygon(String labelId, float[] xs, float[] ys) {
      nPlotPolygon(labelId, xs, ys);
   }

   public static void plotPolygon(String labelId, float[] xs, float[] ys, ImPlotSpec spec) {
      nPlotPolygon(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotPolygon(String var0, float[] var1, float[] var2);

   private static native void nPlotPolygon(String var0, float[] var1, float[] var2, long var3);

   public static void plotPolygon(String labelId, double[] xs, double[] ys) {
      nPlotPolygon(labelId, xs, ys);
   }

   public static void plotPolygon(String labelId, double[] xs, double[] ys, ImPlotSpec spec) {
      nPlotPolygon(labelId, xs, ys, spec.ptr);
   }

   private static native void nPlotPolygon(String var0, double[] var1, double[] var2);

   private static native void nPlotPolygon(String var0, double[] var1, double[] var2, long var3);

   public static void plotPolygonV(String labelId, short[] xs, short[] ys, int count) {
      nPlotPolygonV(labelId, xs, ys, count);
   }

   public static void plotPolygonV(String labelId, short[] xs, short[] ys, int count, ImPlotSpec spec) {
      nPlotPolygonV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotPolygonV(String var0, short[] var1, short[] var2, int var3);

   private static native void nPlotPolygonV(String var0, short[] var1, short[] var2, int var3, long var4);

   public static void plotPolygonV(String labelId, int[] xs, int[] ys, int count) {
      nPlotPolygonV(labelId, xs, ys, count);
   }

   public static void plotPolygonV(String labelId, int[] xs, int[] ys, int count, ImPlotSpec spec) {
      nPlotPolygonV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotPolygonV(String var0, int[] var1, int[] var2, int var3);

   private static native void nPlotPolygonV(String var0, int[] var1, int[] var2, int var3, long var4);

   public static void plotPolygonV(String labelId, long[] xs, long[] ys, int count) {
      nPlotPolygonV(labelId, xs, ys, count);
   }

   public static void plotPolygonV(String labelId, long[] xs, long[] ys, int count, ImPlotSpec spec) {
      nPlotPolygonV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotPolygonV(String var0, long[] var1, long[] var2, int var3);

   private static native void nPlotPolygonV(String var0, long[] var1, long[] var2, int var3, long var4);

   public static void plotPolygonV(String labelId, float[] xs, float[] ys, int count) {
      nPlotPolygonV(labelId, xs, ys, count);
   }

   public static void plotPolygonV(String labelId, float[] xs, float[] ys, int count, ImPlotSpec spec) {
      nPlotPolygonV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotPolygonV(String var0, float[] var1, float[] var2, int var3);

   private static native void nPlotPolygonV(String var0, float[] var1, float[] var2, int var3, long var4);

   public static void plotPolygonV(String labelId, double[] xs, double[] ys, int count) {
      nPlotPolygonV(labelId, xs, ys, count);
   }

   public static void plotPolygonV(String labelId, double[] xs, double[] ys, int count, ImPlotSpec spec) {
      nPlotPolygonV(labelId, xs, ys, count, spec.ptr);
   }

   private static native void nPlotPolygonV(String var0, double[] var1, double[] var2, int var3);

   private static native void nPlotPolygonV(String var0, double[] var1, double[] var2, int var3, long var4);

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, ImVec4 col) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, col.x, col.y, col.z, col.w);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, float colX, float colY, float colZ, float colW) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, colX, colY, colZ, colW);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, ImVec4 col, float size) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, size);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, float colX, float colY, float colZ, float colW, float size) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, colX, colY, colZ, colW, size);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, ImVec4 col, float size, int flags) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, size, flags);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, float colX, float colY, float colZ, float colW, float size, int flags) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, colX, colY, colZ, colW, size, flags);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, ImVec4 col, int flags) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, flags);
   }

   public static boolean dragPoint(int id, ImDouble x, ImDouble y, float colX, float colY, float colZ, float colW, int flags) {
      return nDragPoint(id, x != null ? x.getData() : null, y != null ? y.getData() : null, colX, colY, colZ, colW, flags);
   }

   private static native boolean nDragPoint(int var0, double[] var1, double[] var2, float var3, float var4, float var5, float var6);

   private static native boolean nDragPoint(int var0, double[] var1, double[] var2, float var3, float var4, float var5, float var6, float var7);

   private static native boolean nDragPoint(int var0, double[] var1, double[] var2, float var3, float var4, float var5, float var6, float var7, int var8);

   private static native boolean nDragPoint(int var0, double[] var1, double[] var2, float var3, float var4, float var5, float var6, int var7);

   public static boolean dragLineX(int id, ImDouble x, ImVec4 col) {
      return nDragLineX(id, x != null ? x.getData() : null, col.x, col.y, col.z, col.w);
   }

   public static boolean dragLineX(int id, ImDouble x, float colX, float colY, float colZ, float colW) {
      return nDragLineX(id, x != null ? x.getData() : null, colX, colY, colZ, colW);
   }

   public static boolean dragLineX(int id, ImDouble x, ImVec4 col, float thickness) {
      return nDragLineX(id, x != null ? x.getData() : null, col.x, col.y, col.z, col.w, thickness);
   }

   public static boolean dragLineX(int id, ImDouble x, float colX, float colY, float colZ, float colW, float thickness) {
      return nDragLineX(id, x != null ? x.getData() : null, colX, colY, colZ, colW, thickness);
   }

   public static boolean dragLineX(int id, ImDouble x, ImVec4 col, float thickness, int flags) {
      return nDragLineX(id, x != null ? x.getData() : null, col.x, col.y, col.z, col.w, thickness, flags);
   }

   public static boolean dragLineX(int id, ImDouble x, float colX, float colY, float colZ, float colW, float thickness, int flags) {
      return nDragLineX(id, x != null ? x.getData() : null, colX, colY, colZ, colW, thickness, flags);
   }

   public static boolean dragLineX(int id, ImDouble x, ImVec4 col, int flags) {
      return nDragLineX(id, x != null ? x.getData() : null, col.x, col.y, col.z, col.w, flags);
   }

   public static boolean dragLineX(int id, ImDouble x, float colX, float colY, float colZ, float colW, int flags) {
      return nDragLineX(id, x != null ? x.getData() : null, colX, colY, colZ, colW, flags);
   }

   private static native boolean nDragLineX(int var0, double[] var1, float var2, float var3, float var4, float var5);

   private static native boolean nDragLineX(int var0, double[] var1, float var2, float var3, float var4, float var5, float var6);

   private static native boolean nDragLineX(int var0, double[] var1, float var2, float var3, float var4, float var5, float var6, int var7);

   private static native boolean nDragLineX(int var0, double[] var1, float var2, float var3, float var4, float var5, int var6);

   public static boolean dragLineY(int id, ImDouble y, ImVec4 col) {
      return nDragLineY(id, y != null ? y.getData() : null, col.x, col.y, col.z, col.w);
   }

   public static boolean dragLineY(int id, ImDouble y, float colX, float colY, float colZ, float colW) {
      return nDragLineY(id, y != null ? y.getData() : null, colX, colY, colZ, colW);
   }

   public static boolean dragLineY(int id, ImDouble y, ImVec4 col, float thickness) {
      return nDragLineY(id, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, thickness);
   }

   public static boolean dragLineY(int id, ImDouble y, float colX, float colY, float colZ, float colW, float thickness) {
      return nDragLineY(id, y != null ? y.getData() : null, colX, colY, colZ, colW, thickness);
   }

   public static boolean dragLineY(int id, ImDouble y, ImVec4 col, float thickness, int flags) {
      return nDragLineY(id, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, thickness, flags);
   }

   public static boolean dragLineY(int id, ImDouble y, float colX, float colY, float colZ, float colW, float thickness, int flags) {
      return nDragLineY(id, y != null ? y.getData() : null, colX, colY, colZ, colW, thickness, flags);
   }

   public static boolean dragLineY(int id, ImDouble y, ImVec4 col, int flags) {
      return nDragLineY(id, y != null ? y.getData() : null, col.x, col.y, col.z, col.w, flags);
   }

   public static boolean dragLineY(int id, ImDouble y, float colX, float colY, float colZ, float colW, int flags) {
      return nDragLineY(id, y != null ? y.getData() : null, colX, colY, colZ, colW, flags);
   }

   private static native boolean nDragLineY(int var0, double[] var1, float var2, float var3, float var4, float var5);

   private static native boolean nDragLineY(int var0, double[] var1, float var2, float var3, float var4, float var5, float var6);

   private static native boolean nDragLineY(int var0, double[] var1, float var2, float var3, float var4, float var5, float var6, int var7);

   private static native boolean nDragLineY(int var0, double[] var1, float var2, float var3, float var4, float var5, int var6);

   public static boolean dragRect(int id, ImDouble xMin, ImDouble yMin, ImDouble xMax, ImDouble yMax, ImVec4 col) {
      return nDragRect(
         id,
         xMin != null ? xMin.getData() : null,
         yMin != null ? yMin.getData() : null,
         xMax != null ? xMax.getData() : null,
         yMax != null ? yMax.getData() : null,
         col.x,
         col.y,
         col.z,
         col.w
      );
   }

   public static boolean dragRect(int id, ImDouble xMin, ImDouble yMin, ImDouble xMax, ImDouble yMax, float colX, float colY, float colZ, float colW) {
      return nDragRect(
         id,
         xMin != null ? xMin.getData() : null,
         yMin != null ? yMin.getData() : null,
         xMax != null ? xMax.getData() : null,
         yMax != null ? yMax.getData() : null,
         colX,
         colY,
         colZ,
         colW
      );
   }

   public static boolean dragRect(int id, ImDouble xMin, ImDouble yMin, ImDouble xMax, ImDouble yMax, ImVec4 col, int flags) {
      return nDragRect(
         id,
         xMin != null ? xMin.getData() : null,
         yMin != null ? yMin.getData() : null,
         xMax != null ? xMax.getData() : null,
         yMax != null ? yMax.getData() : null,
         col.x,
         col.y,
         col.z,
         col.w,
         flags
      );
   }

   public static boolean dragRect(int id, ImDouble xMin, ImDouble yMin, ImDouble xMax, ImDouble yMax, float colX, float colY, float colZ, float colW, int flags) {
      return nDragRect(
         id,
         xMin != null ? xMin.getData() : null,
         yMin != null ? yMin.getData() : null,
         xMax != null ? xMax.getData() : null,
         yMax != null ? yMax.getData() : null,
         colX,
         colY,
         colZ,
         colW,
         flags
      );
   }

   private static native boolean nDragRect(int var0, double[] var1, double[] var2, double[] var3, double[] var4, float var5, float var6, float var7, float var8);

   private static native boolean nDragRect(
      int var0, double[] var1, double[] var2, double[] var3, double[] var4, float var5, float var6, float var7, float var8, int var9
   );

   public static void annotation(double x, double y, ImVec4 col, ImVec2 pixOffset, boolean clamp) {
      nAnnotation(x, y, col.x, col.y, col.z, col.w, pixOffset.x, pixOffset.y, clamp);
   }

   public static void annotation(double x, double y, float colX, float colY, float colZ, float colW, float pixOffsetX, float pixOffsetY, boolean clamp) {
      nAnnotation(x, y, colX, colY, colZ, colW, pixOffsetX, pixOffsetY, clamp);
   }

   public static void annotation(double x, double y, ImVec4 col, ImVec2 pixOffset, boolean clamp, boolean round) {
      nAnnotation(x, y, col.x, col.y, col.z, col.w, pixOffset.x, pixOffset.y, clamp, round);
   }

   public static void annotation(
      double x, double y, float colX, float colY, float colZ, float colW, float pixOffsetX, float pixOffsetY, boolean clamp, boolean round
   ) {
      nAnnotation(x, y, colX, colY, colZ, colW, pixOffsetX, pixOffsetY, clamp, round);
   }

   private static native void nAnnotation(double var0, double var2, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10);

   private static native void nAnnotation(
      double var0, double var2, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10, boolean var11
   );

   public static void annotation(double x, double y, ImVec4 col, ImVec2 pixOffset, boolean clamp, String fmt) {
      nAnnotation(x, y, col.x, col.y, col.z, col.w, pixOffset.x, pixOffset.y, clamp, fmt);
   }

   public static void annotation(
      double x, double y, float colX, float colY, float colZ, float colW, float pixOffsetX, float pixOffsetY, boolean clamp, String fmt
   ) {
      nAnnotation(x, y, colX, colY, colZ, colW, pixOffsetX, pixOffsetY, clamp, fmt);
   }

   private static native void nAnnotation(
      double var0, double var2, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10, String var11
   );

   public static void tagX(double x, ImVec4 col) {
      nTagX(x, col.x, col.y, col.z, col.w);
   }

   public static void tagX(double x, float colX, float colY, float colZ, float colW) {
      nTagX(x, colX, colY, colZ, colW);
   }

   public static void tagX(double x, ImVec4 col, boolean round) {
      nTagX(x, col.x, col.y, col.z, col.w, round);
   }

   public static void tagX(double x, float colX, float colY, float colZ, float colW, boolean round) {
      nTagX(x, colX, colY, colZ, colW, round);
   }

   private static native void nTagX(double var0, float var2, float var3, float var4, float var5);

   private static native void nTagX(double var0, float var2, float var3, float var4, float var5, boolean var6);

   public static void tagX(double x, ImVec4 col, String fmt) {
      nTagX(x, col.x, col.y, col.z, col.w, fmt);
   }

   public static void tagX(double x, float colX, float colY, float colZ, float colW, String fmt) {
      nTagX(x, colX, colY, colZ, colW, fmt);
   }

   private static native void nTagX(double var0, float var2, float var3, float var4, float var5, String var6);

   public static void tagY(double y, ImVec4 col) {
      nTagY(y, col.x, col.y, col.z, col.w);
   }

   public static void tagY(double y, float colX, float colY, float colZ, float colW) {
      nTagY(y, colX, colY, colZ, colW);
   }

   public static void tagY(double y, ImVec4 col, boolean round) {
      nTagY(y, col.x, col.y, col.z, col.w, round);
   }

   public static void tagY(double y, float colX, float colY, float colZ, float colW, boolean round) {
      nTagY(y, colX, colY, colZ, colW, round);
   }

   private static native void nTagY(double var0, float var2, float var3, float var4, float var5);

   private static native void nTagY(double var0, float var2, float var3, float var4, float var5, boolean var6);

   public static void tagY(double y, ImVec4 col, String fmt) {
      nTagY(y, col.x, col.y, col.z, col.w, fmt);
   }

   public static void tagY(double y, float colX, float colY, float colZ, float colW, String fmt) {
      nTagY(y, colX, colY, colZ, colW, fmt);
   }

   private static native void nTagY(double var0, float var2, float var3, float var4, float var5, String var6);

   public static void setAxis(int axis) {
      nSetAxis(axis);
   }

   private static native void nSetAxis(int var0);

   public static void setAxes(int xAxis, int yAxis) {
      nSetAxes(xAxis, yAxis);
   }

   private static native void nSetAxes(int var0, int var1);

   public static ImPlotPoint pixelsToPlot(ImVec2 pix) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pix.x, pix.y);
      return dst;
   }

   public static ImPlotPoint pixelsToPlot(float pixX, float pixY) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pixX, pixY);
      return dst;
   }

   public static void pixelsToPlot(ImPlotPoint dst, ImVec2 pix) {
      nPixelsToPlot(dst, pix.x, pix.y);
   }

   public static void pixelsToPlot(ImPlotPoint dst, float pixX, float pixY) {
      nPixelsToPlot(dst, pixX, pixY);
   }

   public static ImPlotPoint pixelsToPlot(ImVec2 pix, int xAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pix.x, pix.y, xAxis);
      return dst;
   }

   public static ImPlotPoint pixelsToPlot(float pixX, float pixY, int xAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pixX, pixY, xAxis);
      return dst;
   }

   public static void pixelsToPlot(ImPlotPoint dst, ImVec2 pix, int xAxis) {
      nPixelsToPlot(dst, pix.x, pix.y, xAxis);
   }

   public static void pixelsToPlot(ImPlotPoint dst, float pixX, float pixY, int xAxis) {
      nPixelsToPlot(dst, pixX, pixY, xAxis);
   }

   public static ImPlotPoint pixelsToPlot(ImVec2 pix, int xAxis, int yAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pix.x, pix.y, xAxis, yAxis);
      return dst;
   }

   public static ImPlotPoint pixelsToPlot(float pixX, float pixY, int xAxis, int yAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nPixelsToPlot(dst, pixX, pixY, xAxis, yAxis);
      return dst;
   }

   public static void pixelsToPlot(ImPlotPoint dst, ImVec2 pix, int xAxis, int yAxis) {
      nPixelsToPlot(dst, pix.x, pix.y, xAxis, yAxis);
   }

   public static void pixelsToPlot(ImPlotPoint dst, float pixX, float pixY, int xAxis, int yAxis) {
      nPixelsToPlot(dst, pixX, pixY, xAxis, yAxis);
   }

   private static native void nPixelsToPlot(ImPlotPoint var0, float var1, float var2);

   private static native void nPixelsToPlot(ImPlotPoint var0, float var1, float var2, int var3);

   private static native void nPixelsToPlot(ImPlotPoint var0, float var1, float var2, int var3, int var4);

   public static ImVec2 plotToPixels(ImPlotPoint plt) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, plt.x, plt.y);
      return dst;
   }

   public static ImVec2 plotToPixels(double pltX, double pltY) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, pltX, pltY);
      return dst;
   }

   public static float plotToPixelsX(ImPlotPoint plt) {
      return nPlotToPixelsX(plt.x, plt.y);
   }

   public static float plotToPixelsY(ImPlotPoint plt) {
      return nPlotToPixelsY(plt.x, plt.y);
   }

   public static void plotToPixels(ImVec2 dst, ImPlotPoint plt) {
      nPlotToPixels(dst, plt.x, plt.y);
   }

   public static void plotToPixels(ImVec2 dst, double pltX, double pltY) {
      nPlotToPixels(dst, pltX, pltY);
   }

   public static ImVec2 plotToPixels(ImPlotPoint plt, int xAxis) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, plt.x, plt.y, xAxis);
      return dst;
   }

   public static ImVec2 plotToPixels(double pltX, double pltY, int xAxis) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, pltX, pltY, xAxis);
      return dst;
   }

   public static float plotToPixelsX(ImPlotPoint plt, int xAxis) {
      return nPlotToPixelsX(plt.x, plt.y, xAxis);
   }

   public static float plotToPixelsY(ImPlotPoint plt, int xAxis) {
      return nPlotToPixelsY(plt.x, plt.y, xAxis);
   }

   public static void plotToPixels(ImVec2 dst, ImPlotPoint plt, int xAxis) {
      nPlotToPixels(dst, plt.x, plt.y, xAxis);
   }

   public static void plotToPixels(ImVec2 dst, double pltX, double pltY, int xAxis) {
      nPlotToPixels(dst, pltX, pltY, xAxis);
   }

   public static ImVec2 plotToPixels(ImPlotPoint plt, int xAxis, int yAxis) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, plt.x, plt.y, xAxis, yAxis);
      return dst;
   }

   public static ImVec2 plotToPixels(double pltX, double pltY, int xAxis, int yAxis) {
      ImVec2 dst = new ImVec2();
      nPlotToPixels(dst, pltX, pltY, xAxis, yAxis);
      return dst;
   }

   public static float plotToPixelsX(ImPlotPoint plt, int xAxis, int yAxis) {
      return nPlotToPixelsX(plt.x, plt.y, xAxis, yAxis);
   }

   public static float plotToPixelsY(ImPlotPoint plt, int xAxis, int yAxis) {
      return nPlotToPixelsY(plt.x, plt.y, xAxis, yAxis);
   }

   public static void plotToPixels(ImVec2 dst, ImPlotPoint plt, int xAxis, int yAxis) {
      nPlotToPixels(dst, plt.x, plt.y, xAxis, yAxis);
   }

   public static void plotToPixels(ImVec2 dst, double pltX, double pltY, int xAxis, int yAxis) {
      nPlotToPixels(dst, pltX, pltY, xAxis, yAxis);
   }

   private static native void nPlotToPixels(ImVec2 var0, double var1, double var3);

   private static native float nPlotToPixelsX(double var0, double var2);

   private static native float nPlotToPixelsY(double var0, double var2);

   private static native void nPlotToPixels(ImVec2 var0, double var1, double var3, int var5);

   private static native float nPlotToPixelsX(double var0, double var2, int var4);

   private static native float nPlotToPixelsY(double var0, double var2, int var4);

   private static native void nPlotToPixels(ImVec2 var0, double var1, double var3, int var5, int var6);

   private static native float nPlotToPixelsX(double var0, double var2, int var4, int var5);

   private static native float nPlotToPixelsY(double var0, double var2, int var4, int var5);

   public static ImVec2 getPlotPos() {
      ImVec2 dst = new ImVec2();
      nGetPlotPos(dst);
      return dst;
   }

   public static float getPlotPosX() {
      return nGetPlotPosX();
   }

   public static float getPlotPosY() {
      return nGetPlotPosY();
   }

   public static void getPlotPos(ImVec2 dst) {
      nGetPlotPos(dst);
   }

   private static native void nGetPlotPos(ImVec2 var0);

   private static native float nGetPlotPosX();

   private static native float nGetPlotPosY();

   public static ImVec2 getPlotSize() {
      ImVec2 dst = new ImVec2();
      nGetPlotSize(dst);
      return dst;
   }

   public static float getPlotSizeX() {
      return nGetPlotSizeX();
   }

   public static float getPlotSizeY() {
      return nGetPlotSizeY();
   }

   public static void getPlotSize(ImVec2 dst) {
      nGetPlotSize(dst);
   }

   private static native void nGetPlotSize(ImVec2 var0);

   private static native float nGetPlotSizeX();

   private static native float nGetPlotSizeY();

   public static ImPlotPoint getPlotMousePos() {
      ImPlotPoint dst = new ImPlotPoint();
      nGetPlotMousePos(dst);
      return dst;
   }

   public static void getPlotMousePos(ImPlotPoint dst) {
      nGetPlotMousePos(dst);
   }

   public static ImPlotPoint getPlotMousePos(int xAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nGetPlotMousePos(dst, xAxis);
      return dst;
   }

   public static void getPlotMousePos(ImPlotPoint dst, int xAxis) {
      nGetPlotMousePos(dst, xAxis);
   }

   public static ImPlotPoint getPlotMousePos(int xAxis, int yAxis) {
      ImPlotPoint dst = new ImPlotPoint();
      nGetPlotMousePos(dst, xAxis, yAxis);
      return dst;
   }

   public static void getPlotMousePos(ImPlotPoint dst, int xAxis, int yAxis) {
      nGetPlotMousePos(dst, xAxis, yAxis);
   }

   private static native void nGetPlotMousePos(ImPlotPoint var0);

   private static native void nGetPlotMousePos(ImPlotPoint var0, int var1);

   private static native void nGetPlotMousePos(ImPlotPoint var0, int var1, int var2);

   public static ImPlotRect getPlotLimits() {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotLimits(dst);
      return dst;
   }

   public static void getPlotLimits(ImPlotRect dst) {
      nGetPlotLimits(dst);
   }

   public static ImPlotRect getPlotLimits(int xAxis) {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotLimits(dst, xAxis);
      return dst;
   }

   public static void getPlotLimits(ImPlotRect dst, int xAxis) {
      nGetPlotLimits(dst, xAxis);
   }

   public static ImPlotRect getPlotLimits(int xAxis, int yAxis) {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotLimits(dst, xAxis, yAxis);
      return dst;
   }

   public static void getPlotLimits(ImPlotRect dst, int xAxis, int yAxis) {
      nGetPlotLimits(dst, xAxis, yAxis);
   }

   private static native void nGetPlotLimits(ImPlotRect var0);

   private static native void nGetPlotLimits(ImPlotRect var0, int var1);

   private static native void nGetPlotLimits(ImPlotRect var0, int var1, int var2);

   public static boolean isPlotHovered() {
      return nIsPlotHovered();
   }

   private static native boolean nIsPlotHovered();

   public static boolean isAxisHovered(int axis) {
      return nIsAxisHovered(axis);
   }

   private static native boolean nIsAxisHovered(int var0);

   public static boolean isSubplotsHovered() {
      return nIsSubplotsHovered();
   }

   private static native boolean nIsSubplotsHovered();

   public static boolean isPlotSelected() {
      return nIsPlotSelected();
   }

   private static native boolean nIsPlotSelected();

   public static ImPlotRect getPlotSelection() {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotSelection(dst);
      return dst;
   }

   public static void getPlotSelection(ImPlotRect dst) {
      nGetPlotSelection(dst);
   }

   public static ImPlotRect getPlotSelection(int xAxis) {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotSelection(dst, xAxis);
      return dst;
   }

   public static void getPlotSelection(ImPlotRect dst, int xAxis) {
      nGetPlotSelection(dst, xAxis);
   }

   public static ImPlotRect getPlotSelection(int xAxis, int yAxis) {
      ImPlotRect dst = new ImPlotRect();
      nGetPlotSelection(dst, xAxis, yAxis);
      return dst;
   }

   public static void getPlotSelection(ImPlotRect dst, int xAxis, int yAxis) {
      nGetPlotSelection(dst, xAxis, yAxis);
   }

   private static native void nGetPlotSelection(ImPlotRect var0);

   private static native void nGetPlotSelection(ImPlotRect var0, int var1);

   private static native void nGetPlotSelection(ImPlotRect var0, int var1, int var2);

   public static void cancelPlotSelection() {
      nCancelPlotSelection();
   }

   private static native void nCancelPlotSelection();

   public static void hideNextItem() {
      nHideNextItem();
   }

   public static void hideNextItem(boolean hidden) {
      nHideNextItem(hidden);
   }

   public static void hideNextItem(boolean hidden, int cond) {
      nHideNextItem(hidden, cond);
   }

   public static void hideNextItem(int cond) {
      nHideNextItem(cond);
   }

   private static native void nHideNextItem();

   private static native void nHideNextItem(boolean var0);

   private static native void nHideNextItem(boolean var0, int var1);

   private static native void nHideNextItem(int var0);

   public static boolean beginAlignedPlots(String groupId) {
      return nBeginAlignedPlots(groupId);
   }

   public static boolean beginAlignedPlots(String groupId, boolean vertical) {
      return nBeginAlignedPlots(groupId, vertical);
   }

   private static native boolean nBeginAlignedPlots(String var0);

   private static native boolean nBeginAlignedPlots(String var0, boolean var1);

   public static void endAlignedPlots() {
      nEndAlignedPlots();
   }

   private static native void nEndAlignedPlots();

   public static boolean beginLegendPopup(String labelId) {
      return nBeginLegendPopup(labelId);
   }

   public static boolean beginLegendPopup(String labelId, int mouseButton) {
      return nBeginLegendPopup(labelId, mouseButton);
   }

   private static native boolean nBeginLegendPopup(String var0);

   private static native boolean nBeginLegendPopup(String var0, int var1);

   public static void endLegendPopup() {
      nEndLegendPopup();
   }

   private static native void nEndLegendPopup();

   public static boolean isLegendEntryHovered(String labelId) {
      return nIsLegendEntryHovered(labelId);
   }

   private static native boolean nIsLegendEntryHovered(String var0);

   public static boolean beginDragDropTargetPlot() {
      return nBeginDragDropTargetPlot();
   }

   private static native boolean nBeginDragDropTargetPlot();

   public static boolean beginDragDropTargetAxis(int axis) {
      return nBeginDragDropTargetAxis(axis);
   }

   private static native boolean nBeginDragDropTargetAxis(int var0);

   public static boolean beginDragDropTargetLegend() {
      return nBeginDragDropTargetLegend();
   }

   private static native boolean nBeginDragDropTargetLegend();

   public static void endDragDropTarget() {
      nEndDragDropTarget();
   }

   private static native void nEndDragDropTarget();

   public static boolean beginDragDropSourcePlot() {
      return nBeginDragDropSourcePlot();
   }

   public static boolean beginDragDropSourcePlot(int flags) {
      return nBeginDragDropSourcePlot(flags);
   }

   private static native boolean nBeginDragDropSourcePlot();

   private static native boolean nBeginDragDropSourcePlot(int var0);

   public static boolean beginDragDropSourceAxis(int axis) {
      return nBeginDragDropSourceAxis(axis);
   }

   public static boolean beginDragDropSourceAxis(int axis, int flags) {
      return nBeginDragDropSourceAxis(axis, flags);
   }

   private static native boolean nBeginDragDropSourceAxis(int var0);

   private static native boolean nBeginDragDropSourceAxis(int var0, int var1);

   public static boolean beginDragDropSourceItem(String labelId) {
      return nBeginDragDropSourceItem(labelId);
   }

   public static boolean beginDragDropSourceItem(String labelId, int flags) {
      return nBeginDragDropSourceItem(labelId, flags);
   }

   private static native boolean nBeginDragDropSourceItem(String var0);

   private static native boolean nBeginDragDropSourceItem(String var0, int var1);

   public static void endDragDropSource() {
      nEndDragDropSource();
   }

   private static native void nEndDragDropSource();

   public static ImPlotStyle getStyle() {
      _GETSTYLE_1.ptr = nGetStyle();
      return _GETSTYLE_1;
   }

   private static native long nGetStyle();

   public static void styleColorsAuto() {
      nStyleColorsAuto();
   }

   public static void styleColorsAuto(ImPlotStyle dst) {
      nStyleColorsAuto(dst.ptr);
   }

   private static native void nStyleColorsAuto();

   private static native void nStyleColorsAuto(long var0);

   public static void styleColorsClassic() {
      nStyleColorsClassic();
   }

   public static void styleColorsClassic(ImPlotStyle dst) {
      nStyleColorsClassic(dst.ptr);
   }

   private static native void nStyleColorsClassic();

   private static native void nStyleColorsClassic(long var0);

   public static void styleColorsDark() {
      nStyleColorsDark();
   }

   public static void styleColorsDark(ImPlotStyle dst) {
      nStyleColorsDark(dst.ptr);
   }

   private static native void nStyleColorsDark();

   private static native void nStyleColorsDark(long var0);

   public static void styleColorsLight() {
      nStyleColorsLight();
   }

   public static void styleColorsLight(ImPlotStyle dst) {
      nStyleColorsLight(dst.ptr);
   }

   private static native void nStyleColorsLight();

   private static native void nStyleColorsLight(long var0);

   public static native void pushStyleColor(int var0, long var1);

   public static void pushStyleColor(int idx, int col) {
      nPushStyleColor(idx, col);
   }

   private static native void nPushStyleColor(int var0, int var1);

   public static void pushStyleColor(int idx, ImVec4 col) {
      nPushStyleColor(idx, col.x, col.y, col.z, col.w);
   }

   public static void pushStyleColor(int idx, float colX, float colY, float colZ, float colW) {
      nPushStyleColor(idx, colX, colY, colZ, colW);
   }

   private static native void nPushStyleColor(int var0, float var1, float var2, float var3, float var4);

   public static void popStyleColor() {
      nPopStyleColor();
   }

   public static void popStyleColor(int count) {
      nPopStyleColor(count);
   }

   private static native void nPopStyleColor();

   private static native void nPopStyleColor(int var0);

   public static void pushStyleVar(int idx, float val) {
      nPushStyleVar(idx, val);
   }

   private static native void nPushStyleVar(int var0, float var1);

   public static void pushStyleVar(int idx, int val) {
      nPushStyleVar(idx, val);
   }

   private static native void nPushStyleVar(int var0, int var1);

   public static void pushStyleVar(int idx, ImVec2 val) {
      nPushStyleVar(idx, val.x, val.y);
   }

   public static void pushStyleVar(int idx, float valX, float valY) {
      nPushStyleVar(idx, valX, valY);
   }

   private static native void nPushStyleVar(int var0, float var1, float var2);

   public static void popStyleVar() {
      nPopStyleVar();
   }

   public static void popStyleVar(int count) {
      nPopStyleVar(count);
   }

   private static native void nPopStyleVar();

   private static native void nPopStyleVar(int var0);

   public static int nextMarker() {
      return nNextMarker();
   }

   private static native int nNextMarker();

   public static ImVec4 getLastItemColor() {
      ImVec4 dst = new ImVec4();
      nGetLastItemColor(dst);
      return dst;
   }

   public static float getLastItemColorX() {
      return nGetLastItemColorX();
   }

   public static float getLastItemColorY() {
      return nGetLastItemColorY();
   }

   public static float getLastItemColorZ() {
      return nGetLastItemColorZ();
   }

   public static float getLastItemColorW() {
      return nGetLastItemColorW();
   }

   public static void getLastItemColor(ImVec4 dst) {
      nGetLastItemColor(dst);
   }

   private static native void nGetLastItemColor(ImVec4 var0);

   private static native float nGetLastItemColorX();

   private static native float nGetLastItemColorY();

   private static native float nGetLastItemColorZ();

   private static native float nGetLastItemColorW();

   public static String getStyleColorName(int idx) {
      return nGetStyleColorName(idx);
   }

   private static native String nGetStyleColorName(int var0);

   public static String getMarkerName(int idx) {
      return nGetMarkerName(idx);
   }

   private static native String nGetMarkerName(int var0);

   public static int addColormap(String name, ImVec4[] cols) {
      return nAddColormap(name, cols);
   }

   public static int addColormap(String name, ImVec4[] cols, boolean qual) {
      return nAddColormap(name, cols, qual);
   }

   private static native int nAddColormap(String var0, ImVec4[] var1);

   private static native int nAddColormap(String var0, ImVec4[] var1, boolean var2);

   public static int addColormap(String name, int[] cols) {
      return nAddColormap(name, cols);
   }

   public static int addColormap(String name, int[] cols, boolean qual) {
      return nAddColormap(name, cols, qual);
   }

   private static native int nAddColormap(String var0, int[] var1);

   private static native int nAddColormap(String var0, int[] var1, boolean var2);

   public static int getColormapCount() {
      return nGetColormapCount();
   }

   private static native int nGetColormapCount();

   public static String getColormapName(int cmap) {
      return nGetColormapName(cmap);
   }

   private static native String nGetColormapName(int var0);

   public static int getColormapIndex(String name) {
      return nGetColormapIndex(name);
   }

   private static native int nGetColormapIndex(String var0);

   public static void pushColormap(int cmap) {
      nPushColormap(cmap);
   }

   private static native void nPushColormap(int var0);

   public static void pushColormap(String name) {
      nPushColormap(name);
   }

   private static native void nPushColormap(String var0);

   public static void popColormap() {
      nPopColormap();
   }

   public static void popColormap(int count) {
      nPopColormap(count);
   }

   private static native void nPopColormap();

   private static native void nPopColormap(int var0);

   public static ImVec4 nextColormapColor() {
      ImVec4 dst = new ImVec4();
      nNextColormapColor(dst);
      return dst;
   }

   public static float nextColormapColorX() {
      return nNextColormapColorX();
   }

   public static float nextColormapColorY() {
      return nNextColormapColorY();
   }

   public static float nextColormapColorZ() {
      return nNextColormapColorZ();
   }

   public static float nextColormapColorW() {
      return nNextColormapColorW();
   }

   public static void nextColormapColor(ImVec4 dst) {
      nNextColormapColor(dst);
   }

   private static native void nNextColormapColor(ImVec4 var0);

   private static native float nNextColormapColorX();

   private static native float nNextColormapColorY();

   private static native float nNextColormapColorZ();

   private static native float nNextColormapColorW();

   public static int getColormapSize() {
      return nGetColormapSize();
   }

   public static int getColormapSize(int cmap) {
      return nGetColormapSize(cmap);
   }

   private static native int nGetColormapSize();

   private static native int nGetColormapSize(int var0);

   public static ImVec4 getColormapColor(int idx) {
      ImVec4 dst = new ImVec4();
      nGetColormapColor(dst, idx);
      return dst;
   }

   public static float getColormapColorX(int idx) {
      return nGetColormapColorX(idx);
   }

   public static float getColormapColorY(int idx) {
      return nGetColormapColorY(idx);
   }

   public static float getColormapColorZ(int idx) {
      return nGetColormapColorZ(idx);
   }

   public static float getColormapColorW(int idx) {
      return nGetColormapColorW(idx);
   }

   public static void getColormapColor(ImVec4 dst, int idx) {
      nGetColormapColor(dst, idx);
   }

   public static ImVec4 getColormapColor(int idx, int cmap) {
      ImVec4 dst = new ImVec4();
      nGetColormapColor(dst, idx, cmap);
      return dst;
   }

   public static float getColormapColorX(int idx, int cmap) {
      return nGetColormapColorX(idx, cmap);
   }

   public static float getColormapColorY(int idx, int cmap) {
      return nGetColormapColorY(idx, cmap);
   }

   public static float getColormapColorZ(int idx, int cmap) {
      return nGetColormapColorZ(idx, cmap);
   }

   public static float getColormapColorW(int idx, int cmap) {
      return nGetColormapColorW(idx, cmap);
   }

   public static void getColormapColor(ImVec4 dst, int idx, int cmap) {
      nGetColormapColor(dst, idx, cmap);
   }

   private static native void nGetColormapColor(ImVec4 var0, int var1);

   private static native float nGetColormapColorX(int var0);

   private static native float nGetColormapColorY(int var0);

   private static native float nGetColormapColorZ(int var0);

   private static native float nGetColormapColorW(int var0);

   private static native void nGetColormapColor(ImVec4 var0, int var1, int var2);

   private static native float nGetColormapColorX(int var0, int var1);

   private static native float nGetColormapColorY(int var0, int var1);

   private static native float nGetColormapColorZ(int var0, int var1);

   private static native float nGetColormapColorW(int var0, int var1);

   public static ImVec4 sampleColormap(float t) {
      ImVec4 dst = new ImVec4();
      nSampleColormap(dst, t);
      return dst;
   }

   public static float sampleColormapX(float t) {
      return nSampleColormapX(t);
   }

   public static float sampleColormapY(float t) {
      return nSampleColormapY(t);
   }

   public static float sampleColormapZ(float t) {
      return nSampleColormapZ(t);
   }

   public static float sampleColormapW(float t) {
      return nSampleColormapW(t);
   }

   public static void sampleColormap(ImVec4 dst, float t) {
      nSampleColormap(dst, t);
   }

   public static ImVec4 sampleColormap(float t, int cmap) {
      ImVec4 dst = new ImVec4();
      nSampleColormap(dst, t, cmap);
      return dst;
   }

   public static float sampleColormapX(float t, int cmap) {
      return nSampleColormapX(t, cmap);
   }

   public static float sampleColormapY(float t, int cmap) {
      return nSampleColormapY(t, cmap);
   }

   public static float sampleColormapZ(float t, int cmap) {
      return nSampleColormapZ(t, cmap);
   }

   public static float sampleColormapW(float t, int cmap) {
      return nSampleColormapW(t, cmap);
   }

   public static void sampleColormap(ImVec4 dst, float t, int cmap) {
      nSampleColormap(dst, t, cmap);
   }

   private static native void nSampleColormap(ImVec4 var0, float var1);

   private static native float nSampleColormapX(float var0);

   private static native float nSampleColormapY(float var0);

   private static native float nSampleColormapZ(float var0);

   private static native float nSampleColormapW(float var0);

   private static native void nSampleColormap(ImVec4 var0, float var1, int var2);

   private static native float nSampleColormapX(float var0, int var1);

   private static native float nSampleColormapY(float var0, int var1);

   private static native float nSampleColormapZ(float var0, int var1);

   private static native float nSampleColormapW(float var0, int var1);

   public static void colormapScale(String label, double scaleMin, double scaleMax) {
      nColormapScale(label, scaleMin, scaleMax);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, ImVec2 size) {
      nColormapScale(label, scaleMin, scaleMax, size.x, size.y);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, float sizeX, float sizeY) {
      nColormapScale(label, scaleMin, scaleMax, sizeX, sizeY);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, ImVec2 size, String format) {
      nColormapScale(label, scaleMin, scaleMax, size.x, size.y, format);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, float sizeX, float sizeY, String format) {
      nColormapScale(label, scaleMin, scaleMax, sizeX, sizeY, format);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, ImVec2 size, String format, int flags) {
      nColormapScale(label, scaleMin, scaleMax, size.x, size.y, format, flags);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, float sizeX, float sizeY, String format, int flags) {
      nColormapScale(label, scaleMin, scaleMax, sizeX, sizeY, format, flags);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, ImVec2 size, String format, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, size.x, size.y, format, flags, cmap);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, float sizeX, float sizeY, String format, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, sizeX, sizeY, format, flags, cmap);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, String format, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, format, flags, cmap);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, flags, cmap);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, ImVec2 size, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, size.x, size.y, flags, cmap);
   }

   public static void colormapScale(String label, double scaleMin, double scaleMax, float sizeX, float sizeY, int flags, int cmap) {
      nColormapScale(label, scaleMin, scaleMax, sizeX, sizeY, flags, cmap);
   }

   private static native void nColormapScale(String var0, double var1, double var3);

   private static native void nColormapScale(String var0, double var1, double var3, float var5, float var6);

   private static native void nColormapScale(String var0, double var1, double var3, float var5, float var6, String var7);

   private static native void nColormapScale(String var0, double var1, double var3, float var5, float var6, String var7, int var8);

   private static native void nColormapScale(String var0, double var1, double var3, float var5, float var6, String var7, int var8, int var9);

   private static native void nColormapScale(String var0, double var1, double var3, String var5, int var6, int var7);

   private static native void nColormapScale(String var0, double var1, double var3, int var5, int var6);

   private static native void nColormapScale(String var0, double var1, double var3, float var5, float var6, int var7, int var8);

   public static boolean colormapSlider(String label, ImFloat t) {
      return nColormapSlider(label, t != null ? t.getData() : null);
   }

   public static boolean colormapSlider(String label, ImFloat t, String format) {
      return nColormapSlider(label, t != null ? t.getData() : null, format);
   }

   public static boolean colormapSlider(String label, ImFloat t, String format, int cmap) {
      return nColormapSlider(label, t != null ? t.getData() : null, format, cmap);
   }

   public static boolean colormapSlider(String label, ImFloat t, int cmap) {
      return nColormapSlider(label, t != null ? t.getData() : null, cmap);
   }

   private static native boolean nColormapSlider(String var0, float[] var1);

   private static native boolean nColormapSlider(String var0, float[] var1, String var2);

   private static native boolean nColormapSlider(String var0, float[] var1, String var2, int var3);

   private static native boolean nColormapSlider(String var0, float[] var1, int var2);

   public static boolean colormapButton(String label) {
      return nColormapButton(label);
   }

   public static boolean colormapButton(String label, ImVec2 size) {
      return nColormapButton(label, size.x, size.y);
   }

   public static boolean colormapButton(String label, float sizeX, float sizeY) {
      return nColormapButton(label, sizeX, sizeY);
   }

   public static boolean colormapButton(String label, ImVec2 size, int cmap) {
      return nColormapButton(label, size.x, size.y, cmap);
   }

   public static boolean colormapButton(String label, float sizeX, float sizeY, int cmap) {
      return nColormapButton(label, sizeX, sizeY, cmap);
   }

   public static boolean colormapButton(String label, int cmap) {
      return nColormapButton(label, cmap);
   }

   private static native boolean nColormapButton(String var0);

   private static native boolean nColormapButton(String var0, float var1, float var2);

   private static native boolean nColormapButton(String var0, float var1, float var2, int var3);

   private static native boolean nColormapButton(String var0, int var1);

   public static void bustColorCache() {
      nBustColorCache();
   }

   public static void bustColorCache(String plotTitleId) {
      nBustColorCache(plotTitleId);
   }

   private static native void nBustColorCache();

   private static native void nBustColorCache(String var0);

   public static ImPlotInputMap getInputMap() {
      _GETINPUTMAP_1.ptr = nGetInputMap();
      return _GETINPUTMAP_1;
   }

   private static native long nGetInputMap();

   public static void mapInputDefault() {
      nMapInputDefault();
   }

   public static void mapInputDefault(ImPlotInputMap dst) {
      nMapInputDefault(dst.ptr);
   }

   private static native void nMapInputDefault();

   private static native void nMapInputDefault(long var0);

   public static void mapInputReverse() {
      nMapInputReverse();
   }

   public static void mapInputReverse(ImPlotInputMap dst) {
      nMapInputReverse(dst.ptr);
   }

   private static native void nMapInputReverse();

   private static native void nMapInputReverse(long var0);

   public static void itemIcon(ImVec4 col) {
      nItemIcon(col.x, col.y, col.z, col.w);
   }

   public static void itemIcon(float colX, float colY, float colZ, float colW) {
      nItemIcon(colX, colY, colZ, colW);
   }

   private static native void nItemIcon(float var0, float var1, float var2, float var3);

   public static void itemIcon(int col) {
      nItemIcon(col);
   }

   private static native void nItemIcon(int var0);

   public static void colormapIcon(int cmap) {
      nColormapIcon(cmap);
   }

   private static native void nColormapIcon(int var0);

   public static ImDrawList getPlotDrawList() {
      return new ImDrawList(nGetPlotDrawList());
   }

   private static native long nGetPlotDrawList();

   public static void pushPlotClipRect() {
      nPushPlotClipRect();
   }

   public static void pushPlotClipRect(float expand) {
      nPushPlotClipRect(expand);
   }

   private static native void nPushPlotClipRect();

   private static native void nPushPlotClipRect(float var0);

   public static void popPlotClipRect() {
      nPopPlotClipRect();
   }

   private static native void nPopPlotClipRect();

   public static boolean showStyleSelector(String label) {
      return nShowStyleSelector(label);
   }

   private static native boolean nShowStyleSelector(String var0);

   public static boolean showColormapSelector(String label) {
      return nShowColormapSelector(label);
   }

   private static native boolean nShowColormapSelector(String var0);

   public static boolean showInputMapSelector(String label) {
      return nShowInputMapSelector(label);
   }

   private static native boolean nShowInputMapSelector(String var0);

   public static void showStyleEditor() {
      nShowStyleEditor();
   }

   public static void showStyleEditor(ImPlotStyle ref) {
      nShowStyleEditor(ref.ptr);
   }

   private static native void nShowStyleEditor();

   private static native void nShowStyleEditor(long var0);

   public static void showUserGuide() {
      nShowUserGuide();
   }

   private static native void nShowUserGuide();

   public static void showMetricsWindow() {
      nShowMetricsWindow();
   }

   public static void showMetricsWindow(ImBoolean pOpen) {
      nShowMetricsWindow(pOpen != null ? pOpen.getData() : null);
   }

   private static native void nShowMetricsWindow();

   private static native void nShowMetricsWindow(boolean[] var0);

   public static void showDemoWindow() {
      nShowDemoWindow();
   }

   public static void showDemoWindow(ImBoolean pOpen) {
      nShowDemoWindow(pOpen != null ? pOpen.getData() : null);
   }

   private static native void nShowDemoWindow();

   private static native void nShowDemoWindow(boolean[] var0);
}
