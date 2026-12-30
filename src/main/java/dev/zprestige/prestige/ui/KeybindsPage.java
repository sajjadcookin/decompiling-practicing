package dev.zprestige.prestige.ui;

import dev.zprestige.prestige.ui.bridge.Bridge;
import java.util.ArrayList;
import java.util.List;

public final class KeybindsPage {
   public static final List<KeybindsPage.Bound> BOUND = new ArrayList<>();
   public static int hoverRow = -1;
   public static int captureRow = -1;
   public static boolean capturing;
   public static float scroll;
   public static float scrollTarget;
   public static long chipIcon = 0L;
   static final float[] DEL_HOT = new float[]{1.0F, 0.5F, 0.5F, 1.0F};

   private KeybindsPage() {
   }

   static void refresh() {
      BOUND.clear();

      for (Bridge.LiveModule m : Bridge.modules()) {
         Bridge.LiveSetting bind = m.keybind();
         if (bind != null) {
            int vk = liveToVk(bind.value());
            if (vk != 0) {
               BOUND.add(new KeybindsPage.Bound(m.name, m.desc, vk, bind.toggleMode(), bind));
            }
         }
      }
   }

   static int liveToVk(Object value) {
      int g = value instanceof Number n ? n.intValue() : -1;
      if (g < 0) {
         return 0;
      } else {
         return g >= 9995 ? g : Input.toVk(g);
      }
   }

   static int vkToLive(int vk) {
      if (vk == 0) {
         return -1;
      } else if (vk >= 9995) {
         return vk;
      } else {
         for (int g = 32; g <= 348; g++) {
            if (Input.toVk(g) == vk) {
               return g;
            }
         }

         return -1;
      }
   }

   private static void setKey(KeybindsPage.Bound b, int vk) {
      b.vk = vk;
      if (b.live != null) {
         b.live.set(vkToLive(vk));
      }
   }

   private static List<KeybindsPage.Bound> visible() {
      List<KeybindsPage.Bound> l = new ArrayList<>();

      for (KeybindsPage.Bound b : BOUND) {
         if (!vkName(b.vk).equals("None")) {
            l.add(b);
         }
      }

      return l;
   }

   private static float v108() {
      return Ui.S.sideW + 30.0F;
   }

   private static float width() {
      return 1100.0F - Ui.S.sideW - 60.0F;
   }

   public static void draw() {
      float v108 = v108();
      float v107 = Ui.S.sideW;
      float v551 = 1000.0F - v108;
      float v619 = width();
      Lib.textBox("Keybinds", v108, 30.0F, v551, 35.0F, 8, Theme.text(), false, false);
      Lib.textBox("Rebind any module", v108, 65.0F, v551, 20.0F, 3, Theme.muted(), false, false);
      float dt = Ui.S.dt;
      scroll = Lib.lerp(scroll, scrollTarget, dt * 8.0F);
      if (Lib.STEADY) {
         scroll = scrollTarget;
      }

      List<KeybindsPage.Bound> list = visible();
      Lib.pushClip(v107, 105.0F, 1100.0F - v107, 580.0F);
      float v618 = 110.0F - scroll;
      if (list.isEmpty()) {
         Lib.textBox("No keybinds set. Configure keybinds in module settings.", v108, 230.0F, v619, 50.0F, 3, Theme.muted(), true, true);
      } else {
         float v884 = Lib.easeOutCubic(ModulesPage.P.enterB);
         float chipAlpha = ModulesPage.P.enterA;
         float v622 = v108 + 15.0F;
         float v623 = v622 + 250.0F + 10.0F;
         float v877 = v619 * 0.5F + v108;
         float v625 = v619 + v108 - 210.0F;
         float v626 = v619 + v108 - 120.0F;

         for (int i = 0; i < list.size(); i++) {
            KeybindsPage.Bound b = list.get(i);
            boolean rowHot = i == hoverRow;
            float v629 = ThemesPage.stagger(v884, i, 0.04F, 0.5F);
            float v630 = (1.0F - v629) * 20.0F + v618;
            Lib.pushTransform(v877, v630 + 30.0F, 0.0F, v629 * 0.04F + 0.96F);
            Lib.fillRect(v108, v630, v619, 60.0F, 8.0F, Theme.surface());
            Lib.strokeRect(v108, v630, v619, 60.0F, 8.0F, 1.0F, Theme.e2850());
            Lib.textBoxEllipsis(b.name, v622, v630 + 12.0F, 235.0F, 20.0F, 5, Theme.text(), false, false);
            if (captureRow == i && capturing) {
               Lib.textBox("Press key", v623, v630 + 14.0F, 100.0F, 20.0F, 4, Theme.accent(), true, true);
            } else {
               chip(v623, v630 + 14.0F, vkName(b.vk), chipAlpha);
            }

            Lib.textBoxEllipsis(b.desc, v622, v630 + 34.0F, 235.0F, 14.0F, 4, Theme.muted(), false, false);
            boolean editHot = rowHot && inBtn(v625, v618);
            Lib.fillRect(v625, v630 + 15.0F, 80.0F, 30.0F, 4.0F, editHot ? Theme.hover() : Theme.surface());
            Lib.strokeRect(v625, v630 + 15.0F, 80.0F, 30.0F, 4.0F, 1.0F, editHot ? Theme.accent() : Theme.e26C0());
            Lib.textBox("Edit", v625, v630 + 20.0F, 80.0F, 20.0F, 4, Theme.text(), true, true);
            boolean delHot = rowHot && inBtn(v626, v618);
            Lib.fillRect(v626, v630 + 15.0F, 80.0F, 30.0F, 4.0F, delHot ? Theme.hover() : Theme.surface());
            Lib.strokeRect(v626, v630 + 15.0F, 80.0F, 30.0F, 4.0F, 1.0F, delHot ? Theme.e29E0() : Theme.e26C0());
            Lib.textBox("Delete", v626, v630 + 20.0F, 80.0F, 20.0F, 4, delHot ? DEL_HOT : Theme.text(), true, true);
            Lib.popTransform();
            v618 += 70.0F;
         }
      }

      Lib.popClip();
   }

   private static boolean inBtn(float bx, float rowY) {
      return Input.mx >= bx && Input.mx <= bx + 80.0F && Input.my >= rowY + 15.0F && Input.my <= rowY + 45.0F;
   }

   static void chip(float x, float y, String label, float alpha) {
      if (!label.equals("None") && !(alpha <= 0.0F)) {
         float w = Lib.textSize(label, 4)[0] + 22.0F + 5.0F;
         float[] s = Theme.surface();
         Lib.fillRect(x, y, w, 22.0F, 4.0F, new float[]{s[0], s[1], s[2], s[3] * alpha});
         float[] b = Theme.e26C0();
         Lib.strokeRect(x, y, w, 22.0F, 4.0F, 1.0F, new float[]{b[0], b[1], b[2], b[3] * alpha});
         float x1 = x + 5.0F;
         float[] m = Theme.muted();
         float[] mc = new float[]{m[0], m[1], m[2], m[3] * alpha};
         if (chipIcon != 0L) {
            Lib.image(chipIcon, x1, y + 4.0F, 14.0F, 14.0F, mc);
         }

         float tx = x1 + 14.0F + 3.0F;
         Lib.textBox(label, tx, y + 2.0F, w - 5.0F - (tx - x), 18.0F, 4, mc, false, true);
      }
   }

   public static void update(float dt) {
      hoverRow = -1;
      if (Ui.S.page == 10) {
         refresh();
         int n = visible().size();
         float v108 = v108();
         float w = width();
         float y = 110.0F - scroll;

         for (int i = 0; i < n; y += 70.0F) {
            if (Input.mx >= v108 && Input.mx <= v108 + w && Input.my >= y && Input.my <= y + 60.0F) {
               hoverRow = i;
               break;
            }

            i++;
         }

         scrollTarget = Math.max(0.0F, Math.min(scrollTarget, maxScroll(n)));
      }
   }

   private static float maxScroll(int n) {
      return Math.max(0.0F, n * 70.0F - 10.0F - 575.0F);
   }

   public static boolean click(int button) {
      List<KeybindsPage.Bound> list = visible();
      if (capturing) {
         if (captureRow >= 0 && captureRow < list.size() && button >= 0 && button <= 4) {
            setKey(list.get(captureRow), 9999 - button);
         }

         captureRow = -1;
         capturing = false;
         return true;
      } else if (button != 0) {
         return false;
      } else if (hoverRow >= 0 && hoverRow < list.size()) {
         float v108 = v108();
         float w = width();
         float rowY = hoverRow * 70.0F + (110.0F - scroll);
         float edit = w + v108 - 210.0F;
         float del = w + v108 - 120.0F;
         if (Input.mx >= edit && Input.mx <= edit + 80.0F && Input.my >= rowY + 15.0F && Input.my <= rowY + 45.0F) {
            captureRow = hoverRow;
            capturing = true;
            return true;
         } else if (Input.mx >= del && Input.mx <= del + 80.0F && Input.my >= rowY + 15.0F && Input.my <= rowY + 45.0F) {
            setKey(list.get(hoverRow), 0);
            captureRow = -1;
            capturing = false;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean scroll(double dy) {
      scrollTarget -= (float)dy * 40.0F;
      scrollTarget = Math.max(0.0F, Math.min(scrollTarget, maxScroll(visible().size())));
      return true;
   }

   public static boolean key(int glfwKey) {
      if (capturing && captureRow >= 0) {
         List<KeybindsPage.Bound> list = visible();
         if (captureRow < list.size()) {
            KeybindsPage.Bound b = list.get(captureRow);
            if (glfwKey != 256 && glfwKey != 261) {
               int vk = Input.toVk(glfwKey);
               if (vk == 0) {
                  return true;
               }

               setKey(b, vk);
            } else {
               setKey(b, 0);
            }
         }

         capturing = false;
         captureRow = -1;
         return true;
      } else {
         return false;
      }
   }

   public static boolean typed(int codepoint) {
      return capturing;
   }

   public static void reset() {
      capturing = false;
      captureRow = -1;
      hoverRow = -1;
   }

   public static String vkName(int k) {
      switch (k) {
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
         case 19:
            return "Pause";
         case 20:
            return "Caps Lock";
         case 27:
            return "Esc";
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
         case 91:
            return "Left Windows";
         case 92:
            return "Right Windows";
         case 93:
            return "Application";
         case 106:
            return "Num *";
         case 107:
            return "Num +";
         case 109:
            return "Num -";
         case 110:
            return "Num Del";
         case 111:
            return "Num /";
         case 144:
            return "Num Lock";
         case 145:
            return "Scroll Lock";
         case 160:
            return "Shift";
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
            if (k >= 48 && k <= 57) {
               return String.valueOf((char)k);
            } else if (k >= 65 && k <= 90) {
               return String.valueOf((char)k);
            } else if (k >= 96 && k <= 105) {
               return "Num " + (k - 96);
            } else {
               return k >= 112 && k <= 135 ? "F" + (k - 111) : "None";
            }
      }
   }

   public static int glfwToVk(int g) {
      if (g >= 48 && g <= 57) {
         return g;
      } else if (g >= 65 && g <= 90) {
         return g;
      } else if (g >= 290 && g <= 313) {
         return 112 + (g - 290);
      } else if (g >= 320 && g <= 329) {
         return 96 + (g - 320);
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
               return 0;
         }
      }
   }

   public static final class Bound {
      public String name;
      public String desc;
      public int vk;
      public boolean toggle;
      public Bridge.LiveSetting live;

      public Bound(String name, String desc, int vk, boolean toggle, Bridge.LiveSetting live) {
         this.name = name;
         this.desc = desc;
         this.vk = vk;
         this.toggle = toggle;
         this.live = live;
      }
   }
}
