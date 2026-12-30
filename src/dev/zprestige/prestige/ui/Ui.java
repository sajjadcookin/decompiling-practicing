package dev.zprestige.prestige.ui;

import java.util.Locale;

public final class Ui {
   public static final Ui.State S = new Ui.State();
   public static final String[] CATS = new String[]{"Combat", "Mace", "Misc", "Movement", "Spear", "Visual"};

   private Ui() {
   }

   public static void initEntries(long[] icons) {
      String[] gn = new String[]{"Settings", "Theme", "Configs", "Socials", "Keybinds"};
      S.cats = new Ui.Entry[CATS.length];

      for (int i = 0; i < CATS.length; i++) {
         int c = 0;

         for (ModulesPage.Mod m : ModulesPage.P.mods) {
            if (m.category.equals(CATS[i])) {
               c++;
            }
         }

         S.cats[i] = new Ui.Entry(CATS[i], icons == null ? 0L : icons[1 + i], c);
      }

      S.general = new Ui.Entry[5];

      for (int i = 0; i < 5; i++) {
         S.general[i] = new Ui.Entry(gn[i], icons == null ? 0L : icons[7 + i], -1);
      }

      S.logoTex = icons == null ? 0L : icons[0];
   }

   public static void frame() {
      Ui.State s = S;
      s.sideW = Lib.lerp(230.0F, 64.0F, Lib.easeInOutCubic(s.collapse));
      Lib.fillRect(0.0F, 0.0F, 1100.0F, 700.0F, 25.0F, Theme.bg());
      Glow.draw(s.time);
      float v27 = s.sideW;
      float t = Math.max(0.0F, 1.0F - Math.min(1.0F, s.collapse * 1.8F));
      float textA = Math.max(0.0F, t);

      for (int k = 0; k < 3; k++) {
         float e = k * 4.0F + 2.0F;
         Lib.fillRect(14.0F - e, k + k + 4.0F + 14.0F, e + e + v27, e + 672.0F, e + 16.0F, new float[]{0.0F, 0.0F, 0.0F, 0.12F - k * 0.035F});
      }

      Lib.fillRect(14.0F, 14.0F, v27, 672.0F, 16.0F, Theme.sidebar());
      Lib.strokeRect(14.0F, 14.0F, v27, 672.0F, 16.0F, 1.0F, Theme.border());
      float v30 = Lib.lerp(26.0F, s.sideW * 0.5F + 14.0F - 15.0F, s.collapse);
      if (s.flagGlow > 0.005F) {
         float[] c = Theme.e3750();
         Lib.fillRect(18.0F, 18.0F, v27 - 8.0F, 42.0F, 10.0F, new float[]{c[0], c[1], c[2], s.flagGlow * 0.55F * c[3]});
      }

      if (s.logoTex != 0L) {
         Lib.image(s.logoTex, v30, 25.0F, 30.0F, 30.0F, Theme.accent());
      }

      if (textA > 0.005F) {
         float v33 = v30 + 30.0F + 8.0F;
         Lib.text("Prestige", v33, 26.0F, 6, Lib.withAlpha(Theme.text(), textA));
         float[] ps = Lib.textSize("Prestige", 6);
         Lib.text(" Client", ps[0] + v33, 26.0F, 7, Lib.withAlpha(Theme.secondary(), textA));
         String rel = s.beta ? "BETA RELEASE" : "RELEASE";
         if (!s.version.isEmpty()) {
            rel = rel + " " + s.version;
         }

         Lib.textEllipsis(rel, v33, ps[1] + 26.0F - 2.0F, s.sideW + 14.0F - 12.0F - v33, 4, Lib.withAlpha(Theme.e38F0(), textA));
         Lib.textBox("MODULES", 38.0F, 95.0F, s.sideW - 48.0F, 17.0F, 4, Lib.withAlpha(Theme.e38F0(), textA), false, false);
      }

      float y = 130.0F;

      for (int m = 0; m < s.cats.length; m++) {
         y = entryRow(s.cats[m], y, 18.0F, 11.0F, 44.0F, textA, true, v27);
      }

      float v876 = y + 5.0F;
      float x0 = s.sideW * 0.12F + 14.0F;
      float x1 = s.sideW * 0.88F + 14.0F;
      float span = x1 - x0;
      float[] bc = Theme.border();
      int i = 0;

      while (i < 24) {
         float t0 = i++ / 24.0F;
         float t1 = i / 24.0F;
         float fade = Math.abs((t1 + t0) * 0.5F - 0.5F);
         Lib.line(span * t0 + x0, v876 + 10.0F, span * t1 + x0, v876 + 10.0F, 1.0F, new float[]{bc[0], bc[1], bc[2], bc[3] * (1.0F - (fade + fade))});
      }

      float v74 = v876 + 30.0F;
      if (textA > 0.005F) {
         Lib.textBox("GENERAL", 38.0F, v74, s.sideW - 48.0F, 18.0F, 4, Lib.withAlpha(Theme.e38F0(), textA), false, false);
      }

      y = v74 + 30.0F;

      for (int n = 0; n < s.general.length; n++) {
         y = entryRow(s.general[n], y, 20.0F, 10.0F, 44.0F, textA, false, v27);
      }

      if (s.page < 6) {
         WidgetsPage.searchBox();
         ModulesPage.draw(CATS);
      } else if (s.page == 7) {
         ThemesPage.draw();
      } else if (s.page == 6) {
         SettingsPage.draw();
      } else if (s.page == 8) {
         ConfigsPage.draw();
      } else if (s.page == 9) {
         SocialsPage.draw();
      } else if (s.page == 10) {
         KeybindsPage.draw();
      }

      WidgetsPage.draw();
   }

   private static float entryRow(Ui.Entry e, float y, float iconSize, float iconOff, float step, float textA, boolean withCount, float sideW) {
      float v44 = e.hover * 3.0F + 26.0F;
      float v45 = sideW - 24.0F;
      if (e.sel1 > 0.01F || e.hover > 0.01F) {
         float v46 = Math.max(e.hover * 0.55F, e.sel1);
         float[] c = Lib.lerp(Theme.e2080(), Theme.e3750(), e.sel1);
         c = new float[]{c[0], c[1], c[2], c[3] * v46};
         Lib.rect(v44, y, v45, 40.0F, 10.0F, true, c);
         if (e.sel1 > 0.05F) {
            float[] b = Theme.border();
            Lib.rect(v44, y, v45, 40.0F, 10.0F, false, new float[]{b[0], b[1], b[2], b[3] * e.sel1});
         }
      }

      float v50 = (e.hover * 0.1F + 1.0F) * iconSize;
      boolean on = e.selected || e.hover > 0.5F;
      float ix = v44 + iconOff - (v50 - iconSize) * 0.5F;
      float iy = y + iconOff - (v50 - iconSize) * 0.5F;
      float[] ic = on ? Theme.accent() : Theme.muted();
      if (e.icon != 0L) {
         Lib.image(e.icon, ix, iy, v50, v50, ic);
      } else {
         Lib.rect(ix, iy, v50, v50, 4.0F, true, ic);
      }

      float tm = Math.max(e.sel1, e.hover);
      float[] lc = Lib.lerp(Theme.muted(), Theme.text(), tm);
      if (textA > 0.005F) {
         Lib.textBoxEllipsis(e.name, v44 + 37.0F, y + 11.0F, v45 - 37.0F - (withCount ? 42.0F : 12.0F), 18.0F, 3, Lib.withAlpha(lc, textA), false, false);
         if (withCount && e.count >= 0) {
            String cs = String.format(Locale.ROOT, "%d", e.count);
            float[] sz = Lib.textSize(cs, 4);
            float cx = v45 + v44 - sz[0] - 14.0F;
            float cy = (40.0F - sz[1]) * 0.5F + y;
            float v63 = Math.max(e.sel1, e.hover * 0.5F);
            Lib.text(cs, cx, cy, 4, Lib.withAlpha(Lib.lerp(Theme.e38F0(), Theme.muted(), v63), textA));
         }
      }

      return y + step;
   }

   static void searchIcon(float x, float y, float size, float[] c) {
      float v10 = size * 0.35F;
      float cx = v10 + x + 2.0F;
      float cy = v10 + y + 2.0F;
      float r = 1.0F * v10;
      if (Lib.dl != null && (Lib.col(c) & 0xFF000000) != 0 && r >= 0.5F) {
         Lib.dl.addCircle(Lib.ox + cx * Lib.scale, Lib.oy + cy * Lib.scale, r * Lib.scale, Lib.col(c), 0, 1.5F * Lib.scale);
      }

      Lib.line(r * 0.7F + cx, r * 0.7F + cy, x + size - 2.0F, y + size - 2.0F, 1.5F, c);
   }

   public static final class Entry {
      public String name;
      public boolean selected;
      public long icon;
      public int count = -1;
      public float hover;
      public float sel1;
      public float sel2;

      public Entry(String n, long icon, int count) {
         this.name = n;
         this.icon = icon;
         this.count = count;
      }
   }

   public static final class State {
      public float dt = 0.016666668F;
      public float collapse;
      public float sideW = 230.0F;
      public float flagGlow;
      public float time;
      public long logoTex;
      public String version = "4.4.0";
      public boolean beta;
      public float searchFocus;
      public boolean searchFocused;
      public String search = "";
      public int page;
      public Ui.Entry[] cats;
      public Ui.Entry[] general;
   }
}
