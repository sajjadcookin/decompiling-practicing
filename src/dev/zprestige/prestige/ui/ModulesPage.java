package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.ui.bridge.Bridge;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class ModulesPage {
   public static final String[] GAMEMODES = new String[]{"Crystal", "Mace", "Sword", "Spear", "UHC", "Cart"};
   public static final ModulesPage.St P = new ModulesPage.St();

   private ModulesPage() {
   }

   static float sideW() {
      return Ui.S.sideW;
   }

   static List<ModulesPage.Mod> visible(String[] catNames) {
      List<ModulesPage.Mod> out = new ArrayList<>();
      String c = catNames[P.cat];

      for (ModulesPage.Mod m : P.mods) {
         if (m.category.equals(c)) {
            out.add(m);
         }
      }

      return out;
   }

   public static void draw(String[] catNames) {
      float v108 = sideW() + 30.0F;
      float v883 = 1100.0F - sideW();
      String title = P.gamemodes && P.gamemode <= 5 ? GAMEMODES[P.gamemode] : catNames[P.cat];
      boolean gm = P.gamemodes;
      List<int[]> ents = gm ? Input.entries() : null;
      List<ModulesPage.Mod> list = visible(catNames);
      if (gm) {
         list = new ArrayList<>();

         for (int[] e : ents) {
            list.add(Input.mod(e[0], e[1]));
         }

         list.removeIf(Objects::isNull);
      }

      float titleMax = 760.0F - v108 - Lib.textSize(" Modules", 8)[0] - 12.0F;
      String t = Lib.ellipsize(title, 9, titleMax);
      float[] ts = Lib.textSize(t, 9);
      Lib.text(t, v108, 30.0F, 9, Theme.secondary());
      Lib.text(" Modules", ts[0] + v108, 30.0F, 8, Theme.text());
      int enabled = 0;

      for (ModulesPage.Mod m : list) {
         if (m.enabled) {
            enabled++;
         }
      }

      Lib.text(String.format(Locale.ROOT, "%d modules · %d enabled", list.size(), enabled), v108, ts[1] + 30.0F + 4.0F, 3, Theme.muted());
      float detail = P.detailT;
      float bx = v108 + 4.0F;
      float by = 104.0F;
      float bw = Lib.textSize("Gamemodes", 3)[0] + 28.0F;
      float bh = 24.0F;
      float g = (1.0F - detail) * P.gamemodeAnim;
      float[] c1 = Lib.lerp(Theme.e31C0(), Theme.e3750(), g);
      c1 = Lib.lerp(c1, Theme.e3750(), P.gmBtnHover * 0.4F);
      Lib.rect(bx, by, bw, bh, bh * 0.5F, true, c1);
      float hv = Math.max(g, P.gmBtnHover * 0.6F);
      Lib.rect(bx, by, bw, bh, bh * 0.5F, false, Lib.lerp(Theme.e26C0(), Theme.border(), hv));
      float[] tc = Lib.lerp(Theme.muted(), Theme.text(), Math.max(g, P.gmBtnHover * 0.7F));
      if (detail < 0.999F) {
         Lib.textBox("Gamemodes", bx, by, bw, bh, 3, Lib.withAlpha(tc, 1.0F - detail), true, true);
      }

      if (detail > 0.001F) {
         float[] tcb = Lib.lerp(Theme.muted(), Theme.text(), Math.max(g, P.gmBtnHover * 0.7F));
         float[] bc = new float[]{tcb[0], tcb[1], tcb[2], tcb[3] * detail};
         float tw = Lib.textSize("Back", 3)[0];
         float v154 = (bw - (tw + 16.0F)) * 0.5F + bx;
         chevron(v154 + 5.0F - P.gmBtnHover * 3.0F, bh * 0.5F + by, 10.0F, bc, 0.5F);
         float v156 = v154 + 16.0F;
         Lib.textBox("Back", v156, by, bw - (v156 - bx), bh, 3, bc, false, true);
      }

      WidgetsPage.gamemodeStrip(P.gamemodeAnim, P.detailT, Input.modeSel, Input.modeHover);
      if (detail < 0.999F) {
         float oldA = Lib.gAlpha;
         Lib.gAlpha = (1.0F - detail) * Lib.gAlpha;
         float vx = v108 + (v883 - 60.0F) - 68.0F - 4.0F;
         float vy = 104.0F;
         Lib.rect(vx, vy, 68.0F, 24.0F, 12.0F, true, Theme.e31C0());

         for (int i = 0; i < 2; i++) {
            if (P.viewHover[i] > 0.01F) {
               Lib.rect(i * 34.0F + vx + 2.0F, vy + 2.0F, 30.0F, 20.0F, 10.0F, true, Lib.lerp(Theme.e31C0(), Theme.e3750(), P.viewHover[i] * 0.4F));
            }
         }

         Lib.rect(34.0F * P.viewAnim + vx + 2.0F, vy + 2.0F, 30.0F, 20.0F, 10.0F, true, Theme.e3750());
         float hmax = Math.max(P.viewHover[0], P.viewHover[1]);
         Lib.rect(vx, vy, 68.0F, 24.0F, 12.0F, false, Lib.lerp(Theme.e26C0(), Theme.border(), hmax * 0.6F));

         for (int ix = 0; ix < 2; ix++) {
            float d = Math.abs(P.viewAnim - ix);
            float s = d <= 1.0F ? 1.0F - d : 0.0F;
            float k = Math.max(s, P.viewHover[ix] * 0.7F);
            float[] ic = Lib.lerp(Theme.muted(), Theme.text(), k);
            float cx = vx + 34.0F * ix + 17.0F;
            float cy = 12.0F + vy;
            float x0 = cx - 6.0F;
            float y0 = cy - 6.0F;
            if (ix == 0) {
               Lib.fillRect(x0, y0, 12.0F, 2.0F, 0.0F, ic);
               Lib.fillRect(x0, cy - 1.0F, 12.0F, 2.0F, 0.0F, ic);
               Lib.fillRect(x0, cy + 4.0F, 12.0F, 2.0F, 0.0F, ic);
            } else {
               Lib.rect(x0, y0, 5.0F, 5.0F, 1.0F, true, ic);
               Lib.rect(cx + 1.0F, cy - 6.0F, 5.0F, 5.0F, 1.0F, true, ic);
               Lib.rect(x0, cy + 1.0F, 5.0F, 5.0F, 1.0F, true, ic);
               Lib.rect(cx + 1.0F, cy + 1.0F, 5.0F, 5.0F, 1.0F, true, ic);
            }
         }

         Lib.gAlpha = oldA;
      }

      Lib.pushClip(sideW(), 147.0F, v883, 538.0F);
      float cardH = P.grid ? 120.0F : 75.0F;
      float wFull = 1100.0F - sideW() - 60.0F;
      float wCol = (wFull - 20.0F) / 3.0F;
      float y0 = 152.0F - P.scroll;
      float v208 = 1.0F - Lib.easeInOutQuad(P.detailT);
      float v885 = -Lib.easeInOutCubic(P.detailT) * 40.0F;
      if (gm && P.detailT < 0.999F) {
         Input.Layout L = Input.layout(ents);

         for (int ixx = 0; ixx < ents.size(); ixx++) {
            ModulesPage.Mod mx = Input.mod(ents.get(ixx)[0], ents.get(ixx)[1]);
            if (mx != null) {
               float[] r = L.r[ixx];
               if (L.hdr[ixx] >= 0.0F) {
                  Lib.text(
                     Ui.CATS[((int[])ents.get(ixx))[0]], v108 + v885, L.hdr[ixx] + 2.0F, 5, Lib.withAlpha(Theme.muted(), v208 * Lib.easeOutCubic(P.enterA))
                  );
               }

               card(mx, ixx, r[0], r[1], r[2], r[3], v208, v885, v108);
            }
         }

         list = new ArrayList<>();
      }

      for (int ixxx = 0; ixxx < list.size() && P.detailT < 0.999F; ixxx++) {
         ModulesPage.Mod mx = list.get(ixxx);
         float lx;
         float ly;
         float lw;
         if (P.grid) {
            lx = v108 + ixxx % 3 * (wCol + 10.0F);
            ly = y0 + ixxx / 3 * (cardH + 10.0F);
            lw = wCol;
         } else {
            lx = v108;
            ly = y0 + ixxx * (cardH + 10.0F);
            lw = wFull;
         }

         card(mx, ixxx, lx, ly, lw, cardH, v208, v885, v108);
      }

      Lib.popClip();
      DetailPage.draw();
   }

   private static float clamp01(float v) {
      return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
   }

   private static void card(ModulesPage.Mod m, int i, float lx, float ly, float lw, float lh, float v208, float v885, float v108) {
      boolean hovered = P.hoverCard == i;
      m.hoverLift = Lib.lerp(m.hoverLift, hovered ? 1.0F : 0.0F, Ui.S.dt * 12.0F);
      m.glow = Lib.lerp(m.glow, m.enabled ? 0.3F : 0.0F, Ui.S.dt * 8.0F);
      m.press = Lib.lerp(m.press, hovered && P.mouseDown ? 1.0F : 0.0F, Ui.S.dt * 30.0F);
      float stag = Math.min(i * 0.08F, 0.85F);
      float den = Math.max(1.0F - stag, 0.01F);
      float tA = clamp01((P.enterA - stag) / den);
      float tB = clamp01((P.enterB - stag) / den);
      float v241 = Lib.easeOutCubic(tA) * v208;
      float tB2 = Math.min(tB * 1.1F, 1.0F);
      float v243 = Lib.easeOutBack(tB2);
      float x = (1.0F - v243) * 50.0F + v885 + lx;
      float y = ly - (m.hoverLift + m.hoverLift - m.press * 3.0F);
      float glowK = Math.min(m.glow / 0.3F, 1.0F);
      Lib.rect(x + 1.0F, y + 6.0F, lw - 2.0F, lh, 12.0F, true, new float[]{0.0F, 0.0F, 0.0F, v241 * 0.2F});
      float[] sb = Theme.sidebar();
      float[] ac = Theme.accent();
      float k = glowK * 0.07F;
      float[] fill = new float[]{(ac[0] - sb[0]) * k + sb[0], (ac[1] - sb[1]) * k + sb[1], (ac[2] - sb[2]) * k + sb[2], (m.hoverLift * 0.04F + sb[3]) * v241};
      Lib.rect(x, y, lw, lh, 10.0F, true, fill);
      Lib.fillRect(x + 6.0F, y + 0.5F, lw - 12.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, v241 * 0.07F});
      float[] bd = Lib.lerp(Theme.e26C0(), Theme.e2850(), Math.max(m.hoverLift, glowK));
      Lib.rect(x, y, lw, lh, 10.0F, false, Lib.withAlpha(bd, v241));
      if (m.glow > 0.01F) {
         float v259 = (3.0F - (glowK + glowK)) * (glowK * glowK);
         float v260 = v259 * v241;
         float v261 = (lh - 24.0F) * v259;
         float v262 = (lh - 24.0F) * 0.5F + (y + 12.0F) - v261 * 0.5F;
         if (v261 > 0.5F) {
            float v264 = x + 2.0F;

            for (int n = 3; n >= 1; n--) {
               float e = n + n;
               float[] a = Theme.accent();
               Lib.rect(v264 - e, v262 - e, e + e + 2.0F, e + e + v261, e + 1.0F, true, new float[]{a[0], a[1], a[2], 0.16F / n * v260});
            }

            float[] a = Theme.accent();
            Lib.rect(v264, v262, 2.0F, v261, 1.0F, true, new float[]{a[0], a[1], a[2], v260});
         }
      }

      float chevX;
      float chevY;
      if (P.grid) {
         Lib.textBoxEllipsis(m.name, x + 20.0F, y + 14.0F, lw - 84.0F, 24.0F, 10, Lib.withAlpha(Theme.text(), v241), false, false);
         wrapped(m.desc, x + 20.0F, y + 46.0F, lw - 40.0F, 4, Lib.withAlpha(Theme.e38F0(), v241), 2);
         chevX = x + lw - 28.0F;
         chevY = y + 96.0F;
      } else {
         float v272 = Math.min(lw - 110.0F, 200.0F);
         String nm = Lib.ellipsize(m.name, 10, v272);
         Lib.textBox(nm, x + 20.0F, y + 18.0F, v272, 24.0F, 10, Lib.withAlpha(Theme.text(), v241), false, false);
         Lib.textBoxEllipsis(m.desc, x + 20.0F, y + 44.0F, lw - 140.0F, 16.0F, 4, Lib.withAlpha(Theme.e38F0(), v241), false, false);
         chevX = x + lw - 85.0F;
         chevY = y + 38.0F;
      }

      boolean chevHot = hovered && P.mx >= chevX - 15.0F && chevX + 15.0F >= P.mx && P.my >= chevY - 15.0F && chevY + 15.0F >= P.my;
      chevron(chevX, chevY, 10.0F, Lib.withAlpha(chevHot ? Theme.accent() : Theme.muted(), v241), -0.5F);
      float tx = x + lw - 60.0F;
      float ty = y + (P.grid ? 14.0F : 30.0F);
      boolean tHot = hovered && P.mx >= tx && tx + 44.0F >= P.mx && P.my >= ty && ty + 24.0F >= P.my;
      m.toggleT = Lib.lerp(m.toggleT < 0.0F ? (m.enabled ? 1.0F : 0.0F) : m.toggleT, m.enabled ? 1.0F : 0.0F, Ui.S.dt * 10.0F);
      toggle(tx, ty, m.enabled, tHot, m.toggleT, v241);
   }

   static void wrapped(String s, float x, float y, float maxW, int font, float[] c, int maxLines) {
      if (s != null && !s.isEmpty()) {
         String[] words = s.split(" ");
         StringBuilder line = new StringBuilder();
         int lines = 0;
         float lh = Lib.FONT_SIZE[font] + 2.0F;

         for (int i = 0; i < words.length; i++) {
            String trial = line.length() == 0 ? words[i] : line + " " + words[i];
            if (Lib.textSize(trial, font)[0] > maxW && line.length() > 0) {
               Lib.text(line.toString(), x, y + lines * lh, font, c);
               lines++;
               line.setLength(0);
               if (lines >= maxLines) {
                  return;
               }

               line.append(words[i]);
            } else {
               line.setLength(0);
               line.append(trial);
            }
         }

         if (line.length() > 0 && lines < maxLines) {
            Lib.text(Lib.ellipsize(line.toString(), font, maxW), x, y + lines * lh, font, c);
         }
      }
   }

   static void chevron(float x, float y, float size, float[] c, float a) {
      float half = size * 0.5F;
      float cs = (float)Math.cos(a * 3.14159F);
      float sn = (float)Math.sin(a * 3.14159F);
      float q = size * 0.25F;
      float nq = -size * 0.25F;
      float v13 = cs * 0.0F - q * sn;
      float v14 = q * cs + sn * 0.0F;
      float v15 = nq * sn;
      float v16 = nq * cs;
      float v17 = cs * half - v15;
      float tipX = v13 + x;
      float tipY = v14 + y;
      Lib.line(tipX, tipY, -half * cs - v15 + x, -half * sn + v16 + y, 2.0F, c);
      Lib.line(v17 + x, sn * half + v16 + y, tipX, tipY, 2.0F, c);
   }

   static void toggle(float x, float y, boolean on, boolean hot, float t, float a) {
      if (!(a <= 0.0F)) {
         float v12 = (float)(Math.pow(t - 1.0F, 3.0) * 2.70158F) + 1.0F;
         v12 += (float)(Math.pow(t - 1.0F, 2.0) * 1.70158F);
         float[] on1 = Theme.e2D00();
         float[] off1 = Theme.e2B70();
         float[] c = Lib.lerp(off1, on1, t);
         if (hot) {
            c[0] = Math.min(c[0] * 1.15F, 1.0F);
            c[1] = Math.min(c[1] * 1.15F, 1.0F);
            c[2] = Math.min(c[2] * 1.15F, 1.0F);
         }

         c[3] *= a;
         Lib.fillRect(x, y, 44.0F, 24.0F, 12.0F, c);
         if (t > 0.1F) {
            float[] g = (float[])Theme.e2210().clone();
            g[3] = t * 0.3F * a;
            Lib.fillRect(x - 2.0F, y - 2.0F, 48.0F, 28.0F, 14.0F, g);
         }

         float[] bd = (float[])Theme.e26C0().clone();
         bd[3] *= a;
         Lib.strokeRect(x, y, 44.0F, 24.0F, 12.0F, 1.0F, bd);
         float cy = y + 12.0F;
         float x0 = x + 8.0F + 4.0F;
         float cx = (x + 44.0F - 8.0F - 4.0F - x0) * v12 + x0;
         Lib.circleFilled(cx, cy, (hot ? 1.1F : 1.0F) * 8.0F, new float[]{1.0F, 1.0F, 1.0F, a * 0.95F});
      }
   }

   public static final class Mod {
      public String category;
      public String name;
      public String desc;
      public boolean enabled;
      public float toggleT = -1.0F;
      public float hoverLift;
      public float glow;
      public float press;
      public Bridge.LiveModule live;

      public Mod(String c, String n, String d) {
         this.category = c;
         this.name = n;
         this.desc = d;
      }
   }

   public static final class St {
      public List<ModulesPage.Mod> mods = new ArrayList<>();
      public float detailT;
      public float gamemodeAnim;
      public float gmBtnHover;
      public boolean gamemodes;
      public int gamemode;
      public int cat;
      public boolean grid;
      public float viewAnim;
      public float[] viewHover = new float[2];
      public float scroll;
      public float enterA = 1.0F;
      public float enterB = 1.0F;
      public int hoverCard = -1;
      public boolean mouseDown;
      public int mx = -10000;
      public int my = -10000;
   }
}
