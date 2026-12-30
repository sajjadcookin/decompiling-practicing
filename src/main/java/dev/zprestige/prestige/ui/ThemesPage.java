package dev.zprestige.prestige.ui;

public final class ThemesPage {
   public static float scroll;
   public static float enterB = Float.parseFloat(System.getProperty("enterB", "1"));
   public static int hover = -1;
   public static float[] hoverA = new float[64];
   public static float[] selA = new float[64];
   public static float[] pressA = new float[64];

   private ThemesPage() {
   }

   static float stagger(float a1, int idx, float a3, float a4) {
      float v4 = idx * a3;
      if (a4 <= v4) {
         v4 = a4;
      }

      float v6 = 1.0F - v4;
      if (v6 <= 0.01F) {
         v6 = 0.01F;
      }

      float v7 = (a1 - v4) / v6;
      float v8 = v7 > 1.0F ? 1.0F : (v7 >= 0.0F ? v7 : 0.0F);
      return 1.0F - (float)Math.pow(1.0F - v8, 3.0);
   }

   public static void draw() {
      float v108 = Ui.S.sideW + 30.0F;
      float v107 = Ui.S.sideW;
      float v883 = 1100.0F - Ui.S.sideW;
      float v336 = 1000.0F - v108;
      Lib.textBox("Themes", v108, 30.0F, v336, 35.0F, 8, Theme.text(), false, false);
      Lib.textBox("Menu accent and colors", v108, 65.0F, v336, 20.0F, 3, Theme.muted(), false, false);
      Lib.pushClip(v107, 105.0F, v883, 580.0F);
      float v337 = 110.0F - scroll;
      float v338 = Lib.easeOutCubic(enterB);

      for (int jj = 0; jj < Theme.NAMES.length; jj++) {
         float x = jj % 3 * 260.0F + v108;
         float y = jj / 3 * 140.0F + v337;
         if (y + 120.0F >= 30.0F && y <= 700.0F) {
            float v342 = stagger(v338, jj, 0.05F, 0.6F);
            float y2 = (1.0F - v342) * 26.0F + y;
            boolean sel = jj == Theme.active;
            boolean hov = jj == hover;
            Lib.pushTransform(x + 120.0F, y2 + 60.0F, 0.0F, v342 * 0.05F + 0.95F);
            card(jj, x, y2, sel, hov);
            Lib.popTransform();
         }
      }

      Lib.popClip();
   }

   static void card(int idx, float a2, float a3, boolean sel, boolean hov) {
      float dt = Ui.S.dt;
      hoverA[idx] = Lib.lerp(hoverA[idx], hov ? 1.0F : 0.0F, dt * 12.0F);
      selA[idx] = Lib.lerp(selA[idx], sel ? 1.0F : 0.0F, dt * 12.0F);
      pressA[idx] = Lib.lerp(pressA[idx], hov && ModulesPage.P.mouseDown ? 1.0F : 0.0F, dt * 30.0F);
      if (Lib.STEADY) {
         hoverA[idx] = hov ? 1.0F : 0.0F;
         selA[idx] = sel ? 1.0F : 0.0F;
         pressA[idx] = 0.0F;
      }

      float h = hoverA[idx];
      float s = selA[idx];
      float p = pressA[idx];
      float v19 = h * 0.02F + 1.0F - p * 0.03F;
      float v20 = (v19 * 240.0F - 240.0F) * 0.5F;
      float v21 = (v19 * 120.0F - 120.0F) * 0.5F;
      float v22 = a2 - v20;
      float v23 = a3 - v21;
      float v24 = v20 + v20 + 240.0F;
      float v25 = v21 + v21 + 120.0F;
      Lib.fillRect(v22 + 1.0F, s + s + (v23 + 5.0F), v24 - 2.0F, v25, 11.0F, new float[]{0.0F, 0.0F, 0.0F, s * 0.12F + 0.2F});
      if (s > 0.01F) {
         Lib.fillRect(v22 - 10.0F, v23 - 6.0F, v24 + 20.0F, v25 + 16.0F, 18.0F, new float[]{0.0F, 0.0F, 0.0F, s * 0.1F});
         float[] a = Theme.accent();
         Lib.fillRect(v22 - 3.0F, v23 - 3.0F, v24 + 6.0F, v25 + 6.0F, 13.0F, new float[]{a[0], a[1], a[2], s * 0.05F});
      }

      float[] c30 = Theme.sidebar();
      float[] c31 = Theme.accent();
      float v34 = Math.max(s * 1.5F, h) * 0.1F;
      float al = Math.max(h, s) * 0.1F + c30[3];
      float[] fill = new float[]{(c31[0] - c30[0]) * v34 + c30[0], (c31[1] - c30[1]) * v34 + c30[1], (c31[2] - c30[2]) * v34 + c30[2], al};
      Lib.fillRect(v22, v23, v24, v25, 10.0F, fill);
      Lib.fillRect(v22 + 6.0F, v23 + 0.5F, v24 - 12.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, 0.0863F});
      float[] bd = Lib.lerp(Theme.e26C0(), Theme.e2850(), h);
      bd = Lib.lerp(bd, Theme.e29E0(), s);
      Lib.strokeRect(v22, v23, v24, v25, 10.0F, 1.0F, bd);
      float v55 = a3 + 12.0F;
      float[][] sw = new float[][]{Theme.slotOf(idx, 4), Theme.slotOf(idx, 6), Theme.slotOf(idx, 9), Theme.slotOf(idx, 10), Theme.slotOf(idx, 14)};

      for (int i = 0; i < 5; i++) {
         float xx = i * 43.2F + (a2 + 12.0F);
         if (i == 0) {
            Lib.fillRectFlags(xx, v55, 43.2F, 36.0F, 6.0F, 80, sw[i]);
         } else if (i == 4) {
            Lib.fillRectFlags(xx, v55, 43.2F, 36.0F, 6.0F, 160, sw[i]);
         } else {
            Lib.fillRect(xx, v55, 43.2F, 36.0F, 0.0F, sw[i]);
         }
      }

      float[] gs = Lib.textSize("GLASS", 4);
      float v66 = gs[0] + 10.0F;
      float v67 = a2 + 240.0F - 12.0F - v66 - 6.0F;
      float v68 = v55 + 11.0F;
      float[] acc = Theme.slotOf(idx, 9);
      Lib.fillRect(v67, v68, v66, 14.0F, 3.0F, new float[]{acc[0], acc[1], acc[2], 0.22F});
      Lib.textBox("GLASS", v67, v68, v66, 14.0F, 4, Theme.slotOf(idx, 27), true, true);
      Lib.textBoxEllipsis(Theme.NAMES[idx], a2 + 12.0F, a3 + 36.0F + 20.0F, 216.0F, 22.0F, 5, Theme.text(), false, false);
      ModulesPage.wrapped(Theme.DESCS[idx], a2 + 12.0F, a3 + 36.0F + 42.0F, 216.0F, 4, Theme.muted(), 2);
      if (s > 0.01F) {
         float v76 = a2 + 240.0F - 28.0F;
         float v77 = a3 + 52.0F;
         float v79 = (float)(Math.pow(s - 1.0F, 3.0) * 4.0 + 1.0 + Math.pow(s - 1.0F, 2.0) * 3.0) * 10.0F;
         float[] g = Theme.e2210();
         float pulse = (((float)Math.sin(Ui.S.time * 1.2F * (float) (Math.PI * 2) + v76 * 0.05F) * 0.5F + 0.5F) * 0.25F + 0.75F) * (s * 0.4F);
         Lib.circleFilled(v76, v77, v79 + 4.0F, new float[]{g[0], g[1], g[2], pulse});
         float[] a = Theme.accent();
         Lib.circleFilled(v76, v77, v79, new float[]{a[0], a[1], a[2], a[3] * s});
         float v88 = Math.min(s * 1.4F, 1.0F);
         float v89 = (float)Math.pow(1.0F - v88, 3.0);
         float ca = 1.0F - v89;
         float v90 = (1.0F - v89) * 13.46F;
         float v91 = Math.min(v90 / 4.24F, 1.0F);
         float[] wc = new float[]{1.0F, 1.0F, 1.0F, ca};
         Lib.line(v76 - 4.0F, v77, v76 - 4.0F + v91 * 3.0F, v91 * 3.0F + v77, 2.0F, wc);
         if (v90 > 4.24F) {
            float v95 = Math.min((v90 - 4.24F) / 9.22F, 1.0F);
            float v96 = v77 + 3.0F;
            float v97 = v76 - 1.0F;
            Lib.line(v97, v96, v95 * 6.0F + v97, v96 - v95 * 7.0F, 2.0F, wc);
         }
      }
   }
}
