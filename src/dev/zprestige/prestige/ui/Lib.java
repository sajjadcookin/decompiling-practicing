package dev.zprestige.prestige.ui;

import imgui.ImDrawList;
import imgui.ImFont;
import imgui.ImGui;
import imgui.ImVec2;
import java.util.ArrayList;

public final class Lib {
   public static ImDrawList dl;
   public static float ox;
   public static float oy;
   public static float gAlpha = 1.0F;
   public static float scale = 1.0F;
   public static final ImFont[] FONT = new ImFont[11];
   public static final float[] FONT_SIZE = new float[]{26.0F, 29.0F, 20.0F, 17.0F, 14.0F, 18.0F, 24.0F, 24.0F, 34.0F, 34.0F, 20.0F};
   public static float[] BAKED = (float[])FONT_SIZE.clone();
   public static final boolean STEADY = Boolean.getBoolean("steady");
   private static final ArrayList<float[]> XF = new ArrayList<>();

   private Lib() {
   }

   public static int col(float[] c) {
      float a = gAlpha * c[3];
      float v1 = a >= 0.0F ? Math.min(1.0F, a) : 0.0F;
      return (int)(c[0] * 255.0F + 0.5F) | (int)(c[1] * 255.0F + 0.5F) << 8 | (int)(c[2] * 255.0F + 0.5F) << 16 | (int)(v1 * 255.0F + 0.5F) << 24;
   }

   public static float[] withAlpha(float[] c, float a) {
      return new float[]{c[0], c[1], c[2], c[3] * a};
   }

   public static float[] lerp(float[] a, float[] b, float t) {
      return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, a[3] + (b[3] - a[3]) * t};
   }

   public static float lerp(float a, float b, float t) {
      return (b - a) * t + a;
   }

   public static float smooth(float cur, float target, float dt, float speed) {
      if (STEADY) {
         return target;
      } else {
         return dt > 0.0F ? (1.0F - (float)Math.exp(-speed * dt)) * (target - cur) + cur : cur;
      }
   }

   public static float easeOutCubic(float t) {
      return 1.0F - (float)Math.pow(1.0F - t, 3.0);
   }

   public static float easeOutBack(float a) {
      float v = a - 1.0F;
      return (float)Math.pow(v, 3.0) * 2.70158F + 1.0F + (float)Math.pow(v, 2.0) * 1.70158F;
   }

   public static float easeInOutQuad(float a) {
      float v = a + a;
      return a >= 0.5F ? 1.0F - (float)Math.pow(2.0 - v, 2.0) * 0.5F : v * a;
   }

   public static float easeInOutCubic(float t) {
      return t >= 0.5F ? 1.0F - (float)Math.pow(2.0 - (t + t), 3.0) * 0.5F : t * 4.0F * t * t;
   }

   public static void pushTransform(float px, float py, float angle, float scale) {
      XF.add(new float[]{px, py, (float)Math.cos(angle), (float)Math.sin(angle), scale});
   }

   public static void popTransform() {
      if (!XF.isEmpty()) {
         XF.remove(XF.size() - 1);
      }
   }

   public static boolean hasTransform() {
      return !XF.isEmpty();
   }

   static float[] pt(float x, float y) {
      if (XF.isEmpty()) {
         return new float[]{ox + x * scale, oy + y * scale};
      } else {
         float[] t = XF.get(XF.size() - 1);
         float v5 = (x - t[0]) * t[4];
         float v6 = (y - t[1]) * t[4];
         return new float[]{ox + (t[2] * v5 - t[3] * v6 + t[0]) * scale, oy + (t[3] * v5 + t[2] * v6 + t[1]) * scale};
      }
   }

   public static void fillRect(float x, float y, float w, float h, float rounding, float[] c) {
      if (dl != null) {
         float[] a = pt(x, y);
         float[] b = pt(x + w, y + h);
         if (!(rounding > 0.5F) && !XF.isEmpty()) {
            float[] q2 = pt(x + w, y);
            float[] q4 = pt(x, y + h);
            dl.addQuadFilled(a[0], a[1], q2[0], q2[1], b[0], b[1], q4[0], q4[1], col(c));
         } else {
            dl.addRectFilled(a[0], a[1], b[0], b[1], col(c), rounding > 0.5F ? rounding * scale : 0.0F, 0);
         }
      }
   }

   public static void strokeRect(float x, float y, float w, float h, float rounding, float thickness, float[] c) {
      if (dl != null) {
         float[] a = pt(x, y);
         float[] b = pt(x + w, y + h);
         dl.addRect(a[0], a[1], b[0], b[1], col(c), rounding * scale, 0, thickness * scale);
      }
   }

   public static void fillRectFlags(float x, float y, float w, float h, float rounding, int flags, float[] c) {
      if (dl != null) {
         float[] a = pt(x, y);
         float[] b = pt(x + w, y + h);
         dl.addRectFilled(a[0], a[1], b[0], b[1], col(c), rounding * scale, flags);
      }
   }

   public static void rect(float x, float y, float w, float h, float rounding, boolean filled, float[] c) {
      if (filled) {
         fillRect(x, y, w, h, rounding, c);
      } else {
         strokeRect(x, y, w, h, rounding, 1.0F, c);
      }
   }

   public static void line(float x1, float y1, float x2, float y2, float thickness, float[] c) {
      if (dl != null) {
         float[] a = pt(x1, y1);
         float[] b = pt(x2, y2);
         dl.addLine(a[0], a[1], b[0], b[1], col(c), thickness * scale);
      }
   }

   public static void pushClip(float x, float y, float w, float h) {
      if (dl != null) {
         dl.pushClipRect(ox + x * scale, oy + y * scale, ox + (x + w) * scale, oy + (y + h) * scale, true);
      }
   }

   public static void popClip() {
      if (dl != null) {
         dl.popClipRect();
      }
   }

   public static float[] textSize(String s, int font) {
      ImFont f = FONT[font];
      ImGui.pushFont(f, BAKED[font]);
      ImVec2 v = new ImVec2();
      ImGui.calcTextSize(v, s);
      ImGui.popFont();
      float k = FONT_SIZE[font] / BAKED[font];
      return new float[]{v.x * k, v.y * k};
   }

   public static void text(String s, float x, float y, int font, float[] c) {
      if (dl != null && s != null && !s.isEmpty()) {
         ImFont f = FONT[font];
         float size = FONT_SIZE[font];
         boolean groupA = font <= 1 || font - 6 <= 3 && font >= 6;
         boolean groupB = font >= 2 && font <= 5 || font == 10;
         float a = gAlpha * c[3];
         if (a > 0.05F && (groupA || groupB)) {
            int sa = (int)((groupA ? 140.0F : 70.0F) * a);
            float[] ps = pt(x + 1.0F, y + 1.0F);
            if (sa != 0) {
               dl.addText(f, (int)BAKED[font], ps[0], ps[1], sa << 24, s);
            }
         }

         int cc = col(c);
         float[] pp = pt(x, y);
         if ((cc & 0xFF000000) != 0) {
            dl.addText(f, (int)BAKED[font], pp[0], pp[1], cc, s);
         }
      }
   }

   public static void textBox(String s, float x, float y, float w, float h, int font, float[] c, boolean hc, boolean vc) {
      if (s != null && !s.isEmpty()) {
         float[] sz = textSize(s, font);
         if (hc) {
            x += (w - sz[0]) * 0.5F;
         }

         if (vc) {
            y += (h - sz[1]) * 0.5F;
         }

         text(s, x, y, font, c);
      }
   }

   public static String ellipsize(String s, int font, float maxW) {
      if (s.isEmpty()) {
         return s;
      } else {
         float w = textSize(s, font)[0];
         if (maxW >= w) {
            return s;
         } else {
            String t = s;

            while (!t.isEmpty() && textSize(t + "...", font)[0] > maxW) {
               t = t.substring(0, t.length() - 1);
            }

            return t + "...";
         }
      }
   }

   public static void textEllipsis(String s, float x, float y, float maxW, int font, float[] c) {
      if (!(maxW <= 0.0F)) {
         text(ellipsize(s, font, maxW), x, y, font, c);
      }
   }

   public static void textBoxEllipsis(String s, float x, float y, float w, float h, int font, float[] c, boolean hc, boolean vc) {
      if (h <= 0.0F) {
      }

      if (!(w <= 0.0F)) {
         textBox(ellipsize(s, font, w), x, y, w, h, font, c, hc, vc);
      }
   }

   public static void image(long tex, float x, float y, float w, float h, float[] c) {
      if (dl != null && tex != 0L) {
         float[] a = pt(x, y);
         float[] b = pt(x + w, y + h);
         dl.addImage(tex, a[0], a[1], b[0], b[1], 0.0F, 0.0F, 1.0F, 1.0F, col(c));
      }
   }

   public static void circleFilled(float cx, float cy, float r, float[] c) {
      if (dl != null) {
         int cc = col(c);
         float[] a = pt(cx, cy);
         if ((cc & 0xFF000000) != 0 && r >= 0.5F) {
            dl.addCircleFilled(a[0], a[1], r * scale, cc, 0);
         }
      }
   }
}
