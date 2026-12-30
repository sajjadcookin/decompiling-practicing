package dev.zprestige.prestige.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ConfigsPage {
   public static final List<ConfigsPage.Cfg> publicCfgs = new ArrayList<>();
   public static final List<ConfigsPage.Cfg> personalCfgs = new ArrayList<>();
   public static int tab = 0;
   public static String query = "";
   public static boolean searchFocused;
   public static boolean loading;
   public static int pageIndex = 0;
   public static int pageTotal = 756;
   public static float scrollCur;
   public static float scrollTarget;
   public static float spin;
   public static int selected = -1;
   public static int hoverCard = -1;
   public static int hoverBtn = -1;
   public static int hoverArrow = -1;
   public static String currentUser = "";
   public static float tabPos = 0.0F;
   public static final float[] tabHover = new float[3];
   public static float tabEnter = 1.0F;
   public static boolean freezeTabs;
   private static int lastTab = 0;
   public static ConfigsPage.Hook onDownload = c -> {};
   public static ConfigsPage.Hook onEdit = c -> {};
   public static ConfigsPage.Hook onUpdate = c -> {};
   public static ConfigsPage.Hook onDelete = c -> {};
   public static Runnable onPageChange = () -> {};
   public static Runnable onSearch = () -> {};
   public static Runnable onTabChange = () -> {};
   private static final Map<Integer, float[]> ANIM = new HashMap<>();

   private ConfigsPage() {
   }

   static List<ConfigsPage.Cfg> list() {
      return tab == 0 ? publicCfgs : personalCfgs;
   }

   public static float enter() {
      float a = Lib.easeOutCubic(tabEnter);
      float b = Lib.easeOutCubic(ThemesPage.enterB);
      return Math.min(a, b);
   }

   static float x0() {
      return Ui.S.sideW + 30.0F;
   }

   static float cardW() {
      return (1100.0F - Ui.S.sideW - 60.0F - 40.0F) / 3.0F;
   }

   static boolean inRect(float x, float y, float w, float h) {
      return Input.mx >= x && Input.mx <= x + w && Input.my >= y && Input.my <= y + h;
   }

   public static void draw() {
      Ui.State S = Ui.S;
      float dt = S.dt;
      float v108 = x0();
      hoverCard = -1;
      hoverBtn = -1;
      Lib.textBox("Configs", v108, 30.0F, 400.0F, 30.0F, 8, Theme.text(), false, false);
      String[] names = new String[]{"Public configs", "Personal configs", "Create config"};
      float v347 = v108 + 150.0F + 12.0F;
      float v348 = v108 + 324.0F;
      float[] tx = new float[]{v108, v347, v348};

      for (int i = 0; i < 3; i++) {
         boolean in = inRect(tx[i], 75.0F, 150.0F, 36.0F) && Input.my >= 75.0F && Input.my <= 111.0F;
         if (!freezeTabs) {
            tabHover[i] = Lib.smooth(tabHover[i], in ? 1.0F : 0.0F, dt, 10.0F);
         }
      }

      if (!freezeTabs) {
         tabPos = Lib.smooth(tabPos, tab, dt, 16.0F);
      }

      for (int ix = 0; ix < 3; ix++) {
         float[] c = Lib.lerp(Theme.surface(), Theme.hover(), tabHover[ix]);
         Lib.rect(tx[ix], 75.0F, 150.0F, 36.0F, 8.0F, true, c);
      }

      Lib.rect(tabPos * 162.0F + v108, 75.0F, 150.0F, 36.0F, 8.0F, true, Theme.accent());

      for (int ix = 0; ix < 3; ix++) {
         float t = 1.0F - Math.abs(ix - tabPos);
         if (t < 0.0F) {
            t = 0.0F;
         }

         float[] c = Lib.lerp(Theme.muted(), Theme.text(), t);
         Lib.textBox(names[ix], tx[ix], 75.0F, 150.0F, 36.0F, 3, c, true, true);
      }

      float v362 = v348 + 150.0F + 24.0F;
      if (tab <= 1) {
         drawSearch(v362);
      }

      float v875 = enter();
      if (tab == 2) {
         CreateConfigPage.draw();
      } else if (loading) {
         drawSpinner();
      } else {
         drawGrid(v108, v875);
         if (tab == 0 && pageTotal > 0) {
            drawPager(v108);
         }
      }
   }

   static void drawSearch(float v362) {
      boolean hov = inRect(v362, 75.0F, 260.0F, 36.0F);
      float[] fill = searchFocused ? Theme.e1D60() : (hov ? Theme.hover() : Theme.surface());
      Lib.rect(v362, 75.0F, 260.0F, 36.0F, 8.0F, true, fill);
      Lib.rect(v362, 75.0F, 260.0F, 36.0F, 8.0F, false, searchFocused ? Theme.accent() : Theme.e26C0());
      Ui.searchIcon(v362 + 12.0F, 85.5F, 15.0F, Theme.muted());
      boolean empty = query.isEmpty();
      float[] col = empty ? Theme.muted() : Theme.text();
      String s = empty ? (tab == 0 ? "Search public configs" : "Search your configs") : query;
      float v373 = v362 + 36.0F;
      float tw = Lib.textSize(s, 4)[0];
      if (searchFocused && !empty && !(tw <= 214.0F)) {
         Lib.pushClip(v373, 77.0F, 214.0F, 32.0F);
         Lib.textBox(s, 214.0F - tw + v373, 75.0F, 214.0F, 36.0F, 4, col, false, true);
         Lib.popClip();
      } else {
         Lib.textBoxEllipsis(s, v373, 75.0F, 214.0F, 36.0F, 4, col, false, true);
      }

      if (searchFocused && (System.currentTimeMillis() / 500L & 1L) == 0L) {
         float qw = empty ? 0.0F : Lib.textSize(query, 4)[0];
         float cx = Math.min(v373 + 214.0F, qw + v373);
         Lib.line(cx, 85.0F, cx, 101.0F, 1.5F, Theme.accent());
      }
   }

   static void drawSpinner() {
      float S0 = Ui.S.sideW;
      float cx = (1100.0F - S0) * 0.5F + S0;
      float k = (float)(Math.sin(Ui.S.time * 0.9F * (float) (Math.PI * 2) + 0.0F) * 0.5 + 0.5) * 0.15F + 0.85F;
      float r = k * 15.0F;

      for (int i = 0; i < 8; i++) {
         float ang = (i * 45.0F + spin) * 0.01745328F;
         float px = (float)Math.cos(ang) * r + cx;
         float py = (float)Math.sin(ang) * r + 350.0F;
         float[] g = (float[])Theme.e2210().clone();
         g[3] = (1.0F - i * 0.125F) * 0.35F;
         Lib.circleFilled(px, py, k * 4.0F, g);
         float[] a = Theme.accent();
         Lib.circleFilled(px, py, k + k, new float[]{a[0], a[1], a[2], 1.0F - i * 0.125F});
      }

      Lib.textBox("Fetching more configs", cx - 150.0F, 400.0F, 300.0F, 30.0F, 3, Theme.muted(), true, true);
   }

   static void drawGrid(float v108, float v875) {
      Ui.State S = Ui.S;
      float v107 = S.sideW;
      boolean pub = tab == 0;
      float clipH = pub ? 514.0F : 554.0F;
      float scr = pub ? scrollCur : 0.0F;
      Lib.pushClip(v107, 131.0F, 1100.0F - v107, clipH);
      float v389 = 1100.0F - v107 - 60.0F;
      float w = (v389 - 40.0F) / 3.0F;
      float v391 = 131.0F - scr;
      List<ConfigsPage.Cfg> L = list();
      float stagMax = pub ? 0.45F : 0.45F;

      for (int i = 0; i < L.size(); i++) {
         float x = i % 3 * (w + 20.0F) + v108;
         float y = i / 3 * 200.0F + v391;
         boolean in = !(Input.mx < x) && !(x + w < Input.mx) && !(Input.my < y) && !(y + 180.0F < Input.my);
         boolean sel = selected == i;
         int btn = -1;
         if (in) {
            hoverCard = i;
            btn = hitButton(L.get(i), i, x, y, w, sel);
            hoverBtn = btn;
         }

         float st = ThemesPage.stagger(v875, i, 0.05F, stagMax);
         Lib.pushTransform(w * 0.5F + x, (1.0F - st) * 22.0F + y + 90.0F, 0.0F, st * 0.04F + 0.96F);
         card(L.get(i), x, (1.0F - st) * 22.0F + y, w, in, btn, sel);
         Lib.popTransform();
      }

      if (L.isEmpty()) {
         float[] c = Theme.muted();
         if (!pub) {
            Lib.textBoxEllipsis("No configs yet. Make one in the Create tab.", v108, 171.0F, v389, 30.0F, 3, c, true, true);
         } else if (query.isEmpty()) {
            Lib.textBoxEllipsis("No public configs available.", v108, 171.0F, v389, 30.0F, 3, c, true, true);
         } else {
            Lib.textBoxEllipsis("No public configs match \"" + query + "\".", v108, 171.0F, v389, 30.0F, 3, c, true, true);
         }
      }

      Lib.popClip();
   }

   static int hitButton(ConfigsPage.Cfg c, int idx, float x, float y, float w, boolean sel) {
      float by = y + 180.0F - 16.0F - 32.0F;
      if (!(Input.my < by) && !(by + 32.0F < Input.my)) {
         float mx = Input.mx;
         float bx = x + 16.0F;
         if (sel) {
            float cell = (w - 32.0F - 16.0F) / 3.0F;
            if (mx >= bx && bx + cell >= mx) {
               return 0;
            }

            if (mx >= bx + cell + 8.0F && bx + cell + 8.0F + cell >= mx) {
               return 1;
            }

            if (mx >= bx + (cell + 8.0F) * 2.0F && x + w - 16.0F >= mx) {
               return 2;
            }
         } else if (c.owned) {
            float cellx = (w - 32.0F - 8.0F) * 0.5F;
            if (mx >= bx && bx + cellx >= mx) {
               return 0;
            }

            if (mx >= bx + cellx + 8.0F && x + w - 16.0F >= mx) {
               return 1;
            }
         } else if (mx >= bx && x + w - 16.0F >= mx) {
            return 0;
         }

         return -1;
      } else {
         return -1;
      }
   }

   static float[] anim(ConfigsPage.Cfg c) {
      return ANIM.computeIfAbsent(c.id, k -> new float[]{0.0F, 0.0F, 0.0F, c.downloads});
   }

   static void card(ConfigsPage.Cfg c, float x, float y, float w, boolean hovered, int btn, boolean sel) {
      float dt = Ui.S.dt;
      float[] an = anim(c);
      if (dt > 0.0F) {
         an[0] += ((hovered ? 1.0F : 0.0F) - an[0]) * (1.0F - (float)Math.exp(dt * -12.0F));
      }

      float pt = hovered && Input.down ? 1.0F : 0.0F;
      if (dt > 0.0F) {
         an[1] += (pt - an[1]) * (1.0F - (float)Math.exp(dt * -30.0F));
      }

      if (c.downloads > an[3]) {
         an[2] = 1.0F;
      }

      an[3] = c.downloads;
      if (dt > 0.0F) {
         an[2] += (0.0F - an[2]) * (1.0F - (float)Math.exp(dt * -3.0F));
      }

      if (Lib.STEADY) {
         an[0] = hovered ? 1.0F : 0.0F;
         an[1] = 0.0F;
      }

      float h = an[0];
      float p = an[1];
      float fl = an[2];
      Lib.pushTransform(w * 0.5F + x, y + 90.0F, 0.0F, h * 0.015F + 1.0F - p * 0.02F);
      float[] ss = new float[]{h * 8.0F + 18.0F, h * 5.0F + 10.0F, h * 2.0F + 4.0F};
      float[] so = new float[]{h * 10.0F + 14.0F, h * 6.0F + 7.0F, h * 3.0F + 3.0F};
      float[] sa = new float[]{h * 0.05F + 0.06F, h * 0.08F + 0.12F, h * 0.12F + 0.22F};

      for (int i = 0; i < 3; i++) {
         float s = ss[i];
         Lib.fillRect(x - s, y - s * 0.35F + so[i], s + s + w, s * 0.8F + 180.0F, s + 10.0F, new float[]{0.0F, 0.0F, 0.0F, sa[i]});
      }

      float[] sb = Theme.sidebar();
      Lib.fillRect(x, y, w, 180.0F, 10.0F, new float[]{sb[0], sb[1], sb[2], h * 0.1F + 0.62F});
      Lib.fillRect(x + 6.0F, y + 0.5F, w - 12.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, h * 0.1F + 0.08F});
      Lib.strokeRect(x, y, w, 180.0F, 10.0F, 1.0F, Lib.lerp(Theme.e26C0(), Theme.e2850(), h));
      String dl = Integer.toString(c.downloads);
      float numW = Lib.textSize(dl, 4)[0] + 24.0F;
      float px = w + x - 16.0F - numW;
      Lib.textBoxEllipsis(c.name, x + 16.0F, y + 16.0F, px - (x + 16.0F) - 8.0F, 24.0F, 5, Theme.text(), false, false);
      float[] ac = Theme.accent();
      Lib.fillRect(px, y + 16.0F, numW, 22.0F, 4.0F, new float[]{ac[0], ac[1], ac[2], fl * 0.55F + 0.15F});
      if (fl > 0.02F) {
         float[] g = Theme.e2210();
         Lib.fillRect(px - 3.0F, y + 13.0F, numW + 6.0F, 28.0F, 6.0F, new float[]{g[0], g[1], g[2], fl * 0.35F});
      }

      if (!dl.isEmpty()) {
         float[] sz = Lib.textSize(dl, 4);
         Lib.text(dl, (numW - sz[0]) * 0.5F + px, (22.0F - sz[1]) * 0.5F + y + 16.0F, 4, ac);
      }

      ModulesPage.wrapped(c.desc, x + 16.0F, y + 16.0F + 28.0F, w - 32.0F, 4, Theme.muted(), 2);
      float[] acol;
      if (c.owned) {
         acol = Theme.e2E90();
      } else if (!currentUser.isEmpty() && currentUser.equals(c.author)) {
         acol = Theme.accent();
      } else {
         acol = Theme.muted();
      }

      float half = w * 0.5F - 16.0F;
      float ay = y + 16.0F + 72.0F;
      if (half > 0.0F) {
         Lib.text(Lib.ellipsize("by " + c.author, 4, half), x + 16.0F, ay, 4, acol);
      }

      float dwid = Lib.textSize(c.date, 4)[0];
      float dx = w + x - 16.0F - Math.min(dwid, half);
      if (!c.date.isEmpty() && half > 0.0F) {
         Lib.text(Lib.ellipsize(c.date, 4, half), dx, ay, 4, Theme.muted());
      }

      float tx = x + 16.0F;
      float ty = y + 16.0F + 92.0F;
      if (c.tags.isEmpty()) {
         float tw = Lib.textSize("No tags", 4)[0] + 12.0F;
         float[] m = Theme.muted();
         Lib.fillRect(tx, ty, tw, 20.0F, 4.0F, new float[]{m[0], m[1], m[2], 0.2F});
         Lib.text("No tags", tx + 6.0F, ty + 2.0F, 4, m);
      } else {
         float lim = w + x - 16.0F;

         for (String tg : c.tags) {
            float tw = Lib.textSize(tg, 4)[0] + 12.0F;
            if (tw + tx > lim) {
               break;
            }

            Lib.fillRect(tx, ty, tw, 20.0F, 4.0F, new float[]{ac[0], ac[1], ac[2], 0.2F});
            if (!tg.isEmpty()) {
               Lib.text(tg, tx + 6.0F, ty + 2.0F, 4, ac);
            }

            tx += tw + 6.0F;
         }
      }

      float by = y + 180.0F - 16.0F - 32.0F;
      float bh = 32.0F;
      float bx = x + 16.0F;
      float avail = w - 32.0F;
      float[] white = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
      if (sel) {
         float cell = (avail - 16.0F) / 3.0F;
         secondary(bx, by, cell, bh, btn == 0);
         Lib.textBox("Back", bx, by, cell, bh, 4, Theme.text(), true, true);
         float ux = bx + cell + 8.0F;
         primary(ux, by, cell, bh, btn == 1);
         Lib.textBox("Update", ux, by, cell, bh, 4, white, true, true);
         float dx2 = ux + cell + 8.0F;
         if (btn == 2) {
            for (int i = 3; i >= 1; i--) {
               float v = i * 3.0F;
               Lib.fillRect(dx2 - v, by - v, v + v + cell, v + v + bh, v + 6.0F, new float[]{0.937F, 0.267F, 0.267F, 0.1F / i});
            }
         }

         Lib.fillRect(dx2, by, cell, bh, 6.0F, btn == 2 ? new float[]{0.937F, 0.267F, 0.267F, 1.0F} : new float[]{0.7496F, 0.2136F, 0.2136F, 1.0F});
         Lib.textBox("Delete", dx2, by, cell, bh, 4, white, true, true);
      } else if (c.owned) {
         float cell = (avail - 8.0F) * 0.5F;
         primary(bx, by, cell, bh, btn == 0);
         Lib.textBox("Download", bx, by, cell, bh, 4, white, true, true);
         float ex = bx + cell + 8.0F;
         secondary(ex, by, cell, bh, btn == 1);
         Lib.textBox("Edit", ex, by, cell, bh, 4, Theme.text(), true, true);
      } else {
         primary(bx, by, avail, bh, btn == 0);
         Lib.textBox("Download", bx, by, avail, bh, 4, white, true, true);
      }

      Lib.popTransform();
   }

   static void primary(float x, float y, float w, float h, boolean hot) {
      float[] a = Theme.accent();
      float[] fill;
      if (hot) {
         for (int i = 3; i >= 1; i--) {
            float v = i * 3.0F;
            Lib.fillRect(x - v, y - v, v + v + w, v + v + h, v + 6.0F, new float[]{a[0], a[1], a[2], 0.1F / i});
         }

         fill = new float[]{a[0], a[1], a[2], a[3]};
      } else {
         fill = new float[]{a[0] * 0.85F, a[1] * 0.85F, a[2] * 0.85F, 1.0F};
      }

      Lib.fillRect(x, y, w, h, 6.0F, fill);
   }

   static void secondary(float x, float y, float w, float h, boolean hot) {
      float[] s = Theme.sidebar();
      Lib.fillRect(x, y, w, h, 6.0F, new float[]{s[0], s[1], s[2], hot ? 0.85F : 0.55F});
      Lib.strokeRect(x, y, w, h, 6.0F, 1.0F, hot ? Theme.e2850() : Theme.e26C0());
   }

   static void drawPager(float v108) {
      float v389 = 1100.0F - Ui.S.sideW - 60.0F;
      float v419 = v389 * 0.5F + v108;
      String s = pageIndex + "/" + pageTotal;
      Lib.textBox(s, v419 - 30.0F, 660.0F, 60.0F, 25.0F, 3, Theme.text(), true, true);
      if (pageIndex > 0) {
         float x = v419 - 50.0F - 30.0F;
         arrow("<", x, hoverArrow == 0);
      }

      if (pageIndex < pageTotal) {
         arrow(">", v419 + 50.0F, hoverArrow == 1);
      }
   }

   static void arrow(String g, float x, boolean hot) {
      Lib.rect(x, 655.0F, 30.0F, 30.0F, 6.0F, true, hot ? Theme.hover() : Theme.surface());
      Lib.rect(x, 655.0F, 30.0F, 30.0F, 6.0F, false, hot ? Theme.accent() : Theme.e26C0());
      Lib.textBox(g, x, 655.0F, 30.0F, 30.0F, 1, hot ? Theme.accent() : Theme.muted(), true, true);
   }

   public static boolean click(int button) {
      if (button != 0) {
         return false;
      } else {
         float v108 = x0();
         if (Input.my >= 75.0F && Input.my <= 111.0F) {
            int t = -1;
            if (Input.mx >= v108 && v108 + 150.0F >= Input.mx) {
               t = 0;
            } else if (Input.mx >= v108 + 162.0F && v108 + 312.0F >= Input.mx) {
               t = 1;
            } else if (Input.mx >= v108 + 324.0F && v108 + 474.0F >= Input.mx) {
               t = 2;
            }

            if (t >= 0) {
               setTab(t);
               return true;
            }

            if (tab <= 1 && Input.mx >= v108 + 498.0F && v108 + 758.0F >= Input.mx) {
               searchFocused = true;
               return true;
            }
         }

         if (tab == 2) {
            return false;
         } else {
            if (tab <= 1) {
               searchFocused = false;
            }

            if (loading) {
               return false;
            } else {
               if (tab == 0) {
                  float v419 = (1100.0F - Ui.S.sideW - 60.0F) * 0.5F + v108;
                  float pv = v419 - 50.0F;
                  float nx = v419 + 50.0F;
                  if (Input.mx >= pv - 30.0F && pv >= Input.mx && Input.my >= 655.0F && Input.my <= 685.0F && pageIndex > 0) {
                     pageIndex--;
                     resetList();
                     onPageChange.run();
                     return true;
                  }

                  if (Input.mx >= nx && nx + 30.0F >= Input.mx && Input.my >= 655.0F && Input.my <= 685.0F && pageIndex < pageTotal) {
                     pageIndex++;
                     resetList();
                     onPageChange.run();
                     return true;
                  }
               }

               if (hoverCard >= 0 && hoverCard < list().size() && hoverBtn >= 0) {
                  ConfigsPage.Cfg c = list().get(hoverCard);
                  if (selected == hoverCard) {
                     if (hoverBtn == 0) {
                        selected = -1;
                     } else if (hoverBtn == 1) {
                        onUpdate.run(c);
                     } else if (hoverBtn == 2 && c.owned) {
                        onDelete.run(c);
                     }
                  } else if (hoverBtn == 0) {
                     onDownload.run(c);
                  } else if (hoverBtn == 1 && c.owned) {
                     selected = hoverCard;
                     onEdit.run(c);
                  }

                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   static void setTab(int t) {
      tab = t;
      searchFocused = false;
      onTabChange.run();
   }

   static void resetList() {
      scrollTarget = 0.0F;
      hoverCard = -1;
      hoverBtn = -1;
   }

   public static boolean scroll(double dy) {
      if (tab > 1) {
         return false;
      } else {
         scrollTarget -= (float)dy * 40.0F * 0.5F;
         int n = list().size();
         float max = n / 3 * 200.0F + 20.0F - (569.0F - (tab != 0 ? 15.0F : 55.0F));
         if (max < 0.0F) {
            max = 0.0F;
         }

         if (scrollTarget < 0.0F) {
            scrollTarget = 0.0F;
         } else if (scrollTarget > max) {
            scrollTarget = max;
         }

         return true;
      }
   }

   public static boolean key(int glfwKey) {
      if (tab > 1 || !searchFocused) {
         return false;
      } else if (glfwKey == 259 && !query.isEmpty()) {
         query = query.substring(0, query.length() - 1);
         return true;
      } else if (glfwKey == 257 || glfwKey == 335) {
         onSearch.run();
         return true;
      } else if (glfwKey == 256) {
         searchFocused = false;
         return true;
      } else {
         return glfwKey == 259;
      }
   }

   public static boolean typed(int codepoint) {
      if (tab <= 1 && searchFocused && codepoint >= 32 && Character.isValidCodePoint(codepoint)) {
         if (query.length() >= 64) {
            return true;
         } else {
            query = query + new String(Character.toChars(codepoint));
            return true;
         }
      } else {
         return false;
      }
   }

   public static void update(float dt) {
      if (tab != lastTab) {
         lastTab = tab;
         tabEnter = 0.0F;
      }

      tabEnter = Math.min(1.0F, tabEnter + dt * 2.4F);
      if (loading) {
         spin += dt * 360.0F;
         if (spin >= 360.0F) {
            spin -= 360.0F;
         }
      }

      scrollCur = Lib.lerp(scrollCur, scrollTarget, dt * 4.0F);
      hoverArrow = -1;
      LocalConfigs.tick();
      if (tab == 0 && !loading && pageTotal > 0) {
         float v419 = (1100.0F - Ui.S.sideW - 60.0F) * 0.5F + x0();
         if (Input.my >= 655.0F && Input.my <= 685.0F) {
            if (pageIndex > 0 && Input.mx >= v419 - 80.0F && Input.mx <= v419 - 50.0F) {
               hoverArrow = 0;
            } else if (pageIndex < pageTotal && Input.mx >= v419 + 50.0F && Input.mx <= v419 + 80.0F) {
               hoverArrow = 1;
            }
         }
      }
   }

   public static final class Cfg {
      public int id;
      public String name = "";
      public String desc = "";
      public String date = "";
      public String author = "";
      public final List<String> tags = new ArrayList<>();
      public boolean owned;
      public int downloads;

      public Cfg() {
      }

      public Cfg(int id, String name, int downloads, String desc, String author, String date, boolean owned, String... tags) {
         this.id = id;
         this.name = name;
         this.downloads = downloads;
         this.desc = desc;
         this.author = author;
         this.date = date;
         this.owned = owned;

         for (String t : tags) {
            this.tags.add(t);
         }
      }
   }

   public interface Hook {
      void run(ConfigsPage.Cfg var1);
   }
}
