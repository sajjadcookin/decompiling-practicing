package dev.zprestige.prestige.ui.mc;

import dev.zprestige.prestige.ui.Data;
import dev.zprestige.prestige.ui.DevCmd;
import dev.zprestige.prestige.ui.Input;
import dev.zprestige.prestige.ui.Lib;
import dev.zprestige.prestige.ui.Theme;
import dev.zprestige.prestige.ui.Ui;
import imgui.ImFontAtlas;
import imgui.ImFontConfig;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.gl3.ImGuiImplGl3;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.Window;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

public final class Overlay {
   public static volatile boolean visible;
   public static volatile double mousePxX = -10000.0;
   public static volatile double mousePxY = -10000.0;
   static float fracX = 0.5F;
   static float fracY = 0.5F;
   static boolean posLoaded;
   static boolean prevDragging;
   static boolean allowUpscale;
   static double dragLastX;
   static double dragLastY;
   static boolean wasGrabbed;
   static double lastRawX = Double.NaN;
   static double lastRawY = Double.NaN;
   public static volatile long lastCloseNanos;
   static final Path CMD = System.getProperty("prestige.ui.cmd") == null ? null : Path.of(System.getProperty("prestige.ui.cmd"));
   static String shotPath;
   static final ArrayList<String> QUEUE = new ArrayList<>();
   static int waitFrames;
   static boolean inited;
   static boolean failed;
   static boolean pendingReset;
   static ImGuiImplGl3 gl3;
   static float bakedScale = -1.0F;
   static long last = System.nanoTime();
   static final String[][] FONTS = new String[][]{
      {"DMSans-Medium", "26"},
      {"DMSans-Medium", "29"},
      {"DMSans-Regular", "20"},
      {"DMSans-Regular", "17"},
      {"DMSans-Regular", "14"},
      {"DMSans-Medium", "18"},
      {"DMSerifDisplay-Regular", "24"},
      {"DMSerifDisplay-Italic", "24"},
      {"DMSerifDisplay-Regular", "34"},
      {"DMSerifDisplay-Italic", "34"},
      {"DMSans-Medium", "20"}
   };

   private Overlay() {
   }

   static Path posFile() {
      try {
         return FabricLoader.getInstance().getConfigDir().resolve("prestige_ui.json");
      } catch (Throwable var1) {
         return null;
      }
   }

   static void loadPos() {
      if (!posLoaded) {
         posLoaded = true;

         try {
            Path f = posFile();
            if (f == null || !Files.exists(f)) {
               return;
            }

            String t = Files.readString(f);
            Matcher mx = Pattern.compile("\"x\"\\s*:\\s*(-?[0-9.]+)").matcher(t);
            Matcher my = Pattern.compile("\"y\"\\s*:\\s*(-?[0-9.]+)").matcher(t);
            if (mx.find()) {
               fracX = Math.max(0.0F, Math.min(1.0F, Float.parseFloat(mx.group(1))));
            }

            allowUpscale = Pattern.compile("\"allowUpscale\"\\s*:\\s*true").matcher(t).find();
            if (my.find()) {
               fracY = Math.max(0.0F, Math.min(1.0F, Float.parseFloat(my.group(1))));
            }
         } catch (Throwable var4) {
            System.out.println("[prestige-ui] loadPos " + var4);
         }
      }
   }

   static void savePos() {
      try {
         Path f = posFile();
         if (f != null) {
            Files.writeString(f, "{\"x\": " + fracX + ", \"y\": " + fracY + ", \"allowUpscale\": " + allowUpscale + "}\n");
         }
      } catch (Throwable var1) {
         System.out.println("[prestige-ui] savePos " + var1);
      }
   }

   public static void open() {
      if (!visible && !failed) {
         MinecraftClient mc = MinecraftClient.getInstance();
         loadPos();
         wasGrabbed = mc.mouse.isCursorLocked();
         if (wasGrabbed) {
            mc.mouse.unlockCursor();
         }

         KeyBinding.unpressAll();
         pendingReset = true;
         Input.ctrlDown = false;
         Input.clipboard = () -> {
            try {
               return MinecraftClient.getInstance().keyboard.getClipboard();
            } catch (Throwable var1) {
               return null;
            }
         };
         lastRawX = Double.NaN;
         lastRawY = Double.NaN;
         prevDragging = false;
         visible = true;
         pollCursor();
      }
   }

   public static void close() {
      if (visible) {
         visible = false;
         lastCloseNanos = System.nanoTime();
         Input.close = false;
         Input.windowDragging = false;
         Input.mouseUp(0);
         MinecraftClient mc = MinecraftClient.getInstance();
         if (wasGrabbed && mc.currentScreen == null && !mc.mouse.isCursorLocked()) {
            mc.mouse.lockCursor();
         }

         wasGrabbed = false;
      }
   }

   public static void tick(MinecraftClient mc) {
      devOpenPoll();
      if (visible && mc.mouse.isCursorLocked()) {
         wasGrabbed = true;
         mc.mouse.unlockCursor();
      }
   }

   static void pollCursor() {
      try {
         Window w = MinecraftClient.getInstance().getWindow();
         double[] cx = new double[1];
         double[] cy = new double[1];
         GLFW.glfwGetCursorPos(w.getHandle(), cx, cy);
         if (cx[0] == lastRawX && cy[0] == lastRawY) {
            return;
         }

         lastRawX = cx[0];
         lastRawY = cy[0];
         mousePxX = cx[0] * w.getFramebufferWidth() / Math.max(1, w.getWidth());
         mousePxY = cy[0] * w.getFramebufferHeight() / Math.max(1, w.getHeight());
      } catch (Throwable var3) {
      }
   }

   static void syncMouse() {
      pollCursor();
      Input.mx = (float)((mousePxX - Lib.ox) / Lib.scale);
      Input.my = (float)((mousePxY - Lib.oy) / Lib.scale);
   }

   static void afterEvent() {
      if (Input.close) {
         Input.close = false;
         close();
      }
   }

   private static void inputError(Throwable t) {
      System.out.println("[prestige-ui] input " + t);
   }

   public static boolean onMouseMove() {
      if (!visible) {
         return false;
      } else {
         try {
            pollCursor();
         } catch (Throwable var1) {
            inputError(var1);
         }

         return true;
      }
   }

   public static boolean onMouseButton(int button, int action) {
      if (!visible) {
         return false;
      } else if (inited && !failed) {
         try {
            syncMouse();
            if (action == 1) {
               Input.mouseDown(button);
            } else if (action == 0) {
               Input.mouseUp(button);
            }

            afterEvent();
         } catch (Throwable var3) {
            inputError(var3);
         }

         return true;
      } else {
         return true;
      }
   }

   public static boolean onScroll(double dy) {
      if (!visible) {
         return false;
      } else if (inited && !failed) {
         try {
            syncMouse();
            Input.scroll(dy);
         } catch (Throwable var3) {
            inputError(var3);
         }

         return true;
      } else {
         return true;
      }
   }

   public static boolean onKey(int key, int action) {
      if (!visible) {
         return false;
      } else if (inited && !failed) {
         try {
            if (key == 341 || key == 345) {
               Input.ctrlDown = action != 0;
            }

            if (action == 1 || action == 2) {
               syncMouse();
               Input.key(key);
               afterEvent();
            }
         } catch (Throwable var3) {
            inputError(var3);
         }

         return true;
      } else {
         return true;
      }
   }

   public static boolean onChar(int cp) {
      if (!visible) {
         return false;
      } else if (inited && !failed) {
         try {
            Input.typed(cp);
            afterEvent();
         } catch (Throwable var2) {
            inputError(var2);
         }

         return true;
      } else {
         return true;
      }
   }

   static byte[] res(String path) throws Exception {
      byte[] var3;
      try (InputStream in = Overlay.class.getResourceAsStream(path)) {
         if (in == null) {
            throw new IllegalStateException("missing resource " + path);
         }

         ByteArrayOutputStream o = new ByteArrayOutputStream();
         in.transferTo(o);
         var3 = o.toByteArray();
      }

      return var3;
   }

   static void init() throws Exception {
      if (!inited) {
         ImGui.createContext();
         ImGuiIO io = ImGui.getIO();
         io.setIniFilename(null);
         gl3 = new ImGuiImplGl3();
         gl3.init("#version 150");
         Data.load(Overlay.class.getResourceAsStream("/prestige_ui/modules.tsv"), Overlay.class.getResourceAsStream("/prestige_ui/settings.tsv"));
         long[] icons = Icons.load();
         Ui.initEntries(icons);
         Theme.active = 1;
         inited = true;
      }
   }

   static void bakeFonts(float scale) throws Exception {
      ImFontAtlas atlas = ImGui.getIO().getFonts();
      atlas.clear();

      for (int i = 0; i < FONTS.length; i++) {
         float px = Math.max(7.0F, (float)Math.round(Lib.FONT_SIZE[i] * scale));
         Lib.BAKED[i] = px;
         ImFontConfig cfg = new ImFontConfig();
         cfg.setPixelSnapH(true);
         Lib.FONT[i] = atlas.addFontFromMemoryTTF(res("/prestige_ui/fonts/" + FONTS[i][0] + ".ttf"), px, cfg);
         cfg.destroy();
      }

      atlas.build();
      gl3.destroyFontsTexture();
      gl3.createFontsTexture();
      bakedScale = scale;
   }

   static void devOpenPoll() {
      try {
         if (CMD == null || visible || !Files.exists(CMD)) {
            return;
         }

         List<String> ls = Files.readAllLines(CMD);
         if (ls.isEmpty() || !ls.get(0).trim().equals("open")) {
            return;
         }

         Files.delete(CMD);
         QUEUE.addAll(ls.subList(1, ls.size()));
         open();
      } catch (Throwable var1) {
         System.out.println("[prestige-ui] devOpen " + var1);
      }
   }

   static void pollCommands() {
      try {
         if (CMD == null) {
            return;
         }

         if (Files.exists(CMD)) {
            QUEUE.addAll(Files.readAllLines(CMD));
            Files.delete(CMD);
         }

         if (QUEUE.isEmpty()) {
            return;
         }

         if (waitFrames > 0) {
            waitFrames--;
            return;
         }

         String l = QUEUE.remove(0);
         String[] a = l.trim().split("\\s+");
         String var2 = a[0];
         switch (var2) {
            case "move":
               mousePxX = Lib.ox + Float.parseFloat(a[1]) * Lib.scale;
               mousePxY = Lib.oy + Float.parseFloat(a[2]) * Lib.scale;
               Input.mx = Float.parseFloat(a[1]);
               Input.my = Float.parseFloat(a[2]);
               break;
            case "down":
               Input.mouseDown(0);
               break;
            case "up":
               Input.mouseUp(0);
               break;
            case "scroll":
               Input.scroll(Double.parseDouble(a[1]));
               break;
            case "esc":
               Input.escape();
               afterEvent();
               break;
            case "key":
               Input.key(Integer.parseInt(a[1]));
               afterEvent();
               break;
            case "char":
               Input.typed(Integer.parseInt(a[1]));
               afterEvent();
               break;
            case "drag":
               mousePxX = mousePxX + Double.parseDouble(a[1]);
               mousePxY = mousePxY + Double.parseDouble(a[2]);
               break;
            case "close":
               close();
               break;
            case "shot":
               shotPath = a[1];
               break;
            case "wait":
               waitFrames = Integer.parseInt(a[1]);
               break;
            case "pointmod":
               float[] c = DevCmd.toggleCenter(l.trim().substring(8).trim());
               System.out.println("[prestige-ui] pointmod -> " + (c == null ? null : c[0] + "," + c[1]));
               if (c != null) {
                  mousePxX = Lib.ox + c[0] * Lib.scale;
                  mousePxY = Lib.oy + c[1] * Lib.scale;
                  Input.mx = c[0];
                  Input.my = c[1];
               }
               break;
            case "state":
               System.out.println("[prestige-ui] STATE " + DevCmd.state(l.trim().substring(5).trim()));
         }
      } catch (Throwable var5) {
         System.out.println("[prestige-ui] cmd " + var5);
      }
   }

   static void shoot(int w, int h) throws Exception {
      ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
      GL11.glReadBuffer(1029);
      GL11.glPixelStorei(3333, 1);
      GL11.glReadPixels(0, 0, w, h, 6408, 5121, buf);
      BufferedImage img = new BufferedImage(w, h, 1);

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int i = ((h - 1 - y) * w + x) * 4;
            img.setRGB(x, y, (buf.get(i) & 255) << 16 | (buf.get(i + 1) & 255) << 8 | buf.get(i + 2) & 255);
         }
      }

      ImageIO.write(img, "png", new File(shotPath));
   }

   public static void shutdown() {
      try {
         close();
      } catch (Throwable var1) {
      }

      visible = false;
      failed = true;
   }

   public static void render() {
      if (visible && !failed) {
         try {
            init();
            Window w = MinecraftClient.getInstance().getWindow();
            int fbW = w.getFramebufferWidth();
            int fbH = w.getFramebufferHeight();
            if (fbW <= 0 || fbH <= 0) {
               return;
            }

            loadPos();
            float scale = Math.min((fbW - 24.0F) / 1100.0F, (fbH - 24.0F) / 700.0F);
            if (!allowUpscale || fbW <= 1100 || fbH <= 700) {
               scale = Math.min(1.0F, scale);
            }

            if (scale < 0.3F) {
               scale = 0.3F;
            }

            scale = Math.round(scale * 50.0F) / 50.0F;
            if (Math.abs(scale - bakedScale) > 0.001F) {
               bakeFonts(scale);
            }

            long now = System.nanoTime();
            float dt = Math.min(0.1F, (float)(now - last) / 1.0E9F);
            last = now;
            ImGuiIO io = ImGui.getIO();
            io.setDisplaySize(fbW, fbH);
            io.setDeltaTime(Math.max(dt, 1.0E-4F));
            Lib.scale = scale;
            loadPos();
            pollCursor();
            pollCommands();
            float freeX = fbW - 1100.0F * scale;
            float freeY = fbH - 700.0F * scale;
            float nx = freeX > 0.0F ? fracX * freeX : freeX * 0.5F;
            float ny = freeY > 0.0F ? fracY * freeY : freeY * 0.5F;
            boolean drag = Input.windowDragging;
            if (drag && prevDragging) {
               nx += (float)(mousePxX - dragLastX);
               ny += (float)(mousePxY - dragLastY);
               if (freeX > 0.0F) {
                  nx = Math.max(0.0F, Math.min(freeX, nx));
                  fracX = nx / freeX;
               }

               if (freeY > 0.0F) {
                  ny = Math.max(0.0F, Math.min(freeY, ny));
                  fracY = ny / freeY;
               }
            }

            if (!drag && prevDragging) {
               savePos();
            }

            prevDragging = drag;
            dragLastX = mousePxX;
            dragLastY = mousePxY;
            Lib.ox = nx;
            Lib.oy = ny;
            Input.mx = (float)((mousePxX - Lib.ox) / scale);
            Input.my = (float)((mousePxY - Lib.oy) / scale);
            if (pendingReset) {
               pendingReset = false;
               Input.close = false;
               Input.windowDragging = false;
               Input.mouseUp(0);
            }

            Input.update(dt);
            gl3.newFrame();
            ImGui.newFrame();
            Lib.dl = ImGui.getForegroundDrawList();
            Ui.frame();
            ImGui.render();
            gl3.renderDrawData(ImGui.getDrawData());
            if (shotPath != null) {
               shoot(fbW, fbH);
               shotPath = null;
            }

            afterEvent();
         } catch (Throwable var13) {
            System.out.println("[prestige-ui] overlay failed: " + var13);
            var13.printStackTrace(System.out);
            shutdown();
         }
      }
   }
}
