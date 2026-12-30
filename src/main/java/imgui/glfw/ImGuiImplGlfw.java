package imgui.glfw;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiPlatformIO;
import imgui.ImGuiViewport;
import imgui.ImVec2;
import imgui.callback.ImPlatformFuncViewport;
import imgui.callback.ImPlatformFuncViewportFloat;
import imgui.callback.ImPlatformFuncViewportImVec2;
import imgui.callback.ImPlatformFuncViewportString;
import imgui.callback.ImPlatformFuncViewportSuppBoolean;
import imgui.callback.ImPlatformFuncViewportSuppImVec2;
import imgui.callback.ImStrConsumer;
import imgui.callback.ImStrSupplier;
import imgui.lwjgl3.glfw.ImGuiImplGlfwNative;
import java.nio.IntBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCursorEnterCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWGamepadState;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMonitorCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWNativeCocoa;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWWindowFocusCallback;
import org.lwjgl.system.Callback;
import org.lwjgl.system.MemoryUtil;

public class ImGuiImplGlfw {
   protected static final String OS = System.getProperty("os.name", "generic").toLowerCase();
   protected static final boolean IS_WINDOWS = OS.contains("win");
   protected static final boolean IS_APPLE = OS.contains("mac") || OS.contains("darwin");
   protected static final boolean IS_LINUX = OS.contains("linux");
   protected ImGuiImplGlfw.Data data = null;
   private final ImGuiImplGlfw.Properties props = new ImGuiImplGlfw.Properties();
   protected static final int glfwVersionCombined = 3400;
   protected static final boolean glfwHasWindowTopmost = true;
   protected static final boolean glfwHasWindowHovered = true;
   protected static final boolean glfwHasWindowAlpha = true;
   protected static final boolean glfwHasPerMonitorDpi = true;
   protected static final boolean glfwHasFocusWindow = true;
   protected static final boolean glfwHasFocusOnShow = true;
   protected static final boolean glfwHasMonitorWorkArea = true;
   protected static final boolean glfwHasOsxWindowPosFix = true;
   protected static final boolean glfwHasNewCursors = true;
   protected static final boolean glfwHasMousePassthrough = true;
   protected static final boolean glfwHasGamepadApi = true;
   protected static final boolean glfwHasGetKeyName = true;
   protected static final boolean glfwHasGetError = true;
   protected static final boolean glfwHasGetPlatform = true;

   protected ImStrSupplier getClipboardTextFn() {
      return new ImStrSupplier() {
         @Override
         public String get() {
            String clipboardString = GLFW.glfwGetClipboardString(ImGuiImplGlfw.this.data.window);
            return clipboardString != null ? clipboardString : "";
         }
      };
   }

   protected ImStrConsumer setClipboardTextFn() {
      return new ImStrConsumer() {
         @Override
         public void accept(String text) {
            GLFW.glfwSetClipboardString(ImGuiImplGlfw.this.data.window, text);
         }
      };
   }

   protected int glfwKeyToImGuiKey(int glfwKey) {
      switch (glfwKey) {
         case 32:
            return 524;
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 40:
         case 41:
         case 42:
         case 43:
         case 58:
         case 60:
         case 62:
         case 63:
         case 64:
         case 94:
         case 95:
         case 97:
         case 98:
         case 99:
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 114:
         case 115:
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 137:
         case 138:
         case 139:
         case 140:
         case 141:
         case 142:
         case 143:
         case 144:
         case 145:
         case 146:
         case 147:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         case 160:
         case 163:
         case 164:
         case 165:
         case 166:
         case 167:
         case 168:
         case 169:
         case 170:
         case 171:
         case 172:
         case 173:
         case 174:
         case 175:
         case 176:
         case 177:
         case 178:
         case 179:
         case 180:
         case 181:
         case 182:
         case 183:
         case 184:
         case 185:
         case 186:
         case 187:
         case 188:
         case 189:
         case 190:
         case 191:
         case 192:
         case 193:
         case 194:
         case 195:
         case 196:
         case 197:
         case 198:
         case 199:
         case 200:
         case 201:
         case 202:
         case 203:
         case 204:
         case 205:
         case 206:
         case 207:
         case 208:
         case 209:
         case 210:
         case 211:
         case 212:
         case 213:
         case 214:
         case 215:
         case 216:
         case 217:
         case 218:
         case 219:
         case 220:
         case 221:
         case 222:
         case 223:
         case 224:
         case 225:
         case 226:
         case 227:
         case 228:
         case 229:
         case 230:
         case 231:
         case 232:
         case 233:
         case 234:
         case 235:
         case 236:
         case 237:
         case 238:
         case 239:
         case 240:
         case 241:
         case 242:
         case 243:
         case 244:
         case 245:
         case 246:
         case 247:
         case 248:
         case 249:
         case 250:
         case 251:
         case 252:
         case 253:
         case 254:
         case 255:
         case 270:
         case 271:
         case 272:
         case 273:
         case 274:
         case 275:
         case 276:
         case 277:
         case 278:
         case 279:
         case 285:
         case 286:
         case 287:
         case 288:
         case 289:
         case 314:
         case 315:
         case 316:
         case 317:
         case 318:
         case 319:
         case 337:
         case 338:
         case 339:
         default:
            return 0;
         case 39:
            return 596;
         case 44:
            return 597;
         case 45:
            return 598;
         case 46:
            return 599;
         case 47:
            return 600;
         case 48:
            return 536;
         case 49:
            return 537;
         case 50:
            return 538;
         case 51:
            return 539;
         case 52:
            return 540;
         case 53:
            return 541;
         case 54:
            return 542;
         case 55:
            return 543;
         case 56:
            return 544;
         case 57:
            return 545;
         case 59:
            return 601;
         case 61:
            return 602;
         case 65:
            return 546;
         case 66:
            return 547;
         case 67:
            return 548;
         case 68:
            return 549;
         case 69:
            return 550;
         case 70:
            return 551;
         case 71:
            return 552;
         case 72:
            return 553;
         case 73:
            return 554;
         case 74:
            return 555;
         case 75:
            return 556;
         case 76:
            return 557;
         case 77:
            return 558;
         case 78:
            return 559;
         case 79:
            return 560;
         case 80:
            return 561;
         case 81:
            return 562;
         case 82:
            return 563;
         case 83:
            return 564;
         case 84:
            return 565;
         case 85:
            return 566;
         case 86:
            return 567;
         case 87:
            return 568;
         case 88:
            return 569;
         case 89:
            return 570;
         case 90:
            return 571;
         case 91:
            return 603;
         case 92:
            return 604;
         case 93:
            return 605;
         case 96:
            return 606;
         case 161:
            return 631;
         case 162:
            return 631;
         case 256:
            return 526;
         case 257:
            return 525;
         case 258:
            return 512;
         case 259:
            return 523;
         case 260:
            return 521;
         case 261:
            return 522;
         case 262:
            return 514;
         case 263:
            return 513;
         case 264:
            return 516;
         case 265:
            return 515;
         case 266:
            return 517;
         case 267:
            return 518;
         case 268:
            return 519;
         case 269:
            return 520;
         case 280:
            return 607;
         case 281:
            return 608;
         case 282:
            return 609;
         case 283:
            return 610;
         case 284:
            return 611;
         case 290:
            return 572;
         case 291:
            return 573;
         case 292:
            return 574;
         case 293:
            return 575;
         case 294:
            return 576;
         case 295:
            return 577;
         case 296:
            return 578;
         case 297:
            return 579;
         case 298:
            return 580;
         case 299:
            return 581;
         case 300:
            return 582;
         case 301:
            return 583;
         case 302:
            return 584;
         case 303:
            return 585;
         case 304:
            return 586;
         case 305:
            return 587;
         case 306:
            return 588;
         case 307:
            return 589;
         case 308:
            return 590;
         case 309:
            return 591;
         case 310:
            return 592;
         case 311:
            return 593;
         case 312:
            return 594;
         case 313:
            return 595;
         case 320:
            return 612;
         case 321:
            return 613;
         case 322:
            return 614;
         case 323:
            return 615;
         case 324:
            return 616;
         case 325:
            return 617;
         case 326:
            return 618;
         case 327:
            return 619;
         case 328:
            return 620;
         case 329:
            return 621;
         case 330:
            return 622;
         case 331:
            return 623;
         case 332:
            return 624;
         case 333:
            return 625;
         case 334:
            return 626;
         case 335:
            return 627;
         case 336:
            return 628;
         case 340:
            return 528;
         case 341:
            return 527;
         case 342:
            return 529;
         case 343:
            return 530;
         case 344:
            return 532;
         case 345:
            return 531;
         case 346:
            return 533;
         case 347:
            return 534;
         case 348:
            return 535;
      }
   }

   protected void updateKeyModifiers(long window) {
      ImGuiIO io = ImGui.getIO();
      io.addKeyEvent(4096, GLFW.glfwGetKey(window, 341) == 1 || GLFW.glfwGetKey(window, 345) == 1);
      io.addKeyEvent(8192, GLFW.glfwGetKey(window, 340) == 1 || GLFW.glfwGetKey(window, 344) == 1);
      io.addKeyEvent(16384, GLFW.glfwGetKey(window, 342) == 1 || GLFW.glfwGetKey(window, 346) == 1);
      io.addKeyEvent(32768, GLFW.glfwGetKey(window, 343) == 1 || GLFW.glfwGetKey(window, 347) == 1);
   }

   protected boolean shouldChainCallback(long window) {
      return this.data.callbacksChainForAllWindows ? true : window == this.data.window;
   }

   public void mouseButtonCallback(long window, int button, int action, int mods) {
      if (this.data.prevUserCallbackMousebutton != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackMousebutton.invoke(window, button, action, mods);
      }

      if (!this.data.mouseIgnoreButtonUp || action != 0) {
         this.updateKeyModifiers(window);
         ImGuiIO io = ImGui.getIO();
         if (button >= 0 && button < 5) {
            io.addMouseButtonEvent(button, action == 1);
         }
      }
   }

   public void scrollCallback(long window, double xOffset, double yOffset) {
      if (this.data.prevUserCallbackScroll != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackScroll.invoke(window, xOffset, yOffset);
      }

      ImGuiIO io = ImGui.getIO();
      io.addMouseWheelEvent((float)xOffset, (float)yOffset);
   }

   protected int translateUntranslatedKey(int key, int scancode) {
      if (key >= 320 && key <= 336) {
         return key;
      } else {
         int resultKey = key;
         GLFWErrorCallback prevErrorCallback = GLFW.glfwSetErrorCallback(null);
         String keyName = GLFW.glfwGetKeyName(key, scancode);
         GLFW.glfwSetErrorCallback(prevErrorCallback);
         this.eatErrors();
         if (keyName != null && keyName.length() == 1) {
            if (keyName.charAt(0) >= '0' && keyName.charAt(0) <= '9') {
               resultKey = 48 + (keyName.charAt(0) - '0');
            } else if (keyName.charAt(0) >= 'A' && keyName.charAt(0) <= 'Z') {
               resultKey = 65 + (keyName.charAt(0) - 'A');
            } else if (keyName.charAt(0) >= 'a' && keyName.charAt(0) <= 'z') {
               resultKey = 65 + (keyName.charAt(0) - 'a');
            } else {
               int index = "`-=[]\\,;'./".indexOf(keyName.charAt(0));
               if (index != -1) {
                  resultKey = this.props.charKeys[index];
               }
            }
         }

         return resultKey;
      }
   }

   protected void eatErrors() {
      PointerBuffer pb = MemoryUtil.memAllocPointer(1);
      GLFW.glfwGetError(pb);
      MemoryUtil.memFree(pb);
   }

   public void keyCallback(long window, int keycode, int scancode, int action, int mods) {
      if (this.data.prevUserCallbackKey != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackKey.invoke(window, keycode, scancode, action, mods);
      }

      if (action == 1 || action == 0) {
         this.updateKeyModifiers(window);
         if (keycode >= 0 && keycode < this.data.keyOwnerWindows.length) {
            this.data.keyOwnerWindows[keycode] = action == 1 ? window : -1L;
         }

         int key = this.translateUntranslatedKey(keycode, scancode);
         ImGuiIO io = ImGui.getIO();
         int imguiKey = this.glfwKeyToImGuiKey(key);
         io.addKeyEvent(imguiKey, action == 1);
         io.setKeyEventNativeData(imguiKey, key, scancode);
      }
   }

   public void windowFocusCallback(long window, boolean focused) {
      if (this.data.prevUserCallbackWindowFocus != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackWindowFocus.invoke(window, focused);
      }

      this.data.mouseIgnoreButtonUp = this.data.mouseIgnoreButtonUpWaitForFocusLoss && !focused;
      this.data.mouseIgnoreButtonUpWaitForFocusLoss = false;
      ImGui.getIO().addFocusEvent(focused);
   }

   public void cursorPosCallback(long window, double x, double y) {
      if (this.data.prevUserCallbackCursorPos != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackCursorPos.invoke(window, x, y);
      }

      float posX = (float)x;
      float posY = (float)y;
      ImGuiIO io = ImGui.getIO();
      if (io.hasConfigFlags(1024)) {
         GLFW.glfwGetWindowPos(window, this.props.windowX, this.props.windowY);
         posX += this.props.windowX[0];
         posY += this.props.windowY[0];
      }

      io.addMousePosEvent(posX, posY);
      this.data.lastValidMousePos.set(posX, posY);
   }

   public void cursorEnterCallback(long window, boolean entered) {
      if (this.data.prevUserCallbackCursorEnter != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackCursorEnter.invoke(window, entered);
      }

      ImGuiIO io = ImGui.getIO();
      if (entered) {
         this.data.mouseWindow = window;
         io.addMousePosEvent(this.data.lastValidMousePos.x, this.data.lastValidMousePos.y);
      } else if (this.data.mouseWindow == window) {
         io.getMousePos(this.data.lastValidMousePos);
         this.data.mouseWindow = -1L;
         io.addMousePosEvent(-Float.MAX_VALUE, -Float.MAX_VALUE);
      }
   }

   public void charCallback(long window, int c) {
      if (this.data.prevUserCallbackChar != null && this.shouldChainCallback(window)) {
         this.data.prevUserCallbackChar.invoke(window, c);
      }

      ImGui.getIO().addInputCharacter(c);
   }

   public void monitorCallback(long window, int event) {
   }

   public void installCallbacks(long window) {
      this.data.prevUserCallbackWindowFocus = GLFW.glfwSetWindowFocusCallback(window, this::windowFocusCallback);
      this.data.prevUserCallbackCursorEnter = GLFW.glfwSetCursorEnterCallback(window, this::cursorEnterCallback);
      this.data.prevUserCallbackCursorPos = GLFW.glfwSetCursorPosCallback(window, this::cursorPosCallback);
      this.data.prevUserCallbackMousebutton = GLFW.glfwSetMouseButtonCallback(window, this::mouseButtonCallback);
      this.data.prevUserCallbackScroll = GLFW.glfwSetScrollCallback(window, this::scrollCallback);
      this.data.prevUserCallbackKey = GLFW.glfwSetKeyCallback(window, this::keyCallback);
      this.data.prevUserCallbackChar = GLFW.glfwSetCharCallback(window, this::charCallback);
      this.data.prevUserCallbackMonitor = GLFW.glfwSetMonitorCallback(this::monitorCallback);
      this.data.installedCallbacks = true;
   }

   protected void freeCallback(Callback cb) {
      if (cb != null) {
         cb.free();
      }
   }

   public void restoreCallbacks(long window) {
      this.freeCallback(GLFW.glfwSetWindowFocusCallback(window, this.data.prevUserCallbackWindowFocus));
      this.freeCallback(GLFW.glfwSetCursorEnterCallback(window, this.data.prevUserCallbackCursorEnter));
      this.freeCallback(GLFW.glfwSetCursorPosCallback(window, this.data.prevUserCallbackCursorPos));
      this.freeCallback(GLFW.glfwSetMouseButtonCallback(window, this.data.prevUserCallbackMousebutton));
      this.freeCallback(GLFW.glfwSetScrollCallback(window, this.data.prevUserCallbackScroll));
      this.freeCallback(GLFW.glfwSetKeyCallback(window, this.data.prevUserCallbackKey));
      this.freeCallback(GLFW.glfwSetCharCallback(window, this.data.prevUserCallbackChar));
      this.freeCallback(GLFW.glfwSetMonitorCallback(this.data.prevUserCallbackMonitor));
      this.data.installedCallbacks = false;
      this.data.prevUserCallbackWindowFocus = null;
      this.data.prevUserCallbackCursorEnter = null;
      this.data.prevUserCallbackCursorPos = null;
      this.data.prevUserCallbackMousebutton = null;
      this.data.prevUserCallbackScroll = null;
      this.data.prevUserCallbackKey = null;
      this.data.prevUserCallbackChar = null;
      this.data.prevUserCallbackMonitor = null;
   }

   public void setCallbacksChainForAllWindows(boolean chainForAllWindows) {
      this.data.callbacksChainForAllWindows = chainForAllWindows;
   }

   protected ImGuiImplGlfw.Data newData() {
      return new ImGuiImplGlfw.Data();
   }

   public boolean init(long window, boolean installCallbacks) {
      return this.initImpl(window, installCallbacks, ImGuiImplGlfw.GlfwClientApi.OPENGL);
   }

   public boolean initForOpenGL(long window, boolean installCallbacks) {
      return this.initImpl(window, installCallbacks, ImGuiImplGlfw.GlfwClientApi.OPENGL);
   }

   public boolean initForVulkan(long window, boolean installCallbacks) {
      return this.initImpl(window, installCallbacks, ImGuiImplGlfw.GlfwClientApi.VULKAN);
   }

   public boolean initForOther(long window, boolean installCallbacks) {
      return this.initImpl(window, installCallbacks, ImGuiImplGlfw.GlfwClientApi.OTHER);
   }

   private boolean initImpl(long window, boolean installCallbacks, ImGuiImplGlfw.GlfwClientApi clientApi) {
      ImGuiIO io = ImGui.getIO();
      this.data = this.newData();
      this.data.window = window;
      this.data.time = 0.0;
      this.data.isWayland = isWayland();
      IntBuffer verMajor = MemoryUtil.memAllocInt(1);
      IntBuffer verMinor = MemoryUtil.memAllocInt(1);
      IntBuffer verRev = MemoryUtil.memAllocInt(1);

      try {
         GLFW.glfwGetVersion(verMajor, verMinor, verRev);
         int versionCombined = verMajor.get(0) * 1000 + verMinor.get(0) * 100 + verRev.get(0);
         io.setBackendPlatformName("imgui_impl_glfw (" + versionCombined + ")");
      } finally {
         MemoryUtil.memFree(verMajor);
         MemoryUtil.memFree(verMinor);
         MemoryUtil.memFree(verRev);
      }

      io.addBackendFlags(6);
      if (!this.data.isWayland) {
         io.addBackendFlags(2048);
      }

      io.addBackendFlags(4096);
      io.setGetClipboardTextFn(this.getClipboardTextFn());
      io.setSetClipboardTextFn(this.setClipboardTextFn());
      GLFWErrorCallback prevErrorCallback = GLFW.glfwSetErrorCallback(null);
      this.data.mouseCursors[0] = GLFW.glfwCreateStandardCursor(221185);
      this.data.mouseCursors[1] = GLFW.glfwCreateStandardCursor(221186);
      this.data.mouseCursors[3] = GLFW.glfwCreateStandardCursor(221190);
      this.data.mouseCursors[4] = GLFW.glfwCreateStandardCursor(221189);
      this.data.mouseCursors[7] = GLFW.glfwCreateStandardCursor(221188);
      this.data.mouseCursors[2] = GLFW.glfwCreateStandardCursor(221193);
      this.data.mouseCursors[5] = GLFW.glfwCreateStandardCursor(221192);
      this.data.mouseCursors[6] = GLFW.glfwCreateStandardCursor(221191);
      this.data.mouseCursors[10] = GLFW.glfwCreateStandardCursor(221194);
      GLFW.glfwSetErrorCallback(prevErrorCallback);
      this.eatErrors();
      if (installCallbacks) {
         this.installCallbacks(window);
      }

      this.updateMonitors();
      GLFW.glfwSetMonitorCallback(this::monitorCallback);
      ImGuiViewport mainViewport = ImGui.getMainViewport();
      mainViewport.setPlatformHandle(window);
      if (IS_WINDOWS) {
         mainViewport.setPlatformHandleRaw(GLFWNativeWin32.glfwGetWin32Window(window));
      }

      if (IS_APPLE) {
         mainViewport.setPlatformHandleRaw(GLFWNativeCocoa.glfwGetCocoaWindow(window));
      }

      if (io.hasConfigFlags(1024)) {
         this.initPlatformInterface();
      }

      this.data.clientApi = clientApi;
      return true;
   }

   private static boolean isWayland() {
      return GLFW.glfwGetPlatform() == 393219;
   }

   public void shutdown() {
      ImGuiIO io = ImGui.getIO();
      this.shutdownPlatformInterface();
      if (this.data.installedCallbacks) {
         this.restoreCallbacks(this.data.window);
      }

      for (int cursorN = 0; cursorN < 11; cursorN++) {
         if (this.data.mouseCursors[cursorN] != 0L) {
            GLFW.glfwDestroyCursor(this.data.mouseCursors[cursorN]);
         }
      }

      io.setBackendPlatformName(null);
      io.removeBackendFlags(6151);
      this.data = null;
   }

   protected void updateMouseData() {
      ImGuiIO io = ImGui.getIO();
      ImGuiPlatformIO platformIO = ImGui.getPlatformIO();
      int mouseViewportId = 0;
      io.getMousePos(this.props.mousePosPrev);

      for (int n = 0; n < platformIO.getViewportsSize(); n++) {
         ImGuiViewport viewport = platformIO.getViewports(n);
         long window = viewport.getPlatformHandle();
         boolean isWindowFocused = GLFW.glfwGetWindowAttrib(window, 131073) != 0;
         if (isWindowFocused) {
            if (io.getWantSetMousePos()) {
               GLFW.glfwSetCursorPos(window, this.props.mousePosPrev.x - viewport.getPosX(), this.props.mousePosPrev.y - viewport.getPosY());
            }

            if (this.data.mouseWindow == -1L) {
               GLFW.glfwGetCursorPos(window, this.props.mouseX, this.props.mouseY);
               double mouseX = this.props.mouseX[0];
               double mouseY = this.props.mouseY[0];
               if (io.hasConfigFlags(1024)) {
                  GLFW.glfwGetWindowPos(window, this.props.windowX, this.props.windowY);
                  mouseX += this.props.windowX[0];
                  mouseY += this.props.windowY[0];
               }

               this.data.lastValidMousePos.set((float)mouseX, (float)mouseY);
               io.addMousePosEvent((float)mouseX, (float)mouseY);
            }
         }

         boolean windowNoInput = viewport.hasFlags(128);
         GLFW.glfwSetWindowAttrib(window, 131085, windowNoInput ? 1 : 0);
         if (GLFW.glfwGetWindowAttrib(window, 131083) != 0) {
            mouseViewportId = viewport.getID();
         }
      }

      if (io.hasBackendFlags(4096)) {
         io.addMouseViewportEvent(mouseViewportId);
      }
   }

   protected void updateMouseCursor() {
      ImGuiIO io = ImGui.getIO();
      if (!io.hasConfigFlags(32) && GLFW.glfwGetInputMode(this.data.window, 208897) != 212995) {
         int imguiCursor = ImGui.getMouseCursor();
         ImGuiPlatformIO platformIO = ImGui.getPlatformIO();

         for (int n = 0; n < platformIO.getViewportsSize(); n++) {
            long windowPtr = platformIO.getViewports(n).getPlatformHandle();
            if (imguiCursor != -1 && !io.getMouseDrawCursor()) {
               long cursor = this.data.mouseCursors[imguiCursor] != 0L ? this.data.mouseCursors[imguiCursor] : this.data.mouseCursors[0];
               if (this.data.lastMouseCursor != cursor) {
                  GLFW.glfwSetCursor(windowPtr, cursor);
                  this.data.lastMouseCursor = cursor;
               }

               GLFW.glfwSetInputMode(windowPtr, 208897, 212993);
            } else if (this.data.lastMouseCursor != -1L) {
               GLFW.glfwSetInputMode(windowPtr, 208897, 212994);
               this.data.lastMouseCursor = -1L;
            }
         }
      } else {
         this.data.lastMouseCursor = -1L;
      }
   }

   private float saturate(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   protected void updateGamepads() {
      ImGuiIO io = ImGui.getIO();
      if (io.hasConfigFlags(2)) {
         io.removeBackendFlags(1);
         GLFWGamepadState gamepad = GLFWGamepadState.create();

         label44: {
            ImGuiImplGlfw.MapButton mapButton;
            ImGuiImplGlfw.MapAnalog mapAnalog;
            try {
               if (!GLFW.glfwGetGamepadState(0, gamepad)) {
                  break label44;
               }

               mapButton = (keyNo, buttonNo, _unused) -> io.addKeyEvent(keyNo, gamepad.buttons(buttonNo) != 0);
               mapAnalog = (keyNo, axisNo, _unused, v0, v1) -> {
                  float v = gamepad.axes(axisNo);
                  v = (v - v0) / (v1 - v0);
                  io.addKeyAnalogEvent(keyNo, v > 0.1F, this.saturate(v));
               };
            } catch (Throwable var8) {
               if (gamepad != null) {
                  try {
                     gamepad.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (gamepad != null) {
               gamepad.close();
            }

            io.addBackendFlags(1);
            mapButton.run(632, 7, 7);
            mapButton.run(633, 6, 6);
            mapButton.run(634, 2, 2);
            mapButton.run(635, 1, 1);
            mapButton.run(636, 3, 3);
            mapButton.run(637, 0, 0);
            mapButton.run(638, 14, 13);
            mapButton.run(639, 12, 11);
            mapButton.run(640, 11, 10);
            mapButton.run(641, 13, 12);
            mapButton.run(642, 4, 4);
            mapButton.run(643, 5, 5);
            mapAnalog.run(644, 4, 4, -0.75F, 1.0F);
            mapAnalog.run(645, 5, 5, -0.75F, 1.0F);
            mapButton.run(646, 9, 8);
            mapButton.run(647, 10, 9);
            mapAnalog.run(648, 0, 0, -0.25F, -1.0F);
            mapAnalog.run(649, 0, 0, 0.25F, 1.0F);
            mapAnalog.run(650, 1, 1, -0.25F, -1.0F);
            mapAnalog.run(651, 1, 1, 0.25F, 1.0F);
            mapAnalog.run(652, 2, 2, -0.25F, -1.0F);
            mapAnalog.run(653, 2, 2, 0.25F, 1.0F);
            mapAnalog.run(654, 3, 3, -0.25F, -1.0F);
            mapAnalog.run(655, 3, 3, 0.25F, 1.0F);
            return;
         }

         if (gamepad != null) {
            gamepad.close();
         }
      }
   }

   protected void updateMonitors() {
      ImGuiPlatformIO platformIO = ImGui.getPlatformIO();
      PointerBuffer monitors = GLFW.glfwGetMonitors();
      if (monitors != null) {
         boolean updatedMonitors = false;

         for (int n = 0; n < monitors.limit(); n++) {
            long monitor = monitors.get(n);
            GLFWVidMode vidMode = GLFW.glfwGetVideoMode(monitor);
            if (vidMode != null && vidMode.width() > 0 && vidMode.height() > 0) {
               GLFW.glfwGetMonitorPos(monitor, this.props.monitorX, this.props.monitorY);
               float mainPosX = this.props.monitorX[0];
               float mainPosY = this.props.monitorY[0];
               float mainSizeX = vidMode.width();
               float mainSizeY = vidMode.height();
               float workPosX = mainPosX;
               float workPosY = mainPosY;
               float workSizeX = mainSizeX;
               float workSizeY = mainSizeY;
               GLFW.glfwGetMonitorWorkarea(
                  monitor, this.props.monitorWorkAreaX, this.props.monitorWorkAreaY, this.props.monitorWorkAreaWidth, this.props.monitorWorkAreaHeight
               );
               if (this.props.monitorWorkAreaWidth[0] > 0 && this.props.monitorWorkAreaHeight[0] > 0) {
                  workPosX = this.props.monitorWorkAreaX[0];
                  workPosY = this.props.monitorWorkAreaY[0];
                  workSizeX = this.props.monitorWorkAreaWidth[0];
                  workSizeY = this.props.monitorWorkAreaHeight[0];
               }

               float dpiScale = getContentScaleForMonitor(monitor);
               if (dpiScale != 0.0F) {
                  if (!updatedMonitors) {
                     platformIO.resizeMonitors(0);
                     updatedMonitors = true;
                  }

                  platformIO.pushMonitors(monitor, mainPosX, mainPosY, mainSizeX, mainSizeY, workPosX, workPosY, workSizeX, workSizeY, dpiScale);
               }
            }
         }
      }
   }

   public static float getContentScaleForWindow(long window) {
      if (IS_APPLE) {
         return 1.0F;
      } else if (GLFW.glfwGetPlatform() == 393219) {
         return 1.0F;
      } else {
         float[] xScale = new float[1];
         float[] yScale = new float[1];
         GLFW.glfwGetWindowContentScale(window, xScale, yScale);
         return xScale[0];
      }
   }

   public static float getContentScaleForMonitor(long monitor) {
      if (IS_APPLE) {
         return 1.0F;
      } else if (GLFW.glfwGetPlatform() == 393219) {
         return 1.0F;
      } else {
         float[] xScale = new float[1];
         float[] yScale = new float[1];
         GLFW.glfwGetMonitorContentScale(monitor, xScale, yScale);
         return xScale[0];
      }
   }

   private void getWindowSizeAndFramebufferScale(long window, ImVec2 outSize, ImVec2 outFbScale) {
      GLFW.glfwGetWindowSize(window, this.props.windowW, this.props.windowH);
      GLFW.glfwGetFramebufferSize(window, this.props.displayW, this.props.displayH);
      float fbScaleX = this.props.windowW[0] > 0 ? (float)this.props.displayW[0] / this.props.windowW[0] : 1.0F;
      float fbScaleY = this.props.windowH[0] > 0 ? (float)this.props.displayH[0] / this.props.windowH[0] : 1.0F;
      if (IS_LINUX && !this.data.isWayland) {
         fbScaleX = 1.0F;
         fbScaleY = 1.0F;
      }

      if (outSize != null) {
         outSize.set(this.props.windowW[0], this.props.windowH[0]);
      }

      if (outFbScale != null) {
         outFbScale.set(fbScaleX, fbScaleY);
      }
   }

   public void newFrame() {
      ImGuiIO io = ImGui.getIO();
      this.getWindowSizeAndFramebufferScale(this.data.window, this.props.tmpDisplaySize, this.props.tmpFbScale);
      io.setDisplaySize(this.props.tmpDisplaySize.x, this.props.tmpDisplaySize.y);
      io.setDisplayFramebufferScale(this.props.tmpFbScale.x, this.props.tmpFbScale.y);
      this.updateMonitors();
      double currentTime = GLFW.glfwGetTime();
      if (currentTime <= this.data.time) {
         currentTime = this.data.time + 1.0E-5F;
      }

      io.setDeltaTime(this.data.time > 0.0 ? (float)(currentTime - this.data.time) : 0.016666668F);
      this.data.time = currentTime;
      this.data.mouseIgnoreButtonUp = false;
      this.updateMouseData();
      this.updateMouseCursor();
      this.updateGamepads();
   }

   public static void sleep(long milliseconds) {
      try {
         Thread.sleep(milliseconds);
      } catch (InterruptedException var3) {
         Thread.currentThread().interrupt();
      }
   }

   private void windowCloseCallback(long windowId) {
      ImGuiViewport vp = ImGui.findViewportByPlatformHandle(windowId);
      if (vp.isValidPtr()) {
         vp.setPlatformRequestClose(true);
      }
   }

   private void windowPosCallback(long windowId, int xPos, int yPos) {
      ImGuiViewport vp = ImGui.findViewportByPlatformHandle(windowId);
      if (!vp.isNotValidPtr()) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            boolean ignoreEvent = ImGui.getFrameCount() <= vd.ignoreWindowPosEventFrame + 1;
            if (ignoreEvent) {
               return;
            }
         }

         vp.setPlatformRequestMove(true);
      }
   }

   private void windowSizeCallback(long windowId, int width, int height) {
      ImGuiViewport vp = ImGui.findViewportByPlatformHandle(windowId);
      if (!vp.isNotValidPtr()) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            boolean ignoreEvent = ImGui.getFrameCount() <= vd.ignoreWindowSizeEventFrame + 1;
            if (ignoreEvent) {
               return;
            }
         }

         vp.setPlatformRequestResize(true);
      }
   }

   protected void initPlatformInterface() {
      ImGuiPlatformIO platformIO = ImGui.getPlatformIO();
      platformIO.setPlatformCreateWindow(new ImGuiImplGlfw.CreateWindowFunction());
      platformIO.setPlatformDestroyWindow(new ImGuiImplGlfw.DestroyWindowFunction());
      platformIO.setPlatformShowWindow(new ImGuiImplGlfw.ShowWindowFunction());
      platformIO.setPlatformGetWindowPos(new ImGuiImplGlfw.GetWindowPosFunction());
      platformIO.setPlatformSetWindowPos(new ImGuiImplGlfw.SetWindowPosFunction());
      platformIO.setPlatformGetWindowSize(new ImGuiImplGlfw.GetWindowSizeFunction());
      platformIO.setPlatformSetWindowSize(new ImGuiImplGlfw.SetWindowSizeFunction());
      platformIO.setPlatformSetWindowTitle(new ImGuiImplGlfw.SetWindowTitleFunction());
      platformIO.setPlatformSetWindowFocus(new ImGuiImplGlfw.SetWindowFocusFunction());
      platformIO.setPlatformGetWindowFocus(new ImGuiImplGlfw.GetWindowFocusFunction());
      platformIO.setPlatformGetWindowMinimized(new ImGuiImplGlfw.GetWindowMinimizedFunction());
      platformIO.setPlatformSetWindowAlpha(new ImGuiImplGlfw.SetWindowAlphaFunction());
      platformIO.setPlatformRenderWindow(new ImGuiImplGlfw.RenderWindowFunction());
      platformIO.setPlatformSwapBuffers(new ImGuiImplGlfw.SwapBuffersFunction());
      ImGuiViewport mainViewport = ImGui.getMainViewport();
      ImGuiImplGlfw.ViewportData vd = new ImGuiImplGlfw.ViewportData();
      vd.window = this.data.window;
      vd.windowOwned = false;
      mainViewport.setPlatformUserData(vd);
      mainViewport.setPlatformHandle(this.data.window);
   }

   protected void shutdownPlatformInterface() {
      ImGui.destroyPlatformWindows();
   }

   private final class CreateWindowFunction extends ImPlatformFuncViewport {
      private CreateWindowFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = new ImGuiImplGlfw.ViewportData();
         vp.setPlatformUserData(vd);
         if (ImGuiImplGlfw.IS_LINUX) {
            ImGuiImplGlfw.this.data.mouseIgnoreButtonUpWaitForFocusLoss = true;
         }

         GLFW.glfwWindowHint(131076, 0);
         GLFW.glfwWindowHint(131073, 0);
         GLFW.glfwWindowHint(131084, 0);
         GLFW.glfwWindowHint(131077, vp.hasFlags(8) ? 0 : 1);
         GLFW.glfwWindowHint(131079, vp.hasFlags(1024) ? 1 : 0);
         long shareWindow = ImGuiImplGlfw.this.data.clientApi == ImGuiImplGlfw.GlfwClientApi.OPENGL ? ImGuiImplGlfw.this.data.window : 0L;
         vd.window = GLFW.glfwCreateWindow((int)vp.getSizeX(), (int)vp.getSizeY(), "No Title Yet", 0L, shareWindow);
         vd.windowOwned = true;
         vp.setPlatformHandle(vd.window);
         if (ImGuiImplGlfw.IS_WINDOWS) {
            vp.setPlatformHandleRaw(GLFWNativeWin32.glfwGetWin32Window(vd.window));
         } else if (ImGuiImplGlfw.IS_APPLE) {
            vp.setPlatformHandleRaw(GLFWNativeCocoa.glfwGetCocoaWindow(vd.window));
         }

         GLFW.glfwSetWindowPos(vd.window, (int)vp.getPosX(), (int)vp.getPosY());
         GLFW.glfwSetWindowFocusCallback(vd.window, ImGuiImplGlfw.this::windowFocusCallback);
         GLFW.glfwSetCursorEnterCallback(vd.window, ImGuiImplGlfw.this::cursorEnterCallback);
         GLFW.glfwSetCursorPosCallback(vd.window, ImGuiImplGlfw.this::cursorPosCallback);
         GLFW.glfwSetMouseButtonCallback(vd.window, ImGuiImplGlfw.this::mouseButtonCallback);
         GLFW.glfwSetScrollCallback(vd.window, ImGuiImplGlfw.this::scrollCallback);
         GLFW.glfwSetKeyCallback(vd.window, ImGuiImplGlfw.this::keyCallback);
         GLFW.glfwSetCharCallback(vd.window, ImGuiImplGlfw.this::charCallback);
         GLFW.glfwSetWindowCloseCallback(vd.window, x$0 -> ImGuiImplGlfw.this.windowCloseCallback(x$0));
         GLFW.glfwSetWindowPosCallback(vd.window, (x$0, x$1, x$2) -> ImGuiImplGlfw.this.windowPosCallback(x$0, x$1, x$2));
         GLFW.glfwSetWindowSizeCallback(vd.window, (x$0, x$1, x$2) -> ImGuiImplGlfw.this.windowSizeCallback(x$0, x$1, x$2));
         if (ImGuiImplGlfw.this.data.clientApi == ImGuiImplGlfw.GlfwClientApi.OPENGL) {
            GLFW.glfwMakeContextCurrent(vd.window);
            GLFW.glfwSwapInterval(0);
         }
      }
   }

   protected static class Data {
      protected long window = -1L;
      protected ImGuiImplGlfw.GlfwClientApi clientApi = ImGuiImplGlfw.GlfwClientApi.UNKNOWN;
      protected double time = 0.0;
      protected long mouseWindow = -1L;
      protected long[] mouseCursors = new long[11];
      protected long lastMouseCursor = -1L;
      protected boolean mouseIgnoreButtonUpWaitForFocusLoss = false;
      protected boolean mouseIgnoreButtonUp = false;
      protected ImVec2 lastValidMousePos = new ImVec2();
      protected long[] keyOwnerWindows = new long[348];
      protected boolean isWayland = false;
      protected boolean installedCallbacks = false;
      protected boolean callbacksChainForAllWindows = false;
      protected GLFWWindowFocusCallback prevUserCallbackWindowFocus = null;
      protected GLFWCursorPosCallback prevUserCallbackCursorPos = null;
      protected GLFWCursorEnterCallback prevUserCallbackCursorEnter = null;
      protected GLFWMouseButtonCallback prevUserCallbackMousebutton = null;
      protected GLFWScrollCallback prevUserCallbackScroll = null;
      protected GLFWKeyCallback prevUserCallbackKey = null;
      protected GLFWCharCallback prevUserCallbackChar = null;
      protected GLFWMonitorCallback prevUserCallbackMonitor = null;
   }

   private final class DestroyWindowFunction extends ImPlatformFuncViewport {
      private DestroyWindowFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null && vd.windowOwned) {
            for (int i = 0; i < ImGuiImplGlfw.this.data.keyOwnerWindows.length; i++) {
               if (ImGuiImplGlfw.this.data.keyOwnerWindows[i] == vd.window) {
                  ImGuiImplGlfw.this.keyCallback(vd.window, i, 0, 0, 0);
               }
            }

            Callbacks.glfwFreeCallbacks(vd.window);
            GLFW.glfwDestroyWindow(vd.window);
            vd.window = -1L;
         }

         vp.setPlatformHandle(-1L);
         vp.setPlatformUserData(null);
      }
   }

   private static final class GetWindowFocusFunction extends ImPlatformFuncViewportSuppBoolean {
      private GetWindowFocusFunction() {
      }

      @Override
      public boolean get(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData data = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         return GLFW.glfwGetWindowAttrib(data.window, 131073) != 0;
      }
   }

   private static final class GetWindowMinimizedFunction extends ImPlatformFuncViewportSuppBoolean {
      private GetWindowMinimizedFunction() {
      }

      @Override
      public boolean get(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         return vd != null ? GLFW.glfwGetWindowAttrib(vd.window, 131074) != 0 : false;
      }
   }

   private static final class GetWindowPosFunction extends ImPlatformFuncViewportSuppImVec2 {
      private final int[] posX = new int[1];
      private final int[] posY = new int[1];

      private GetWindowPosFunction() {
      }

      @Override
      public void get(ImGuiViewport vp, ImVec2 dst) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            this.posX[0] = 0;
            this.posY[0] = 0;
            GLFW.glfwGetWindowPos(vd.window, this.posX, this.posY);
            dst.set(this.posX[0], this.posY[0]);
         }
      }
   }

   private static final class GetWindowSizeFunction extends ImPlatformFuncViewportSuppImVec2 {
      private final int[] width = new int[1];
      private final int[] height = new int[1];

      private GetWindowSizeFunction() {
      }

      @Override
      public void get(ImGuiViewport vp, ImVec2 dst) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            this.width[0] = 0;
            this.height[0] = 0;
            GLFW.glfwGetWindowSize(vd.window, this.width, this.height);
            dst.x = this.width[0];
            dst.y = this.height[0];
         }
      }
   }

   static enum GlfwClientApi {
      UNKNOWN,
      OPENGL,
      VULKAN,
      OTHER;
   }

   @FunctionalInterface
   private interface MapAnalog {
      void run(int var1, int var2, int var3, float var4, float var5);
   }

   @FunctionalInterface
   private interface MapButton {
      void run(int var1, int var2, int var3);
   }

   private static final class Properties {
      private final int[] windowW = new int[1];
      private final int[] windowH = new int[1];
      private final int[] windowX = new int[1];
      private final int[] windowY = new int[1];
      private final int[] displayW = new int[1];
      private final int[] displayH = new int[1];
      private final ImVec2 mousePosPrev = new ImVec2();
      private final double[] mouseX = new double[1];
      private final double[] mouseY = new double[1];
      private final ImVec2 tmpDisplaySize = new ImVec2();
      private final ImVec2 tmpFbScale = new ImVec2();
      private final int[] monitorX = new int[1];
      private final int[] monitorY = new int[1];
      private final int[] monitorWorkAreaX = new int[1];
      private final int[] monitorWorkAreaY = new int[1];
      private final int[] monitorWorkAreaWidth = new int[1];
      private final int[] monitorWorkAreaHeight = new int[1];
      private final float[] monitorContentScaleX = new float[1];
      private final float[] monitorContentScaleY = new float[1];
      private final String charNames = "`-=[]\\,;'./";
      private final int[] charKeys = new int[]{96, 45, 61, 91, 93, 92, 44, 59, 39, 46, 47};

      private Properties() {
      }
   }

   private final class RenderWindowFunction extends ImPlatformFuncViewport {
      private RenderWindowFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null && ImGuiImplGlfw.this.data.clientApi == ImGuiImplGlfw.GlfwClientApi.OPENGL) {
            GLFW.glfwMakeContextCurrent(vd.window);
         }
      }
   }

   private final class SetWindowAlphaFunction extends ImPlatformFuncViewportFloat {
      private SetWindowAlphaFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp, float value) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            GLFW.glfwSetWindowOpacity(vd.window, value);
         }
      }
   }

   private final class SetWindowFocusFunction extends ImPlatformFuncViewport {
      private SetWindowFocusFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            GLFW.glfwFocusWindow(vd.window);
         }
      }
   }

   private static final class SetWindowPosFunction extends ImPlatformFuncViewportImVec2 {
      private SetWindowPosFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp, ImVec2 value) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            vd.ignoreWindowPosEventFrame = ImGui.getFrameCount();
            GLFW.glfwSetWindowPos(vd.window, (int)value.x, (int)value.y);
         }
      }
   }

   private final class SetWindowSizeFunction extends ImPlatformFuncViewportImVec2 {
      private final int[] x = new int[1];
      private final int[] y = new int[1];
      private final int[] width = new int[1];
      private final int[] height = new int[1];

      private SetWindowSizeFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp, ImVec2 value) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            if (ImGuiImplGlfw.IS_APPLE) {
            }

            vd.ignoreWindowSizeEventFrame = ImGui.getFrameCount();
            GLFW.glfwSetWindowSize(vd.window, (int)value.x, (int)value.y);
         }
      }
   }

   private static final class SetWindowTitleFunction extends ImPlatformFuncViewportString {
      private SetWindowTitleFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp, String value) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            GLFW.glfwSetWindowTitle(vd.window, value);
         }
      }
   }

   private static final class ShowWindowFunction extends ImPlatformFuncViewport {
      private ShowWindowFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null) {
            if (ImGuiImplGlfw.IS_WINDOWS && vp.hasFlags(16)) {
               ImGuiImplGlfwNative.win32hideFromTaskBar(vp.getPlatformHandleRaw());
            }

            GLFW.glfwShowWindow(vd.window);
         }
      }
   }

   private final class SwapBuffersFunction extends ImPlatformFuncViewport {
      private SwapBuffersFunction() {
      }

      @Override
      public void accept(ImGuiViewport vp) {
         ImGuiImplGlfw.ViewportData vd = (ImGuiImplGlfw.ViewportData)vp.getPlatformUserData();
         if (vd != null && ImGuiImplGlfw.this.data.clientApi == ImGuiImplGlfw.GlfwClientApi.OPENGL) {
            GLFW.glfwMakeContextCurrent(vd.window);
            GLFW.glfwSwapBuffers(vd.window);
         }
      }
   }

   private static final class ViewportData {
      long window = -1L;
      boolean windowOwned = false;
      int ignoreWindowPosEventFrame = -1;
      int ignoreWindowSizeEventFrame = -1;

      private ViewportData() {
      }
   }
}
