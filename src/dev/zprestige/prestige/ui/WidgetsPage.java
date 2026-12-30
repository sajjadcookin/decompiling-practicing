package dev.zprestige.prestige.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class WidgetsPage {
   private static final Map<DetailPage.Setting, float[]> MCHK = new WeakHashMap<>();
   private static final Map<String, Float> appear = new HashMap<>();
   public static float toastTime;
   public static String toastMsg = "";
   public static String tipText = "";
   public static float tipX;
   public static float tipY;
   public static float tipW;
   public static long tipUntil;
   private static float tipAnim;
   public static int dlgMode;
   public static int dlgSel;
   public static String dlgTitle = "";
   public static String dlgMsg = "";
   public static Runnable dlgOk;
   private static float dlgAnim;
   private static final float PANEL_BOTTOM = 685.0F;
   private static final float LIST_TOP = 252.0F;

   private WidgetsPage() {
   }

   public static boolean[] multi(DetailPage.Setting s) {
      return Input.multiFlags(s);
   }

   static void dlgAnimSet(float v) {
      dlgAnim = v;
   }

   public static void toast(String msg) {
      toastMsg = msg;
      toastTime = 2.4F;
   }

   public static void tooltip(String text, float ax, float ay, float aw, long ms) {
      tipText = text;
      tipX = ax;
      tipY = ay;
      tipW = aw;
      tipUntil = System.currentTimeMillis() + ms;
   }

   public static void dialog(int mode, String title, String msg, Runnable onOk) {
      dlgMode = mode;
      dlgTitle = title;
      dlgMsg = msg;
      dlgOk = onOk;
      dlgSel = 0;
   }

   private static float[] a(float[] c, float al) {
      return new float[]{c[0], c[1], c[2], c[3] * al};
   }

   private static float clamp01(float v) {
      return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
   }

   private static float backK(float t, float k) {
      float v = t - 1.0F;
      return (float)Math.pow(v, 3.0) * (k + 1.0F) + 1.0F + (float)Math.pow(v, 2.0) * k;
   }

   static float rowY(DetailPage.Setting s) {
      int vi = Input.vis().indexOf(s);
      return vi < 0 ? Float.NaN : Input.rowY(vi);
   }

   static float popupX() {
      float[] p = Input.panel();
      return p[0] + p[2] - 160.0F;
   }

   public static void update(float dt) {
      Ui.State s = Ui.S;
      boolean idle = !s.searchFocused && Input.searchAlpha < 0.01F;
      if (idle) {
         appear.clear();
      } else {
         Map<String, Float> next = new HashMap<>();

         for (Input.Result r : Input.results) {
            String k = key(r);
            Float v = appear.get(k);
            next.put(k, v == null ? 0.0F : Lib.smooth(v, 1.0F, dt, 12.0F));
         }

         appear.clear();
         appear.putAll(next);
      }

      if (toastTime > 0.0F) {
         toastTime = Math.max(0.0F, toastTime - dt);
      }

      boolean tipOn = !tipText.isEmpty() && System.currentTimeMillis() < tipUntil;
      tipAnim = Lib.smooth(tipAnim, tipOn ? 1.0F : 0.0F, dt, 14.0F);
      dlgAnim = Lib.smooth(dlgAnim, dlgMode != 0 ? 1.0F : 0.0F, dt, 14.0F);
      if (dlgMode != 0) {
         float[] b = dlgButtons();
         dlgSel = -1;

         for (int i = 0; i < b.length / 4; i++) {
            if (Input.in(b[i * 4], b[i * 4 + 1], b[i * 4 + 2], b[i * 4 + 3])) {
               dlgSel = i == 0 && dlgMode == 1 ? 1 : 0;
            }
         }
      }

      DetailPage.Setting ms = Input.msShown;
      if (ms != null) {
         float[] c = chk(ms);
         boolean[] sel = multi(ms);

         for (int ix = 0; ix < c.length && ix < sel.length; ix++) {
            c[ix] = Lib.smooth(c[ix], sel[ix] ? 1.0F : 0.0F, dt, 14.0F);
         }
      }
   }

   private static float[] chk(DetailPage.Setting s) {
      float[] c = MCHK.get(s);
      if (c == null || c.length != s.opts.length) {
         c = new float[s.opts.length];
         boolean[] b = multi(s);

         for (int i = 0; i < c.length; i++) {
            c[i] = i < b.length && b[i] ? 1.0F : 0.0F;
         }

         MCHK.put(s, c);
      }

      return c;
   }

   private static long resultIcon(Input.Result r) {
      Ui.State s = Ui.S;
      if (r.type == 0 || r.type == 2 && r.page < 6) {
         return s.cats != null && r.page >= 0 && r.page < s.cats.length ? s.cats[r.page].icon : 0L;
      } else {
         int g = r.page - 6;
         if (r.type == 1) {
            if (s.general != null) {
               for (Ui.Entry e : s.general) {
                  if (e.name.equalsIgnoreCase("configs")) {
                     return e.icon;
                  }
               }
            }

            return 0L;
         } else {
            return s.general != null && g >= 0 && g < s.general.length ? s.general[g].icon : 0L;
         }
      }
   }

   private static String key(Input.Result r) {
      return r.type + "|" + r.title + "|" + r.label;
   }

   public static boolean click(int button) {
      if (dlgMode == 0) {
         return false;
      } else {
         if (button == 0) {
            float[] b = dlgButtons();

            for (int i = 0; i < b.length / 4; i++) {
               if (Input.in(b[i * 4], b[i * 4 + 1], b[i * 4 + 2], b[i * 4 + 3])) {
                  boolean ok = dlgMode != 1 || i != 0;
                  dlgMode = 0;
                  if (ok && dlgOk != null) {
                     dlgOk.run();
                  }

                  return true;
               }
            }
         }

         return true;
      }
   }

   public static boolean scroll(double dy) {
      return dlgMode != 0;
   }

   public static boolean key(int k) {
      if (dlgMode == 0) {
         return false;
      } else {
         if (k == 256) {
            dlgMode = 0;
         }

         return true;
      }
   }

   public static boolean typed(int cp) {
      return dlgMode != 0;
   }

   public static boolean escape() {
      if (dlgMode != 0) {
         dlgMode = 0;
         return true;
      } else {
         return false;
      }
   }

   public static void draw() {
      Ui.State s = Ui.S;
      Lib.pushClip(s.sideW, 105.0F, 1100.0F - s.sideW, 580.0F);
      if (s.page < 6) {
         DetailPage.Setting dd = Input.ddShown;
         DetailPage.Setting ms = Input.msShown;
         if (dd != null && dd.opts.length > 0) {
            float ry = rowY(dd);
            if (!Float.isNaN(ry)) {
               dropdownPopup(dd.opts, dd.sval, popupX(), Input.popupY(Input.vis().indexOf(dd), dd.opts.length * 28.0F), Input.ddA, Input.ddHover);
            }
         }

         if (ms != null && ms.opts.length > 0) {
            float ry = rowY(ms);
            if (!Float.isNaN(ry)) {
               multiSelectPopup(ms.opts, multi(ms), chk(ms), popupX(), Input.popupY(Input.vis().indexOf(ms), ms.opts.length * 28.0F), Input.msA, Input.msHover);
            }
         }

         colorPickerPopup();
      }

      Lib.popClip();
      dialogDraw(dlgAnim);
      tooltipDraw(tipText, tipX, tipY, tipW, tipAnim);
      searchOverlay(Input.searchAlpha);
      if (toastTime > 0.0F) {
         toastDraw(toastMsg, toastTime);
      }

      Lib.strokeRect(0.0F, 0.0F, 1100.0F, 700.0F, 25.0F, 1.0F, Theme.e26C0());
   }

   static void colorPickerPopup() {
      DetailPage.Setting st = Input.cpShown;
      if (st != null && Input.vis().indexOf(st) >= 0) {
         float[] g = Input.cpGeom(st);
         float old = Lib.gAlpha;
         Lib.gAlpha = clamp01(Input.cpA) * old;
         SettingsPage.colorPicker(
            g[6], g[7], Input.cpHue, Input.cpSat, Input.cpVal, Input.cpAlpha, Input.cpHex.toString(), Input.cpHexEdit, true, Input.cpB, g[6], g[7]
         );
         Lib.gAlpha = old;
      }
   }

   private static void popupFrame(float x, float y, float h, float anim, float sc, float yo) {
      Lib.pushTransform(x + 70.0F, y, 0.0F, sc);
      Lib.fillRect(x + 2.0F, y + 2.0F - yo, 140.0F, h, 6.0F, new float[]{0.0F, 0.0F, 0.0F, anim * 0.3F});
      Lib.fillRect(x, y - yo, 140.0F, h, 6.0F, a(Theme.surface(), anim));
      Lib.strokeRect(x, y - yo, 140.0F, h, 6.0F, 1.0F, a(Theme.accent(), anim));
   }

   private static float stag(float anim, int i) {
      float st = i * 0.04F;
      float den = Math.max(1.0F - st, 0.001F);
      return Lib.easeOutCubic(clamp01((anim - st) / den));
   }

   private static void hoverBar(float x, float y, int i, int n, float t) {
      float yy = y;
      float hh = 28.0F;
      int fl = 256;
      if (i == 0) {
         yy = y + 1.0F;
         hh = 27.0F;
         fl = 304;
      }

      if (i == n - 1) {
         fl |= 192;
         hh--;
      }

      Lib.fillRectFlags(x + 1.0F, yy, 138.0F, hh, 5.0F, fl, a(Theme.hover(), t));
   }

   public static void dropdownPopup(String[] opts, String cur, float x, float y, float anim, int hover) {
      if (opts.length != 0) {
         float h = opts.length * 28.0F;
         float k = backK(anim, 2.4F);
         float sc = k * 0.08F + 0.92F;
         float yo = (1.0F - k) * 8.0F;
         Lib.pushClip(Ui.S.sideW, 252.0F, 1100.0F - Ui.S.sideW, 433.0F);
         popupFrame(x, y, h, anim, sc, yo);

         for (int i = 0; i < opts.length; i++) {
            float t = stag(anim, i);
            float iy = i * 28.0F + y - yo + (1.0F - t) * 6.0F;
            boolean selv = opts[i].equals(cur);
            boolean hov = hover == i;
            if (hov) {
               hoverBar(x, iy, i, opts.length, t);
            }

            float[] c;
            if (selv) {
               Lib.circleFilled(x + 10.0F, iy + 14.0F, 3.0F, a(Theme.accent(), t));
               c = Theme.accent();
            } else {
               c = hov ? Theme.text() : Theme.muted();
            }

            Lib.textBoxEllipsis(opts[i], x + 20.0F, iy + 4.0F, 112.0F, 20.0F, 4, a(c, t), false, true);
         }

         Lib.popTransform();
         Lib.popClip();
      }
   }

   public static void multiSelectPopup(String[] opts, boolean[] sel, float[] chk, float x, float y, float anim, int hover) {
      if (opts.length != 0) {
         float h = opts.length * 28.0F;
         float k = backK(anim, 2.4F);
         float sc = k * 0.08F + 0.92F;
         float yo = (1.0F - k) * 8.0F;
         Lib.pushClip(Ui.S.sideW, 252.0F, 1100.0F - Ui.S.sideW, 433.0F);
         popupFrame(x, y, h, anim, sc, yo);

         for (int i = 0; i < opts.length; i++) {
            float t = stag(anim, i);
            float iy = i * 28.0F + y - yo + (1.0F - t) * 6.0F;
            boolean on = i < sel.length && sel[i];
            boolean hov = hover == i;
            if (hov) {
               hoverBar(x, iy, i, opts.length, t);
            }

            float bx = x + 10.0F;
            float by = iy + 14.0F - 6.0F;
            float ca = chk[i];
            Lib.fillRect(bx, by, 12.0F, 12.0F, 2.0F, a(Lib.lerp(Theme.e2B70(), Theme.accent(), ca), t));
            if (ca > 0.02F) {
               float[] w = new float[]{1.0F, 1.0F, 1.0F, ca * t};
               float v = Math.min(1.0F, ca + ca);
               Lib.line(bx + 3.0F, by + 6.0F, v + v + (bx + 3.0F), v * 3.0F + (by + 6.0F), 1.5F, w);
               if (ca > 0.5F) {
                  float u = Math.min(1.0F, ca - 0.5F + (ca - 0.5F));
                  Lib.line(bx + 5.0F, by + 9.0F, u * 4.0F + (bx + 5.0F), by + 9.0F - u * 6.0F, 1.5F, w);
               }
            }

            float[] c = on ? Theme.accent() : (hov ? Theme.text() : Theme.muted());
            Lib.textBoxEllipsis(opts[i], x + 28.0F, iy + 4.0F, 104.0F, 20.0F, 4, a(c, t), false, true);
         }

         Lib.popTransform();
         Lib.popClip();
      }
   }

   public static void multiSelectRow(DetailPage.Setting s, float x, float y, boolean hot) {
      multiSelectRow(x, y, 140.0F, s.opts, multi(s), hot, 28.0F);
   }

   public static void multiSelectRow(float x, float y, float w, String[] opts, boolean[] sel, boolean hot, float h) {
      Lib.fillRect(x, y, w, h, 4.0F, hot ? Theme.hover() : Theme.surface());
      Lib.strokeRect(x, y, w, h, 4.0F, 1.0F, hot ? Theme.accent() : Theme.e26C0());
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < opts.length; i++) {
         if (i < sel.length && sel[i]) {
            if (sb.length() > 0) {
               sb.append(", ");
            }

            sb.append(opts[i]);
         }
      }

      if (sb.length() == 0) {
         sb.append("None");
      }

      float v22 = w - 20.0F - 16.0F;
      float v21 = y + 2.0F;
      if (v22 > 0.0F) {
         String t = Lib.ellipsize(sb.toString(), 3, v22);
         float[] sz = Lib.textSize(t, 3);
         Lib.text(t, x + 8.0F, (h - 4.0F - sz[1]) * 0.5F + v21, 3, Theme.text());
      }

      float v28 = w + x - 12.0F;
      float v29 = h * 0.5F + y;
      float v30 = v29 - 2.0F;
      float v31 = v29 + 2.0F;
      Lib.line(v28 - 3.0F, v30, v28, v31, 1.5F, Theme.muted());
      Lib.line(v28, v31, v28 + 3.0F, v30, 1.5F, Theme.muted());
   }

   public static void textFieldRow(DetailPage.Setting s, float x, float y, boolean hot) {
      boolean ed = Input.textEdit && Input.textSetting == s;
      textFieldRow(x, y, 240.0F, ed ? Input.textBuf.toString() : (s.sval == null ? "" : s.sval), ed, hot, 28.0F);
   }

   public static void textFieldRow(float x, float y, float w, String text, boolean ed, boolean hot, float h) {
      float[] bd;
      if (ed) {
         Lib.fillRect(x, y, w, h, 4.0F, Theme.e1D60());
         bd = Theme.accent();
      } else {
         Lib.fillRect(x, y, w, h, 4.0F, hot ? Theme.hover() : Theme.surface());
         bd = Theme.e26C0();
      }

      Lib.strokeRect(x, y, w, h, 4.0F, 1.0F, bd);
      float v13 = x + 8.0F;
      float v14 = w - 16.0F;
      float tw = Lib.textSize(text, 4)[0];
      if (ed && tw > v14) {
         Lib.pushClip(x + 2.0F, y, w - 4.0F, h);
         Lib.textBox(text, v14 - tw + v13, y + 2.0F, v14, h - 4.0F, 4, Theme.text(), false, true);
         Lib.popClip();
      } else {
         Lib.textBoxEllipsis(text, v13, y + 2.0F, v14, h - 4.0F, 4, Theme.text(), false, true);
      }

      if (ed) {
         float cx = Math.min(w + x - 8.0F, tw + v13);
         Lib.line(cx, y + 4.0F, cx, y + h - 4.0F, 1.5F, Theme.accent());
      }
   }

   static float[][] chipRects() {
      float sideW = Ui.S.sideW;
      float x0 = sideW + 30.0F;
      float bx = x0 + 4.0F;
      float bw = Lib.textSize("Gamemodes", 3)[0] + 28.0F;
      float x = bw + bx + 12.0F;
      float y = 105.0F;
      float[][] r = new float[6][];

      for (int i = 0; i < 6; i++) {
         float w = Lib.textSize(ModulesPage.GAMEMODES[i], 4)[0] + 18.0F;
         r[i] = new float[]{x, y, w, 22.0F};
         x += w + 5.0F;
      }

      return r;
   }

   public static void gamemodeStrip(float gm, float detail, float[] sel, float[] hov) {
      float v160 = (1.0F - detail) * gm;
      if (!(v160 <= 0.01F)) {
         float[] ac = Theme.accent();
         float[][] r = chipRects();

         for (int i = 0; i < 6; i++) {
            float x = r[i][0] - (i * 15.0F + 40.0F) * (1.0F - gm);
            float y = r[i][1];
            float w = r[i][2];
            float h = r[i][3];
            float s = sel[i];
            float hv = hov[i];
            float[] f = new float[]{
               Lib.lerp(ac[0] * 0.3F, ac[0], s),
               Lib.lerp(ac[1] * 0.3F, ac[1], s),
               Lib.lerp(ac[2] * 0.3F, ac[2], s),
               Lib.lerp(hv * 0.08F + 0.12F, 0.25F, s) * v160
            };
            Lib.rect(x, y, w, h, h * 0.5F, true, f);
            if (s > 0.01F) {
               Lib.rect(x, y, w, h, h * 0.5F, false, new float[]{ac[0], ac[1], ac[2], s * 0.4F * v160});
            }

            float al = Math.min(1.0F, Lib.lerp(0.65F, 0.95F, s) + hv * 0.15F);
            Lib.textBox(
               ModulesPage.GAMEMODES[i],
               x,
               y,
               w,
               h,
               4,
               new float[]{Lib.lerp(0.6F, 0.93F, s), Lib.lerp(0.6F, 0.91F, s), Lib.lerp(0.68F, 1.0F, s), v160 * al},
               true,
               true
            );
         }
      }
   }

   public static void searchBox() {
      Ui.State s = Ui.S;
      Lib.rect(760.0F, 42.0F, 310.0F, 36.0F, 8.0F, true, Theme.e31C0());
      float f = s.searchFocus;
      Lib.rect(760.0F, 42.0F, 310.0F, 36.0F, 8.0F, false, Lib.lerp(Theme.border(), Theme.accent(), f * 0.6F));
      if (f > 0.01F) {
         for (int ii = 2; ii >= 1; ii--) {
            Lib.rect(760.0F - ii, 42.0F - ii, ii + ii + 310.0F, ii + ii + 36.0F, ii + 8.0F, true, a(Theme.accent(), 0.055F / ii * f));
         }
      }

      searchIcon(774.0F, 51.0F, 18.0F, Lib.lerp(Theme.muted(), Theme.accent(), f * 0.8F), s.searchFocused);
      String q = s.search == null ? "" : s.search;
      if (q.isEmpty()) {
         Lib.textBox("Search modules", 800.0F, 51.0F, 250.0F, 18.0F, 3, Theme.muted(), false, false);
      } else {
         float tw = Lib.textSize(q, 3)[0];
         if (s.searchFocused && tw > 250.0F) {
            Lib.pushClip(800.0F, 44.0F, 250.0F, 32.0F);
            Lib.textBox(q, 250.0F - tw + 800.0F, 51.0F, 250.0F, 18.0F, 3, Theme.text(), false, false);
            Lib.popClip();
         } else {
            Lib.textBoxEllipsis(q, 800.0F, 51.0F, 250.0F, 18.0F, 3, Theme.text(), false, false);
         }
      }

      if (s.searchFocused && Input.caretOn) {
         float cx = Math.min(1050.0F, Lib.textSize(q, 3)[0] + 802.5F);
         Lib.line(cx, 48.0F, cx, 72.0F, 1.5F, Theme.text());
      }
   }

   static void searchIcon(float x, float y, float size, float[] c, boolean focused) {
      float v10 = size * 0.35F;
      float cx = v10 + x + 2.0F;
      float cy = v10 + y + 2.0F;
      float k = 1.0F;
      if (focused) {
         k = ((float)Math.sin(Ui.S.time * 1.6F * (float) (Math.PI * 2)) * 0.5F + 0.5F) * 0.05F + 1.0F;
         Lib.circleFilled(cx, cy, k * v10 + 3.0F, a(Theme.e2210(), 0.35F));
      }

      float r = k * v10;
      if (Lib.dl != null && (Lib.col(c) & 0xFF000000) != 0 && r >= 0.5F) {
         float[] p = Lib.pt(cx, cy);
         Lib.dl.addCircle(p[0], p[1], r * Lib.scale, Lib.col(c), 0, 1.5F * Lib.scale);
      }

      Lib.line(r * 0.7F + cx, r * 0.7F + cy, x + size - 2.0F, y + size - 2.0F, 1.5F, c);
   }

   public static void searchOverlay(float sa) {
      if (!(sa <= 0.005F)) {
         float x = 740.0F;
         float y = 86.0F;
         float w = 350.0F;
         float h = Input.searchPopupH;
         float an = Lib.easeOutCubic(sa);
         float y0 = y - (1.0F - an) * 8.0F;

         for (int i = 3; i >= 1; i--) {
            Lib.fillRect(x - (i + i), y0 - (i + i), i * 4.0F + w, i * 4.0F + h, i + 16.0F, new float[]{0.0F, 0.0F, 0.0F, an * 0.12F});
         }

         Lib.fillRect(x, y0, w, h, 14.0F, a(Theme.surface(), an));
         Lib.strokeRect(x, y0, w, h, 14.0F, 1.0F, a(Theme.e26C0(), an));
         float ix = x + 8.0F;
         float iy = y0 + 12.0F;
         float iw = w - 16.0F;
         float ih = h - 24.0F;
         Lib.pushClip(ix, iy, iw, ih);
         List<Input.Result> results = Input.results;
         if (results.isEmpty()) {
            float[] hint = a(Theme.e38F0(), an);
            float[] mut = a(Theme.muted(), an);
            float[] txt = a(Theme.text(), an);
            float cx = iw * 0.5F + ix;
            float cy = ih * 0.5F + iy - 22.0F;
            int i = 0;

            while (i < 24) {
               float a0 = i++ / 24.0F * (float) (Math.PI * 2);
               float a1 = i / 24.0F * (float) (Math.PI * 2);
               Lib.line(
                  (float)Math.cos(a0) * 11.0F + cx,
                  (float)Math.sin(a0) * 11.0F + cy,
                  (float)Math.cos(a1) * 11.0F + cx,
                  (float)Math.sin(a1) * 11.0F + cy,
                  2.0F,
                  hint
               );
            }

            Lib.line(
               (float)Math.cos(0.785F) * 11.0F + cx,
               (float)Math.sin(0.785F) * 11.0F + cy,
               (float)Math.cos(0.785F) * 18.0F + cx,
               (float)Math.sin(0.785F) * 18.0F + cy,
               2.5F,
               hint
            );
            String q = Ui.S.search == null ? "" : Ui.S.search;
            float my = ih * 0.5F + iy;
            if (!q.isEmpty()) {
               Lib.textBoxEllipsis("No results for \"" + q + "\"", ix, my + 4.0F, iw, 22.0F, 3, txt, true, true);
               Lib.textBox("Try a different search", ix, my + 28.0F, iw, 18.0F, 4, mut, true, true);
            } else {
               Lib.textBox("Type to search", ix, my + 4.0F, iw, 22.0F, 3, txt, true, true);
               Lib.textBox("Cracked by skid solutions", ix, my + 28.0F, iw, 18.0F, 4, mut, true, true);
            }
         } else {
            float cy = iy - Input.searchScrollCur;
            int prev = 0;
            int pc = -1;
            boolean first = true;
            float rx = ix + 4.0F;
            float rw = iw - 8.0F;
            float a14 = an * 0.14F;
            float a90 = an * 0.9F;
            float tx = rx + 12.0F + 22.0F + 12.0F;
            float tw = rw - (tx - rx) - 12.0F - 150.0F - 10.0F;
            float right = rx + rw;

            for (int i = 0; i < results.size(); i++) {
               Input.Result r = results.get(i);
               if (first || r.type != prev) {
                  String lab = r.type == 0 ? "MODULES" : (r.type == 1 ? "CONFIG TABS" : "CATEGORIES");
                  Lib.textBox(lab, ix + 14.0F, cy + 4.0F, iw - 28.0F, 22.0F, 4, a(Theme.accent(), a90), false, false);
                  cy += 26.0F;
                  prev = r.type;
                  pc = -1;
                  first = false;
               }

               if (r.type == 0 && r.page != pc) {
                  String cn = r.page >= 0 && r.page < Ui.S.cats.length ? Ui.S.cats[r.page].name : "Other";
                  float[] bc = Theme.border();
                  Lib.line(ix + 14.0F, cy + 2.0F, iw + ix - 14.0F, cy + 2.0F, 1.0F, new float[]{bc[0], bc[1], bc[2], bc[3] * (an * 0.6F)});
                  Lib.textBox(cn, ix + 14.0F + 4.0F, cy + 4.0F, iw - 28.0F - 4.0F, 18.0F, 4, a(Theme.muted(), a90), false, false);
                  cy += 22.0F;
                  pc = r.page;
               }

               boolean sel = Input.searchSel == i;
               Float ap = appear.get(key(r));
               float av = ap == null ? 1.0F : ap;
               float st = i * 0.03F;
               float den = Math.max(1.0F - st, 0.001F);
               float v821 = clamp01((an - st) / den);
               float v823 = 1.0F - (float)Math.pow(1.0F - Math.min(av, v821), 3.0);
               float iy2 = cy - (1.0F - v823) * 6.0F;
               if (sel) {
                  float[] ac = Theme.accent();
                  Lib.fillRect(rx, iy2 + 2.0F, rw, 42.0F, 8.0F, new float[]{ac[0], ac[1], ac[2], ac[3] * (an * 0.18F) * v823});
                  Lib.strokeRect(rx, iy2 + 2.0F, rw, 42.0F, 8.0F, 1.0F, new float[]{ac[0], ac[1], ac[2], ac[3] * (an * 0.35F) * v823});
               }

               float yy = iy2 + 12.0F;
               float ic = rx + 12.0F;
               float al = v823 * an;
               float[] icc = a(sel ? Theme.accent() : Theme.muted(), al);
               long icon = resultIcon(r);
               if (icon != 0L) {
                  Lib.image(icon, ic, yy, 22.0F, 22.0F, icc);
               } else {
                  Lib.strokeRect(ic, yy, 22.0F, 22.0F, 4.0F, 1.0F, icc);
               }

               Lib.textBoxEllipsis(r.title, tx, iy2 + 6.0F, tw, 20.0F, 5, a(Theme.text(), al), false, false);
               Lib.textBoxEllipsis(r.label, tx, iy2 + 26.0F, tw, 16.0F, 4, a(Theme.muted(), al), false, false);
               String lab = r.type == 0 ? "Module" : (r.type == 1 ? "Config" : "Category");
               float bw = Lib.textSize(lab, 4)[0] + 20.0F;
               float bxp = right - bw - 12.0F;
               Lib.fillRect(bxp, iy2 + 13.0F, bw, 20.0F, 10.0F, a(Theme.accent(), v823 * a14));
               Lib.textBox(lab, bxp, iy2 + 13.0F, bw, 20.0F, 4, a(Theme.accent(), a90 * v823), true, true);
               cy += 46.0F;
            }
         }

         Lib.popClip();
      }
   }

   public static void toastDraw(String msg, float left) {
      float v846 = left >= 0.4F ? (left <= 2.0F ? 1.0F : (2.4F - left) / 0.4F) : left / 0.4F;
      float w = Math.min(1052.0F, Lib.textSize(msg, 3)[0] + 36.0F);
      float x = 1100.0F - w - 24.0F;
      float e = (float)Math.pow(v846 - 1.0F, 3.0) * 3.4F + 1.0F;
      e += (float)Math.pow(v846 - 1.0F, 2.0) * 2.4F;
      float y = (1.0F - e) * 22.0F + 638.0F;
      Lib.pushTransform(w * 0.5F + x, y + 19.0F, 0.0F, e * 0.14F + 0.86F);

      for (int i = 3; i >= 1; i--) {
         Lib.fillRect(x - (i + i), y - (i + i) + 2.0F, w + i * 4.0F, i * 4.0F + 38.0F, i + 10.0F, new float[]{0.0F, 0.0F, 0.0F, v846 * 0.15F});
      }

      float pulse = ((float)Math.sin(Ui.S.time * 1.6F * (float) (Math.PI * 2)) * 0.5F + 0.5F) * 0.5F + 0.5F;

      for (int i = 3; i >= 1; i--) {
         float v = i * 3.0F;
         Lib.fillRect(x - v, y - v, w + v + v, v + v + 38.0F, v + 10.0F, a(Theme.accent(), 0.08F / i * v846 * pulse));
      }

      float[] sb = Theme.sidebar();
      Lib.fillRect(x, y, w, 38.0F, 10.0F, new float[]{sb[0], sb[1], sb[2], v846 * 0.95F});
      Lib.rect(x, y, w, 38.0F, 10.0F, false, a(Theme.e2850(), v846));
      float r = pulse * 1.5F + 4.0F;
      Lib.circleFilled(x + 14.0F, y + 19.0F, r + 3.0F, new float[]{Theme.e2210()[0], Theme.e2210()[1], Theme.e2210()[2], v846 * 0.6F * pulse});
      Lib.circleFilled(x + 14.0F, y + 19.0F, r, a(Theme.accent(), v846));
      Lib.textBoxEllipsis(msg, x + 26.0F, y, w - 36.0F, 38.0F, 3, a(Theme.text(), v846), false, true);
      Lib.popTransform();
   }

   public static void tooltipDraw(String text, float ax, float ay, float aw, float an) {
      if (!(an < 0.005F) && !text.isEmpty()) {
         float w = Math.max(aw, Lib.textSize(text, 4)[0] + 24.0F);
         float x = aw * 0.5F + ax - w * 0.5F;
         float y = ay - 28.0F - 8.0F;
         if (y < 38.0F) {
            y = ay + 24.0F + 8.0F;
         }

         float e = (float)Math.pow(an - 1.0F, 3.0) * 3.4F + 1.0F + (float)Math.pow(an - 1.0F, 2.0) * 2.4F;
         Lib.pushTransform(w * 0.5F + x, y + 14.0F, 0.0F, e * 0.1F + 0.9F);
         float y2 = y - (1.0F - e) * 6.0F;
         Lib.fillRect(x - 2.0F, y2 + 2.0F, w + 4.0F, 31.0F, 8.0F, new float[]{0.0F, 0.0F, 0.0F, an * 0.28F});
         Lib.fillRect(x, y2, w, 28.0F, 8.0F, a(Theme.hover(), an * 0.98F));
         Lib.strokeRect(x, y2, w, 28.0F, 8.0F, 1.0F, a(Theme.accent(), an));
         Lib.textBox(text, x + 12.0F, y2, w - 24.0F, 28.0F, 4, a(Theme.text(), an), true, true);
         Lib.popTransform();
      }
   }

   private static float dlgH() {
      return dlgMode == 1 ? 180.0F : 140.0F;
   }

   private static float[] dlgButtons() {
      float h = dlgH();
      float y = (700.0F - h) * 0.5F + h - 55.0F;
      if (dlgMode == 1) {
         return new float[]{370.0F, y, 175.0F, 35.0F, 555.0F, y, 175.0F, 35.0F};
      } else {
         return dlgMode == 2 ? new float[]{370.0F, y, 360.0F, 35.0F} : new float[0];
      }
   }

   private static void accentButton(float x, float y, float w, float h, boolean hot) {
      float[] ac = Theme.accent();
      float[] c;
      if (hot) {
         for (int i = 3; i >= 1; i--) {
            float v = i * 3.0F;
            Lib.fillRect(x - v, y - v, v + v + w, v + v + h, v + 6.0F, new float[]{ac[0], ac[1], ac[2], 0.1F / i});
         }

         c = ac;
      } else {
         c = new float[]{ac[0] * 0.85F, ac[1] * 0.85F, ac[2] * 0.85F, 1.0F};
      }

      Lib.fillRect(x, y, w, h, 6.0F, c);
   }

   public static void dialogDraw(float an) {
      if (!(an < 0.005F) || dlgMode != 0) {
         Lib.fillRect(0.0F, 0.0F, 1100.0F, 700.0F, 0.0F, new float[]{0.02F, 0.02F, 0.05F, an * 0.62F});
         if (dlgMode != 0) {
            float h = dlgH();
            float top = (700.0F - h) * 0.5F;
            float e = (float)Math.pow(an - 1.0F, 3.0) * 3.4F + 1.0F + (float)Math.pow(an - 1.0F, 2.0) * 2.4F;
            Lib.pushTransform(550.0F, h * 0.5F + top, 0.0F, e * 0.12F + 0.88F);

            for (int i = 0; i < 3; i++) {
               float k = i * 5.0F + 2.0F;
               Lib.fillRect(350.0F - k, i * 3.0F + 4.0F + top, k + k + 400.0F, k + h, k + 12.0F, new float[]{0.0F, 0.0F, 0.0F, (0.18F - i * 0.05F) * an});
            }

            float[] sb = Theme.sidebar();
            Lib.fillRect(350.0F, top, 400.0F, h, 12.0F, new float[]{sb[0], sb[1], sb[2], an * 0.97F});
            Lib.fillRect(358.0F, top + 0.5F, 384.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, an * 0.1F});
            Lib.strokeRect(350.0F, top, 400.0F, h, 12.0F, 1.0F, a(Theme.e2850(), an));
            Lib.textBoxEllipsis(dlgTitle, 370.0F, top + 20.0F, 360.0F, 30.0F, 5, Theme.text(), false, false);
            float lh = Lib.textSize("Ag", 3)[1] + 2.0F;
            int maxLines = lh <= 0.0F ? 1 : Math.max(1, (int)((h - 110.0F) / lh));
            ModulesPage.wrapped(dlgMsg, 370.0F, top + 55.0F, 360.0F, 3, Theme.muted(), maxLines);
            float[] b = dlgButtons();
            float[] white = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
            if (dlgMode == 1) {
               boolean cs = dlgSel == 1;
               Lib.fillRect(370.0F, b[1], 175.0F, 35.0F, 6.0F, new float[]{sb[0], sb[1], sb[2], cs ? 0.85F : 0.65F});
               Lib.strokeRect(370.0F, b[1], 175.0F, 35.0F, 6.0F, 1.0F, cs ? Theme.e2850() : Theme.e26C0());
               Lib.textBox("Cancel", 370.0F, b[1], 175.0F, 35.0F, 3, Theme.text(), true, true);
               accentButton(555.0F, b[1], 175.0F, 35.0F, dlgSel == 0);
               Lib.textBox("Confirm", 555.0F, b[1], 175.0F, 35.0F, 3, white, true, true);
            } else {
               accentButton(370.0F, b[1], 360.0F, 35.0F, dlgSel == 0);
               Lib.textBox("OK", 370.0F, b[1], 360.0F, 35.0F, 3, white, true, true);
            }

            Lib.popTransform();
         }
      }
   }
}
