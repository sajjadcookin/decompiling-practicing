package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.ui.bridge.Bridge;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DetailPage {
   public static final DetailPage.St D = new DetailPage.St();

   private DetailPage() {
   }

   static float clamp01(float v) {
      return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
   }

   public static void draw() {
      ModulesPage.St p = ModulesPage.P;
      float detail = p.detailT;
      if (!(detail <= 0.001F) && D.mod != null) {
         float px = Ui.S.sideW + 30.0F;
         float py = 152.0F;
         float pw = 1100.0F - Ui.S.sideW - 60.0F;
         float ph = 533.0F;
         float titleY = py + 20.0F;
         float descY = titleY + 32.0F;
         float lineY = descY + 40.0F;
         float listTop = lineY + 8.0F;
         float v9 = Lib.easeInOutQuad(detail);
         float v10 = (1.0F - Lib.easeInOutCubic(detail)) * 40.0F;
         float v11 = clamp01(Math.min(1.0F, (detail - 0.06F) / 0.94F));
         float v13 = (3.0F - (v11 + v11)) * (v11 * v11) * v9;
         float v14 = clamp01(Math.min(1.0F, (detail - 0.14F) / 0.86F));
         float v15 = (3.0F - (v14 + v14)) * (v14 * v14) * v9;
         Lib.pushClip(px, py, pw, ph);
         float x = px + v10;
         Lib.fillRect(px + 2.0F + v10, py + 6.0F, pw - 4.0F, ph - 6.0F, 12.0F, new float[]{0.0F, 0.0F, 0.0F, v9 * 0.28F});
         float[] sb = Theme.sidebar();
         Lib.fillRect(x, py, pw, ph, 12.0F, new float[]{sb[0], sb[1], sb[2], v9 * 0.78F});
         Lib.fillRect(px + 8.0F + v10, py + 0.5F, pw - 16.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, v9 * 0.08F});
         float[] b = Theme.e2850();
         Lib.strokeRect(x, py, pw, ph, 12.0F, 1.0F, new float[]{b[0], b[1], b[2], b[3] * v9});
         float textX = px + 20.0F + v10;
         float maxW = pw - 40.0F - 64.0F;
         String title = Lib.ellipsize(D.mod.name, 10, maxW);
         Lib.text(title, textX, titleY, 10, Lib.withAlpha(Theme.text(), v13));
         float tx = px + pw - 20.0F - 44.0F + v10;
         float ty = titleY + 1.0F;
         boolean hot = false;
         D.mod.toggleT = Lib.lerp(D.mod.toggleT < 0.0F ? (D.mod.enabled ? 1.0F : 0.0F) : D.mod.toggleT, D.mod.enabled ? 1.0F : 0.0F, Ui.S.dt * 10.0F);
         ModulesPage.toggle(tx, ty, D.mod.enabled, hot, D.mod.toggleT, v13);
         ModulesPage.wrapped(D.mod.desc, textX, descY, pw - 40.0F, 4, Lib.withAlpha(Theme.e38F0(), v15), 2);
         Lib.fillRect(textX, lineY, pw - 40.0F, 1.5F, 0.0F, new float[]{0.0F, 0.0F, 0.0F, v15 * 0.45F});
         Lib.fillRect(textX, lineY + 1.5F, pw - 40.0F, 2.0F, 0.0F, new float[]{0.0F, 0.0F, 0.0F, v15 * 0.22F});
         Lib.fillRect(textX, lineY + 3.5F, pw - 40.0F, 3.0F, 0.0F, new float[]{0.0F, 0.0F, 0.0F, v15 * 0.1F});
         Lib.popClip();
         Lib.pushClip(px, listTop, pw, py + ph - listTop);
         float oldA = Lib.gAlpha;
         Lib.gAlpha = clamp01(v9 * Lib.gAlpha);
         List<DetailPage.Setting> vis = new ArrayList<>();

         for (DetailPage.Setting s : D.settings) {
            if (s.visible && !s.name.equals("Enabled")) {
               vis.add(s);
            }
         }

         float y = listTop + 14.0F - D.scroll;

         for (int i = 0; i < vis.size(); i++) {
            DetailPage.Setting sx = vis.get(i);
            boolean rowHot = D.hoverRow == i;
            sx.hoverA = Lib.smooth(sx.hoverA, rowHot ? 1.0F : 0.0F, Ui.S.dt, 12.0F);
            if (sx.hoverA > 0.005F) {
               float v66 = (3.0F - (sx.hoverA + sx.hoverA)) * (sx.hoverA * sx.hoverA);
               if (v66 * 48.0F > 0.5F) {
                  float[] a = Theme.accent();
                  Lib.fillRect(x + 14.0F, (53.0F - v66 * 48.0F) * 0.5F + y, 2.0F, v66 * 48.0F, 0.0F, new float[]{a[0], a[1], a[2], v66 * 0.45F});
               }
            }

            if (Boolean.getBoolean("debugRows")) {
               System.out.println("row " + sx.name + " y=" + (y + Lib.oy) + " type=" + sx.type);
            }

            row(sx, x, y, pw, rowHot);
            if (i != vis.size() - 1) {
               Lib.fillRect(x + 20.0F, y + 54.0F - 1.0F, pw - 40.0F, 1.0F, 0.0F, new float[]{0.0F, 0.0F, 0.0F, 0.35F});
            }

            y += 54.0F;
         }

         Lib.gAlpha = oldA;
         Lib.popClip();
      }
   }

   static void row(DetailPage.Setting s, float a2, float a3, float a4, boolean hot) {
      float v12 = a4 + a2;
      float v13 = v12 - 20.0F;
      float v14 = a2 + 20.0F;
      float ctrl = 160.0F;
      switch (s.type) {
         case 0:
            ctrl = 248.0F;
            break;
         case 1:
            ctrl = 64.0F;
            break;
         case 2:
            ctrl = 76.0F;
            break;
         case 3:
         case 4:
         case 5:
            ctrl = 336.0F;
         case 6:
         case 7:
         default:
            break;
         case 8:
            ctrl = 260.0F;
      }

      float v16 = a4 - ctrl - 12.0F - 20.0F;
      boolean hasDesc = s.desc != null && !s.desc.isEmpty();
      float v19 = hasDesc ? a3 + 2.0F : a3 + 14.0F;
      if (!s.name.isEmpty() && v16 > 0.0F) {
         String nm = Lib.ellipsize(s.name, 10, v16);
         Lib.text(nm, v14, v19, 10, Theme.text());
      }

      if (hasDesc) {
         Lib.textBoxEllipsis(s.desc, v14, a3 + 30.0F, v16, 16.0F, 4, Theme.e38F0(), false, false);
      }

      switch (s.type) {
         case 0:
            keybind(s, v13, a3, hot);
            break;
         case 1:
            s.toggleT = Lib.lerp(s.toggleT < 0.0F ? (s.bval ? 1.0F : 0.0F) : s.toggleT, s.bval ? 1.0F : 0.0F, Ui.S.dt * 10.0F);
            settingToggle(v12 - 64.0F, a3 + 16.0F, s.bval, hot, s.toggleT);
            break;
         case 2:
            colorSwatch(v12 - 76.0F, a3 + 13.0F, 28.0F, s.color, hot, Input.cpShown == s ? Input.cpA : 0.0F);
            break;
         case 3:
            valueBox(v13, a3, String.format(Locale.ROOT, "%.2f", s.fval));
            slider(v13 - 308.0F, a3 + 17.0F, 200.0F, 20.0F, s.fval, s.fmin, s.fmax, hot, false);
            break;
         case 4:
            valueBox(v13, a3, String.format(Locale.ROOT, "%d", s.ival));
            slider(v13 - 308.0F, a3 + 17.0F, 200.0F, 20.0F, s.ival, s.imin, s.imax, hot, false);
            break;
         case 5:
            rangeRow(s, v13, a3, hot);
            break;
         case 6:
            dropdown(v12 - 160.0F, a3 + 13.0F, 140.0F, s.sval, 0.0F, Input.ddShown == s ? Input.ddA : 0.0F, 28.0F);
            break;
         case 7:
            WidgetsPage.multiSelectRow(s, v12 - 160.0F, a3 + 13.0F, hot);
            break;
         case 8:
            WidgetsPage.textFieldRow(s, v13 - 240.0F, a3 + 13.0F, hot);
      }
   }

   static void valueBox(float v13, float a3, String text) {
      Lib.fillRect(v13 - 96.0F, a3 + 15.0F, 96.0F, 24.0F, 4.0F, Theme.surface());
      Lib.strokeRect(v13 - 96.0F, a3 + 15.0F, 96.0F, 24.0F, 4.0F, 1.0F, Theme.e26C0());
      int font = Lib.textSize(text, 3)[0] > 80.0F ? 4 : 3;
      float[] sz = Lib.textSize(text, font);
      Lib.text(text, (96.0F - sz[0]) * 0.5F + (v13 - 96.0F), (24.0F - sz[1]) * 0.5F + (a3 + 15.0F), font, Theme.text());
   }

   static void rangeRow(DetailPage.Setting s, float v13, float a3, boolean hot) {
      String txt = String.format(Locale.ROOT, "%.1f – %.1f", s.lo, s.hi);
      if (Lib.textSize(txt, 4)[0] > 80.0F) {
         txt = String.format(Locale.ROOT, "%.0f – %.0f", s.lo, s.hi);
      }

      Lib.fillRect(v13 - 96.0F, a3 + 15.0F, 96.0F, 24.0F, 4.0F, Theme.surface());
      Lib.strokeRect(v13 - 96.0F, a3 + 15.0F, 96.0F, 24.0F, 4.0F, 1.0F, Theme.e26C0());
      float[] sz = Lib.textSize(txt, 4);
      Lib.text(txt, (96.0F - sz[0]) * 0.5F + (v13 - 96.0F), (24.0F - sz[1]) * 0.5F + (a3 + 15.0F), 4, Theme.text());
      float v73 = v13 - 308.0F;
      float v74 = a3 + 17.0F + 10.0F;
      Lib.fillRect(v73, v74 - 3.0F, 200.0F, 6.0F, 3.0F, new float[]{1.0F, 1.0F, 1.0F, 0.1F});
      float span = s.rmax - s.rmin;
      if (!(span > 0.0F)) {
         span = 1.0F;
      }

      float a = Math.min(1.0F, (s.lo - s.rmin) / span);
      if (a < 0.0F) {
         a = 0.0F;
      }

      float bb = Math.min(1.0F, (s.hi - s.rmin) / span);
      if (bb < 0.0F) {
         bb = 0.0F;
      }

      float x1 = a * 200.0F + v73;
      float x2 = bb * 200.0F + v73;
      Lib.fillRect(x1, v74 - 3.0F, x2 - x1, 6.0F, 3.0F, Theme.accent());
      knob(x1, v74, hot, false);
      knob(x2, v74, hot, false);
   }

   static void knob(float cx, float cy, boolean hot, boolean drag) {
      float r = drag ? 8.0F : (hot ? 7.0F : 6.0F);
      float[] g = Theme.e2210();
      if (drag || hot) {
         int i = 0;

         while (i < 3) {
            float rr = i + (r + 1.0F);
            i++;
            Lib.circleFilled(cx, cy, rr, new float[]{g[0], g[1], g[2], 0.25F / i});
         }
      }

      Lib.circleFilled(cx, cy, r, Theme.accent());
      Lib.circleFilled(cx, cy, r - 3.0F, Theme.accent());
   }

   static void slider(float x, float y, float w, float h, float val, float min, float max, boolean hot, boolean drag) {
      float cy = h * 0.5F + y;
      Lib.fillRect(x, cy - 3.0F, w, 6.0F, 3.0F, new float[]{1.0F, 1.0F, 1.0F, 0.1F});
      float t = max > min ? Math.min(1.0F, (val - min) / (max - min)) : 0.0F;
      if (!(t >= 0.0F)) {
         t = 0.0F;
      }

      float fw = t * w;
      Lib.fillRect(x, cy - 3.0F, fw, 6.0F, 3.0F, Theme.accent());
      knob(fw + x, cy, hot, drag);
   }

   static void settingToggle(float x, float y, boolean on, boolean hot, float t) {
      float v10 = (float)(Math.pow(t - 1.0F, 3.0) * 2.70158F) + 1.0F;
      v10 += (float)(Math.pow(t - 1.0F, 2.0) * 1.70158F);
      float[] c = Lib.lerp(Theme.e2B70(), Theme.e2D00(), t);
      if (hot) {
         c[0] = Math.min(c[0] * 1.15F, 1.0F);
         c[1] = Math.min(c[1] * 1.15F, 1.0F);
         c[2] = Math.min(c[2] * 1.15F, 1.0F);
      }

      Lib.fillRect(x, y, 44.0F, 22.0F, 11.0F, c);
      if (t > 0.1F) {
         float[] g = Theme.e2210();
         Lib.fillRect(x - 1.0F, y - 1.0F, 46.0F, 24.0F, 12.0F, new float[]{g[0], g[1], g[2], t * 0.2F});
      }

      Lib.strokeRect(x, y, 44.0F, 22.0F, 11.0F, 1.0F, Theme.e26C0());
      float x0 = x + 11.0F + 2.0F;
      float cx = (x + 44.0F - 11.0F - 2.0F - x0) * v10 + x0;
      Lib.circleFilled(cx, y + 11.0F, (hot ? 1.15F : 1.0F) * 8.0F, new float[]{1.0F, 1.0F, 1.0F, 1.0F});
   }

   static void colorSwatch(float a1, float a2, float a3, float[] col, boolean hot, float a6) {
      float v8 = a6 * 0.02F + 1.0F;
      float v9 = (a3 * v8 - a3) * 0.5F;
      float v10 = (v8 * (a3 + 28.0F) - (a3 + 28.0F)) * 0.5F;
      float v11 = a2 - v9;
      float v12 = a1 - v10;
      float v13 = v9 + v9 + a3;
      float v14 = v10 + v10 + (a3 + 28.0F);
      Lib.fillRect(v12, v11, v14, v13, 4.0F, Lib.lerp(Theme.surface(), Theme.hover(), a6));
      Lib.strokeRect(v12, v11, v14, v13, 4.0F, 1.0F, Lib.lerp(Theme.e26C0(), Theme.accent(), a6));
      float v26 = a3 - 8.0F;
      float v27 = a1 + 4.0F;
      float v28 = a2 + 4.0F;
      Lib.fillRect(v27, v28, v26, v26, 3.0F, new float[]{0.3F, 0.3F, 0.3F, 1.0F});
      int v30 = (int)v26;

      for (int v29 = 0; v29 < v30; v29 += 4) {
         for (int i = 0; i < v30; i += 4) {
            if (((v29 >>> 2) + (i >>> 2) & 1) == 0) {
               float v32 = v29 + v27;
               float v33 = Math.min(v32 + 4.0F, v27 + v26);
               float v34 = i + v28;
               float v35 = Math.min(v34 + 4.0F, v28 + v26);
               Lib.fillRect(v32, v34, v33 - v32, v35 - v34, 0.0F, new float[]{0.5F, 0.5F, 0.5F, 1.0F});
            }
         }
      }

      Lib.fillRect(v27, v28, v26, v26, 1.0F, col);
      Lib.strokeRect(v27, v28, v26, v26, 1.0F, 1.0F, Theme.e26C0());
      float[] cc = hot ? Theme.accent() : Theme.muted();
      float v38 = a3 * 0.5F + a2;
      float v39 = a1 + (a3 + 28.0F) - 10.0F;
      Lib.line(v39 - 3.0F, v38 - 2.0F, v39, v38 + 2.0F, 1.5F, cc);
      Lib.line(v39 + 3.0F, v38 - 2.0F, v39, v38 + 2.0F, 1.5F, cc);
   }

   static void dropdown(float a1, float a2, float a3, String label, float hover, float open, float a8) {
      float v11 = ((hover * 0.01F + 1.0F) * a3 - a3) * 0.5F;
      float v12 = v11 + v11;
      float v13 = a1 - v11;
      float v14 = v12 + a3;
      Lib.fillRect(v13, a2, v14, a8, 4.0F, Lib.lerp(Theme.surface(), Theme.hover(), hover));
      float v21 = Math.max(hover, open);
      Lib.strokeRect(v13, a2, v14, a8, 4.0F, 1.0F, Lib.lerp(Theme.e26C0(), Theme.accent(), v21));
      Lib.textBoxEllipsis(label, a1 + 8.0F - v11, a2 + 2.0F, a3 - 36.0F + v12, a8 - 4.0F, 3, Theme.text(), false, true);
      float[] cc = Lib.lerp(Theme.muted(), Theme.accent(), hover);
      float v33 = a1 + a3 - 12.0F + v11;
      float v34 = a8 * 0.5F + a2;
      float c = (float)Math.cos(open * 3.14159F);
      float sn = (float)Math.sin(open * 3.14159F);
      float v42 = c + c + sn * 0.0F + v34;
      float v43 = c * 0.0F - (sn + sn) + v33;
      float v39 = sn * -2.0F;
      float v40 = c * 3.0F - v39;
      float v41 = sn * 3.0F + c * -2.0F;
      Lib.line(c * -3.0F - v39 + v33, c * -2.0F - sn * 3.0F + v34, v43, v42, 1.5F, cc);
      Lib.line(v43, v42, v40 + v33, v41 + v34, 1.5F, cc);
   }

   static void keybind(DetailPage.Setting s, float v13, float a3, boolean hot) {
      String label = s.key == 0 ? "None" : keyName(s.key);
      float v94 = a3 + 13.0F;
      float v95 = v13 - 228.0F;
      boolean disabled = s.key == 0;
      modePill(v95, v94, 96.0F, 28.0F, s.toggleMode, 0.0F, 0.0F, disabled, false);
      float bx = v13 - 120.0F;
      Lib.fillRect(bx, v94, 120.0F, 28.0F, 4.0F, Theme.surface());
      Lib.strokeRect(bx, v94, 120.0F, 28.0F, 4.0F, 1.0F, Theme.e26C0());
      Lib.textBoxEllipsis(label, bx + 8.0F, v94 + 2.0F, 104.0F, 24.0F, 4, Theme.text(), true, true);
   }

   static void modePill(float a1, float a2, float a3, float a4, boolean toggleSel, float hl, float hr, boolean dim, boolean pressed) {
      float v13 = a3 * 0.5F;
      float v14 = a4 * 0.5F;
      float v15 = dim ? 0.4F : 1.0F;
      float[] sf = Theme.surface();
      Lib.fillRect(a1, a2, a3, a4, v14, new float[]{sf[0], sf[1], sf[2], sf[3] * v15});
      if (!dim) {
         float[] ac = Theme.accent();
         if (toggleSel) {
            if (!pressed) {
               Lib.fillRect(a1 + v13, a2, v13, a4, v14, ac);
            }
         } else {
            Lib.fillRect(a1, a2, v13, a4, v14, ac);
         }
      }

      float[] bd = Theme.e26C0();
      float[] bdd = new float[]{bd[0], bd[1], bd[2], bd[3] * v15};
      Lib.line(a1 + v13, a2 + 3.0F, a1 + v13, a2 + a4 - 3.0F, 1.0F, bdd);
      Lib.strokeRect(a1, a2, a3, a4, v14, 1.0F, bdd);
      float[] holdC;
      float[] togC;
      if (toggleSel) {
         holdC = (float[])Theme.muted().clone();
         togC = (float[])Theme.text().clone();
      } else {
         holdC = (float[])Theme.text().clone();
         togC = (float[])Theme.muted().clone();
      }

      holdC[3] *= v15;
      togC[3] *= pressed ? v15 * 0.4F : v15;
      float[] hs = Lib.textSize("Hold", 4);
      Lib.text("Hold", (v13 - hs[0]) * 0.5F + a1, (a4 - hs[1]) * 0.5F + a2, 4, holdC);
      float[] ts = Lib.textSize("Toggle", 4);
      Lib.text("Toggle", (v13 - ts[0]) * 0.5F + (a1 + v13), (a4 - ts[1]) * 0.5F + a2, 4, togC);
   }

   static String keyName(int k) {
      if (k >= 65 && k <= 90) {
         return String.valueOf((char)k);
      } else if (k >= 48 && k <= 57) {
         return String.valueOf((char)k);
      } else {
         switch (k) {
            case 32:
               return "Space";
            case 9997:
               return "MMB";
            case 9998:
               return "RMB";
            case 9999:
               return "LMB";
            default:
               return "Key " + k;
         }
      }
   }

   public static final class Setting {
      public String name = "";
      public String desc = "";
      public int type;
      public boolean visible = true;
      public boolean bval;
      public int key;
      public boolean toggleMode;
      public float fval;
      public float fmin;
      public float fmax;
      public int ival;
      public int imin;
      public int imax;
      public float lo;
      public float hi;
      public float rmin;
      public float rmax;
      public String sval = "";
      public String[] opts = new String[0];
      public float[] color = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
      public Bridge.LiveSetting live;
      public float a36;
      public float a40;
      public float hoverA;
      public float tipA;
      public float toggleT = -1.0F;
   }

   public static final class St {
      public ModulesPage.Mod mod;
      public List<DetailPage.Setting> settings = new ArrayList<>();
      public float scroll;
      public int hoverRow = Integer.getInteger("hoverRow", -1);
      public String title;
   }
}
