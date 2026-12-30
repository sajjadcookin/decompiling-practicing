package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.ui.bridge.Bridge;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public final class Input {
   public static float mx = -10000.0F;
   public static float my = -10000.0F;
   public static boolean down;
   public static boolean close;
   public static boolean active = true;
   public static int menuKey = 161;
   public static boolean capturingMenuKey;
   public static boolean ctrlDown;
   public static Supplier<String> clipboard = () -> null;
   public static LongSupplier clock = System::currentTimeMillis;
   public static Input.Listener listener = new Input.Listener() {
      @Override
      public void toast(String msg) {
         WidgetsPage.toast(msg);
      }
   };
   public static final Map<String, Integer> gamemodeMask = new HashMap<>();
   static boolean detailOpen;
   static int openCat = -1;
   static int openIdx = -1;
   static float scrollTarget;
   static float detailScrollTarget;
   static float themeScrollTarget;
   public static int hoverSidebar = -1;
   public static boolean hoverHeader;
   public static boolean hoverGmBtn;
   public static int hoverMode = -1;
   public static int hoverView = -1;
   public static boolean hoverBack;
   public static float backHoverA;
   public static final float[] modeSel = new float[6];
   public static final float[] modeHover = new float[6];
   public static int gmClicks;
   public static final List<Input.Result> results = new ArrayList<>();
   public static int searchSel = -1;
   public static float searchAlpha;
   public static float searchScrollCur;
   public static float searchScrollTarget;
   public static float searchPopupH = 120.0F;
   public static float caretT;
   public static boolean caretOn;
   public static boolean ddOpen;
   public static DetailPage.Setting ddSetting;
   public static int ddHover = -1;
   public static float ddA;
   public static float ddB;
   public static boolean msOpen;
   public static DetailPage.Setting msSetting;
   public static int msHover = -1;
   public static float msA;
   public static float msB;
   private static final Map<DetailPage.Setting, boolean[]> MULTI = new WeakHashMap<>();
   public static boolean cpOpen;
   public static DetailPage.Setting cpSetting;
   public static boolean cpDragSV;
   public static boolean cpDragHue;
   public static boolean cpDragAlpha;
   public static boolean cpHexEdit;
   public static float cpHue;
   public static float cpSat;
   public static float cpVal;
   public static float cpAlpha = 1.0F;
   public static final StringBuilder cpHex = new StringBuilder();
   public static float cpA;
   public static float cpB;
   public static DetailPage.Setting ddShown;
   public static DetailPage.Setting msShown;
   public static DetailPage.Setting cpShown;
   public static DetailPage.Setting dragSetting;
   public static boolean rangeDragLo;
   public static boolean rangeDragHi;
   static long lastSliderSound;
   public static boolean capturing;
   public static DetailPage.Setting capSetting;
   static int capPrevKey;
   static boolean capPrevToggle;
   public static boolean textEdit;
   public static DetailPage.Setting textSetting;
   public static final StringBuilder textBuf = new StringBuilder();
   public static boolean windowDragging;
   public static boolean sidebarCollapsed;
   public static boolean enterAnimating;
   public static int prevPage;
   public static int configsSubPage;
   public static int themePrev = -1;
   public static float themeFade = 1.0F;
   public static boolean themeFading;
   private static float X = -10000.0F;
   private static float Y = -10000.0F;
   private static int lastMx = Integer.MIN_VALUE;
   private static int lastMy = Integer.MIN_VALUE;

   private Input() {
   }

   public static void setGamemodes(String module, int mask) {
      gamemodeMask.put(module, mask);
   }

   public static void setGamemodes(Map<String, Integer> masks) {
      gamemodeMask.putAll(masks);
   }

   static void snd(String n) {
      listener.sound(n);
   }

   static boolean incl(float x, float y, float w, float h) {
      return X >= x && x + w >= X && Y >= y && y + h >= Y;
   }

   static float clamp01(float v) {
      return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
   }

   static float sideW() {
      return Ui.S.sideW;
   }

   static float px() {
      return sideW() + 30.0F;
   }

   static float pw() {
      return 1100.0F - sideW() - 60.0F;
   }

   static float tw(String s, int font) {
      return Lib.textSize(s, font)[0];
   }

   private static float toCoord(float v) {
      int i = (int)v;
      return i < 0 ? i & 65535 : i;
   }

   private static void syncMouse() {
      X = toCoord(mx);
      Y = toCoord(my);
      int ix = (int)X;
      int iy = (int)Y;
      ModulesPage.P.mx = ix;
      ModulesPage.P.my = iy;
      if (ix != lastMx || iy != lastMy) {
         lastMx = ix;
         lastMy = iy;
         if (active) {
            onMouseMove();
         }
      }
   }

   static List<ModulesPage.Mod> modsOf(int cat) {
      List<ModulesPage.Mod> out = new ArrayList<>();
      if (cat >= 0 && cat < Ui.CATS.length) {
         for (ModulesPage.Mod m : ModulesPage.P.mods) {
            if (m.category.equals(Ui.CATS[cat])) {
               out.add(m);
            }
         }

         return out;
      } else {
         return out;
      }
   }

   static ModulesPage.Mod mod(int cat, int idx) {
      List<ModulesPage.Mod> l = modsOf(cat);
      return idx >= 0 && idx < l.size() ? l.get(idx) : null;
   }

   static int catOf(ModulesPage.Mod m) {
      for (int i = 0; i < Ui.CATS.length; i++) {
         if (Ui.CATS[i].equals(m.category)) {
            return i;
         }
      }

      return -1;
   }

   static int modIdx(ModulesPage.Mod m) {
      return modsOf(catOf(m)).indexOf(m);
   }

   static boolean isEnabledName(DetailPage.Setting s) {
      return "Enabled".equals(s.name);
   }

   static List<DetailPage.Setting> vis() {
      List<DetailPage.Setting> o = new ArrayList<>();

      for (DetailPage.Setting s : DetailPage.D.settings) {
         if (s.visible && !isEnabledName(s)) {
            o.add(s);
         }
      }

      return o;
   }

   static int settingIndex(DetailPage.Setting s) {
      return DetailPage.D.settings.indexOf(s);
   }

   static void dirty(DetailPage.Setting s) {
      Data.push(s);
      listener.settingChanged(openCat, openIdx, s == null ? -1 : settingIndex(s));
   }

   static boolean sdet() {
      return detailOpen && openCat >= 0;
   }

   public static boolean[] multiFlags(DetailPage.Setting s) {
      return MULTI.computeIfAbsent(s, k -> new boolean[Math.max(0, k.opts.length)]);
   }

   static float[] panel() {
      float x = px();
      float w = pw();
      float y = 152.0F;
      float h = 533.0F;
      float bw = tw("Gamemodes", 3) + 28.0F;
      float titleY = y + 20.0F;
      float descY = titleY + 32.0F;
      float lineY = descY + 40.0F;
      float listTop = lineY + 8.0F;
      float n = 0.0F;

      for (DetailPage.Setting s : DetailPage.D.settings) {
         if (s.visible && !isEnabledName(s)) {
            n += 54.0F;
         }
      }

      float total = n + 14.0F + 30.0F;
      float mx_ = total - (y + h - listTop);
      return new float[]{x, y, w, h, x + 4.0F, 104.0F, bw, 24.0F, titleY, descY, lineY, listTop, total, mx_ >= 0.0F ? mx_ : 0.0F};
   }

   static float rowY(int visIdx) {
      float[] p = panel();
      return p[11] + 14.0F - DetailPage.D.scroll + visIdx * 54.0F;
   }

   static float popupY(int visIdx, float popH) {
      float[] p = panel();
      float ry = rowY(visIdx);
      return p[1] + p[3] < ry + 54.0F + popH ? Math.max(p[11], ry - popH - 6.0F) : ry + 54.0F;
   }

   static float[] viewRect() {
      return new float[]{px() + pw() - 68.0F - 4.0F, 104.0F, 34.0F, 24.0F};
   }

   static float[][] stripRects() {
      float bx = px() + 4.0F;
      float bw = tw("Gamemodes", 3) + 28.0F;
      float x = bw + bx + 12.0F;
      float y = 105.0F;
      float[][] r = new float[ModulesPage.GAMEMODES.length][];

      for (int i = 0; i < r.length; i++) {
         float w = tw(ModulesPage.GAMEMODES[i], 4) + 18.0F;
         r[i] = new float[]{x, y, w, 22.0F};
         x += w + 5.0F;
      }

      return r;
   }

   static List<int[]> entries() {
      List<int[]> o = new ArrayList<>();
      ModulesPage.St p = ModulesPage.P;
      if (p.gamemodes) {
         int bit = 1 << p.gamemode;

         for (int c = 0; c < Ui.CATS.length; c++) {
            List<ModulesPage.Mod> l = modsOf(c);

            for (int m = 0; m < l.size(); m++) {
               if ((gamemodeMask.getOrDefault(l.get(m).name, 0) & bit) != 0) {
                  o.add(new int[]{c, m});
               }
            }
         }
      } else {
         int c = Ui.S.page;
         if (c >= 0 && c < Ui.CATS.length) {
            for (int mx = 0; mx < modsOf(c).size(); mx++) {
               o.add(new int[]{c, mx});
            }
         }
      }

      return o;
   }

   static Input.Layout layout(List<int[]> e) {
      Input.Layout L = new Input.Layout();
      int n = e.size();
      L.r = new float[n][];
      L.hdr = new float[n];
      Arrays.fill(L.hdr, -1.0F);
      float v11 = px();
      float v12 = pw();
      float v13 = ModulesPage.P.grid ? 120.0F : 75.0F;
      float v14 = ModulesPage.P.scroll;
      float v15 = 152.0F - v14;
      boolean gm = ModulesPage.P.gamemodes;
      if (ModulesPage.P.grid) {
         float v19 = (v12 - 20.0F) / 3.0F;
         int i = 0;

         while (i < n) {
            if (gm && (i == 0 || e.get(i - 1)[0] != e.get(i)[0])) {
               L.hdr[i] = v15;
               v15 += 30.0F;
            }

            int j = i + 1;

            for (int cnt = 1; j < n && cnt < 3 && (!gm || ((int[])e.get(j - 1))[0] == ((int[])e.get(j))[0]); cnt++) {
               j++;
            }

            for (int k = i; k < j; k++) {
               L.r[k] = new float[]{(k - i) * (v19 + 10.0F) + v11, v15, v19, v13};
            }

            v15 += v13 + 10.0F;
            i = j;
         }
      } else {
         for (int i = 0; i < n; i++) {
            if (gm && (i == 0 || e.get(i - 1)[0] != e.get(i)[0])) {
               L.hdr[i] = v15;
               v15 += 30.0F;
            }

            L.r[i] = new float[]{v11, v15, v12, v13};
            v15 += v13 + 10.0F;
         }
      }

      L.total = v15 + v14 - 152.0F;
      float m = L.total - 528.0F;
      L.max = m >= 0.0F ? m : 0.0F;
      return L;
   }

   static Input.Layout layout() {
      return layout(entries());
   }

   public static void update(float dt) {
      Ui.State s = Ui.S;
      ModulesPage.St p = ModulesPage.P;
      s.dt = dt;
      syncMouse();
      p.mouseDown = down;
      s.time += dt;
      if (s.page >= 0 && s.page < 6) {
         p.cat = s.page;
      }

      if (Bridge.available()) {
         for (ModulesPage.Mod m : p.mods) {
            if (m.live != null) {
               m.enabled = m.live.enabled();
            }
         }
      }

      if (themeFading) {
         themeFade += dt;
         if (themeFade >= 1.0F) {
            themeFade = 1.0F;
            themeFading = false;
         }
      }

      ThemesPage.scroll = Lib.smooth(ThemesPage.scroll, themeScrollTarget, dt, 12.0F);
      p.scroll = Lib.smooth(p.scroll, scrollTarget, dt, 12.0F);
      if (enterAnimating) {
         p.enterA += dt * 0.6F;
         p.enterB += dt * 0.6F;
         if (p.enterA >= 1.0F && p.enterB >= 1.0F) {
            p.enterA = 1.0F;
            p.enterB = 1.0F;
            enterAnimating = false;
         }
      }

      ThemesPage.enterB = p.enterB;
      p.detailT = Lib.smooth(p.detailT, detailOpen ? 1.0F : 0.0F, dt, 7.0F);
      if (!detailOpen && p.detailT < 0.01F) {
         p.detailT = 0.0F;
         openCat = -1;
         openIdx = -1;
      }

      DetailPage.D.scroll = Lib.smooth(DetailPage.D.scroll, detailScrollTarget, dt, 12.0F);
      backHoverA = Lib.smooth(backHoverA, hoverBack ? 1.0F : 0.0F, dt, 16.0F);
      if (openCat >= 0 && DetailPage.D.mod != null) {
         float mxs = panel()[13];
         detailScrollTarget = clampTo(detailScrollTarget, mxs);
         DetailPage.D.scroll = clampTo(DetailPage.D.scroll, mxs);
      }

      ddA = Lib.smooth(ddA, ddOpen ? 1.0F : 0.0F, dt, 18.0F);
      ddB = Lib.smooth(ddB, ddOpen ? 1.0F : 0.0F, dt, 14.0F);
      msA = Lib.smooth(msA, msOpen ? 1.0F : 0.0F, dt, 18.0F);
      msB = Lib.smooth(msB, msOpen ? 1.0F : 0.0F, dt, 14.0F);
      cpA = Lib.smooth(cpA, cpOpen ? 1.0F : 0.0F, dt, 18.0F);
      cpB = Lib.smooth(cpB, cpOpen ? 1.0F : 0.0F, dt, 14.0F);
      if (ddOpen && ddSetting != null) {
         ddShown = ddSetting;
      } else if (ddA < 0.01F) {
         ddShown = null;
      }

      if (msOpen && msSetting != null) {
         msShown = msSetting;
      } else if (msA < 0.01F) {
         msShown = null;
      }

      if (cpOpen && cpSetting != null) {
         cpShown = cpSetting;
      } else if (cpA < 0.01F) {
         cpShown = null;
      }

      for (int i = 0; i < s.cats.length; i++) {
         Ui.Entry e = s.cats[i];
         e.selected = s.page == i;
         e.hover = Lib.lerp(e.hover, hoverSidebar == i ? 1.0F : 0.0F, dt * 12.0F);
         e.sel1 = Lib.lerp(e.sel1, e.selected ? 1.0F : 0.0F, dt * 12.0F);
         e.sel2 = Lib.lerp(e.sel2, e.selected ? 1.0F : 0.0F, dt * 12.0F);
      }

      for (int i = 0; i < s.general.length; i++) {
         Ui.Entry e = s.general[i];
         e.selected = s.page == 6 + i;
         e.hover = Lib.lerp(e.hover, hoverSidebar == 100 + i ? 1.0F : 0.0F, dt * 12.0F);
         e.sel1 = Lib.lerp(e.sel1, e.selected ? 1.0F : 0.0F, dt * 12.0F);
         e.sel2 = Lib.lerp(e.sel2, e.selected ? 1.0F : 0.0F, dt * 12.0F);
      }

      s.collapse = Lib.smooth(s.collapse, sidebarCollapsed ? 1.0F : 0.0F, dt, 11.0F);
      s.flagGlow = Lib.smooth(s.flagGlow, hoverHeader ? 1.0F : 0.0F, dt, 14.0F);
      s.sideW = Lib.lerp(230.0F, 64.0F, Lib.easeInOutCubic(s.collapse));
      if (s.page < 6) {
         p.gamemodeAnim = Lib.lerp(p.gamemodeAnim, p.gamemodes ? 1.0F : 0.0F, dt * 8.0F);
         p.gmBtnHover = Lib.lerp(p.gmBtnHover, hoverGmBtn ? 1.0F : 0.0F, dt * 10.0F);

         for (int i = 0; i < 6; i++) {
            modeSel[i] = Lib.lerp(modeSel[i], p.gamemode == i ? 1.0F : 0.0F, dt * 8.0F);
            modeHover[i] = Lib.lerp(modeHover[i], hoverMode == i && p.gamemode != i ? 1.0F : 0.0F, dt * 10.0F);
         }

         if (p.detailT < 0.999F) {
            p.viewAnim = Lib.lerp(p.viewAnim, p.grid ? 1.0F : 0.0F, dt * 10.0F);

            for (int i = 0; i < 2; i++) {
               p.viewHover[i] = Lib.lerp(p.viewHover[i], hoverView == i && (p.grid ? 1 : 0) != i ? 1.0F : 0.0F, dt * 10.0F);
            }
         }

         float lmax = layout().max;
         if (scrollTarget > lmax) {
            scrollTarget = lmax;
         }

         if (p.scroll > lmax) {
            p.scroll = lmax;
         }
      }

      buildResults();
      if (results.isEmpty()) {
         searchSel = -1;
      } else if (searchSel >= results.size()) {
         searchSel = results.size() - 1;
      }

      if (s.searchFocused) {
         searchAlpha = Lib.smooth(searchAlpha, 1.0F, dt, 16.0F);
      } else {
         searchAlpha = Lib.smooth(searchAlpha, 0.0F, dt, 16.0F);
         if (searchAlpha < 0.001F) {
            searchAlpha = 0.0F;
            searchSel = -1;
         }
      }

      searchScrollCur = Lib.smooth(searchScrollCur, searchScrollTarget, dt, 14.0F);
      s.searchFocus = Lib.smooth(s.searchFocus, s.searchFocused ? 1.0F : 0.0F, dt, 14.0F);
      if (s.searchFocused) {
         caretT += dt;
         if (caretT >= 0.53F) {
            caretT = 0.0F;
            caretOn = !caretOn;
         }
      }

      float target = searchPopupTarget();
      if (searchAlpha < 0.01F) {
         searchPopupH = target;
      } else {
         searchPopupH = Lib.smooth(searchPopupH, target, dt, 20.0F);
         if (Math.abs(searchPopupH - target) < 0.5F) {
            searchPopupH = target;
         }
      }

      SettingsPage.update(dt);
      KeybindsPage.update(dt);
      SocialsPage.update(dt);
      ConfigsPage.update(dt);
      CreateConfigPage.update(dt);
      WidgetsPage.update(dt);
   }

   private static float clampTo(float v, float mx_) {
      float m = Math.min(v, mx_);
      return m >= 0.0F ? Math.min(mx_, v) : 0.0F;
   }

   static boolean matches(String name) {
      String q = Ui.S.search;
      return q.isEmpty() || name.toLowerCase().contains(q.toLowerCase());
   }

   static void buildResults() {
      results.clear();
      if (!Ui.S.search.isEmpty()) {
         for (int c = 0; c < Ui.CATS.length; c++) {
            List<ModulesPage.Mod> l = modsOf(c);

            for (int m = 0; m < l.size(); m++) {
               if (matches(l.get(m).name)) {
                  Input.Result r = new Input.Result();
                  r.type = 0;
                  r.title = l.get(m).name;
                  r.label = Ui.CATS[c];
                  r.page = c;
                  r.idx = m;
                  r.sub = -1;
                  results.add(r);
               }
            }
         }

         String[] cf = new String[]{"Public configs", "Personal configs", "Create config"};

         for (int i = 0; i < 3; i++) {
            if (matches(cf[i]) || matches("configs")) {
               Input.Result r = new Input.Result();
               r.type = 1;
               r.title = cf[i];
               r.label = "Configs";
               r.page = 8;
               r.idx = -1;
               r.sub = i;
               results.add(r);
            }
         }

         for (int ix = 0; ix < Ui.S.general.length; ix++) {
            if (matches(Ui.S.general[ix].name)) {
               Input.Result r = new Input.Result();
               r.type = 2;
               r.title = Ui.S.general[ix].name;
               r.label = "Category";
               r.page = ix + 6;
               r.idx = -1;
               r.sub = -1;
               results.add(r);
            }
         }

         for (int ixx = 0; ixx < Ui.S.cats.length; ixx++) {
            if (matches(Ui.S.cats[ixx].name)) {
               Input.Result r = new Input.Result();
               r.type = 2;
               r.title = Ui.S.cats[ixx].name;
               r.label = "Module Category";
               r.page = ixx;
               r.idx = -1;
               r.sub = -1;
               results.add(r);
            }
         }
      }
   }

   static float searchPopupTarget() {
      float v6 = 0.0F;
      boolean first = true;
      int lastType = 0;
      int lastCat = -1;

      for (Input.Result r : results) {
         if (first || r.type != lastType) {
            v6 += 26.0F;
            lastType = r.type;
            lastCat = -1;
            first = false;
         }

         if (r.type == 0 && r.page != lastCat) {
            v6 += 22.0F;
            lastCat = r.page;
         }

         v6 += 46.0F;
      }

      float extra = results.isEmpty() ? 120.0F : 0.0F;
      return Math.min(440.0F, Math.max(90.0F, v6 + 24.0F + extra));
   }

   static float[] searchRect() {
      return new float[]{740.0F, 86.0F, 350.0F, searchPopupH};
   }

   static int hitResult(float a1, float a2) {
      if (!(searchAlpha < 0.1F) && !results.isEmpty()) {
         float v17 = 86.0F - (float)Math.pow(1.0F - searchAlpha, 3.0) * 8.0F + 12.0F;
         if (!(a1 < 748.0F) && !(a1 > 1082.0F) && !(v17 > a2) && !(a2 > searchPopupH - 24.0F + v17)) {
            float v18 = v17 - searchScrollCur;
            boolean first = true;
            int lastType = 0;
            int lastCat = -1;

            for (int i = 0; i < results.size(); i++) {
               Input.Result r = results.get(i);
               if (first || r.type != lastType) {
                  v18 += 26.0F;
                  lastType = r.type;
                  lastCat = -1;
                  first = false;
               }

               if (r.type == 0 && r.page != lastCat) {
                  v18 += 22.0F;
                  lastCat = r.page;
               }

               if (a2 >= v18 && v18 + 46.0F > a2 && a1 >= 752.0F && a1 <= 1078.0F) {
                  return i;
               }

               v18 += 46.0F;
            }

            return -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   static void followSel() {
      if (searchSel >= 0 && searchSel < results.size()) {
         float top = 0.0F;
         boolean first = true;
         int lastType = 0;
         int lastCat = -1;

         for (int i = 0; i < results.size(); i++) {
            Input.Result r = results.get(i);
            if (first || r.type != lastType) {
               top += 26.0F;
               lastType = r.type;
               lastCat = -1;
               first = false;
            }

            if (r.type == 0 && r.page != lastCat) {
               top += 22.0F;
               lastCat = r.page;
            }

            if (i == searchSel) {
               break;
            }

            top += 46.0F;
         }

         float vh = searchPopupTarget() - 24.0F;
         if (top < searchScrollTarget) {
            searchScrollTarget = Math.max(0.0F, top - 26.0F);
         } else if (top + 46.0F > searchScrollTarget + vh) {
            searchScrollTarget = top + 46.0F - vh;
         }
      }
   }

   static void clearSearch() {
      Ui.S.searchFocused = false;
      Ui.S.search = "";
      searchSel = -1;
      searchScrollCur = 0.0F;
      searchScrollTarget = 0.0F;
   }

   static void resetPopups() {
      ddOpen = false;
      msOpen = false;
      cpOpen = false;
      textEdit = false;
      textSetting = null;
      cpHexEdit = false;
   }

   static void deselectAll() {
   }

   static void activateResult(Input.Result r) {
      ModulesPage.St p = ModulesPage.P;
      resetPopups();
      if (r.type == 0) {
         switchPage(r.page);
         ModulesPage.Mod m = mod(r.page, r.idx);
         if (m != null) {
            openDetail(m);
            List<int[]> e = entries();
            int k = -1;

            for (int i = 0; i < e.size(); i++) {
               if (e.get(i)[0] == r.page && e.get(i)[1] == r.idx) {
                  k = i;
                  break;
               }
            }

            float v24 = 0.0F;
            if (k != -1) {
               Input.Layout L = layout(e);
               float v30 = L.hdr[k] < 0.0F ? 0.0F : 30.0F;
               float v31 = p.scroll + L.r[k][1] - 152.0F - v30;
               if (Math.min(v31, L.max) >= 0.0F) {
                  v24 = Math.min(L.max, v31);
               }
            }

            p.scroll = v24;
            scrollTarget = v24;
         }
      } else if (r.type == 1) {
         switchPage(r.page);
         p.scroll = 0.0F;
         scrollTarget = 0.0F;
         configsSubPage = r.sub;
      } else {
         switchPage(r.page);
         p.scroll = 0.0F;
         scrollTarget = 0.0F;
      }
   }

   static void resetCardAnims() {
      for (ModulesPage.Mod m : ModulesPage.P.mods) {
         m.hoverLift = 0.0F;
         m.glow = 0.0F;
         m.press = 0.0F;
      }
   }

   static void startEnter() {
      ModulesPage.P.enterA = 0.0F;
      ModulesPage.P.enterB = 0.0F;
      enterAnimating = true;
   }

   static void switchPage(int page) {
      Ui.State s = Ui.S;
      if (s.page != page) {
         prevPage = s.page;
         startEnter();
         resetCardAnims();
         if (openCat >= 0) {
            closeDetail();
            ModulesPage.P.detailT = 0.0F;
            openCat = -1;
            openIdx = -1;
         }

         s.page = page;
         if (page < 6) {
            ModulesPage.P.cat = page;
         }
      }
   }

   static void selectPage(int page, int cat) {
      switchPage(page == -1 ? cat : page);
   }

   static boolean in(float x, float y, float w, float h) {
      return incl(x, y, w, h);
   }

   static void openDetail(ModulesPage.Mod m) {
      int c = catOf(m);
      int i = modIdx(m);
      if (c >= 0 && i >= 0) {
         openCat = c;
         openIdx = i;
         detailOpen = true;
         DetailPage.D.mod = m;
         DetailPage.D.settings = Data.settingsFor(m.name);
         Data.seedMulti(DetailPage.D.settings);

         for (DetailPage.Setting st : DetailPage.D.settings) {
            if (isEnabledName(st)) {
               st.bval = m.enabled;
            }
         }

         DetailPage.D.scroll = 0.0F;
         detailScrollTarget = 0.0F;
      }
   }

   static void closeDetail() {
      detailOpen = false;
      hoverBack = false;
      if (capturing && capSetting != null) {
         capSetting.key = capPrevKey;
         capSetting.toggleMode = capPrevToggle;
      }

      capturing = false;
      capSetting = null;
      capPrevKey = 0;
      capPrevToggle = false;
      dragSetting = null;
      rangeDragLo = false;
      rangeDragHi = false;
      textEdit = false;
      textSetting = null;
      ddOpen = false;
      ddSetting = null;
      msOpen = false;
      msSetting = null;
      cpOpen = false;
      cpSetting = null;
      cpHexEdit = false;
      cpDragSV = false;
      cpDragHue = false;
      cpDragAlpha = false;
      DetailPage.D.hoverRow = -1;
   }

   static void toggleModule(ModulesPage.Mod m) {
      boolean was = m.enabled;
      m.enabled = !was;
      if (m.live != null) {
         m.live.setEnabled(m.enabled);
      }

      snd(was ? "pop3" : "pop2");
      if (DetailPage.D.mod == m) {
         for (DetailPage.Setting st : DetailPage.D.settings) {
            if (isEnabledName(st)) {
               st.bval = m.enabled;
            }
         }
      }

      listener.settingChanged(catOf(m), modIdx(m), 0);
   }

   public static int enabledCount(int cat) {
      int n = 0;

      for (ModulesPage.Mod m : modsOf(cat)) {
         if (m.enabled) {
            n++;
         }
      }

      return n;
   }

   static void onMouseMove() {
      Ui.State s = Ui.S;
      ModulesPage.St p = ModulesPage.P;
      float x = X;
      float y = Y;
      if (searchAlpha > 0.1F) {
         if (!results.isEmpty()) {
            int r = hitResult(x, y);
            if (r != -1) {
               int old = searchSel;
               searchSel = r;
               if (old != r) {
                  snd("hover");
               }

               return;
            }
         }

         float[] sr = searchRect();
         if (x >= sr[0] && sr[0] + sr[2] >= x && y >= sr[1] && sr[1] + sr[3] >= y) {
            hoverSidebar = -1;
            p.hoverCard = -1;
            return;
         }
      }

      boolean old871E = hoverHeader;
      if (!(x < 18.0F) && !(sideW() + 14.0F - 4.0F < x) && !(y < 18.0F) && !(y > 60.0F)) {
         hoverHeader = true;
         if (!old871E) {
            snd("hover");
         }
      } else {
         hoverHeader = false;
      }

      float right = sideW() + 14.0F - 12.0F;
      int old9C = hoverSidebar;
      hoverSidebar = -1;
      float yy = 130.0F;
      int found = -1;

      for (int i = 0; i < s.cats.length; yy += 44.0F) {
         if (!(x < 26.0F) && !(right < x) && !(y < yy) && !(yy + 40.0F < y)) {
            found = i;
            break;
         }

         i++;
      }

      if (found != -1) {
         if (old9C != found) {
            snd("hover");
         }

         hoverSidebar = found;
      } else {
         float y2 = yy + 30.0F + 35.0F;

         for (int i = 0; i < s.general.length; y2 += 44.0F) {
            if (!(x < 26.0F) && !(right < x) && !(y < y2) && !(y2 + 40.0F < y)) {
               if (old9C != i + 100) {
                  snd("hover");
               }

               hoverSidebar = i + 100;
               break;
            }

            i++;
         }
      }

      boolean mods = s.page < 6;
      boolean oldGm = hoverGmBtn;
      int oldMode = hoverMode;
      hoverGmBtn = false;
      hoverMode = -1;
      if (mods) {
         float[] pn = panel();
         if (incl(pn[4], pn[5], pn[6], pn[7])) {
            hoverGmBtn = true;
         }

         if (p.gamemodeAnim > 0.7F && !detailOpenNow()) {
            float[][] sr = stripRects();

            for (int i = 0; i < sr.length; i++) {
               if (incl(sr[i][0], sr[i][1], sr[i][2], sr[i][3])) {
                  hoverMode = i;
                  break;
               }
            }
         }

         if (oldGm != hoverGmBtn && hoverGmBtn) {
            snd("hover");
         }

         if (oldMode != hoverMode && hoverMode != -1) {
            snd("hover");
         }
      }

      hoverView = -1;
      if (mods && !detailOpenNow()) {
         float[] v = viewRect();
         if (X >= v[0] && v[2] * 2.0F + v[0] > X && Y >= v[1] && v[1] + v[3] >= Y) {
            int k = (int)((X - v[0]) / v[2]);
            if (k < 0) {
               k = 0;
            }

            if (k > 1) {
               k = 1;
            }

            hoverView = k;
         }
      }

      int oldCard = p.hoverCard;
      int oldRow = DetailPage.D.hoverRow;
      p.hoverCard = -1;
      DetailPage.D.hoverRow = -1;
      hoverBack = false;
      if (mods) {
         if (detailOpenNow()) {
            p.hoverCard = openIdx;
            float[] pnx = panel();
            hoverBack = x >= pnx[4] - 4.0F && pnx[6] + pnx[4] + 4.0F >= x && y >= pnx[5] - 4.0F && pnx[7] + pnx[5] + 4.0F >= y;
            if (!(y <= pnx[11]) && !(x < pnx[0]) && !(pnx[2] + pnx[0] < x)) {
               float ry = pnx[11] + 14.0F - DetailPage.D.scroll;
               int vi = 0;

               for (DetailPage.Setting st : DetailPage.D.settings) {
                  if (!isEnabledName(st) && st.visible) {
                     if (y >= ry && 54.0F + ry > y) {
                        DetailPage.D.hoverRow = vi;
                        if (oldRow != vi) {
                           snd("hover");
                        }
                        break;
                     }

                     ry += 54.0F;
                     vi++;
                  }
               }
            }
         } else {
            List<int[]> e = entries();
            Input.Layout L = layout(e);

            for (int ix = 0; ix < e.size(); ix++) {
               float[] r = L.r[ix];
               if (x >= r[0] && r[0] + r[2] >= x && y >= r[1] && r[1] + r[3] >= y && y >= 30.0F && y <= 700.0F) {
                  p.hoverCard = ix;
                  if (oldCard != ix) {
                     snd("hover");
                  }
                  break;
               }
            }
         }
      }

      if (dragSetting != null && mods) {
         dragUpdate();
      }

      if (!cpUpdateDrag()) {
         int od = ddHover;
         int om = msHover;
         ddHover = -1;
         if (ddOpen && ddSetting != null && mods && ddSetting.type == 6) {
            ddHover = listHover(ddSetting, ddSetting.opts.length, null, od);
         }

         msHover = -1;
         if (msOpen && msSetting != null && mods && msSetting.type == 7) {
            msHover = listHover(msSetting, msSetting.opts.length, null, om);
         }
      }

      ThemesPage.hover = -1;
      if (s.page == 7) {
         for (int j = 0; j < Theme.NAMES.length; j++) {
            float tx = j % 3 * 260.0F + (sideW() + 30.0F);
            float ty = j / 3 * 140.0F + (110.0F - ThemesPage.scroll);
            if (x >= tx && tx + 240.0F >= x && y >= ty && ty + 120.0F >= y && y >= 105.0F && y <= 685.0F) {
               if (ThemesPage.hover != j) {
                  snd("hover");
               }

               ThemesPage.hover = j;
               break;
            }
         }
      }
   }

   private static boolean detailOpenNow() {
      return openCat >= 0 && detailOpen;
   }

   private static int listHover(DetailPage.Setting st, int n, Object unused, int old) {
      int vi = vis().indexOf(st);
      if (vi < 0) {
         return -1;
      } else {
         float[] pn = panel();
         float lx = pn[2] + pn[0] - 160.0F;
         float y1 = popupY(vi, n * 28.0F);
         float bottom = pn[3] + pn[1];

         for (int i = 0; i < n; i++) {
            float yi = i * 28.0F + y1;
            if (X >= lx && lx + 140.0F >= X && Y >= yi && yi + 28.0F >= Y && Y >= pn[11] && bottom >= Y) {
               if (old != i) {
                  snd("hover");
               }

               return i;
            }
         }

         return -1;
      }
   }

   private static void dragUpdate() {
      DetailPage.Setting st = dragSetting;
      long now = clock.getAsLong();
      float t = (X - (1100.0F - sideW() - 60.0F + (sideW() + 30.0F) - 328.0F)) / 200.0F;
      if (st.type != 5) {
         float v = Math.min(1.0F, t);
         if (v < 0.0F) {
            v = 0.0F;
         }

         if (st.type == 3) {
            float old = st.fval;
            st.fval = (st.fmax - st.fmin) * v + st.fmin;
            if (Math.abs(st.fval - old) < 0.01F || now - lastSliderSound < 40L) {
               return;
            }
         } else {
            if (st.type != 4) {
               return;
            }

            int old = st.ival;
            st.ival = (int)((st.imax - st.imin) * v) + st.imin;
            if (st.ival == old || now - lastSliderSound < 40L) {
               return;
            }
         }

         snd("pop");
         lastSliderSound = now;
      } else {
         float vx = Math.min(1.0F, t);
         if (vx < 0.0F) {
            vx = 0.0F;
         }

         float lo = st.lo;
         float hi = st.hi;
         float rmax = st.rmax;
         float rmin = st.rmin;
         float val = (rmax - rmin) * vx + rmin;
         float a = lo;
         float b = hi;
         if (rangeDragLo) {
            float nl = Math.max(rmin, Math.min(val, rmax));
            if (nl <= hi) {
               st.lo = nl;
               a = nl;
               b = hi;
            } else {
               st.hi = nl;
               rangeDragLo = false;
               rangeDragHi = true;
               st.lo = hi;
               a = hi;
               b = nl;
            }
         } else if (rangeDragHi) {
            float nh = Math.min(val, rmax);
            if (rmin > nh) {
               nh = rmin;
            }

            if (lo <= nh) {
               st.hi = nh;
               a = lo;
               b = nh;
            } else {
               st.hi = lo;
               st.lo = nh;
               rangeDragHi = false;
               rangeDragLo = true;
               a = nh;
               b = lo;
            }
         }

         if ((a != lo || b != hi) && now - lastSliderSound >= 40L) {
            snd("pop");
            lastSliderSound = now;
         }
      }
   }

   static float[] cpGeom() {
      return cpGeom(cpSetting);
   }

   static float[] cpGeom(DetailPage.Setting st) {
      int vi = vis().indexOf(st);
      float[] pn = panel();
      float v370 = pn[0] + pn[2] - 76.0F - 220.0F + 24.0F;
      float v371 = popupY(vi, 258.0F);
      float v372 = v370 + 12.0F;
      float v373 = v371 + 12.0F;
      float v374 = v372 + 170.0F;
      float v375 = v374 + 8.0F;
      float v376 = v373 + 170.0F;
      float v377 = v376 + 10.0F;
      float v378 = v377 + 16.0F + 10.0F;
      float v379 = v372 + 28.0F + 8.0F;
      return new float[]{v372, v373, v375, v377, v378, v379, v370, v371};
   }

   private static boolean cpValid() {
      return cpOpen && cpSetting != null && cpSetting.type == 2 && vis().contains(cpSetting);
   }

   private static void applyHsv() {
      cpSetting.color = hsv2rgb(cpHue, cpSat, cpVal, cpAlpha);
      setHex(cpSetting.color);
      Data.push(cpSetting);
   }

   private static boolean cpUpdateDrag() {
      if (!cpValid()) {
         return false;
      } else if (!cpDragSV && !cpDragHue && !cpDragAlpha) {
         return false;
      } else {
         float[] g = cpGeom();
         if (cpDragSV) {
            cpSat = clamp01((X - g[0]) / 170.0F);
            cpVal = clamp01(1.0F - (Y - g[1]) / 170.0F);
            applyHsv();
            return true;
         } else if (cpDragHue) {
            float h = (Y - g[1]) / 170.0F * 360.0F;
            cpHue = h < 0.0F ? 0.0F : Math.min(h, 360.0F);
            applyHsv();
            return true;
         } else {
            cpAlpha = clamp01((X - g[0]) / 196.0F);
            applyHsv();
            return true;
         }
      }
   }

   static float[] hsv2rgb(float h, float s, float v, float a) {
      float c = s * v;
      float m = v - c;
      float xx = (float)((1.0 - Math.abs(h / 60.0 % 2.0 - 1.0)) * c);
      float r;
      float g;
      float b;
      if (h < 60.0F) {
         r = c;
         g = xx;
         b = 0.0F;
      } else if (h < 120.0F) {
         r = xx;
         g = c;
         b = 0.0F;
      } else if (h < 180.0F) {
         r = 0.0F;
         g = c;
         b = xx;
      } else if (h < 240.0F) {
         r = 0.0F;
         g = xx;
         b = c;
      } else if (h < 300.0F) {
         r = xx;
         g = 0.0F;
         b = c;
      } else {
         r = c;
         g = 0.0F;
         b = xx;
      }

      return new float[]{r + m, g + m, b + m, a};
   }

   static float[] rgb2hsv(float r, float g, float b) {
      float mxv = Math.max(Math.max(g, b), r);
      float mn = Math.min(Math.min(g, b), r);
      float d = mxv - mn;
      float hue;
      float sat;
      if (mxv == 0.0F) {
         hue = 0.0F;
         sat = 0.0F;
      } else {
         sat = d / mxv;
         if (d == 0.0F) {
            hue = 0.0F;
         } else {
            float v12;
            if (mxv == r) {
               v12 = (float)((g - b) / d % 6.0);
            } else if (mxv == g) {
               v12 = (b - r) / d + 2.0F;
            } else {
               v12 = (r - g) / d + 4.0F;
            }

            hue = v12 * 60.0F;
            if (hue < 0.0F) {
               hue += 360.0F;
            }
         }
      }

      return new float[]{hue, sat, mxv};
   }

   static void loadPicker(DetailPage.Setting st) {
      float[] c = st.color;
      float[] h = rgb2hsv(c[0], c[1], c[2]);
      cpHue = h[0];
      cpSat = h[1];
      cpVal = h[2];
      cpAlpha = c[3];
      setHex(c);
   }

   static void setHex(float[] c) {
      int r = (int)(c[0] * 255.0F + 0.5F);
      int g = (int)(c[1] * 255.0F + 0.5F);
      int b = (int)(c[2] * 255.0F + 0.5F);
      int a = (int)(c[3] * 255.0F + 0.5F);
      cpHex.setLength(0);
      cpHex.append(a >= 255 ? String.format("#%02X%02X%02X", r, g, b) : String.format("#%02X%02X%02X%02X", r, g, b, a));
   }

   static float[] parseHex(String t) {
      if (t.isEmpty()) {
         return null;
      } else {
         if (t.charAt(0) == '#') {
            t = t.substring(1);
         }

         if (t.length() != 6 && t.length() != 8) {
            return null;
         } else {
            try {
               int r = Integer.parseInt(t.substring(0, 2), 16);
               int g = Integer.parseInt(t.substring(2, 4), 16);
               int b = Integer.parseInt(t.substring(4, 6), 16);
               int a = t.length() == 8 ? Integer.parseInt(t.substring(6, 8), 16) : 255;
               return new float[]{r / 255.0F, g / 255.0F, b / 255.0F, a / 255.0F};
            } catch (NumberFormatException var5) {
               return null;
            }
         }
      }
   }

   private static void closePicker() {
      cpOpen = false;
      cpSetting = null;
      cpHexEdit = false;
      cpDragSV = false;
      cpDragHue = false;
      cpDragAlpha = false;
   }

   public static void mouseDown(int button) {
      if (active) {
         syncMouse();
         if (!WidgetsPage.click(button)) {
            if (Ui.S.page == 10 && KeybindsPage.capturing && button >= 2 && button <= 4) {
               KeybindsPage.click(button);
            } else {
               switch (button) {
                  case 0:
                     lDown();
                     break;
                  case 1:
                     rDown();
                     break;
                  case 2:
                     assignMouseKey(9997);
                     break;
                  case 3:
                     assignMouseKey(9996);
                     break;
                  case 4:
                     assignMouseKey(9995);
               }
            }
         }
      }
   }

   private static void assignMouseKey(int code) {
      if (capturing && capSetting != null && Ui.S.page < 6) {
         capSetting.key = code;
         if (capPrevKey <= 0) {
            capSetting.toggleMode = true;
         }

         dirty(capSetting);
         endCapture();
         snd("pop");
      }
   }

   private static void endCapture() {
      capturing = false;
      capSetting = null;
      capPrevKey = 0;
      capPrevToggle = false;
   }

   private static void lDown() {
      Ui.State s = Ui.S;
      ModulesPage.St p = ModulesPage.P;
      down = true;
      float x = X;
      float y = Y;
      if (s.page < 6 && x >= 760.0F && x <= 1070.0F && y >= 42.0F && y <= 78.0F) {
         snd("pop");
         if (!s.searchFocused) {
            s.search = "";
            searchSel = -1;
            searchScrollCur = 0.0F;
            searchScrollTarget = 0.0F;
         }

         s.searchFocused = true;
         textEdit = false;
         textSetting = null;
      } else {
         if (searchAlpha > 0.2F) {
            int r = hitResult(x, y);
            if (r >= 0 && r < results.size()) {
               snd("pop2");
               Input.Result res = results.get(r);
               activateResult(res);
               clearSearch();
               return;
            }

            float[] sr = searchRect();
            if (x >= sr[0] && sr[0] + sr[2] >= x && y >= sr[1] && sr[1] + sr[3] >= y) {
               return;
            }
         }

         s.searchFocused = false;
         float v321 = sideW() + 14.0F;
         if (x >= 18.0F && v321 - 4.0F >= x && y >= 18.0F && y <= 60.0F) {
            sidebarCollapsed = !sidebarCollapsed;
            snd("pop");
         } else if (y < 30.0F && y != 0.0F && x > v321) {
            windowDragging = true;
         } else {
            float right = v321 - 12.0F;
            float yy = 130.0F;

            for (int i = 0; i < s.cats.length; yy += 44.0F) {
               if (!(x < 26.0F) && !(right < x) && !(y < yy) && !(yy + 40.0F < y)) {
                  if (s.page == i && !p.gamemodes) {
                     return;
                  }

                  prevPage = s.page;
                  startEnter();
                  resetCardAnims();
                  if (openCat >= 0) {
                     closeDetail();
                     p.detailT = 0.0F;
                     openCat = -1;
                     openIdx = -1;
                  }

                  textEdit = false;
                  textSetting = null;
                  s.page = i;
                  p.cat = i;
                  p.scroll = 0.0F;
                  scrollTarget = 0.0F;
                  p.gamemodes = false;
                  snd("pop");
                  return;
               }

               i++;
            }

            float y2 = yy + 30.0F + 35.0F;

            for (int i = 0; i < s.general.length; y2 += 44.0F) {
               if (!(x < 26.0F) && !(right < x) && !(y < y2) && !(y2 + 40.0F < y)) {
                  prevPage = s.page;
                  startEnter();
                  resetCardAnims();
                  if (openCat >= 0) {
                     closeDetail();
                     p.detailT = 0.0F;
                     openCat = -1;
                     openIdx = -1;
                  }

                  textEdit = false;
                  textSetting = null;
                  s.page = 6 + i;
                  p.gamemodes = false;
                  snd("pop");
                  ThemesPage.scroll = 0.0F;
                  themeScrollTarget = 0.0F;
                  return;
               }

               i++;
            }

            if (capturing && capSetting != null && s.page < 6) {
               boolean inBox = false;
               if (detailOpenNow() && vis().contains(capSetting) && capSetting.type == 0) {
                  float[] g = keyGeom(vis().indexOf(capSetting));
                  inBox = x >= g[8] && g[8] + 116.0F > x && y >= g[9] && g[9] + 28.0F > y;
               }

               if (inBox) {
                  capSetting.key = 9999;
                  capSetting.toggleMode = false;
                  dirty(capSetting);
                  snd("pop2");
               } else {
                  capSetting.key = capPrevKey;
                  capSetting.toggleMode = capPrevToggle;
                  dirty(capSetting);
                  snd("pop3");
               }

               endCapture();
            } else if (s.page >= 6) {
               pageClick(0);
            } else if (ddOpen && ddSetting != null) {
               if (ddHover >= 0 && ddHover < ddSetting.opts.length) {
                  ddSetting.sval = ddSetting.opts[ddHover];
                  Data.applyVisibility(DetailPage.D.settings);
                  dirty(ddSetting);
                  snd("pop");
                  ddOpen = false;
                  ddSetting = null;
               } else {
                  snd("dropdown");
                  ddOpen = false;
                  ddSetting = null;
               }
            } else if (msOpen && msSetting != null) {
               if (msHover >= 0) {
                  boolean[] f = multiFlags(msSetting);
                  if (msHover < f.length) {
                     f[msHover] = !f[msHover];
                  }

                  dirty(msSetting);
                  snd("pop");
               } else {
                  snd("dropdown");
                  msOpen = false;
                  msSetting = null;
               }
            } else if (cpOpen && cpSetting != null) {
               if (!cpValid()) {
                  closePicker();
               } else {
                  float[] g = cpGeom();
                  if (x < g[6] || g[6] + 220.0F < x || y < g[7] || g[7] + 258.0F < y) {
                     snd("dropdown");
                     closePicker();
                  } else if (x >= g[0] && g[0] + 170.0F >= x && y >= g[1] && g[1] + 170.0F >= y) {
                     cpDragSV = true;
                     cpSat = clamp01((x - g[0]) / 170.0F);
                     cpVal = clamp01(1.0F - (y - g[1]) / 170.0F);
                     applyHsv();
                     snd("pop");
                  } else if (x >= g[2] && g[2] + 18.0F >= x && y >= g[1] && g[1] + 170.0F >= y) {
                     cpDragHue = true;
                     float h = (y - g[1]) / 170.0F * 360.0F;
                     cpHue = h < 0.0F ? 0.0F : Math.min(h, 360.0F);
                     applyHsv();
                     snd("pop");
                  } else if (x >= g[0] && g[0] + 196.0F >= x && y >= g[3] && g[3] + 16.0F >= y) {
                     cpDragAlpha = true;
                     cpAlpha = clamp01((x - g[0]) / 196.0F);
                     applyHsv();
                     snd("pop");
                  } else if (x >= g[5] && g[5] + 160.0F >= x && y >= g[4] && g[4] + 28.0F >= y) {
                     cpHexEdit = true;
                     snd("pop");
                  } else {
                     cpHexEdit = false;
                  }
               }
            } else if (!detailOpenNow()) {
               float[] pn = panel();
               if (incl(pn[4], pn[5], pn[6], pn[7])) {
                  p.gamemodes = !p.gamemodes;
                  if (p.gamemodes) {
                     p.gamemode = 0;
                  }

                  if (openCat >= 0) {
                     closeDetail();
                     p.detailT = 0.0F;
                     openCat = -1;
                     openIdx = -1;
                  }

                  resetCardAnims();
                  startEnter();
                  p.scroll = 0.0F;
                  scrollTarget = 0.0F;
                  snd("pop");
               } else {
                  if (p.gamemodeAnim > 0.5F) {
                     float[][] sr = stripRects();

                     for (int i = 0; i < sr.length; i++) {
                        if (x >= sr[i][0] && sr[i][0] + sr[i][2] >= x && y >= sr[i][1] && sr[i][1] + sr[i][3] >= y) {
                           gmClicks++;
                           if (p.gamemode == i) {
                              return;
                           }

                           p.gamemode = i;
                           if (openCat >= 0) {
                              closeDetail();
                              p.detailT = 0.0F;
                              openCat = -1;
                              openIdx = -1;
                           }

                           resetCardAnims();
                           startEnter();
                           p.scroll = 0.0F;
                           scrollTarget = 0.0F;
                           snd("pop");
                           return;
                        }
                     }
                  }

                  float[] v = viewRect();
                  if (x >= v[0] && v[2] * 2.0F + v[0] > x && y >= v[1] && v[1] + v[3] >= y) {
                     int k = (int)((x - v[0]) / v[2]);
                     if (k < 0) {
                        k = 0;
                     }

                     if (k > 1) {
                        k = 1;
                     }

                     if (k != (p.grid ? 1 : 0)) {
                        p.grid = k == 1;
                        if (openCat >= 0) {
                           closeDetail();
                           p.detailT = 0.0F;
                           openCat = -1;
                           openIdx = -1;
                        }

                        resetCardAnims();
                        startEnter();
                        float max = layout().max;
                        scrollTarget = Math.min(scrollTarget, max) >= 0.0F ? Math.min(max, scrollTarget) : 0.0F;
                        p.scroll = Math.min(p.scroll, max) >= 0.0F ? Math.min(max, p.scroll) : 0.0F;
                        snd("pop");
                     }
                  } else {
                     List<int[]> e = entries();
                     Input.Layout L = layout(e);

                     for (int ix = 0; ix < e.size(); ix++) {
                        float[] rx = L.r[ix];
                        if (x >= rx[0] && rx[0] + rx[2] >= x && y >= rx[1] && rx[1] + rx[3] >= y && y >= 30.0F) {
                           int[] en = e.get(ix);
                           cardHoverSet(en);
                           float bx = rx[0] + rx[2] - 60.0F;
                           float by = rx[1] + (p.grid ? 14.0F : 30.0F);
                           ModulesPage.Mod m = mod(en[0], en[1]);
                           if (m == null) {
                              return;
                           }

                           if (!(x < bx) && !(bx + 44.0F < x) && !(y < by) && !(by + 24.0F < y)) {
                              toggleModule(m);
                           } else {
                              snd("pop");
                              openDetail(m);
                              snd("woosh");
                           }

                           return;
                        }
                     }
                  }
               }
            } else {
               float[] pn = panel();
               ModulesPage.Mod mx = mod(openCat, openIdx);
               if (x >= pn[4] - 4.0F && pn[6] + pn[4] + 4.0F >= x && y >= pn[5] - 4.0F && pn[7] + pn[5] + 4.0F >= y) {
                  closeDetail();
                  snd("pop3");
               } else {
                  float tx = pn[0] + pn[2] - 20.0F - 44.0F;
                  float ty = pn[8] + 1.0F;
                  if (mx != null && x >= tx && tx + 44.0F >= x && y >= ty && ty + 24.0F >= y) {
                     toggleModule(mx);
                  } else {
                     detailRowClick();
                  }
               }
            }
         }
      }
   }

   private static void cardHoverSet(int[] en) {
      Ui.State s = Ui.S;
      if (ModulesPage.P.gamemodes && s.page != en[0]) {
         s.page = en[0];
         ModulesPage.P.cat = en[0];
         ModulesPage.P.hoverCard = en[1];
      } else {
         ModulesPage.P.hoverCard = en[1];
      }
   }

   private static void pageClick(int button) {
      int pg = Ui.S.page;
      if (pg == 6) {
         SettingsPage.click(button);
      } else if (pg == 7) {
         if (ThemesPage.hover >= 0) {
            setTheme(ThemesPage.hover);
            snd("pop");
         }
      } else if (pg == 8) {
         if (!ConfigsPage.click(button)) {
            CreateConfigPage.click(button);
         }
      } else if (pg == 9) {
         SocialsPage.click(button);
      } else if (pg == 10) {
         KeybindsPage.click(button);
      }
   }

   static void setTheme(int idx) {
      if (idx >= 0 && idx < Theme.NAMES.length && idx != Theme.active) {
         themePrev = Theme.active;
         themeFade = 0.0F;
         themeFading = true;
         Theme.active = idx;
      }
   }

   private static float[] keyGeom(int vi) {
      float[] pn = panel();
      float v426 = pn[0] + pn[2] - 20.0F;
      float ry = rowY(vi);
      float y = ry + 13.0F;
      float x0 = v426 - 228.0F;
      return new float[]{x0, y, 96.0F, 28.0F, x0, x0 + 48.0F, x0 + 48.0F, x0 + 96.0F, v426 - 116.0F, y};
   }

   private static void detailRowClick() {
      float[] pn = panel();
      float x = X;
      float y = Y;
      if (!(y <= pn[11]) && !(x < pn[0]) && !(pn[0] + pn[2] < x)) {
         List<DetailPage.Setting> vs = vis();
         float ry = pn[11] + 14.0F - DetailPage.D.scroll;

         for (int vi = 0; vi < vs.size(); ry += 54.0F) {
            DetailPage.Setting st = vs.get(vi);
            if (!(y < ry) && !(ry + 54.0F <= y)) {
               float v13 = pn[0] + pn[2] - 20.0F;
               switch (st.type) {
                  case 0:
                     float[] g = keyGeom(vi);
                     boolean left = x >= g[4] && g[5] > x && y >= g[1] && g[1] + 28.0F > y;
                     boolean right = x >= g[6] && g[7] > x && y >= g[1] && g[1] + 28.0F > y;
                     if (left) {
                        if (st.key != 0) {
                           if (!st.toggleMode) {
                              return;
                           }

                           st.toggleMode = false;
                           dirty(st);
                           snd("pop");
                        } else {
                           listener.toast("Assign a key first");
                           snd("pop3");
                        }
                     } else if (right) {
                        if (st.key != 0) {
                           if (st.key != 9998 && st.key != 9999) {
                              if (st.toggleMode) {
                                 return;
                              }

                              st.toggleMode = true;
                              dirty(st);
                              snd("pop");
                           } else {
                              listener.toast("Toggle not available for mouse buttons");
                              snd("pop3");
                           }
                        } else {
                           listener.toast("Assign a key first");
                           snd("pop3");
                        }
                     } else if (x >= g[8] && g[8] + 116.0F > x && y >= g[9] && g[9] + 28.0F > y) {
                        capPrevKey = st.key;
                        capPrevToggle = st.toggleMode;
                        capSetting = st;
                        capturing = true;
                        dirty(st);
                        snd("pop");
                     }

                     return;
                  case 1:
                     float ty = ry + 16.0F;
                     if (!(x < v13 - 44.0F) && !(v13 < x) && !(y < ty) && !(ty + 22.0F < y)) {
                        st.bval = !st.bval;
                        dirty(st);
                        snd("pop");
                        return;
                     }

                     return;
                  case 2:
                     float cx = v13 - 56.0F;
                     float cy = ry + 13.0F;
                     if (!(x < cx) && !(cx + 56.0F < x) && !(y < cy) && !(cy + 28.0F < y)) {
                        if (cpOpen && cpSetting == st) {
                           snd("dropdown");
                           closePicker();
                           return;
                        }

                        snd("dropdown");
                        ddOpen = false;
                        msOpen = false;
                        cpSetting = st;
                        cpOpen = true;
                        cpHexEdit = false;
                        loadPicker(st);
                        dirty(st);
                        return;
                     }

                     return;
                  case 3:
                  case 4:
                     float sx = v13 - 308.0F;
                     if (!(x < sx) && !(sx + 200.0F < x) && !(y < ry + 17.0F) && !(ry + 37.0F < y)) {
                        dragSetting = st;
                        float t = Math.min(1.0F, (x - sx) / 200.0F);
                        if (t < 0.0F) {
                           t = 0.0F;
                        }

                        if (st.type == 3) {
                           st.fval = (st.fmax - st.fmin) * t + st.fmin;
                        } else {
                           st.ival = st.imin + (int)((st.imax - st.imin) * t);
                        }

                        dirty(st);
                        snd("pop");
                        return;
                     }

                     return;
                  case 5:
                     float sx = v13 - 308.0F;
                     float span = st.rmax - st.rmin;
                     float k1 = (st.lo - st.rmin) / span * 200.0F + sx;
                     float k2 = (st.hi - st.rmin) / span * 200.0F + sx;
                     if (!(y < ry + 17.0F) && !(ry + 37.0F < y)) {
                        float d1 = Math.abs(x - k1);
                        float d2 = Math.abs(x - k2);
                        if (d1 > 15.0F && d2 > 15.0F) {
                           return;
                        }

                        dragSetting = st;
                        rangeDragLo = d2 > d1;
                        rangeDragHi = d2 <= d1;
                        dirty(st);
                        snd("pop");
                        return;
                     }

                     return;
                  case 6:
                     float bx = v13 - 140.0F;
                     float by = ry + 13.0F;
                     if (!(x < bx) && !(bx + 140.0F < x) && !(y < by) && !(by + 28.0F < y) && st.opts.length != 0) {
                        int cur = 0;

                        for (int i = 0; i < st.opts.length; i++) {
                           if (st.opts[i].equals(st.sval)) {
                              cur = i;
                              break;
                           }
                        }

                        st.sval = st.opts[(cur + 1) % st.opts.length];
                        Data.applyVisibility(DetailPage.D.settings);
                        dirty(st);
                        snd("pop");
                        return;
                     }

                     return;
                  case 7:
                     float bx = v13 - 140.0F;
                     float by = ry + 13.0F;
                     if (!(x < bx) && !(bx + 140.0F < x) && !(y < by) && !(by + 28.0F < y) && st.opts.length != 0) {
                        if (msOpen && msSetting == st) {
                           snd("dropdown");
                           msOpen = false;
                           msSetting = null;
                        } else {
                           snd("dropdown");
                           ddOpen = false;
                           ddSetting = null;
                           cpOpen = false;
                           cpSetting = null;
                           cpHexEdit = false;
                           msSetting = st;
                           msOpen = true;
                        }

                        dirty(st);
                        return;
                     }

                     return;
                  case 8:
                     float by = ry + 13.0F;
                     if (!(x < v13 - 240.0F) && !(v13 < x) && !(y < by) && !(by + 28.0F < y)) {
                        textSetting = st;
                        textEdit = true;
                        textBuf.setLength(0);
                        textBuf.append(st.sval == null ? "" : st.sval);
                        dirty(st);
                        snd("pop");
                        return;
                     }

                     return;
                  default:
                     return;
               }
            }

            vi++;
         }
      }
   }

   private static void rDown() {
      Ui.State s = Ui.S;
      ModulesPage.St p = ModulesPage.P;
      int hr = DetailPage.D.hoverRow;
      if (s.page < 6 && p.hoverCard >= 0 && hr >= 0 && detailOpenNow()) {
         List<DetailPage.Setting> vs = vis();
         if (hr < vs.size()) {
            DetailPage.Setting st = vs.get(hr);
            if (st.type == 6 && st.opts.length > 0) {
               if (ddOpen && ddSetting == st) {
                  snd("dropdown");
                  ddOpen = false;
                  ddSetting = null;
               } else {
                  snd("dropdown");
                  msOpen = false;
                  msSetting = null;
                  cpOpen = false;
                  cpSetting = null;
                  cpHexEdit = false;
                  ddSetting = st;
                  ddOpen = true;
                  dirty(st);
               }

               return;
            }

            if (st.type == 0 && !capturing) {
               if (st.key != 0 && st.key != 9998 && st.key != 9999) {
                  st.toggleMode = !st.toggleMode;
                  dirty(st);
                  snd("pop");
                  return;
               }
            } else {
               if (st.type == 7 && st.opts.length > 0) {
                  if (msOpen && msSetting == st) {
                     snd("dropdown");
                     msOpen = false;
                     msSetting = null;
                  } else {
                     snd("dropdown");
                     ddOpen = false;
                     ddSetting = null;
                     cpOpen = false;
                     cpSetting = null;
                     cpHexEdit = false;
                     msSetting = st;
                     msOpen = true;
                     dirty(st);
                  }

                  return;
               }

               if (st.type == 2) {
                  if (cpOpen && cpSetting == st) {
                     snd("dropdown");
                     cpOpen = false;
                     cpSetting = null;
                  } else {
                     snd("dropdown");
                     ddOpen = false;
                     msOpen = false;
                     cpSetting = st;
                     cpOpen = true;
                     loadPicker(st);
                  }

                  return;
               }
            }
         }
      }

      if (capturing && capSetting != null && s.page < 6) {
         boolean hold = !capSetting.toggleMode;
         capSetting.key = 9998;
         capSetting.toggleMode = false;
         dirty(capSetting);
         if (!hold) {
            listener.toast("Mode set to Hold (Toggle not available for mouse buttons)");
         }

         endCapture();
         snd("pop");
      } else if (s.page < 6 && !detailOpenNow() && p.hoverCard >= 0) {
         List<int[]> e = entries();
         int k = p.hoverCard;
         if (k < e.size()) {
            int[] en = e.get(k);
            if (p.gamemodes && s.page != en[0]) {
               s.page = en[0];
               p.cat = en[0];
            }

            ModulesPage.Mod m = mod(en[0], en[1]);
            if (m != null) {
               openDetail(m);
               snd("pop");
               snd("woosh");
            }
         }
      } else {
         if (s.page >= 6) {
            pageClick(1);
         }
      }
   }

   public static void mouseUp(int button) {
      if (active) {
         if (button == 0) {
            syncMouse();
            down = false;
            windowDragging = false;
            if (dragSetting != null) {
               dirty(dragSetting);
               dragSetting = null;
               rangeDragLo = false;
               rangeDragHi = false;
            }

            if (cpDragSV || cpDragHue || cpDragAlpha) {
               dirty(cpSetting);
               cpDragSV = false;
               cpDragHue = false;
               cpDragAlpha = false;
            }
         }
      }
   }

   public static void scroll(double dy) {
      if (active) {
         syncMouse();
         if (!WidgetsPage.scroll(dy)) {
            Ui.State s = Ui.S;
            float notch = (float)dy;
            if (searchAlpha > 0.2F && !results.isEmpty()) {
               float h = searchPopupH;
               float total = 0.0F;
               boolean first = true;
               int lastType = 0;

               for (Input.Result r : results) {
                  if (first || r.type != lastType) {
                     total += 26.0F;
                     lastType = r.type;
                     first = false;
                  }

                  total += 46.0F;
               }

               float mxs = Math.max(0.0F, total - (h - 24.0F));
               searchScrollTarget -= notch * 40.0F;
               searchScrollTarget = searchScrollTarget < 0.0F ? 0.0F : Math.min(searchScrollTarget, mxs);
            } else if (s.page == 7) {
               themeScrollTarget -= notch * 40.0F;
               float m = (Theme.NAMES.length + 2) / 3 * 140.0F - 20.0F - 575.0F;
               if (m < 0.0F) {
                  m = 0.0F;
               }

               themeScrollTarget = Math.min(themeScrollTarget, m) < 0.0F ? 0.0F : Math.min(m, themeScrollTarget);
            } else if (s.page < 6) {
               if (detailOpenNow()) {
                  detailScrollTarget -= notch * 40.0F;
                  float m = panel()[13];
                  detailScrollTarget = Math.min(detailScrollTarget, m) < 0.0F ? 0.0F : Math.min(m, detailScrollTarget);
               } else {
                  scrollTarget -= notch * 40.0F;
                  Input.Layout L = layout();
                  float k = Math.max(1.0F, L.total / 600.0F);
                  scrollTarget -= k * 40.0F * 0.1F * notch;
                  scrollTarget = Math.min(scrollTarget, L.max) >= 0.0F ? Math.min(L.max, scrollTarget) : 0.0F;
               }
            } else {
               if (s.page == 6) {
                  SettingsPage.scroll(dy);
               } else if (s.page == 8) {
                  if (!ConfigsPage.scroll(dy)) {
                     CreateConfigPage.scroll(dy);
                  }
               } else if (s.page == 9) {
                  SocialsPage.scroll(dy);
               } else if (s.page == 10) {
                  KeybindsPage.scroll(dy);
               }
            }
         }
      }
   }

   public static int toVk(int g) {
      if (g >= 65 && g <= 90) {
         return g;
      } else if (g >= 48 && g <= 57) {
         return g;
      } else {
         switch (g) {
            case 32:
               return 32;
            case 39:
               return 222;
            case 44:
               return 188;
            case 45:
               return 189;
            case 46:
               return 190;
            case 47:
               return 191;
            case 59:
               return 186;
            case 61:
               return 187;
            case 91:
               return 219;
            case 92:
               return 220;
            case 93:
               return 221;
            case 96:
               return 192;
            case 256:
               return 27;
            case 257:
               return 13;
            case 258:
               return 9;
            case 259:
               return 8;
            case 260:
               return 45;
            case 261:
               return 46;
            case 262:
               return 39;
            case 263:
               return 37;
            case 264:
               return 40;
            case 265:
               return 38;
            case 266:
               return 33;
            case 267:
               return 34;
            case 268:
               return 36;
            case 269:
               return 35;
            case 280:
               return 20;
            case 281:
               return 145;
            case 282:
               return 144;
            case 283:
               return 44;
            case 284:
               return 19;
            case 330:
               return 110;
            case 331:
               return 111;
            case 332:
               return 106;
            case 333:
               return 109;
            case 334:
               return 107;
            case 335:
               return 13;
            case 340:
               return 160;
            case 341:
               return 162;
            case 342:
               return 164;
            case 343:
               return 91;
            case 344:
               return 161;
            case 345:
               return 163;
            case 346:
               return 165;
            case 347:
               return 92;
            case 348:
               return 93;
            default:
               if (g >= 290 && g <= 313) {
                  return 112 + (g - 290);
               } else {
                  return g >= 320 && g <= 329 ? 96 + (g - 320) : 0;
               }
         }
      }
   }

   public static void key(int glfwKey) {
      if (active) {
         syncMouse();
         if (!WidgetsPage.key(glfwKey)) {
            int vk = toVk(glfwKey);
            if (vk != 0) {
               int pg = Ui.S.page;
               if (vk != menuKey && !textEdit && !capturing && !capturingMenuKey) {
                  if (pg == 6 && SettingsPage.key(glfwKey)) {
                     return;
                  }

                  if (pg == 8 && (ConfigsPage.key(glfwKey) || CreateConfigPage.key(glfwKey))) {
                     return;
                  }

                  if (pg == 9 && SocialsPage.key(glfwKey)) {
                     return;
                  }

                  if (pg == 10 && KeybindsPage.key(glfwKey)) {
                     return;
                  }
               }

               keyDown(vk);
               if (vk == 8 || vk == 13 || vk == 27) {
                  onChar(vk);
               }
            }
         }
      }
   }

   public static void typed(int cp) {
      if (active) {
         syncMouse();
         if (!WidgetsPage.typed(cp)) {
            int pg = Ui.S.page;
            if (!textEdit && !cpHexEdit && !Ui.S.searchFocused) {
               if (pg == 6 && SettingsPage.typed(cp)) {
                  return;
               }

               if (pg == 8 && (ConfigsPage.typed(cp) || CreateConfigPage.typed(cp))) {
                  return;
               }

               if (pg == 9 && SocialsPage.typed(cp)) {
                  return;
               }

               if (pg == 10 && KeybindsPage.typed(cp)) {
                  return;
               }
            }

            onChar(cp);
         }
      }
   }

   public static void escape() {
      if (!WidgetsPage.escape()) {
         keyDown(27);
         onChar(27);
      }
   }

   private static void commitText() {
      if (textSetting != null && vis().contains(textSetting)) {
         textSetting.sval = textBuf.toString();
         dirty(textSetting);
      }
   }

   static void keyDown(int v5) {
      Ui.State s = Ui.S;
      if (v5 == menuKey) {
         snd("pop3");
         close = true;
      } else {
         if (s.searchFocused) {
            if (v5 == 40 && !results.isEmpty()) {
               searchSel = Math.min(results.size() - 1, searchSel + 1);
               if (searchSel < 0) {
                  searchSel = 0;
               }

               followSel();
               snd("hover");
               return;
            }

            if (v5 == 38 && !results.isEmpty()) {
               searchSel = searchSel - 1 >= 0 ? searchSel - 1 : 0;
               followSel();
               snd("hover");
               return;
            }

            if (v5 == 13 && searchSel >= 0 && searchSel < results.size()) {
               snd("pop2");
               activateResult(results.get(searchSel));
               clearSearch();
               return;
            }

            if (v5 == 27) {
               snd("pop3");
               clearSearch();
               return;
            }
         } else if (v5 == 27 && textEdit) {
            commitText();
            textEdit = false;
            textSetting = null;
            snd("pop3");
            return;
         }

         if (v5 == 86 && ctrlDown && textEdit && textSetting != null) {
            String c = clipboard.get();
            if (c != null) {
               for (char ch : c.toCharArray()) {
                  if (ch >= ' ' && ch <= '~') {
                     textBuf.append(ch);
                  }
               }

               commitText();
            }
         }

         if (textEdit) {
            if (v5 == 8) {
               if (textBuf.length() == 0) {
                  return;
               }

               textBuf.setLength(textBuf.length() - 1);
               commitText();
               snd("pop");
               return;
            }

            if (v5 == 13) {
               commitText();
               snd("pop");
               textEdit = false;
               textSetting = null;
               return;
            }
         }

         if (capturingMenuKey) {
            if (v5 != 27 && v5 != 46) {
               menuKey = v5;
               capturingMenuKey = false;
               listener.settingChanged(-1, -1, -1);
               snd("pop2");
            } else {
               capturingMenuKey = false;
               snd("pop3");
            }
         } else if (v5 != 27 && v5 != 46) {
            if (capturing && capSetting != null && s.page < 6) {
               capSetting.key = v5;
               if (capPrevKey <= 0) {
                  capSetting.toggleMode = true;
               }

               dirty(capSetting);
               endCapture();
               snd("pop2");
            }
         } else if (capturing && capSetting != null) {
            capSetting.key = 0;
            dirty(capSetting);
            endCapture();
            snd("pop3");
         } else {
            if (v5 == 27) {
               if (cpOpen) {
                  snd("dropdown");
                  closePicker();
                  return;
               }

               if (ddOpen || msOpen) {
                  snd("dropdown");
                  ddOpen = false;
                  ddSetting = null;
                  msOpen = false;
                  msSetting = null;
                  return;
               }

               if (detailOpen && s.page < 6) {
                  closeDetail();
                  snd("pop3");
                  return;
               }

               close = true;
            }
         }
      }
   }

   static void onChar(int c) {
      Ui.State s = Ui.S;
      if (c != 8 && textEdit && textSetting != null) {
         if (c >= 32 && c <= 126) {
            textBuf.append((char)c);
            commitText();
            snd("pop");
         }
      } else if (cpHexEdit && cpOpen && cpSetting != null) {
         if (c == 8) {
            if (cpHex.length() > 0) {
               cpHex.setLength(cpHex.length() - 1);
               snd("pop");
            }
         } else if (c == 13 || c == 10) {
            float[] col = parseHex(cpHex.toString());
            if (col != null && s.page < 6) {
               cpSetting.color = col;
               loadPickerKeepHex(col);
               dirty(cpSetting);
               snd("pop");
            }

            cpHexEdit = false;
         } else if (c == 27) {
            cpHexEdit = false;
            snd("pop");
         } else {
            boolean ok = c >= 48 && c <= 57 || c >= 65 && c <= 70 || c >= 97 && c <= 102 || c == 35;
            if (ok && cpHex.length() < 9) {
               cpHex.append((char)c);
               if (cpHex.length() == 7 || cpHex.length() == 9) {
                  float[] col = parseHex(cpHex.toString());
                  if (col != null && s.page < 6) {
                     cpSetting.color = col;
                     loadPickerKeepHex(col);
                     dirty(cpSetting);
                     snd("pop");
                  }
               }
            }
         }
      } else {
         if (s.searchFocused) {
            if (c == 8) {
               if (!s.search.isEmpty()) {
                  s.search = s.search.substring(0, s.search.length() - 1);
                  searchSel = -1;
                  searchScrollTarget = 0.0F;
                  snd("pop");
                  resetSearchPopups();
               }

               return;
            }

            if (c == 13) {
               s.searchFocused = false;
               return;
            }

            if (c >= 32 && c <= 126) {
               s.search = s.search + (char)c;
               scrollTarget = 0.0F;
               searchSel = 0;
               searchScrollTarget = 0.0F;
               resetSearchPopups();
               snd("pop");
            }
         }
      }
   }

   private static void loadPickerKeepHex(float[] col) {
      float[] h = rgb2hsv(col[0], col[1], col[2]);
      cpHue = h[0];
      cpSat = h[1];
      cpVal = h[2];
      cpAlpha = col[3];
   }

   private static void resetSearchPopups() {
      msOpen = false;
      cpOpen = false;
      ddSetting = null;
      msSetting = null;
      cpSetting = null;
   }

   static final class Layout {
      float[][] r;
      float[] hdr;
      float total;
      float max;
   }

   public interface Listener {
      default void sound(String name) {
      }

      default void settingChanged(int cat, int mod, int setting) {
      }

      default void toast(String msg) {
      }
   }

   public static final class Result {
      public int type;
      public String title;
      public String label;
      public int page;
      public int idx;
      public int sub;
   }
}
