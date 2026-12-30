package imgui.sdl3;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.callback.ImStrConsumer;
import imgui.callback.ImStrSupplier;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.sdl.SDLClipboard;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLHints;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLTimer;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_KeyboardEvent;
import org.lwjgl.sdl.SDL_MouseButtonEvent;
import org.lwjgl.sdl.SDL_MouseMotionEvent;
import org.lwjgl.sdl.SDL_MouseWheelEvent;
import org.lwjgl.sdl.SDL_TextInputEvent;
import org.lwjgl.sdl.SDL_WindowEvent;
import org.lwjgl.system.MemoryStack;

public class ImGuiImplSdl3 {
   public static final int GAMEPAD_MODE_AUTO_FIRST = 0;
   public static final int GAMEPAD_MODE_AUTO_ALL = 1;
   public static final int GAMEPAD_MODE_MANUAL = 2;
   public static final int MOUSE_CAPTURE_MODE_DISABLED = 0;
   public static final int MOUSE_CAPTURE_MODE_ENABLED = 1;
   public static final int MOUSE_CAPTURE_MODE_ENABLED_AFTER_DRAG = 2;
   protected ImGuiImplSdl3.Data data = null;
   private long frequency;

   protected ImStrSupplier getClipboardTextFn() {
      return new ImStrSupplier() {
         @Override
         public String get() {
            if (SDLClipboard.SDL_HasClipboardText()) {
               String clipboardString = SDLClipboard.SDL_GetClipboardText();
               return clipboardString != null ? clipboardString : "";
            } else {
               return null;
            }
         }
      };
   }

   protected ImStrConsumer setClipboardTextFn() {
      return new ImStrConsumer() {
         @Override
         public void accept(String text) {
            if (text != null) {
               SDLClipboard.SDL_SetClipboardText(text);
            }
         }
      };
   }

   public boolean init(long sdlWindow) {
      ImGuiIO io = ImGui.getIO();
      io.setBackendPlatformName("imgui_impl_sdl3 (lwjgl)");
      io.addBackendFlags(2);
      io.addBackendFlags(4);
      this.data = new ImGuiImplSdl3.Data();
      this.data.window = sdlWindow;
      this.data.windowID = SDLVideo.SDL_GetWindowID(sdlWindow);
      this.data.mouseCanUseGlobalState = false;
      this.data.mouseCaptureMode = 0;
      this.data.gamepadMode = 0;
      this.data.wantUpdateGamepadsList = true;
      this.data.mouseCursors[0] = SDLMouse.SDL_CreateSystemCursor(0);
      this.data.mouseCursors[1] = SDLMouse.SDL_CreateSystemCursor(1);
      this.data.mouseCursors[2] = SDLMouse.SDL_CreateSystemCursor(9);
      this.data.mouseCursors[3] = SDLMouse.SDL_CreateSystemCursor(8);
      this.data.mouseCursors[4] = SDLMouse.SDL_CreateSystemCursor(7);
      this.data.mouseCursors[5] = SDLMouse.SDL_CreateSystemCursor(6);
      this.data.mouseCursors[6] = SDLMouse.SDL_CreateSystemCursor(5);
      this.data.mouseCursors[7] = SDLMouse.SDL_CreateSystemCursor(11);
      this.data.mouseCursors[8] = SDLMouse.SDL_CreateSystemCursor(2);
      this.data.mouseCursors[9] = SDLMouse.SDL_CreateSystemCursor(4);
      this.data.mouseCursors[10] = SDLMouse.SDL_CreateSystemCursor(10);
      io.setGetClipboardTextFn(this.getClipboardTextFn());
      io.setSetClipboardTextFn(this.setClipboardTextFn());
      SDLHints.SDL_SetHint("SDL_MOUSE_FOCUS_CLICKTHROUGH", "1");
      SDLHints.SDL_SetHint("SDL_MOUSE_AUTO_CAPTURE", "0");
      SDLHints.SDL_SetHint("SDL_BORDERLESS_WINDOWED_STYLE", "0");
      return true;
   }

   public final boolean initForOpenGL(long sdlWindow, long sdlGlContext) {
      return this.init(sdlWindow);
   }

   public final boolean initForVulkan(long sdlWindow) {
      return this.init(sdlWindow);
   }

   public final boolean initForD3D(long sdlWindow) {
      return this.init(sdlWindow);
   }

   public final boolean initForMetal(long sdlWindow) {
      return this.init(sdlWindow);
   }

   public final boolean initForSDLRenderer(long sdlWindow, long sdlRenderer) {
      return this.init(sdlWindow);
   }

   public final boolean initForSDLGPU(long sdlWindow) {
      return this.init(sdlWindow);
   }

   public final boolean initForOther(long sdlWindow) {
      return this.init(sdlWindow);
   }

   public void shutdown() {
      ImGuiIO io = ImGui.getIO();

      for (int i = 0; i < 11; i++) {
         if (this.data.mouseCursors[i] != 0L) {
            SDLMouse.SDL_DestroyCursor(this.data.mouseCursors[i]);
            this.data.mouseCursors[i] = 0L;
         }
      }

      this.closeGamepads();
      io.setBackendPlatformName(null);
      io.removeBackendFlags(14343);
      this.data = null;
   }

   public void setMouseCaptureMode(int mode) {
      if (mode == 0 && this.data.mouseCaptureMode != 0) {
         SDLMouse.SDL_CaptureMouse(false);
      }

      this.data.mouseCaptureMode = mode;
   }

   public void setGamepadMode(int mode, long[] manualGamepads) {
      this.closeGamepads();
      if (mode == 2) {
         if (manualGamepads != null) {
            for (long g : manualGamepads) {
               this.data.gamepads.add(g);
            }
         }
      } else {
         this.data.wantUpdateGamepadsList = true;
      }

      this.data.gamepadMode = mode;
   }

   public boolean processEvent(long sdlEventPtr) {
      SDL_Event event = SDL_Event.create(sdlEventPtr);
      ImGuiIO io = ImGui.getIO();
      int type = event.type();
      switch (type) {
         case 337:
         case 338:
         case 339:
         case 340:
         case 343:
         case 344:
            this.data.wantUpdateMonitors = true;
            return true;
         case 517:
         case 518:
         case 528:
            return true;
         case 524:
            return this.processWindowMouseEnter(event);
         case 525:
            return this.processWindowMouseLeave(event);
         case 526:
         case 527:
            return this.processWindowFocus(event, io, type);
         case 768:
         case 769:
            return this.processKey(event, io, type);
         case 771:
            return this.processTextInput(event, io);
         case 1024:
            return this.processMouseMotion(event, io);
         case 1025:
         case 1026:
            return this.processMouseButton(event, io, type);
         case 1027:
            return this.processMouseWheel(event, io);
         case 1619:
         case 1620:
            this.data.wantUpdateGamepadsList = true;
            return true;
         default:
            return false;
      }
   }

   private boolean processMouseMotion(SDL_Event event, ImGuiIO io) {
      SDL_MouseMotionEvent motion = event.motion();
      if (motion.windowID() != this.data.windowID) {
         return false;
      } else {
         float mx = motion.x();
         float my = motion.y();
         if ((io.getConfigFlags() & 1024) != 0) {
            MemoryStack stack = MemoryStack.stackPush();

            try {
               IntBuffer pwx = stack.mallocInt(1);
               IntBuffer pwy = stack.mallocInt(1);
               SDLVideo.SDL_GetWindowPosition(this.data.window, pwx, pwy);
               mx += pwx.get(0);
               my += pwy.get(0);
            } catch (Throwable var10) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (stack != null) {
               stack.close();
            }
         }

         io.addMouseSourceEvent(motion.which() == -1 ? 1 : 0);
         io.addMousePosEvent(mx, my);
         return true;
      }
   }

   private boolean processMouseWheel(SDL_Event event, ImGuiIO io) {
      SDL_MouseWheelEvent wheel = event.wheel();
      if (wheel.windowID() != this.data.windowID) {
         return false;
      } else {
         float wheelX = -wheel.x();
         float wheelY = wheel.y();
         io.addMouseSourceEvent(wheel.which() == -1 ? 1 : 0);
         io.addMouseWheelEvent(wheelX, wheelY);
         return true;
      }
   }

   private boolean processMouseButton(SDL_Event event, ImGuiIO io, int type) {
      SDL_MouseButtonEvent button = event.button();
      if (button.windowID() != this.data.windowID) {
         return false;
      } else {
         int mouseButton = -1;
         int btn = button.button() & 255;
         if (btn == 1) {
            mouseButton = 0;
         } else if (btn == 3) {
            mouseButton = 1;
         } else if (btn == 2) {
            mouseButton = 2;
         } else if (btn == 4) {
            mouseButton = 3;
         } else if (btn == 5) {
            mouseButton = 4;
         }

         if (mouseButton == -1) {
            return false;
         } else {
            boolean down = type == 1025;
            io.addMouseSourceEvent(button.which() == -1 ? 1 : 0);
            io.addMouseButtonEvent(mouseButton, down);
            if (down) {
               this.data.mouseButtonsDown |= 1 << mouseButton;
            } else {
               this.data.mouseButtonsDown &= ~(1 << mouseButton);
            }

            return true;
         }
      }
   }

   private boolean processTextInput(SDL_Event event, ImGuiIO io) {
      SDL_TextInputEvent text = event.text();
      if (text.windowID() != this.data.windowID) {
         return false;
      } else {
         io.addInputCharactersUTF8(text.textString());
         return true;
      }
   }

   private boolean processKey(SDL_Event event, ImGuiIO io, int type) {
      SDL_KeyboardEvent key = event.key();
      if (key.windowID() != this.data.windowID) {
         return false;
      } else {
         updateKeyModifiers(key.mod());
         int imguiKey = keyEventToImGuiKey(key.key(), key.scancode());
         io.addKeyEvent(imguiKey, type == 768);
         io.setKeyEventNativeData(imguiKey, key.key(), key.scancode(), key.scancode());
         return true;
      }
   }

   private boolean processWindowMouseEnter(SDL_Event event) {
      SDL_WindowEvent win = event.window();
      if (win.windowID() != this.data.windowID) {
         return false;
      } else {
         this.data.mouseWindowID = win.windowID();
         this.data.mousePendingLeaveFrame = 0;
         return true;
      }
   }

   private boolean processWindowMouseLeave(SDL_Event event) {
      SDL_WindowEvent win = event.window();
      if (win.windowID() != this.data.windowID) {
         return false;
      } else {
         this.data.mousePendingLeaveFrame = ImGui.getFrameCount() + 1;
         return true;
      }
   }

   private boolean processWindowFocus(SDL_Event event, ImGuiIO io, int type) {
      SDL_WindowEvent win = event.window();
      if (win.windowID() != this.data.windowID) {
         return false;
      } else {
         io.addFocusEvent(type == 526);
         return true;
      }
   }

   public void newFrame() {
      ImGuiIO io = ImGui.getIO();
      int[] wh = this.getWindowSize();
      float[] fbScale = this.getFramebufferScale(wh[0], wh[1]);
      io.setDisplaySize(wh[0], wh[1]);
      io.setDisplayFramebufferScale(fbScale[0], fbScale[1]);
      if (this.frequency == 0L) {
         this.frequency = SDLTimer.SDL_GetPerformanceFrequency();
      }

      long currentTime = SDLTimer.SDL_GetPerformanceCounter();
      if (currentTime <= this.data.time) {
         currentTime = this.data.time + 1L;
      }

      io.setDeltaTime(this.data.time > 0L ? (float)((double)(currentTime - this.data.time) / this.frequency) : 0.016666668F);
      this.data.time = currentTime;
      if (this.data.mousePendingLeaveFrame != 0 && this.data.mousePendingLeaveFrame >= ImGui.getFrameCount() && this.data.mouseButtonsDown == 0) {
         this.data.mouseWindowID = 0;
         this.data.mousePendingLeaveFrame = 0;
         io.addMousePosEvent(-Float.MAX_VALUE, -Float.MAX_VALUE);
      }

      this.updateMouseData(io);
      this.updateMouseCursor(io);
      this.updateGamepads(io);
   }

   private int[] getWindowSize() {
      int[] wh = new int[2];
      MemoryStack stack = MemoryStack.stackPush();

      try {
         IntBuffer pw = stack.mallocInt(1);
         IntBuffer ph = stack.mallocInt(1);
         SDLVideo.SDL_GetWindowSize(this.data.window, pw, ph);
         wh[0] = pw.get(0);
         wh[1] = ph.get(0);
      } catch (Throwable var6) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (stack != null) {
         stack.close();
      }

      if ((SDLVideo.SDL_GetWindowFlags(this.data.window) & 64L) != 0L) {
         wh[0] = 0;
         wh[1] = 0;
      }

      return wh;
   }

   private float[] getFramebufferScale(int w, int h) {
      MemoryStack stack = MemoryStack.stackPush();

      int dw;
      int dh;
      try {
         IntBuffer pdw = stack.mallocInt(1);
         IntBuffer pdh = stack.mallocInt(1);
         SDLVideo.SDL_GetWindowSizeInPixels(this.data.window, pdw, pdh);
         dw = pdw.get(0);
         dh = pdh.get(0);
      } catch (Throwable var9) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (stack != null) {
         stack.close();
      }

      float fx = w > 0 ? (float)dw / w : 1.0F;
      float fy = h > 0 ? (float)dh / h : 1.0F;
      return new float[]{fx, fy};
   }

   private void updateMouseData(ImGuiIO io) {
      boolean isAppFocused = (SDLVideo.SDL_GetWindowFlags(this.data.window) & 512L) != 0L;
      if (isAppFocused && io.getWantSetMousePos()) {
         SDLMouse.SDL_WarpMouseInWindow(this.data.window, io.getMousePosX(), io.getMousePosY());
      }
   }

   private void updateMouseCursor(ImGuiIO io) {
      if ((io.getConfigFlags() & 32) == 0) {
         int imguiCursor = ImGui.getMouseCursor();
         if (!io.getMouseDrawCursor() && imguiCursor != -1) {
            long expected = this.data.mouseCursors[imguiCursor] != 0L ? this.data.mouseCursors[imguiCursor] : this.data.mouseCursors[0];
            if (this.data.mouseLastCursor != expected) {
               SDLMouse.SDL_SetCursor(expected);
               this.data.mouseLastCursor = expected;
            }

            SDLMouse.SDL_ShowCursor();
         } else {
            SDLMouse.SDL_HideCursor();
         }
      }
   }

   private void closeGamepads() {
      if (this.data.gamepadMode != 2) {
         for (Long g : this.data.gamepads) {
            SDLGamepad.SDL_CloseGamepad(g);
         }
      }

      this.data.gamepads.clear();
   }

   private void updateGamepads(ImGuiIO io) {
      if (this.data.wantUpdateGamepadsList && this.data.gamepadMode != 2) {
         this.closeGamepads();
         IntBuffer ids = SDLGamepad.SDL_GetGamepads();
         if (ids != null) {
            while (ids.hasRemaining()) {
               int id = ids.get();
               long gp = SDLGamepad.SDL_OpenGamepad(id);
               if (gp != 0L) {
                  this.data.gamepads.add(gp);
                  if (this.data.gamepadMode == 0) {
                     break;
                  }
               }
            }
         }

         this.data.wantUpdateGamepadsList = false;
      }

      io.removeBackendFlags(1);
      if (!this.data.gamepads.isEmpty()) {
         io.addBackendFlags(1);
         int thumbDeadZone = 8000;
         this.updateGamepadButton(io, 632, 6);
         this.updateGamepadButton(io, 633, 4);
         this.updateGamepadButton(io, 634, 2);
         this.updateGamepadButton(io, 635, 1);
         this.updateGamepadButton(io, 636, 3);
         this.updateGamepadButton(io, 637, 0);
         this.updateGamepadButton(io, 638, 13);
         this.updateGamepadButton(io, 639, 14);
         this.updateGamepadButton(io, 640, 11);
         this.updateGamepadButton(io, 641, 12);
         this.updateGamepadButton(io, 642, 9);
         this.updateGamepadButton(io, 643, 10);
         this.updateGamepadAnalog(io, 644, 4, 0.0F, 32767.0F);
         this.updateGamepadAnalog(io, 645, 5, 0.0F, 32767.0F);
         this.updateGamepadButton(io, 646, 7);
         this.updateGamepadButton(io, 647, 8);
         this.updateGamepadAnalog(io, 648, 0, -8000.0F, -32768.0F);
         this.updateGamepadAnalog(io, 649, 0, 8000.0F, 32767.0F);
         this.updateGamepadAnalog(io, 650, 1, -8000.0F, -32768.0F);
         this.updateGamepadAnalog(io, 651, 1, 8000.0F, 32767.0F);
         this.updateGamepadAnalog(io, 652, 2, -8000.0F, -32768.0F);
         this.updateGamepadAnalog(io, 653, 2, 8000.0F, 32767.0F);
         this.updateGamepadAnalog(io, 654, 3, -8000.0F, -32768.0F);
         this.updateGamepadAnalog(io, 655, 3, 8000.0F, 32767.0F);
      }
   }

   private void updateGamepadButton(ImGuiIO io, int key, int sdlButton) {
      boolean merged = false;

      for (Long g : this.data.gamepads) {
         merged |= SDLGamepad.SDL_GetGamepadButton(g, sdlButton);
      }

      io.addKeyEvent(key, merged);
   }

   private void updateGamepadAnalog(ImGuiIO io, int key, int sdlAxis, float v0, float v1) {
      float merged = 0.0F;

      for (Long g : this.data.gamepads) {
         float vn = saturate((SDLGamepad.SDL_GetGamepadAxis(g, sdlAxis) - v0) / (v1 - v0));
         if (merged < vn) {
            merged = vn;
         }
      }

      io.addKeyAnalogEvent(key, merged > 0.1F, merged);
   }

   private static float saturate(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   private static void updateKeyModifiers(int sdlKeyMods) {
      ImGuiIO io = ImGui.getIO();
      io.addKeyEvent(4096, (sdlKeyMods & 192) != 0);
      io.addKeyEvent(8192, (sdlKeyMods & 3) != 0);
      io.addKeyEvent(16384, (sdlKeyMods & 768) != 0);
      io.addKeyEvent(32768, (sdlKeyMods & 3072) != 0);
   }

   public static int keyEventToImGuiKey(int keycode, int scancode) {
      switch (scancode) {
         case 84:
            return 623;
         case 85:
            return 624;
         case 86:
            return 625;
         case 87:
            return 626;
         case 88:
            return 627;
         case 89:
            return 613;
         case 90:
            return 614;
         case 91:
            return 615;
         case 92:
            return 616;
         case 93:
            return 617;
         case 94:
            return 618;
         case 95:
            return 619;
         case 96:
            return 620;
         case 97:
            return 621;
         case 98:
            return 612;
         case 99:
            return 622;
         case 100:
         case 101:
         case 102:
         default:
            switch (keycode) {
               case 8:
                  return 523;
               case 9:
                  return 512;
               case 13:
                  return 525;
               case 27:
                  return 526;
               case 32:
                  return 524;
               case 44:
                  return 597;
               case 46:
                  return 599;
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
               case 97:
                  return 546;
               case 98:
                  return 547;
               case 99:
                  return 548;
               case 100:
                  return 549;
               case 101:
                  return 550;
               case 102:
                  return 551;
               case 103:
                  return 552;
               case 104:
                  return 553;
               case 105:
                  return 554;
               case 106:
                  return 555;
               case 107:
                  return 556;
               case 108:
                  return 557;
               case 109:
                  return 558;
               case 110:
                  return 559;
               case 111:
                  return 560;
               case 112:
                  return 561;
               case 113:
                  return 562;
               case 114:
                  return 563;
               case 115:
                  return 564;
               case 116:
                  return 565;
               case 117:
                  return 566;
               case 118:
                  return 567;
               case 119:
                  return 568;
               case 120:
                  return 569;
               case 121:
                  return 570;
               case 122:
                  return 571;
               case 127:
                  return 522;
               case 1073741881:
                  return 607;
               case 1073741882:
                  return 572;
               case 1073741883:
                  return 573;
               case 1073741884:
                  return 574;
               case 1073741885:
                  return 575;
               case 1073741886:
                  return 576;
               case 1073741887:
                  return 577;
               case 1073741888:
                  return 578;
               case 1073741889:
                  return 579;
               case 1073741890:
                  return 580;
               case 1073741891:
                  return 581;
               case 1073741892:
                  return 582;
               case 1073741893:
                  return 583;
               case 1073741894:
                  return 610;
               case 1073741895:
                  return 608;
               case 1073741896:
                  return 611;
               case 1073741897:
                  return 521;
               case 1073741898:
                  return 519;
               case 1073741899:
                  return 517;
               case 1073741901:
                  return 520;
               case 1073741902:
                  return 518;
               case 1073741903:
                  return 514;
               case 1073741904:
                  return 513;
               case 1073741905:
                  return 516;
               case 1073741906:
                  return 515;
               case 1073741907:
                  return 609;
               case 1073741925:
                  return 535;
               case 1073741928:
                  return 584;
               case 1073741929:
                  return 585;
               case 1073741930:
                  return 586;
               case 1073741931:
                  return 587;
               case 1073741932:
                  return 588;
               case 1073741933:
                  return 589;
               case 1073741934:
                  return 590;
               case 1073741935:
                  return 591;
               case 1073741936:
                  return 592;
               case 1073741937:
                  return 593;
               case 1073741938:
                  return 594;
               case 1073741939:
                  return 595;
               case 1073742048:
                  return 527;
               case 1073742049:
                  return 528;
               case 1073742050:
                  return 529;
               case 1073742051:
                  return 530;
               case 1073742052:
                  return 531;
               case 1073742053:
                  return 532;
               case 1073742054:
                  return 533;
               case 1073742055:
                  return 534;
               case 1073742106:
                  return 629;
               case 1073742107:
                  return 630;
               default:
                  switch (scancode) {
                     case 45:
                        return 598;
                     case 46:
                        return 602;
                     case 47:
                        return 603;
                     case 48:
                        return 605;
                     case 49:
                        return 604;
                     case 51:
                        return 601;
                     case 52:
                        return 596;
                     case 53:
                        return 606;
                     case 54:
                        return 597;
                     case 55:
                        return 599;
                     case 56:
                        return 600;
                     case 100:
                        return 631;
                     default:
                        return 0;
                  }
            }
         case 103:
            return 628;
      }
   }

   public final long getWindow() {
      return this.data.window;
   }

   protected static class Data {
      protected long window;
      protected int windowID;
      protected long time;
      protected boolean wantUpdateMonitors;
      protected int mouseWindowID;
      protected int mouseButtonsDown;
      protected final long[] mouseCursors = new long[11];
      protected long mouseLastCursor;
      protected int mousePendingLeaveFrame;
      protected boolean mouseCanUseGlobalState;
      protected int mouseCaptureMode;
      protected final List<Long> gamepads = new ArrayList<>();
      protected int gamepadMode = 0;
      protected boolean wantUpdateGamepadsList;
   }

   private static final class SDLWindowFlags {
      static final long SDL_WINDOW_MINIMIZED = 64L;
   }
}
