package dev.zprestige.prestige.client;

import dev.zprestige.prestige.EventBus;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.ModuleManager;
import dev.zprestige.prestige.combat.BotFilter;
import dev.zprestige.prestige.combat.ClickScheduler;
import dev.zprestige.prestige.combat.ExplosionDamageCalculator;
import dev.zprestige.prestige.combat.TargetTracker;
import dev.zprestige.prestige.combat.VisualRotationManager;
import dev.zprestige.prestige.config.ConfigManager;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.event.ModuleStateSync;
import dev.zprestige.prestige.event.Render2DEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.gui.ClickGuiScreen;
import dev.zprestige.prestige.gui.HudEditorScreen;
import dev.zprestige.prestige.input.KeybindManager;
import dev.zprestige.prestige.network.InventorySwapQueue;
import dev.zprestige.prestige.network.SilentSlotManager;
import dev.zprestige.prestige.network.TotemPopManager;
import dev.zprestige.prestige.render.EspShaderManager;
import dev.zprestige.prestige.render.FontManager;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.RenderCore;
import dev.zprestige.prestige.render.SilentRotationManager;
import dev.zprestige.prestige.social.FriendManager;
import dev.zprestige.prestige.util.FrameDeltaTimer;
import dev.zprestige.prestige.util.NotificationManager;
import dev.zprestige.prestige.util.SimulatedClickManager;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Prestige {
   private static final AtomicBoolean initialized = new AtomicBoolean(false);
   private static final AtomicInteger renderErrorCount = new AtomicInteger();
   public static EventBus eventBus;
   public static FontManager fontManager;
   public static ModuleManager moduleManager;
   public static ConfigManager configManager;
   public static ExplosionDamageCalculator damageCalculator;
   public static FriendManager friendManager;
   public static FrameDeltaTimer frameDeltaTimer;
   public static BotFilter botFilter;
   public static ClickScheduler clickScheduler;
   public static ClickGuiScreen clickGuiScreen;
   public static HudEditorScreen hudEditorScreen;
   public static ModuleStateSync moduleStateSync;
   public static TargetTracker targetTracker;
   public static SilentRotationManager silentRotationManager;
   public static VisualRotationManager visualRotationManager;
   public static SimulatedClickManager simulatedClickManager;
   public static TotemPopManager totemPopManager;
   public static KeybindManager keybindManager;
   public static SilentSlotManager silentSlotManager;
   public static InventorySwapQueue inventorySwapQueue;
   public static NotificationManager notificationManager;
   public static boolean selfDestructed = false;

   public void init() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 1
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:365)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:428)
      //   at org.jetbrains.java.decompiler.modules.decompiler.TryWithResourcesProcessor.makeTryWithResourceJ11(TryWithResourcesProcessor.java:168)
      //   at org.jetbrains.java.decompiler.modules.decompiler.TryHelper.makeTryWithResourceRec(TryHelper.java:39)
      //   at org.jetbrains.java.decompiler.modules.decompiler.TryHelper.makeTryWithResourceRec(TryHelper.java:45)
      //   at org.jetbrains.java.decompiler.modules.decompiler.TryHelper.makeTryWithResourceRec(TryHelper.java:45)
      //   at org.jetbrains.java.decompiler.modules.decompiler.TryHelper.enhanceTryStats(TryHelper.java:12)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:345)
      //
      // Bytecode:
      // 000: bipush 0
      // 001: istore 1
      // 002: getstatic dev/zprestige/prestige/client/Prestige.initialized Ljava/util/concurrent/atomic/AtomicBoolean;
      // 005: bipush 0
      // 006: bipush 1
      // 007: invokevirtual java/util/concurrent/atomic/AtomicBoolean.compareAndSet (ZZ)Z
      // 00a: ifeq 106
      // 00d: new dev/zprestige/prestige/EventBus
      // 010: dup
      // 011: invokespecial dev/zprestige/prestige/EventBus.<init> ()V
      // 014: putstatic dev/zprestige/prestige/client/Prestige.eventBus Ldev/zprestige/prestige/EventBus;
      // 017: new dev/zprestige/prestige/ModuleManager
      // 01a: dup
      // 01b: invokespecial dev/zprestige/prestige/ModuleManager.<init> ()V
      // 01e: putstatic dev/zprestige/prestige/client/Prestige.moduleManager Ldev/zprestige/prestige/ModuleManager;
      // 021: getstatic dev/zprestige/prestige/client/Prestige.moduleManager Ldev/zprestige/prestige/ModuleManager;
      // 024: invokevirtual dev/zprestige/prestige/ModuleManager.getModules ()Ljava/util/List;
      // 027: invokestatic dev/zprestige/prestige/Native.registerModules (Ljava/util/List;)V
      // 02a: new dev/zprestige/prestige/render/FontManager
      // 02d: dup
      // 02e: invokespecial dev/zprestige/prestige/render/FontManager.<init> ()V
      // 031: putstatic dev/zprestige/prestige/client/Prestige.fontManager Ldev/zprestige/prestige/render/FontManager;
      // 034: new dev/zprestige/prestige/config/ConfigManager
      // 037: dup
      // 038: invokespecial dev/zprestige/prestige/config/ConfigManager.<init> ()V
      // 03b: putstatic dev/zprestige/prestige/client/Prestige.configManager Ldev/zprestige/prestige/config/ConfigManager;
      // 03e: new dev/zprestige/prestige/combat/ExplosionDamageCalculator
      // 041: dup
      // 042: invokespecial dev/zprestige/prestige/combat/ExplosionDamageCalculator.<init> ()V
      // 045: putstatic dev/zprestige/prestige/client/Prestige.damageCalculator Ldev/zprestige/prestige/combat/ExplosionDamageCalculator;
      // 048: new dev/zprestige/prestige/social/FriendManager
      // 04b: dup
      // 04c: invokespecial dev/zprestige/prestige/social/FriendManager.<init> ()V
      // 04f: putstatic dev/zprestige/prestige/client/Prestige.friendManager Ldev/zprestige/prestige/social/FriendManager;
      // 052: new dev/zprestige/prestige/util/FrameDeltaTimer
      // 055: dup
      // 056: invokespecial dev/zprestige/prestige/util/FrameDeltaTimer.<init> ()V
      // 059: putstatic dev/zprestige/prestige/client/Prestige.frameDeltaTimer Ldev/zprestige/prestige/util/FrameDeltaTimer;
      // 05c: new dev/zprestige/prestige/combat/BotFilter
      // 05f: dup
      // 060: invokespecial dev/zprestige/prestige/combat/BotFilter.<init> ()V
      // 063: putstatic dev/zprestige/prestige/client/Prestige.botFilter Ldev/zprestige/prestige/combat/BotFilter;
      // 066: new dev/zprestige/prestige/combat/ClickScheduler
      // 069: dup
      // 06a: invokespecial dev/zprestige/prestige/combat/ClickScheduler.<init> ()V
      // 06d: putstatic dev/zprestige/prestige/client/Prestige.clickScheduler Ldev/zprestige/prestige/combat/ClickScheduler;
      // 070: new dev/zprestige/prestige/gui/ClickGuiScreen
      // 073: dup
      // 074: invokespecial dev/zprestige/prestige/gui/ClickGuiScreen.<init> ()V
      // 077: putstatic dev/zprestige/prestige/client/Prestige.clickGuiScreen Ldev/zprestige/prestige/gui/ClickGuiScreen;
      // 07a: bipush 1
      // 07b: istore 1
      // 07c: new dev/zprestige/prestige/gui/HudEditorScreen
      // 07f: dup
      // 080: invokespecial dev/zprestige/prestige/gui/HudEditorScreen.<init> ()V
      // 083: putstatic dev/zprestige/prestige/client/Prestige.hudEditorScreen Ldev/zprestige/prestige/gui/HudEditorScreen;
      // 086: new dev/zprestige/prestige/event/ModuleStateSync
      // 089: dup
      // 08a: invokespecial dev/zprestige/prestige/event/ModuleStateSync.<init> ()V
      // 08d: putstatic dev/zprestige/prestige/client/Prestige.moduleStateSync Ldev/zprestige/prestige/event/ModuleStateSync;
      // 090: new dev/zprestige/prestige/combat/TargetTracker
      // 093: dup
      // 094: invokespecial dev/zprestige/prestige/combat/TargetTracker.<init> ()V
      // 097: putstatic dev/zprestige/prestige/client/Prestige.targetTracker Ldev/zprestige/prestige/combat/TargetTracker;
      // 09a: new dev/zprestige/prestige/render/SilentRotationManager
      // 09d: dup
      // 09e: invokespecial dev/zprestige/prestige/render/SilentRotationManager.<init> ()V
      // 0a1: putstatic dev/zprestige/prestige/client/Prestige.silentRotationManager Ldev/zprestige/prestige/render/SilentRotationManager;
      // 0a4: new dev/zprestige/prestige/combat/VisualRotationManager
      // 0a7: dup
      // 0a8: invokespecial dev/zprestige/prestige/combat/VisualRotationManager.<init> ()V
      // 0ab: putstatic dev/zprestige/prestige/client/Prestige.visualRotationManager Ldev/zprestige/prestige/combat/VisualRotationManager;
      // 0ae: new dev/zprestige/prestige/util/SimulatedClickManager
      // 0b1: dup
      // 0b2: invokespecial dev/zprestige/prestige/util/SimulatedClickManager.<init> ()V
      // 0b5: putstatic dev/zprestige/prestige/client/Prestige.simulatedClickManager Ldev/zprestige/prestige/util/SimulatedClickManager;
      // 0b8: new dev/zprestige/prestige/network/TotemPopManager
      // 0bb: dup
      // 0bc: invokespecial dev/zprestige/prestige/network/TotemPopManager.<init> ()V
      // 0bf: putstatic dev/zprestige/prestige/client/Prestige.totemPopManager Ldev/zprestige/prestige/network/TotemPopManager;
      // 0c2: new dev/zprestige/prestige/network/SilentSlotManager
      // 0c5: dup
      // 0c6: invokespecial dev/zprestige/prestige/network/SilentSlotManager.<init> ()V
      // 0c9: putstatic dev/zprestige/prestige/client/Prestige.silentSlotManager Ldev/zprestige/prestige/network/SilentSlotManager;
      // 0cc: new dev/zprestige/prestige/network/InventorySwapQueue
      // 0cf: dup
      // 0d0: invokespecial dev/zprestige/prestige/network/InventorySwapQueue.<init> ()V
      // 0d3: putstatic dev/zprestige/prestige/client/Prestige.inventorySwapQueue Ldev/zprestige/prestige/network/InventorySwapQueue;
      // 0d6: new dev/zprestige/prestige/input/KeybindManager
      // 0d9: dup
      // 0da: invokespecial dev/zprestige/prestige/input/KeybindManager.<init> ()V
      // 0dd: putstatic dev/zprestige/prestige/client/Prestige.keybindManager Ldev/zprestige/prestige/input/KeybindManager;
      // 0e0: new dev/zprestige/prestige/util/NotificationManager
      // 0e3: dup
      // 0e4: invokespecial dev/zprestige/prestige/util/NotificationManager.<init> ()V
      // 0e7: putstatic dev/zprestige/prestige/client/Prestige.notificationManager Ldev/zprestige/prestige/util/NotificationManager;
      // 0ea: invokestatic java/lang/Thread.currentThread ()Ljava/lang/Thread;
      // 0ed: invokestatic dev/zprestige/prestige/render/RenderCore.setRenderThread (Ljava/lang/Thread;)V
      // 0f0: getstatic dev/zprestige/prestige/render/RenderEvents.HUD_RENDER Ldev/zprestige/prestige/render/RenderEvents$RenderEvent;
      // 0f3: invokedynamic onRender ()Ldev/zprestige/prestige/render/RenderCallback; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V, dev/zprestige/prestige/client/Prestige.lambda$init$0 (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V, (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V ]
      // 0f8: invokevirtual dev/zprestige/prestige/render/RenderEvents$RenderEvent.register (Ldev/zprestige/prestige/render/RenderCallback;)V
      // 0fb: getstatic dev/zprestige/prestige/render/RenderEvents.WORLD_RENDER Ldev/zprestige/prestige/render/RenderEvents$RenderEvent;
      // 0fe: invokedynamic onRender ()Ldev/zprestige/prestige/render/RenderCallback; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V, dev/zprestige/prestige/client/Prestige.lambda$init$1 (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V, (Ldev/zprestige/prestige/render/BufferSource;Ldev/zprestige/prestige/data/CameraMatrices;)V ]
      // 103: invokevirtual dev/zprestige/prestige/render/RenderEvents$RenderEvent.register (Ldev/zprestige/prestige/render/RenderCallback;)V
      // 106: goto 119
      // 109: astore 2
      // 10a: iload 1
      // 10b: ifne 115
      // 10e: getstatic dev/zprestige/prestige/client/Prestige.initialized Ljava/util/concurrent/atomic/AtomicBoolean;
      // 111: bipush 0
      // 112: invokevirtual java/util/concurrent/atomic/AtomicBoolean.set (Z)V
      // 115: aload 2
      // 116: invokevirtual java/lang/Throwable.printStackTrace ()V
      // 119: return
   }

   public static void logRenderError(Throwable error) {
      if (renderErrorCount.getAndIncrement() < 5) {
         error.printStackTrace();
      }
   }

   public static boolean needsWorldRender() {
      return EspShaderManager.enabled || eventBus != null && eventBus.hasListeners(Render3DEvent.class);
   }

   public static boolean needsHudRender() {
      return eventBus == null
         ? false
         : needsWorldRender()
            || eventBus.hasListeners(Render2DEvent.class)
            || eventBus.hasListenerOfType(FrameEvent.class, Module.class)
            || hudEditorScreen != null && hudEditorScreen.shouldRenderHud()
            || notificationManager != null && notificationManager.hasNotifications();
   }

   public static void postFrameEvent() {
      if (!selfDestructed && eventBus != null && MinecraftAccess.mc.field_1687 != null && MinecraftAccess.mc.field_1724 != null) {
         new FrameEvent(RenderCore.BUFFER_SOURCE, null).post();
      }
   }
}
