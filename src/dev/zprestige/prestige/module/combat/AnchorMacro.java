package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2626;
import net.minecraft.class_2885;
import net.minecraft.class_3965;

public class AnchorMacro extends Module {
   private BoolSetting onlyOwnAnchors;
   private RangeSetting delay;
   private BoolSetting place;
   private KeybindSetting placeBind;
   private EnumSetting placeSwap;
   private BoolSetting placeSwapBack;
   private BoolSetting glowstone;
   private EnumSetting glowstoneSwap;
   private BoolSetting glowstoneSwapBack;
   private BoolSetting onlyOnPlaceBind;
   private BoolSetting explode;
   private EnumSetting explodeSwap;
   private IntSetting explodeSlot;
   private BoolSetting explodeSwapBack;
   public static boolean acting;
   private StopWatch actionTimer = new StopWatch();
   private boolean placedThisPress;
   private ArrayList ownAnchors = new ArrayList();
   private ArrayList bindPlacedAnchors = new ArrayList();
   private int placeSwapBackSlot = -1;
   private int glowstoneSwapBackSlot = -1;
   private int explodeSwapBackSlot = -1;

   public AnchorMacro() {
      Bootstrap.pre(this);
      this.explodeSlot.visibleWhen(ignored -> this.explode.getValue());
      this.explodeSwapBack.visibleWhen(ignored -> this.explode.getValue() && this.explodeSwap.getValue().equals("Swap"));
      this.glowstoneSwap.visibleWhen(ignored -> this.glowstone.getValue());
      this.onlyOnPlaceBind.visibleWhen(ignored -> this.glowstone.getValue());
      this.glowstoneSwapBack.visibleWhen(ignored -> this.glowstone.getValue() && this.glowstoneSwap.getValue().equals("Swap"));
      this.explodeSwap.visibleWhen(ignored -> this.explode.getValue());
      this.placeBind.visibleWhen(ignored -> this.place.getValue());
      this.placeSwapBack.visibleWhen(ignored -> this.place.getValue() && this.placeSwap.getValue().equals("Swap"));
      this.placeSwap.visibleWhen(ignored -> this.place.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.ownAnchors.clear();
      this.bindPlacedAnchors.clear();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !AutoObbyCrystal.sequenceActive
         && !AnchorPearlCatch.active
         && !Prestige.silentRotationManager.hasActedThisTick()
         && this.actionTimer.hasElapsedRandom(this.delay)) {
         if (this.onlyOwnAnchors.getValue()) {
            this.ownAnchors.removeIf(anchorPos -> mc.field_1687.method_8320((class_2338)anchorPos).method_26204() != class_2246.field_23152);
         }

         this.actionTimer.reset();
         this.delay.reroll();
         acting = true;
         if ((!this.place.getValue() || !this.tryPlaceAnchor()) && (!this.glowstone.getValue() || !this.tryChargeAnchor())) {
            if (this.explode.getValue()) {
               this.tryExplodeAnchor();
            }

            acting = false;
         }
      }
   }

   private boolean tryPlaceAnchor() {
      if (this.placeBind.getValue() == -1) {
         return false;
      } else if (this.placeSwapBackSlot != -1) {
         InventoryUtil.selectSlot(this.placeSwapBackSlot);
         this.placeSwapBackSlot = -1;
         return false;
      } else if (!this.placeBind.isPressed()) {
         this.placedThisPress = false;
         return false;
      } else {
         if (!this.placedThisPress) {
            ModuleNotificationsElement.postNotification(this, "Is placing an anchor.", NotificationType.INFO);
         }

         if (!this.placedThisPress && mc.field_1765 instanceof class_3965 crosshairHit) {
            boolean emptyAnchor = BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_23152)
               && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) == 0;
            if (!BlockUtil.isClickableBlockHit(crosshairHit) && !emptyAnchor) {
               return false;
            } else {
               int silentRestoreSlot = -1;
               String var4 = this.placeSwap.getValue();
               switch (var4) {
                  case "None":
                     if (emptyAnchor && !InventoryUtil.isHolding(class_1802.field_8801)) {
                        return false;
                     }

                     if (!InventoryUtil.isHolding(class_1802.field_23141)) {
                        return false;
                     }
                     break;
                  case "Swap":
                     if (this.placeSwapBack.getValue()) {
                        this.placeSwapBackSlot = InventoryUtil.getSelectedSlot();
                     }

                     if (emptyAnchor) {
                        if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                           return false;
                        }
                     } else if (!InventoryUtil.switchToBlock(class_2246.field_23152)) {
                        return false;
                     }
                     break;
                  case "Silent":
                     silentRestoreSlot = InventoryUtil.getSelectedSlot();
                     if (emptyAnchor) {
                        if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                           return false;
                        }
                     } else if (!InventoryUtil.switchToBlock(class_2246.field_23152)) {
                        return false;
                     }
               }

               if (!emptyAnchor) {
                  this.bindPlacedAnchors
                     .add(
                        !BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_10036)
                              && !BlockUtil.isOf(crosshairHit.method_17777(), BlockUtil.getShortGrass())
                           ? crosshairHit.method_17777()
                              .method_10069(
                                 crosshairHit.method_17780().method_10148(),
                                 crosshairHit.method_17780().method_10164(),
                                 crosshairHit.method_17780().method_10165()
                              )
                           : crosshairHit.method_17777()
                     );
               }

               PlayerInteractions.interactBlock(crosshairHit);
               if (silentRestoreSlot != -1) {
                  InventoryUtil.selectSlot(silentRestoreSlot);
               }

               this.placedThisPress = true;
               return true;
            }
         } else {
            return false;
         }
      }
   }

   public boolean tryChargeAnchor() {
      if (this.glowstoneSwapBackSlot != -1) {
         InventoryUtil.selectSlot(this.glowstoneSwapBackSlot);
         this.glowstoneSwapBackSlot = -1;
         return false;
      } else if (!(mc.field_1765 instanceof class_3965 crosshairHit)) {
         return false;
      } else if (mc.field_1724.method_5715()
         || !BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)
         || this.onlyOwnAnchors.getValue() && !this.ownAnchors.contains(crosshairHit.method_17777())
         || BlockUtil.getAnchorCharges(crosshairHit.method_17777()) != 0) {
         return false;
      } else if (this.onlyOnPlaceBind.getValue() && !this.bindPlacedAnchors.contains(crosshairHit.method_17777())) {
         return false;
      } else {
         int silentRestoreSlot = -1;
         String var3 = this.glowstoneSwap.getValue();
         switch (var3) {
            case "None":
               if (!InventoryUtil.isHolding(class_1802.field_8801)) {
                  return false;
               }
               break;
            case "Swap":
               if (this.glowstoneSwapBack.getValue()) {
                  this.glowstoneSwapBackSlot = InventoryUtil.getSelectedSlot();
               }

               if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                  return false;
               }
               break;
            case "Silent":
               silentRestoreSlot = InventoryUtil.getSelectedSlot();
               if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                  return false;
               }
         }

         PlayerInteractions.interactBlock(crosshairHit);
         if (silentRestoreSlot != -1) {
            InventoryUtil.selectSlot(silentRestoreSlot);
         }

         return true;
      }
   }

   private void tryExplodeAnchor() {
      if (this.explodeSwapBackSlot != -1) {
         InventoryUtil.selectSlot(this.explodeSwapBackSlot);
         this.explodeSwapBackSlot = -1;
      } else if (mc.field_1765 instanceof class_3965 crosshairHit
         && !mc.field_1724.method_5715()
         && BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)
         && (!this.onlyOwnAnchors.getValue() || this.ownAnchors.contains(crosshairHit.method_17777()))
         && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) != 0) {
         int silentRestoreSlot = -1;
         String var3 = this.explodeSwap.getValue();
         switch (var3) {
            case "None":
               if (this.explodeSlot.getValue() - 1 != InventoryUtil.getSelectedSlot()) {
                  return;
               }
               break;
            case "Swap":
               if (this.explodeSwapBack.getValue()) {
                  this.explodeSwapBackSlot = InventoryUtil.getSelectedSlot();
               }

               InventoryUtil.selectSlot(this.explodeSlot.getValue() - 1);
               break;
            case "Silent":
               silentRestoreSlot = InventoryUtil.getSelectedSlot();
               InventoryUtil.selectSlot(this.explodeSlot.getValue() - 1);
         }

         PlayerInteractions.interactBlock(crosshairHit);
         if (silentRestoreSlot != -1) {
            InventoryUtil.selectSlot(silentRestoreSlot);
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket
         && (interactPacket.method_12546().equals(class_1268.field_5808) ? mc.field_1724.method_6047() : mc.field_1724.method_6079()).method_7909()
            == class_1802.field_23141) {
         class_3965 hitResult = interactPacket.method_12543();
         class_2338 placePos = hitResult.method_17777()
            .method_10069(hitResult.method_17780().method_10148(), hitResult.method_17780().method_10164(), hitResult.method_17780().method_10165());
         if (!this.onlyOwnAnchors.getValue() || this.ownAnchors.contains(placePos)) {
            return;
         }

         this.ownAnchors
            .add(
               !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_23152)
                     && !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_10036)
                     && !BlockUtil.isOf(hitResult.method_17777(), BlockUtil.getShortGrass())
                  ? placePos
                  : hitResult.method_17777()
            );
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2626 blockUpdate) {
         if (blockUpdate.method_11308() == null || blockUpdate.method_11308().method_26204() == class_2246.field_23152) {
            return;
         }

         mc.execute(() -> {
            this.bindPlacedAnchors.remove(blockUpdate.method_11309());
            this.ownAnchors.remove(blockUpdate.method_11309());
         });
      }
   }
}
