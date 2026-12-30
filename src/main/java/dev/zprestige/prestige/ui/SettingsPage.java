package dev.zprestige.prestige.ui;

import java.util.HashMap;

public final class SettingsPage {
   public static float hue = Float.intBitsToFloat(1131850629);
   public static float sat = Float.intBitsToFloat(1057501479);
   public static float val = Float.intBitsToFloat(1065151889);
   public static float alpha = 1.0F;
   public static boolean hexEditing;
   public static StringBuilder hexBuf = new StringBuilder();
   static boolean dragSV;
   static boolean dragHue;
   static boolean dragAlpha;
   public static int menuKey = 161;
   public static boolean listening;
   public static boolean keyHover;
   static float hoverA;
   static float listenA;
   static final HashMap<Long, float[]> ANIM = new HashMap<>();

   private SettingsPage() {
   }

   static float[] layout() {
      float v2 = Ui.S.sideW + 30.0F;
      float v3 = v2 + 260.0F + 24.0F;
      float v4 = 1070.0F - v3;
      float v5 = v3 + 20.0F;
      float v6 = v4 - 40.0F;
      return new float[]{
         20.0F,
         v2,
         100.0F,
         260.0F,
         358.0F,
         118.0F,
         142.0F,
         v2 + 20.0F,
         180.0F,
         v3,
         100.0F,
         v4,
         146.0F,
         118.0F,
         142.0F,
         v5,
         170.0F,
         v6,
         56.0F,
         v6 + v5 - 120.0F - 14.0F,
         184.0F,
         120.0F,
         28.0F
      };
   }

   public static void draw() {
      float[] l = layout();
      float v108 = Ui.S.sideW + 30.0F;
      float v285 = 1000.0F - v108;
      Lib.textBox("Settings", v108, 30.0F, v285, 35.0F, 8, Theme.text(), false, false);
      Lib.textBox("Appearance and keybinds", v108, 65.0F, v285, 18.0F, 4, Theme.e38F0(), false, false);
      float v291 = Lib.easeOutCubic(ThemesPage.enterB);
      float a1 = (1.0F - ThemesPage.stagger(v291, 0, 0.06F, 0.3F)) * 20.0F;
      float a2 = (1.0F - ThemesPage.stagger(v291, 1, 0.06F, 0.3F)) * 20.0F;
      card(l[1], l[2] + a1, l[3], l[4]);
      float tx = l[0] + l[1];
      float tw = l[3] - l[0] * 2.0F;
      Lib.textBox("Main color", tx, l[5] + a1, tw, 22.0F, 5, Theme.text(), false, false);
      ModulesPage.wrapped("Accent for trails, effects and HUD", tx, l[6] + a1, tw, 4, Theme.e38F0(), 2);
      String hex = hexEditing ? hexBuf.toString() : hexString(hsv(hue, sat, val, alpha));
      colorPicker(l[7], l[8] + a1, hue, sat, val, alpha, hex, hexEditing, false, 1.0F, l[7], l[8]);
      card(l[9], l[10] + a2, l[11], l[12]);
      float rx = l[9] + l[0];
      float rw = l[11] - l[0] * 2.0F;
      Lib.textBox("Menu Bind", rx, l[13] + a2, rw, 22.0F, 5, Theme.text(), false, false);
      Lib.textBox("Key to open/close this menu", rx, l[14] + a2, rw, 18.0F, 4, Theme.e38F0(), false, false);
      float v313 = l[16] + a2;
      float bx = l[15];
      float bw = l[17];
      float bh = l[18];
      Lib.fillRect(bx, v313, bw, bh, 8.0F, Theme.surface());
      Lib.strokeRect(bx, v313, bw, bh, 8.0F, 1.0F, Theme.e26C0());
      Lib.textBox("Toggle menu", bx + 14.0F, v313, bw - l[21] - 42.0F, bh, 3, Theme.text(), false, true);
      float dt = Ui.S.dt;
      hoverA = Lib.smooth(hoverA, keyHover ? 1.0F : 0.0F, dt, 14.0F);
      listenA = Lib.smooth(listenA, listening ? 1.0F : 0.0F, dt, 10.0F);
      float kx = l[19];
      float kw = l[21];
      float kh = l[22];
      float ky = l[20] + a2;
      if (listenA > 0.01F) {
         float v323 = ((float)Math.sin(Ui.S.time * 1.4F * (float) (Math.PI * 2)) * 0.5F + 0.5F) * 0.45F + 0.55F;

         for (int i = 4; i >= 1; i--) {
            float g = i * 3.0F;
            float[] ac = Theme.accent();
            Lib.fillRect(kx - g, ky - g, g + g + kw, g + g + kh, g + 4.0F, new float[]{ac[0], ac[1], ac[2], 0.16F / i * listenA * v323});
         }
      }

      Lib.fillRect(kx, ky, kw, kh, 4.0F, Theme.e1D60());
      float[] bd = Lib.lerp(Lib.lerp(Theme.e26C0(), Theme.e2850(), hoverA), Theme.e29E0(), listenA);
      Lib.strokeRect(kx, ky, kw, kh, 4.0F, 1.0F, bd);
      String kn = listening ? "Press a key" : keyName(menuKey);
      float[] tc = Lib.lerp(Theme.text(), Theme.accent(), listenA);
      Lib.textBoxEllipsis(kn, kx + 8.0F, ky, kw - 16.0F, kh, 4, tc, true, true);
   }

   static void card(float x, float y, float w, float h) {
      Lib.fillRect(x + 1.0F, y + 5.0F, w - 2.0F, h, 13.0F, new float[]{0.0F, 0.0F, 0.0F, 0.2F});
      float[] sb = Theme.sidebar();
      Lib.fillRect(x, y, w, h, 12.0F, new float[]{sb[0], sb[1], sb[2], 0.78F});
      Lib.fillRect(x + 8.0F, y + 0.5F, w - 16.0F, 1.0F, 0.0F, new float[]{1.0F, 1.0F, 1.0F, 0.085F});
      Lib.strokeRect(x, y, w, h, 12.0F, 1.0F, Theme.e2850());
   }

   public static float[] hsv(float h, float s, float v, float a) {
      float c = s * v;
      float m = v - c;
      float x = (1.0F - Math.abs(h / 60.0F % 2.0F - 1.0F)) * c;
      float r;
      float g;
      float b;
      if (h < 60.0F) {
         r = c;
         g = x;
         b = 0.0F;
      } else if (h < 120.0F) {
         r = x;
         g = c;
         b = 0.0F;
      } else if (h < 180.0F) {
         r = 0.0F;
         g = c;
         b = x;
      } else if (h < 240.0F) {
         r = 0.0F;
         g = x;
         b = c;
      } else if (h < 300.0F) {
         r = x;
         g = 0.0F;
         b = c;
      } else {
         r = c;
         g = 0.0F;
         b = x;
      }

      return new float[]{r + m, g + m, b + m, a};
   }

   public static float[] rgbToHsv(float r, float g, float b) {
      float mx = Math.max(Math.max(g, b), r);
      float mn = Math.min(Math.min(g, b), r);
      float d = mx - mn;
      if (mx == 0.0F) {
         return new float[]{0.0F, 0.0F, mx};
      } else {
         float s = d / mx;
         float h;
         if (d == 0.0F) {
            h = 0.0F;
         } else {
            float t;
            if (mx == r) {
               t = (g - b) / d % 6.0F;
            } else if (mx == g) {
               t = (b - r) / d + 2.0F;
            } else {
               t = (r - g) / d + 4.0F;
            }

            h = t * 60.0F;
            if (h < 0.0F) {
               h += 360.0F;
            }
         }

         return new float[]{h, s, mx};
      }
   }

   public static String hexString(float[] c) {
      int r = (int)(c[0] * 255.0F + 0.5F);
      int g = (int)(c[1] * 255.0F + 0.5F);
      int b = (int)(c[2] * 255.0F + 0.5F);
      int a = (int)(c[3] * 255.0F + 0.5F);
      return a >= 255 ? String.format("#%02X%02X%02X", r, g, b) : String.format("#%02X%02X%02X%02X", r, g, b, a);
   }

   public static float[] parseHex(String s) {
      if (s.isEmpty()) {
         return null;
      } else {
         if (s.charAt(0) == '#') {
            s = s.substring(1);
         }

         if (s.length() != 6 && s.length() != 8) {
            return null;
         } else {
            try {
               int r = Integer.parseInt(s.substring(0, 2), 16);
               int g = Integer.parseInt(s.substring(2, 4), 16);
               int b = Integer.parseInt(s.substring(4, 6), 16);
               int a = s.length() == 8 ? Integer.parseInt(s.substring(6, 8), 16) : 255;
               return new float[]{r / 255.0F, g / 255.0F, b / 255.0F, a / 255.0F};
            } catch (NumberFormatException var5) {
               return null;
            }
         }
      }
   }

   static float approach(float cur, float target, float dt) {
      return dt > 0.0F ? (target - cur) * (1.0F - (float)Math.exp(dt * -22.0F)) + cur : cur;
   }

   public static void colorPicker(
      float x, float y, float hue, float sat, float val, float alpha, String text, boolean editing, boolean useScale, float scaleAnim, float keyX, float keyY
   ) {
      if (keyX < 0.0F) {
         keyX = x;
      }

      if (keyY < 0.0F) {
         keyY = y;
      }

      long key = (int)(keyY + 0.5F) | (long)((int)(keyX + 0.5F)) << 32;
      float[] st = ANIM.get(key);
      if (st == null) {
         st = new float[]{sat, val, hue, alpha};
         ANIM.put(key, st);
      }

      float dt = Ui.S.dt;
      if (Lib.STEADY) {
         st[0] = sat;
         st[1] = val;
         st[2] = hue;
         st[3] = alpha;
      } else {
         st[0] = approach(st[0], sat, dt);
         st[1] = approach(st[1], val, dt);
         st[2] = approach(st[2], hue, dt);
         st[3] = approach(st[3], alpha, dt);
      }

      boolean pushed = false;
      if (useScale && scaleAnim < 0.9995F) {
         float v29 = scaleAnim - 1.0F;
         float p2 = (float)Math.pow(v29, 2.0);
         float p3 = (float)Math.pow(v29, 3.0);
         Lib.pushTransform(x + 110.0F, y + 129.0F, 0.0F, (p3 * 3.0F + 1.0F + (p2 + p2)) * 0.06F + 0.94F);
         pushed = true;
      }

      float[] white = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
      Lib.fillRect(x, y, 220.0F, 258.0F, 8.0F, Theme.surface());
      Lib.strokeRect(x, y, 220.0F, 258.0F, 8.0F, 1.0F, Theme.e26C0());
      float v32 = x + 12.0F;
      float v33 = y + 12.0F;
      Lib.fillRect(v32, v33, 170.0F, 170.0F, 4.0F, white);

      for (int i = 0; i < 170; i += 2) {
         float v37 = 170.0F - i;
         float v38 = i / 170.0F;
         float v39 = i + v32;
         float w = v37 <= 2.0F ? v37 : 2.0F;

         for (int j = 0; j < 170; j += 2) {
            float[] c = hsv(hue, v38, 1.0F - j / 170.0F, 1.0F);
            float h = 170.0F - j;
            if (h > 2.0F) {
               h = 2.0F;
            }

            Lib.fillRect(v39, j + v33, w, h, 0.0F, c);
         }
      }

      Lib.strokeRect(v32, v33, 170.0F, 170.0F, 4.0F, 1.0F, Theme.e26C0());
      float hx = st[0] * 170.0F + v32;
      float hy = (1.0F - st[1]) * 170.0F + v33;
      float[] g = Theme.e2210();
      float[] fillC = new float[]{g[0], g[1], g[2], 0.35F};
      if (Lib.dl != null) {
         float[] p = Lib.pt(hx, hy);
         int cc = Lib.col(fillC);
         if ((cc & 0xFF000000) != 0) {
            Lib.dl.addCircleFilled(p[0], p[1], 9.0F * Lib.scale, cc, 0);
         }

         int cw = Lib.col(white);
         if ((cw & 0xFF000000) != 0) {
            Lib.dl.addCircle(p[0], p[1], 6.5F * Lib.scale, cw, 0, 2.0F * Lib.scale);
         }

         int cb = Lib.col(new float[]{0.0F, 0.0F, 0.0F, 1.0F});
         if ((cb & 0xFF000000) != 0) {
            Lib.dl.addCircle(p[0], p[1], 4.5F * Lib.scale, cb, 0, 1.0F * Lib.scale);
         }
      }

      float v55 = v32 + 170.0F + 8.0F;

      for (int j = 0; j < 48; j++) {
         float[] c = hsv(j / 48.0F * 360.0F, 1.0F, 1.0F, 1.0F);
         float v57 = j * 3.5416667F;
         float h = 170.0F - v57;
         if (h > 4.541667F) {
            h = 4.541667F;
         }

         Lib.fillRect(v55, v33 + v57, 18.0F, h, 0.0F, c);
      }

      Lib.strokeRect(v55, v33, 18.0F, 170.0F, 4.0F, 1.0F, Theme.e26C0());
      Lib.strokeRect(v55 - 2.0F, st[2] / 360.0F * 170.0F + v33 - 3.0F, 22.0F, 6.0F, 2.0F, 1.0F, white);
      float v60 = v33 + 170.0F + 10.0F;
      Lib.fillRect(v32, v60, 196.0F, 16.0F, 4.0F, new float[]{0.4F, 0.4F, 0.4F, 1.0F});
      float[] chk = new float[]{0.6F, 0.6F, 0.6F, 1.0F};

      for (int k = 0; k < 196; k += 8) {
         for (int m = 0; m < 16; m += 8) {
            if (((k >>> 3) + (m >>> 3) & 1) == 0) {
               float v63 = k + v32;
               float v64 = m + v60;
               float v65 = v63 + 8.0F;
               if (v32 + 196.0F <= v65) {
                  v65 = v32 + 196.0F;
               }

               float v66 = v64 + 8.0F;
               if (v60 + 16.0F <= v66) {
                  v66 = v60 + 16.0F;
               }

               Lib.fillRect(v63, v64, v65 - v63, v66 - v64, 0.0F, chk);
            }
         }
      }

      float[] rgb = hsv(hue, sat, val, 1.0F);

      for (int n = 0; n < 48; n++) {
         float v68 = n * 4.0833335F;
         float v69 = 196.0F - v68;
         if (v69 > 5.0833335F) {
            v69 = 5.0833335F;
         }

         Lib.fillRect(v68 + v32, v60, v69, 16.0F, 0.0F, new float[]{rgb[0], rgb[1], rgb[2], (n + 0.5F) / 48.0F});
      }

      Lib.strokeRect(v32, v60, 196.0F, 16.0F, 4.0F, 1.0F, Theme.e26C0());
      Lib.strokeRect(st[3] * 196.0F + v32 - 3.0F, v60 - 2.0F, 6.0F, 20.0F, 2.0F, 1.0F, white);
      float v71 = v60 + 16.0F + 10.0F;
      Lib.fillRect(v32, v71, 28.0F, 28.0F, 4.0F, new float[]{0.4F, 0.4F, 0.4F, 1.0F});
      Lib.fillRect(v32, v71, 28.0F, 28.0F, 4.0F, hsv(hue, sat, val, alpha));
      Lib.strokeRect(v32, v71, 28.0F, 28.0F, 4.0F, 1.0F, Theme.e26C0());
      float v72 = v32 + 28.0F + 8.0F;
      if (editing) {
         Lib.fillRect(v72, v71, 160.0F, 28.0F, 4.0F, Theme.e1D60());
         Lib.strokeRect(v72, v71, 160.0F, 28.0F, 4.0F, 1.0F, Theme.accent());
      } else {
         Lib.fillRect(v72, v71, 160.0F, 28.0F, 4.0F, Theme.hover());
         Lib.strokeRect(v72, v71, 160.0F, 28.0F, 4.0F, 1.0F, Theme.e26C0());
      }

      float v74 = v72 + 8.0F;
      float tw = Lib.textSize(text, 4)[0];
      if (editing && tw > 144.0F) {
         Lib.pushClip(v72 + 2.0F, v71, 156.0F, 28.0F);
         Lib.textBox(text, 144.0F - tw + v74, v71 + 4.0F, 144.0F, 20.0F, 4, Theme.text(), false, true);
         Lib.popClip();
      } else {
         Lib.textBoxEllipsis(text, v74, v71 + 4.0F, 144.0F, 20.0F, 4, Theme.text(), false, true);
      }

      if (editing) {
         float v78 = Math.min(v72 + 160.0F - 8.0F, tw + v74);
         float[] tcol = Theme.text();
         float blink = ((float)Math.sin(Ui.S.time * 1.1F * (float) (Math.PI * 2) + 0.0F) * 0.5F + 0.5F) * 0.65F + 0.35F;
         Lib.line(v78, v71 + 6.0F, v78, v71 + 28.0F - 6.0F, 1.0F, new float[]{tcol[0], tcol[1], tcol[2], tcol[3] * blink});
      }

      if (pushed) {
         Lib.popTransform();
      }
   }

   public static String keyName(int vk) {
      switch (vk) {
         case 8:
            return "Backspace";
         case 9:
            return "Tab";
         case 13:
            return "Enter";
         case 16:
            return "Shift";
         case 17:
            return "Ctrl";
         case 18:
            return "Alt";
         case 20:
            return "Caps Lock";
         case 32:
            return "Space";
         case 33:
            return "Page Up";
         case 34:
            return "Page Down";
         case 35:
            return "End";
         case 36:
            return "Home";
         case 37:
            return "Left";
         case 38:
            return "Up";
         case 39:
            return "Right";
         case 40:
            return "Down";
         case 45:
            return "Insert";
         case 46:
            return "Delete";
         case 160:
            return "Left Shift";
         case 161:
            return "Right Shift";
         case 162:
            return "Ctrl";
         case 163:
            return "Right Ctrl";
         case 164:
            return "Alt";
         case 165:
            return "Right Alt";
         case 186:
            return ";";
         case 187:
            return "=";
         case 188:
            return ",";
         case 189:
            return "-";
         case 190:
            return ".";
         case 191:
            return "/";
         case 192:
            return "`";
         case 219:
            return "[";
         case 220:
            return "\\";
         case 221:
            return "]";
         case 222:
            return "'";
         case 9995:
            return "MB5";
         case 9996:
            return "MB4";
         case 9997:
            return "MMB";
         case 9998:
            return "RMB";
         case 9999:
            return "LMB";
         default:
            if ((vk < 65 || vk > 90) && (vk < 48 || vk > 57)) {
               if (vk >= 112 && vk <= 135) {
                  return "F" + (vk - 111);
               } else {
                  return vk >= 96 && vk <= 105 ? "Num " + (vk - 96) : "None";
               }
            } else {
               return String.valueOf((char)vk);
            }
      }
   }

   static int toVk(int k) {
      if ((k < 65 || k > 90) && (k < 48 || k > 57) && k != 32) {
         if (k >= 290 && k <= 314) {
            return 112 + (k - 290);
         } else {
            switch (k) {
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
               case 340:
                  return 160;
               case 341:
                  return 162;
               case 342:
                  return 164;
               case 344:
                  return 161;
               case 345:
                  return 163;
               case 346:
                  return 165;
               default:
                  return 0;
            }
         }
      } else {
         return k;
      }
   }

   static boolean inRect(float x, float y, float w, float h) {
      return Input.mx >= x && Input.mx <= x + w && Input.my >= y && Input.my <= y + h;
   }

   static void applySV() {
      float[] l = layout();
      float px = l[7] + 12.0F;
      float py = l[8] + 12.0F;
      sat = clamp01((Input.mx - px) / 170.0F);
      val = clamp01(1.0F - (Input.my - py) / 170.0F);
   }

   static void applyHue() {
      float[] l = layout();
      hue = clampN((Input.my - (l[8] + 12.0F)) / 170.0F * 360.0F, 360.0F);
   }

   static void applyAlpha() {
      float[] l = layout();
      alpha = clamp01((Input.mx - (l[7] + 12.0F)) / 196.0F);
   }

   static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   static float clampN(float v, float n) {
      return v < 0.0F ? 0.0F : (v > n ? n : v);
   }

   public static boolean click(int button) {
      if (button != 0) {
         return false;
      } else {
         float[] l = layout();
         float px = l[7];
         float py = l[8];
         hexEditing = false;
         if (inRect(px + 12.0F, py + 12.0F, 170.0F, 170.0F)) {
            dragSV = true;
            applySV();
            return true;
         } else if (inRect(px + 12.0F + 178.0F, py + 12.0F, 18.0F, 170.0F)) {
            dragHue = true;
            applyHue();
            return true;
         } else if (inRect(px + 12.0F, py + 12.0F + 180.0F, 196.0F, 16.0F)) {
            dragAlpha = true;
            applyAlpha();
            return true;
         } else if (inRect(px + 12.0F + 36.0F, py + 12.0F + 170.0F + 10.0F + 16.0F + 10.0F, 160.0F, 28.0F)) {
            hexEditing = true;
            hexBuf = new StringBuilder(hexString(hsv(hue, sat, val, alpha)));
            return true;
         } else {
            if (keyHover) {
               listening = true;
            }

            return true;
         }
      }
   }

   public static boolean scroll(double dy) {
      return false;
   }

   public static boolean key(int glfwKey) {
      if (hexEditing) {
         if (glfwKey == 259) {
            if (hexBuf.length() > 0) {
               hexBuf.setLength(hexBuf.length() - 1);
            }

            return true;
         } else if (glfwKey == 257 || glfwKey == 335) {
            float[] c = parseHex(hexBuf.toString());
            if (c != null) {
               float[] h = rgbToHsv(c[0], c[1], c[2]);
               hue = h[0];
               sat = h[1];
               val = h[2];
               alpha = c[3];
            }

            hexEditing = false;
            return true;
         } else if (glfwKey == 256) {
            hexEditing = false;
            return true;
         } else {
            return false;
         }
      } else if (listening) {
         if (glfwKey != 256 && glfwKey != 261) {
            int vk = toVk(glfwKey);
            if (vk != 0) {
               menuKey = vk;
            }
         }

         listening = false;
         return true;
      } else {
         return false;
      }
   }

   public static boolean typed(int cp) {
      if (!hexEditing) {
         return false;
      } else {
         boolean ok = cp >= 48 && cp <= 57 || cp >= 97 && cp <= 102 || cp >= 65 && cp <= 70 || cp == 35;
         if (ok && hexBuf.length() < 9) {
            hexBuf.append((char)cp);
         }

         return true;
      }
   }

   public static void update(float dt) {
      if (Ui.S.page == 6) {
         if (!Input.down) {
            dragAlpha = false;
            dragHue = false;
            dragSV = false;
         }

         if (dragSV) {
            applySV();
         }

         if (dragHue) {
            applyHue();
         }

         if (dragAlpha) {
            applyAlpha();
         }

         float[] l = layout();
         keyHover = inRect(l[19], l[20], l[21], l[22]);
      }
   }

   static final class L {
      float[] v = new float[23];
   }
}
