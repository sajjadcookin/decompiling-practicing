package dev.zprestige.prestige.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class SocialsPage {
   public static final List<String> players = new ArrayList<>();
   public static final List<String> friends = new ArrayList<>();
   public static String search = "";
   public static int tab = 0;
   public static boolean searchFocused = false;
   public static float scrollTarget = 0.0F;
   public static float scrollA = 0.0F;
   public static int hoverPlayer = -1;
   public static int hoverFriend = -1;
   public static float clickYOffset = 10.0F;
   public static Consumer<String> onAddFriend;
   public static Consumer<String> onRemoveFriend;
   public static Boolean caretOn = null;
   private static final float[] WHITE = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static final float[] REMOVE_FILL = new float[]{0.8F, 0.2F, 0.2F, 0.3F};
   private static final float[] REMOVE_LINE = new float[]{0.9F, 0.3F, 0.3F, 1.0F};
   private static final float[] REMOVE_TEXT = new float[]{1.0F, 0.5F, 0.5F, 1.0F};

   private SocialsPage() {
   }

   static boolean matches(String name) {
      return search.isEmpty() ? true : name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));
   }

   private static boolean in(float mx, float my, float x, float y, float w, float h) {
      return mx >= x && w + x >= mx && my >= y && h + y >= my;
   }

   public static void draw() {
      float sideW = Ui.S.sideW;
      float v108 = sideW + 30.0F;
      float v551 = 1000.0F - v108;
      int mx = (int)Input.mx;
      int my = (int)Input.my;
      Lib.textBox("Socials", v108, 30.0F, v551, 35.0F, 8, Theme.text(), false, false);
      Lib.textBox("Friends and requests", v108, 65.0F, v551, 20.0F, 3, Theme.muted(), false, false);
      boolean t0 = tab == 0;
      boolean h0 = mx >= v108 && v108 + 150.0F >= mx && my >= 100.0F && my <= 135.0F;
      float[] f0 = t0 ? Theme.accent() : (h0 ? Theme.hover() : Theme.surface());
      Lib.rect(v108, 100.0F, 150.0F, 35.0F, 6.0F, true, f0);
      Lib.rect(v108, 100.0F, 150.0F, 35.0F, 6.0F, false, t0 ? Theme.accent() : Theme.e26C0());
      Lib.textBox("All Players", v108, 100.0F, 150.0F, 35.0F, 3, t0 ? WHITE : Theme.text(), true, true);
      float v558 = v108 + 150.0F + 10.0F;
      boolean t1 = tab == 1;
      boolean h1 = mx >= v558 && v558 + 150.0F >= mx && my >= 100.0F && my <= 135.0F;
      float[] f1 = t1 ? Theme.accent() : (h1 ? Theme.hover() : Theme.surface());
      Lib.rect(v558, 100.0F, 150.0F, 35.0F, 6.0F, true, f1);
      Lib.rect(v558, 100.0F, 150.0F, 35.0F, 6.0F, false, t1 ? Theme.accent() : Theme.e26C0());
      Lib.textBox("Friends", v558, 100.0F, 150.0F, 35.0F, 3, t1 ? WHITE : Theme.text(), true, true);
      scrollA = Lib.lerp(scrollA, scrollTarget, Ui.S.dt * 8.0F);
      float v565 = v558 + 150.0F + 20.0F;
      boolean hs = mx >= v565 && v565 + 250.0F >= mx && my >= 100.0F && my <= 135.0F;
      float[] sf = searchFocused ? Theme.e1D60() : (hs ? Theme.hover() : Theme.surface());
      Lib.rect(v565, 100.0F, 250.0F, 35.0F, 6.0F, true, sf);
      Lib.rect(v565, 100.0F, 250.0F, 35.0F, 6.0F, false, searchFocused ? Theme.accent() : Theme.e26C0());
      Ui.searchIcon(v565 + 10.0F, 110.0F, 15.0F, Theme.muted());
      boolean empty = search.isEmpty();
      float[] tc = empty ? Theme.muted() : Theme.text();
      String shown = empty ? "Search" : search;
      float v574 = v565 + 35.0F;
      float tw = Lib.textSize(shown, 4)[0];
      if (searchFocused && !empty && !(tw <= 205.0F)) {
         Lib.pushClip(v574, 102.0F, 205.0F, 31.0F);
         Lib.textBox(shown, 205.0F - tw + v574, 100.0F, 205.0F, 35.0F, 4, tc, false, true);
         Lib.popClip();
      } else {
         Lib.textBoxEllipsis(shown, v574, 100.0F, 205.0F, 35.0F, 4, tc, false, true);
      }

      boolean blink = caretOn != null ? caretOn : (System.currentTimeMillis() / 500L & 1L) == 0L;
      if (searchFocused && blink) {
         float v575 = Math.min(v574 + 205.0F, Lib.textSize(search, 4)[0] + v574);
         Lib.line(v575, 110.0F, v575, 125.0F, 1.5F, Theme.accent());
      }

      Lib.pushClip(sideW, 155.0F, 1100.0F - sideW, 530.0F);
      float v576 = 155.0F - scrollA;
      float v577 = 1100.0F - sideW - 60.0F;
      float v578 = (v577 - 12.0F) * 0.5F;
      float ease = Lib.easeOutCubic(ThemesPage.enterB);
      if (tab != 0) {
         if (friends.isEmpty()) {
            Lib.textBox("No friends added yet", v108, v576 + 100.0F, v577, 50.0F, 3, Theme.muted(), true, true);
         } else {
            int c = 0;

            for (int k = 0; k < friends.size(); k++) {
               String name = friends.get(k);
               if (matches(name)) {
                  c = row(name, k == hoverFriend, c, v108, v576, v578, ease, mx, my, true);
               }
            }
         }
      } else if (players.isEmpty()) {
         Lib.textBox("No players in server", v108, v576 + 100.0F, v577, 50.0F, 3, Theme.muted(), true, true);
      } else {
         int c = 0;

         for (int kx = 0; kx < players.size(); kx++) {
            String name = players.get(kx);
            if (matches(name)) {
               c = row(name, kx == hoverPlayer, c, v108, v576, v578, ease, mx, my, false);
            }
         }
      }

      Lib.popClip();
   }

   private static int row(String name, boolean hov, int c, float v108, float v576, float w, float ease, int mx, int my, boolean friend) {
      float x = (w + 12.0F) * (c % 2) + v108;
      float st = ThemesPage.stagger(ease, c, 0.04F, 0.5F);
      float y = (1.0F - st) * 20.0F + (c / 2 * 70.0F + v576);
      Lib.pushTransform(w * 0.5F + x, y + 30.0F, 0.0F, st * 0.04F + 0.96F);
      Lib.rect(x, y, w, 60.0F, 8.0F, true, hov ? Theme.hover() : Theme.surface());
      Lib.rect(x, y, w, 60.0F, 8.0F, false, Theme.e2850());
      avatar(x + 15.0F, y + 16.0F, 28.0F);
      float bw = friend ? 115.0F : 95.0F;
      float bx = x + w - bw - 12.0F;
      float by = y + 15.0F;
      Lib.textBoxEllipsis(name, x + 55.0F, y + 20.0F, bx - (x + 55.0F) - 8.0F, 20.0F, 5, Theme.text(), false, false);
      boolean bh = hov && mx >= bx && bx + bw >= mx && my >= by && by + 30.0F >= my;
      float[] fill;
      float[] line;
      float[] txt;
      if (friend) {
         fill = bh ? REMOVE_FILL : Theme.e1D60();
         line = bh ? REMOVE_LINE : Theme.e26C0();
         txt = bh ? REMOVE_TEXT : Theme.text();
      } else {
         fill = bh ? Theme.accent() : Theme.e1D60();
         line = bh ? Theme.accent() : Theme.e26C0();
         txt = bh ? WHITE : Theme.text();
      }

      Lib.rect(bx, by, bw, 30.0F, 4.0F, true, fill);
      Lib.rect(bx, by, bw, 30.0F, 4.0F, false, line);
      Lib.textBox(friend ? "Remove friend" : "Add friend", bx, by + 5.0F, bw, 20.0F, 4, txt, true, true);
      Lib.popTransform();
      return c + 1;
   }

   static void avatar(float x, float y, float size) {
      if (Lib.dl != null) {
         float r = size * 0.5F;
         float cx = r + x;
         float cy = r + y;
         float[] g = Theme.e2210();
         float pulse = (float)Math.sin(Ui.S.time * 0.7F * (float) (Math.PI * 2) + x * 0.09F);
         float ga = g[3] * (((pulse * 0.5F + 0.5F) * 0.5F + 0.5F) * 0.35F);
         circle48(cx, cy, r + 3.0F, new float[]{g[0], g[1], g[2], ga}, true, 0.0F);
         circle48(cx, cy, r, Theme.accent(), false, 2.0F);
         float[] m = Theme.muted();
         circle48(cx, cy - r * 0.2F, r * 0.28F, m, false, 1.5F);
         float v21 = r * 0.25F;
         float v23 = r * 0.5F;
         float v24 = v21 + cy;
         float v25 = r * 0.6F + cy;
         Lib.line(cx - v23, v25, cx - v21, v24, 1.5F, m);
         Lib.line(cx - v21, v24, v21 + cx, v24, 1.5F, m);
         Lib.line(v21 + cx, v24, v23 + cx, v25, 1.5F, m);
      }
   }

   private static void circle48(float cx, float cy, float r, float[] c, boolean filled, float thick) {
      int cc = Lib.col(c);
      float[] p = Lib.pt(cx, cy);
      if ((cc & 0xFF000000) != 0 && !(r < 0.5F)) {
         if (filled) {
            Lib.dl.addCircleFilled(p[0], p[1], r * Lib.scale, cc, 48);
         } else {
            Lib.dl.addCircle(p[0], p[1], r * Lib.scale, cc, 48, thick * Lib.scale);
         }
      }
   }

   public static void update(float dt) {
      if (Ui.S.page == 9) {
         float sideW = Ui.S.sideW;
         float v243 = sideW + 30.0F;
         float v244 = 155.0F + clickYOffset - scrollA;
         float w = (1100.0F - sideW - 60.0F - 12.0F) * 0.5F;
         hoverPlayer = -1;
         hoverFriend = -1;
         int mx = (int)Input.mx;
         int my = (int)Input.my;
         List<String> l = tab != 0 ? friends : players;

         for (int i = 0; i < l.size(); i++) {
            float x = (i & 1) * (w + 12.0F) + v243;
            float y = (i >> 1) * 70.0F + v244;
            if (in(mx, my, x, y, w, 60.0F)) {
               if (tab != 0) {
                  hoverFriend = i;
               } else {
                  hoverPlayer = i;
               }
               break;
            }
         }
      }
   }

   public static boolean click(int button) {
      if (button != 0) {
         return false;
      } else {
         float sideW = Ui.S.sideW;
         float v566 = sideW + 30.0F;
         float yo = clickYOffset;
         float v567 = 155.0F + yo - scrollA;
         float v568 = (1100.0F - sideW - 60.0F - 12.0F) * 0.5F;
         int mx = (int)Input.mx;
         int my = (int)Input.my;
         boolean used = false;
         if (in(mx, my, v566, 100.0F + yo, 150.0F, 35.0F)) {
            tab = 0;
            scrollTarget = 0.0F;
            used = true;
         } else if (mx >= v566 + 160.0F && v566 + 310.0F >= mx && my >= 100.0F + yo && my <= 135.0F + yo) {
            tab = 1;
            scrollTarget = 0.0F;
            used = true;
         }

         float v570 = v566 + 300.0F + 30.0F;
         if (in(mx, my, v570, 100.0F + yo, 250.0F, 35.0F)) {
            searchFocused = true;
            used = true;
         }

         if (tab == 0) {
            int i = hoverPlayer;
            if (i != -1 && i < players.size()) {
               float bx = (v568 + 12.0F) * (i % 2) + v566 + v568 - 95.0F - 12.0F;
               float by = i / 2 * 70.0F + v567 + 15.0F;
               if (in(mx, my, bx, by, 95.0F, 30.0F)) {
                  String name = players.get(i);
                  if (!friends.contains(name)) {
                     friends.add(name);
                     players.remove(i);
                     if (onAddFriend != null) {
                        onAddFriend.accept(name);
                     }
                  }

                  return true;
               }
            }
         } else {
            int i = hoverFriend;
            if (i != -1 && i < friends.size()) {
               float bx = (v568 + 12.0F) * (i % 2) + v566 + v568 - 115.0F - 12.0F;
               float by = i / 2 * 70.0F + v567 + 15.0F;
               if (in(mx, my, bx, by, 115.0F, 30.0F)) {
                  String name = friends.get(i);
                  players.add(name);
                  friends.remove(i);
                  hoverFriend = -1;
                  if (onRemoveFriend != null) {
                     onRemoveFriend.accept(name);
                  }

                  return true;
               }
            }
         }

         return used;
      }
   }

   public static boolean scroll(double dy) {
      scrollTarget -= (float)dy * 20.0F;
      int n = 0;

      for (String s : tab != 0 ? friends : players) {
         if (matches(s)) {
            n++;
         }
      }

      float max = (n + 1 >> 1) * 70.0F - 10.0F - 530.0F;
      if (max < 0.0F) {
         max = 0.0F;
      }

      if (Math.min(scrollTarget, max) < 0.0F) {
         scrollTarget = 0.0F;
      } else if (max <= scrollTarget) {
         scrollTarget = max;
      }

      return true;
   }

   public static boolean key(int glfwKey) {
      if (!searchFocused) {
         return false;
      } else if (glfwKey == 256 || glfwKey == 257 || glfwKey == 335) {
         searchFocused = false;
         return true;
      } else if (glfwKey == 259) {
         backspace();
         return true;
      } else {
         return false;
      }
   }

   public static boolean typed(int cp) {
      if (!searchFocused) {
         return false;
      } else {
         if (cp == 8) {
            backspace();
         } else {
            if (cp < 32 || cp > 126) {
               return false;
            }

            search = search + (char)cp;
         }

         return true;
      }
   }

   private static void backspace() {
      if (!search.isEmpty()) {
         search = search.substring(0, search.length() - 1);
      }
   }
}
