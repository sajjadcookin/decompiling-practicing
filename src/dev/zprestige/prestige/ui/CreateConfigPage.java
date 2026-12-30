package dev.zprestige.prestige.ui;

public final class CreateConfigPage {
   public static final StringBuilder name = new StringBuilder();
   public static final StringBuilder desc = new StringBuilder();
   public static boolean nameFocus;
   public static boolean descFocus;
   public static boolean visOpen;
   public static boolean tagsOpen;
   public static int visibility;
   public static final String[] TAGS = new String[]{"Crystal", "Sword", "Legit", "Blatant"};
   public static final boolean[] tagSel = new boolean[TAGS.length];
   public static String username = System.getProperty("user", "skid solutions");
   public static boolean createRequested;
   public static float tabEnter = 1.0F;
   private static float aVisHover;
   private static float aVisOpen;
   private static float aCreateHover;
   private static int hoverVis = -1;
   private static int hoverTag = -1;
   private static final String[] VIS = new String[]{"Personal", "Public"};
   private static final float[] WHITE = new float[]{1.0F, 1.0F, 1.0F, 1.0F};

   private CreateConfigPage() {
   }

   private static float[] layout() {
      float[] L = new float[37];
      float v2 = Ui.S.sideW + 30.0F;
      float v3 = v2 + 24.0F;
      float v4 = v2 + 480.0F + 24.0F;
      L[0] = 24.0F;
      L[1] = v2;
      L[2] = 131.0F;
      L[3] = 480.0F;
      L[4] = 396.0F;
      L[5] = 155.0F;
      L[6] = 183.0F;
      L[7] = 215.0F;
      L[8] = 231.0F;
      L[9] = v3;
      L[10] = 253.0F;
      L[11] = 432.0F;
      L[12] = 36.0F;
      L[13] = 305.0F;
      L[14] = v3;
      L[15] = 327.0F;
      L[16] = 432.0F;
      L[17] = 36.0F;
      L[18] = 379.0F;
      L[19] = v3;
      L[20] = 401.0F;
      L[21] = 208.0F;
      L[22] = 36.0F;
      L[23] = v3 + 208.0F + 16.0F;
      L[24] = 401.0F;
      L[25] = 208.0F;
      L[26] = 36.0F;
      L[27] = v3;
      L[28] = 461.0F;
      L[29] = 432.0F;
      L[30] = 42.0F;
      L[31] = 30.0F;
      L[32] = 6.0F;
      L[33] = 4.0F;
      L[34] = v4;
      L[35] = 131.0F;
      L[36] = 1070.0F - v4;
      return L;
   }

   private static boolean active() {
      return ConfigsPage.tab == 2;
   }

   private static boolean hit(float x, float y, float w, float h) {
      float mx = (int)Input.mx;
      float my = (int)Input.my;
      return mx >= x && x + w >= mx && my >= y && y + h >= my;
   }

   public static void draw() {
      float[] L = layout();
      float dt = Ui.S.dt;
      float v375 = Math.min(Lib.easeOutCubic(tabEnter), Lib.easeOutCubic(ModulesPage.P.enterB));
      float v475 = L[1];
      float v476 = L[0] + v475;
      float v477 = L[3] - L[0] * 2.0F;
      Lib.pushTransform((L[34] + v475 + L[36]) * 0.5F, L[4] * 0.5F + L[2], 0.0F, v375 * 0.035F + 0.965F);
      Lib.fillRect(L[1] + 1.0F, L[2] + 5.0F, L[3] - 2.0F, L[4], 13.0F, new float[]{0.0F, 0.0F, 0.0F, 0.2F});
      float[] sb = Theme.sidebar();
      Lib.fillRect(L[1], L[2], L[3], L[4], 12.0F, new float[]{sb[0], sb[1], sb[2], 0.62F});
      Lib.fillRect(L[1] + 6.0F, L[2] + 0.5F, L[3] - 12.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, 0.08F});
      Lib.strokeRect(L[1], L[2], L[3], L[4], 12.0F, 1.0F, Theme.e26C0());
      Lib.textBox("Create a new config", v476, L[5], v477, 24.0F, 10, Theme.text(), false, false);
      Lib.textBox("Snapshots your current settings and saves them as a config.", v476, L[6], v477, 18.0F, 4, Theme.muted(), false, false);
      Lib.line(v476, L[7], v477 + v476, L[7], 1.0F, Theme.e26C0());
      Lib.textBox("Config name", v476, L[8], v477 * 0.5F, 16.0F, 5, Theme.text(), false, false);
      counter(name.length(), 20, v477 + v476, L[8]);
      boolean nameHov = hit(L[9], L[10], L[11], L[12]);
      textInput(L[9], L[10], L[11], name.toString(), nameFocus, nameHov, L[12]);
      if (name.length() == 0) {
         Lib.textBox("e.g. Crystal PvP config", L[9] + 8.0F, L[10] + 2.0F, L[11] - 16.0F, L[12] - 4.0F, 4, Theme.muted(), false, true);
      }

      Lib.textBox("Description", v476, L[13], v477 * 0.5F, 16.0F, 5, Theme.text(), false, false);
      counter(desc.length(), 50, v477 + v476, L[13]);
      boolean descHov = hit(L[14], L[15], L[16], L[17]);
      textInput(L[14], L[15], L[16], desc.toString(), descFocus, descHov, L[17]);
      if (desc.length() == 0) {
         Lib.textBox("What the config does", L[14] + 8.0F, L[15] + 2.0F, L[16] - 16.0F, L[17] - 4.0F, 4, Theme.muted(), false, true);
      }

      Lib.textBox("Visibility", v476, L[18], L[21], 16.0F, 5, Theme.text(), false, false);
      Lib.textBox("Tags", L[23], L[18], L[25], 16.0F, 5, Theme.text(), false, false);
      boolean visHov = hit(L[19], L[20], L[21], L[22]);
      boolean tagHov = hit(L[23], L[24], L[25], L[26]);
      aVisHover = Lib.smooth(aVisHover, visHov ? 1.0F : 0.0F, dt, 12.0F);
      aVisOpen = Lib.smooth(aVisOpen, visOpen ? 1.0F : 0.0F, dt, 14.0F);
      visDropdown(L[19], L[20], L[21], VIS[visibility], aVisHover, aVisOpen, L[22]);
      tagsDropdown(L[23], L[24], L[25], tagHov, L[26]);
      boolean cbHot = !visOpen && !tagsOpen && hit(L[27], L[28], L[29], L[30]);
      aCreateHover = Lib.smooth(aCreateHover, cbHot ? 1.0F : 0.0F, dt, 12.0F);
      float h = aCreateHover;
      if (h > 0.01F) {
         for (int i = 3; i >= 1; i--) {
            float g = i * 3.0F;
            float[] a = Theme.accent();
            Lib.rect(L[27] - g, L[28] - g, L[29] + g + g, L[30] + g + g, g + 8.0F, true, new float[]{a[0], a[1], a[2], 0.1F / i * h});
         }
      }

      float[] bf = Lib.lerp(Theme.e2080(), Theme.accent(), h * 0.45F + 0.55F);
      Lib.rect(L[27], L[28], L[29], L[30], 8.0F, true, bf);
      Lib.textBox("Create config", L[27], L[28], L[29], L[30], 5, WHITE, true, true);
      Lib.textBox("Preview", L[34], L[35], L[36], 18.0F, 5, Theme.text(), false, false);
      Lib.textBox("How it looks on the site", L[34], L[35] + 20.0F, L[36], 16.0F, 4, Theme.muted(), false, false);
      String pn = name.length() == 0 ? "Config name" : name.toString();
      String pd = desc.length() == 0 ? "Your description will appear here." : desc.toString();
      float cy = L[35] + 48.0F;
      previewCard(L[34], cy, L[36], pn, pd, 0, username, "Just now");
      float[] yy = new float[]{cy + 200.0F};
      checkRow(L, yy, name.length() >= 3, "Name needs 3-20 chars");
      checkRow(L, yy, desc.length() >= 3, "Description needs 3-50 chars");
      Lib.circleFilled(L[34] + 7.0F, yy[0] + 10.0F, 2.5F, Theme.accent());
      Lib.textBoxEllipsis(
         visibility == 1 ? "Everyone can see it" : "Only you can see it", L[34] + 22.0F, yy[0], L[36] - 22.0F, 20.0F, 4, Theme.muted(), false, true
      );
      Lib.popTransform();
      if (visOpen) {
         float y = L[22] + L[20] + L[32];
         popupFrame(L[19], y, L[21], 2.0F * L[31] + L[33] * 2.0F);
         float iy = L[33] + y;

         for (int i = 0; i < 2; i++) {
            if (hoverVis == i) {
               Lib.rect(L[19] + 4.0F, iy, L[21] - 8.0F, L[31], 5.0F, true, a(Theme.accent(), 0.16F));
            }

            boolean sel = visibility == i;
            Lib.textBox(VIS[i], L[19] + 8.0F, iy, L[21] - 16.0F, L[31], 4, sel ? Theme.accent() : Theme.text(), false, true);
            if (sel) {
               Lib.circleFilled(L[19] + L[21] - 8.0F, L[31] * 0.5F + iy, 2.5F, Theme.accent());
            }

            iy += L[31];
         }
      }

      if (tagsOpen) {
         float y = L[26] + L[24] + L[32];
         popupFrame(L[23], y, L[25], TAGS.length * L[31] + L[33] * 2.0F);
         float iy = L[33] + y;

         for (int i = 0; i < TAGS.length; i++) {
            if (hoverTag == i) {
               Lib.rect(L[23] + 4.0F, iy, L[25] - 8.0F, L[31], 5.0F, true, a(Theme.accent(), 0.16F));
            }

            float bx = L[23] + 8.0F;
            float by = (L[31] - 14.0F) * 0.5F + iy;
            Lib.rect(bx, by, 14.0F, 14.0F, 3.0F, true, tagSel[i] ? Theme.accent() : Theme.e26C0());
            if (tagSel[i]) {
               Lib.line(bx + 3.0F, by + 7.0F, bx + 7.0F - 1.0F, by + 14.0F - 3.0F, 1.5F, Theme.text());
               Lib.line(bx + 7.0F - 1.0F, by + 14.0F - 3.0F, bx + 14.0F - 2.0F, by + 2.0F, 1.5F, Theme.text());
            }

            float tx = bx + 14.0F + 8.0F;
            Lib.textBoxEllipsis(TAGS[i], tx, iy, L[23] + L[25] - tx - 8.0F, L[31], 4, Theme.text(), false, true);
            iy += L[31];
         }
      }
   }

   private static float[] a(float[] c, float al) {
      return new float[]{c[0], c[1], c[2], al};
   }

   private static void counter(int n, int max, float right, float y) {
      String s = n + "/" + max;
      float w = Lib.textSize(s, 4)[0];
      Lib.textBox(s, right - w, y, w, 16.0F, 4, n < max ? Theme.muted() : Theme.e3AC0(), false, false);
   }

   static void textInput(float x, float y, float w, String s, boolean focused, boolean hover, float h) {
      if (focused) {
         Lib.fillRect(x, y, w, h, 4.0F, Theme.e1D60());
         Lib.strokeRect(x, y, w, h, 4.0F, 1.0F, Theme.accent());
      } else {
         Lib.fillRect(x, y, w, h, 4.0F, hover ? Theme.hover() : Theme.surface());
         Lib.strokeRect(x, y, w, h, 4.0F, 1.0F, Theme.e26C0());
      }

      float x0 = x + 8.0F;
      float maxW = w - 16.0F;
      float tw = Lib.textSize(s, 4)[0];
      if (focused && tw > maxW) {
         Lib.pushClip(x + 2.0F, y, w - 4.0F, h);
         Lib.textBox(s, maxW - tw + x0, y + 2.0F, maxW, h - 4.0F, 4, Theme.text(), false, true);
         Lib.popClip();
      } else {
         Lib.textBoxEllipsis(s, x0, y + 2.0F, maxW, h - 4.0F, 4, Theme.text(), false, true);
         if (!focused) {
            return;
         }
      }

      float cx = Math.min(w + x - 8.0F, tw + x0);
      Lib.line(cx, y + 4.0F, cx, y + h - 4.0F, 1.5F, Theme.accent());
   }

   static void visDropdown(float x, float y, float w, String label, float hov, float open, float h) {
      float g = ((hov * 0.01F + 1.0F) * w - w) * 0.5F;
      float gx = x - g;
      float gw = g + g + w;
      Lib.fillRect(gx, y, gw, h, 4.0F, Lib.lerp(Theme.surface(), Theme.hover(), hov));
      Lib.strokeRect(gx, y, gw, h, 4.0F, 1.0F, Lib.lerp(Theme.e26C0(), Theme.accent(), Math.max(hov, open)));
      Lib.textBoxEllipsis(label, x + 8.0F - g, y + 2.0F, w - 36.0F + (g + g), h - 4.0F, 3, Theme.text(), false, true);
      float[] c = Lib.lerp(Theme.muted(), Theme.accent(), hov);
      float cx = x + w - 12.0F + g;
      float cy = h * 0.5F + y;
      float ang = open * 3.14159F;
      float co = (float)Math.cos(ang);
      float si = (float)Math.sin(ang);
      float px = -2.0F * si + cx;
      float py = 2.0F * co + cy;
      float lx = -3.0F * co + 2.0F * si + cx;
      float ly = -3.0F * si - 2.0F * co + cy;
      float rx = 3.0F * co + 2.0F * si + cx;
      float ry = 3.0F * si - 2.0F * co + cy;
      Lib.line(lx, ly, px, py, 1.5F, c);
      Lib.line(px, py, rx, ry, 1.5F, c);
   }

   static void tagsDropdown(float x, float y, float w, boolean hov, float h) {
      Lib.fillRect(x, y, w, h, 4.0F, hov ? Theme.hover() : Theme.surface());
      Lib.strokeRect(x, y, w, h, 4.0F, 1.0F, hov ? Theme.accent() : Theme.e26C0());
      StringBuilder sb = new StringBuilder();
      int n = 0;

      for (int i = 0; i < TAGS.length; i++) {
         if (tagSel[i]) {
            if (n++ > 0) {
               sb.append(", ");
            }

            sb.append(TAGS[i]);
         }
      }

      if (n == 0) {
         sb.append("None");
      }

      float tw = w - 20.0F - 16.0F;
      String s = Lib.ellipsize(sb.toString(), 3, tw);
      if (tw > 0.0F) {
         float th = Lib.textSize(s, 3)[1];
         Lib.text(s, x + 8.0F, (h - 4.0F - th) * 0.5F + (y + 2.0F), 3, Theme.text());
      }

      float cx = w + x - 12.0F;
      float cy = h * 0.5F + y;
      Lib.line(cx - 3.0F, cy - 2.0F, cx, cy + 2.0F, 1.5F, Theme.muted());
      Lib.line(cx, cy + 2.0F, cx + 3.0F, cy - 2.0F, 1.5F, Theme.muted());
   }

   private static void popupFrame(float x, float y, float w, float h) {
      Lib.fillRect(x + 1.0F, y + 4.0F, w - 2.0F, h, 9.0F, new float[]{0.0F, 0.0F, 0.0F, 0.35F});
      float[] bg = Theme.bg();
      Lib.fillRect(x, y, w, h, 8.0F, new float[]{bg[0], bg[1], bg[2], 1.0F});
      Lib.fillRect(x, y, w, h, 8.0F, Theme.surface());
      Lib.strokeRect(x, y, w, h, 8.0F, 1.0F, Theme.e29E0());
   }

   private static void checkRow(float[] L, float[] yy, boolean ok, String label) {
      float y = yy[0] + 3.0F;
      float x = L[34];
      Lib.fillRect(x, y, 14.0F, 14.0F, 3.0F, ok ? Theme.e2E90() : Theme.e1D60());
      Lib.strokeRect(x, y, 14.0F, 14.0F, 3.0F, 1.0F, ok ? Theme.e2E90() : Theme.e26C0());
      if (ok) {
         Lib.line(x + 3.0F, y + 7.0F, x + 6.0F, y + 11.0F, 1.5F, WHITE);
         Lib.line(x + 6.0F, y + 11.0F, x + 12.0F, y + 3.0F, 1.5F, WHITE);
      }

      Lib.textBox(label, x + 22.0F, yy[0], L[36] - 22.0F, 20.0F, 4, ok ? Theme.text() : Theme.muted(), false, true);
      yy[0] += 26.0F;
   }

   private static void previewCard(float x, float y, float w, String nm, String ds, int count, String author, String time) {
      Lib.pushTransform(w * 0.5F + x, y + 90.0F, 0.0F, 1.0F);
      float[] gs = new float[]{18.0F, 10.0F, 4.0F};
      float[] go = new float[]{14.0F, 7.0F, 3.0F};
      float[] ga = new float[]{0.06F, 0.12F, 0.22F};

      for (int i = 0; i < 3; i++) {
         float s = gs[i];
         Lib.fillRect(x - s, y - s * 0.35F + go[i], s + s + w, s * 0.8F + 180.0F, s + 10.0F, new float[]{0.0F, 0.0F, 0.0F, ga[i]});
      }

      float[] sb = Theme.sidebar();
      Lib.fillRect(x, y, w, 180.0F, 10.0F, new float[]{sb[0], sb[1], sb[2], 0.62F});
      Lib.fillRect(x + 6.0F, y + 0.5F, w - 12.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, 0.08F});
      Lib.strokeRect(x, y, w, 180.0F, 10.0F, 1.0F, Theme.e26C0());
      String cs = Integer.toString(count);
      float bw = Lib.textSize(cs, 4)[0] + 24.0F;
      float bx = w + x - 16.0F - bw;
      Lib.textBoxEllipsis(nm, x + 16.0F, y + 16.0F, bx - (x + 16.0F) - 8.0F, 24.0F, 5, Theme.text(), false, false);
      Lib.fillRect(bx, y + 16.0F, bw, 22.0F, 4.0F, a(Theme.accent(), 0.15F));
      float[] cz = Lib.textSize(cs, 4);
      Lib.text(cs, (bw - cz[0]) * 0.5F + bx, (22.0F - cz[1]) * 0.5F + (y + 16.0F), 4, Theme.accent());
      ModulesPage.wrapped(ds, x + 16.0F, y + 16.0F + 28.0F, w - 32.0F, 4, Theme.muted(), 2);
      float half = w * 0.5F - 16.0F;
      float[] ac = Theme.e2E90();
      Lib.textEllipsis("by " + author, x + 16.0F, y + 16.0F + 72.0F, half, 4, ac);
      float tw = Math.min(Lib.textSize(time, 4)[0], half);
      Lib.textEllipsis(time, w + x - 16.0F - tw, y + 16.0F + 72.0F, half, 4, Theme.muted());
      float tx = x + 16.0F;
      float ty = y + 16.0F + 92.0F;
      float right = w + x - 16.0F;
      boolean any = false;

      for (int i = 0; i < TAGS.length; i++) {
         if (tagSel[i]) {
            any = true;
            float pw = Lib.textSize(TAGS[i], 4)[0] + 12.0F;
            if (pw + tx > right) {
               break;
            }

            Lib.fillRect(tx, ty, pw, 20.0F, 4.0F, a(Theme.accent(), 0.2F));
            Lib.text(TAGS[i], tx + 6.0F, ty + 2.0F, 4, Theme.accent());
            tx += pw + 6.0F;
         }
      }

      if (!any) {
         float pw = Lib.textSize("No tags", 4)[0] + 12.0F;
         Lib.fillRect(tx, ty, pw, 20.0F, 4.0F, a(Theme.muted(), 0.2F));
         Lib.text("No tags", tx + 6.0F, ty + 2.0F, 4, Theme.muted());
      }

      float by = y + 180.0F - 16.0F - 32.0F;
      float bh = 32.0F;
      float bx0 = x + 16.0F;
      float bwid = (w - 32.0F - 8.0F) * 0.5F;
      float[] ap = Theme.accent();
      Lib.fillRect(bx0, by, bwid, bh, 6.0F, new float[]{ap[0] * 0.85F, ap[1] * 0.85F, ap[2] * 0.85F, 1.0F});
      Lib.textBox("Download", bx0, by, bwid, bh, 4, WHITE, true, true);
      float bx1 = bx0 + bwid + 8.0F;
      Lib.fillRect(bx1, by, bwid, bh, 6.0F, new float[]{sb[0], sb[1], sb[2], 0.55F});
      Lib.strokeRect(bx1, by, bwid, bh, 6.0F, 1.0F, Theme.e26C0());
      float[] es = Lib.textSize("Edit", 4);
      Lib.text("Edit", (bwid - es[0]) * 0.5F + bx1, (bh - es[1]) * 0.5F + by, 4, Theme.text());
      Lib.popTransform();
   }

   public static boolean click(int button) {
      if (active() && button == 0) {
         float[] L = layout();
         boolean popupHandled = false;
         if (visOpen) {
            float y = L[22] + L[20] + L[32];
            if (hit(L[19], y, L[21], L[31] * 2.0F + L[33] * 2.0F)) {
               int idx = (int)Math.floor(((int)Input.my - (L[33] + y)) / L[31]);
               if (idx >= 0 && idx <= 1) {
                  visibility = idx;
               }

               visOpen = false;
               return true;
            }

            if (hit(L[19], L[20], L[21], L[22])) {
               visOpen = false;
               return true;
            }

            visOpen = false;
            popupHandled = true;
         } else if (tagsOpen) {
            float yx = L[26] + L[24] + L[32];
            if (hit(L[23], yx, L[25], TAGS.length * L[31] + L[33] * 2.0F)) {
               int idx = (int)Math.floor(((int)Input.my - (L[33] + yx)) / L[31]);
               if (idx >= 0 && idx < TAGS.length) {
                  tagSel[idx] = !tagSel[idx];
               }

               return true;
            }

            tagsOpen = false;
            if (hit(L[23], L[24], L[25], L[26])) {
               return true;
            }

            popupHandled = true;
         }

         if (hit(L[9], L[10], L[11], L[12])) {
            nameFocus = true;
            descFocus = false;
            return true;
         } else if (hit(L[14], L[15], L[16], L[17])) {
            descFocus = true;
            nameFocus = false;
            return true;
         } else if (hit(L[19], L[20], L[21], L[22])) {
            visOpen = true;
            tagsOpen = false;
            descFocus = false;
            nameFocus = false;
            return true;
         } else if (hit(L[23], L[24], L[25], L[26])) {
            tagsOpen = true;
            visOpen = false;
            descFocus = false;
            nameFocus = false;
            return true;
         } else if (!popupHandled && hit(L[27], L[28], L[29], L[30])) {
            createRequested = true;
            return true;
         } else {
            descFocus = false;
            nameFocus = false;
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean scroll(double dy) {
      return false;
   }

   public static boolean key(int glfwKey) {
      if (!active()) {
         return false;
      } else {
         return glfwKey == 259 ? typed(8) : false;
      }
   }

   public static boolean typed(int cp) {
      if (!active()) {
         return false;
      } else {
         StringBuilder sb;
         int max;
         if (nameFocus) {
            sb = name;
            max = 20;
         } else {
            if (!descFocus) {
               return false;
            }

            sb = desc;
            max = 50;
         }

         if (cp == 8) {
            if (sb.length() > 0) {
               sb.setLength(sb.length() - 1);
               return true;
            } else {
               return false;
            }
         } else if (cp <= 61 && (3170534141963796479L >>> cp & 1L) != 0L) {
            return false;
         } else if (cp < 127 && sb.length() < max) {
            sb.append((char)cp);
            return true;
         } else {
            return false;
         }
      }
   }

   public static void update(float dt) {
      hoverVis = -1;
      hoverTag = -1;
      if (active()) {
         float[] L = layout();
         if (visOpen) {
            float y = L[22] + L[20] + L[32] + L[33];

            for (int i = 0; i < 2; y += L[31]) {
               if (hit(L[19], y, L[21], L[31])) {
                  hoverVis = i;
                  break;
               }

               i++;
            }
         }

         if (tagsOpen) {
            float y = L[26] + L[24] + L[32] + L[33];

            for (int i = 0; i < TAGS.length; y += L[31]) {
               if (hit(L[23], y, L[25], L[31])) {
                  hoverTag = i;
                  break;
               }

               i++;
            }
         }
      }
   }
}
