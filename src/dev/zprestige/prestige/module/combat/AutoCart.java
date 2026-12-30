package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.AutoCartState;
import dev.zprestige.prestige.type.CartIgnitionMode;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1701;
import net.minecraft.class_1753;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2846;
import net.minecraft.class_2886;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2846.class_2847;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.lwjgl.glfw.GLFW;

public class AutoCart extends Module implements RotationProvider {
   private IntSetting switchDelay;
   private IntSetting bowBackDelay;
   private IntSetting minCharge;
   private IntSetting arc;
   private KeybindSetting triggerBind;
   private IntSetting overload;
   private KeybindSetting overloadBind;
   private RangeSetting overloadDelay;
   private BoolSetting overloadHotbarOnly;
   private EnumSetting placeMode;
   private BoolSetting onBowShot;
   private BoolSetting autoHitPlaced;
   private FloatSetting autoHitRange;
   private IntSetting autoHitMinCharge;
   private BoolSetting switchBackToBow;
   private BoolSetting safeBlocks;
   private BoolSetting silentAim;
   private FloatSetting silentAimFov;
   private BoolSetting renderPath;
   private ColorSetting renderColor;
   private static final class_1792[] RAIL_ITEMS = new class_1792[]{class_1802.field_8129, class_1802.field_8848, class_1802.field_8211, class_1802.field_8655};
   private static final class_2248[] RAIL_BLOCKS = new class_2248[]{
      class_2246.field_10167, class_2246.field_10425, class_2246.field_10025, class_2246.field_10546
   };
   private static final Set SAFE_BLOCK_ITEMS = Set.of(
      class_1802.field_8281,
      class_1802.field_22421,
      class_1802.field_22018,
      class_1802.field_28866,
      class_1802.field_29025,
      class_1802.field_8466,
      class_1802.field_23141
   );
   private AutoCartState state = AutoCartState.IDLE;
   private CartIgnitionMode ignitionMode = CartIgnitionMode.PASSIVE;
   private int railX;
   private int railY;
   private int railZ;
   private class_2338 landingBlock;
   private boolean useLandingBlock;
   private int previousSlot = -1;
   private int delayTicks = 0;
   private int railRetryTicks = 0;
   private boolean usingCrossbow = false;
   private boolean triggerWasPressed = false;
   private boolean overloadWasPressed = false;
   private boolean overloadActive = false;
   private int cartsPlaced = 0;
   private boolean waitingOverloadDelay = false;
   private StopWatch overloadTimer = new StopWatch();
   private int releaseWaitTicks = 0;
   private boolean shootFirst = false;
   private class_2338 shootTarget = null;
   private boolean skipNextPacket = false;
   private class_1701 autoHitTarget;
   private boolean autoHitReady = false;
   private Rotation weaponAim;
   private boolean ignoreOwnShot = false;
   private int pulledCartSlot = -1;

   public AutoCart() {
      Bootstrap.pre(this);
      this.overloadBind.visibleWhen(ignored -> this.overload.getValue() > 1);
      this.overloadHotbarOnly.visibleWhen(ignored -> this.overload.getValue() > 1);
      this.overloadDelay.visibleWhen(ignored -> this.overload.getValue() > 1);
      this.silentAim.visibleWhen(ignored -> this.placeMode.getValue().equals("Trajectory"));
      this.silentAimFov.visibleWhen(ignored -> this.placeMode.getValue().equals("Trajectory") && this.silentAim.getValue());
      this.renderPath.visibleWhen(ignored -> this.placeMode.getValue().equals("Trajectory"));
      this.autoHitRange.visibleWhen(ignored -> this.autoHitPlaced.getValue());
      this.autoHitMinCharge.visibleWhen(ignored -> this.autoHitPlaced.getValue());
      this.renderColor.visibleWhen(ignored -> this.placeMode.getValue().equals("Trajectory") && this.renderPath.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   private boolean isRailItem(class_1792 item) {
      class_1792[] rails = RAIL_ITEMS;

      for (class_1792 rail : rails) {
         if (item == rail) {
            return true;
         }
      }

      return false;
   }

   private boolean isRailBlock(class_2338 pos) {
      class_2248 block = mc.field_1687.method_8320(pos).method_26204();

      for (class_2248 rail : RAIL_BLOCKS) {
         if (block == rail) {
            return true;
         }
      }

      return false;
   }

   private int findRailSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (this.isRailItem(mc.field_1724.method_31548().method_5438(slot).method_7909())) {
            return slot;
         }
      }

      return -1;
   }

   private int findSafeBlockSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (SAFE_BLOCK_ITEMS.contains(stack.method_7909())) {
            return slot;
         }
      }

      return -1;
   }

   private Integer findOrPullCartSlot() {
      Integer hotbarCartSlot = InventoryUtil.findHotbarSlot(class_1802.field_8069);
      if (hotbarCartSlot != null) {
         this.pulledCartSlot = -1;
         return hotbarCartSlot;
      } else {
         int inventoryCartSlot = -1;

         for (int inventoryIndex = 9; inventoryIndex < 36; inventoryIndex++) {
            if (mc.field_1724.method_31548().method_5438(inventoryIndex).method_7909() == class_1802.field_8069) {
               inventoryCartSlot = inventoryIndex;
               break;
            }
         }

         if (inventoryCartSlot == -1) {
            return null;
         } else {
            int selectedSlot = InventoryUtil.getSelectedSlot();
            int emptyHotbarSlot = -1;

            for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
               if (hotbarIndex != selectedSlot && mc.field_1724.method_31548().method_5438(hotbarIndex).method_7960()) {
                  emptyHotbarSlot = hotbarIndex;
                  break;
               }
            }

            if (emptyHotbarSlot == -1) {
               return null;
            } else {
               if (this.pulledCartSlot != -1) {
                  if (Prestige.inventorySwapQueue != null && Prestige.inventorySwapQueue.hasPendingSwaps()) {
                     return this.pulledCartSlot;
                  }

                  this.pulledCartSlot = -1;
               }

               InventoryUtil.swapSlot(inventoryCartSlot, emptyHotbarSlot);
               this.pulledCartSlot = emptyHotbarSlot;
               return emptyHotbarSlot;
            }
         }
      }
   }

   private int findChargedCrossbowSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_7909() == class_1802.field_8399 && stack.method_58694(class_9334.field_49649) != null) {
            return slot;
         }
      }

      return -1;
   }

   private boolean isChargedCrossbow(class_1799 stack) {
      return stack.method_7909() == class_1802.field_8399 && stack.method_58694(class_9334.field_49649) != null;
   }

   private void resetSequence() {
      this.state = AutoCartState.IDLE;
      this.ignitionMode = CartIgnitionMode.PASSIVE;
      this.previousSlot = -1;
      this.delayTicks = 0;
      this.railRetryTicks = 0;
      this.usingCrossbow = false;
      this.landingBlock = null;
      this.useLandingBlock = false;
      this.weaponAim = null;
      this.overloadActive = false;
      this.cartsPlaced = 0;
      this.waitingOverloadDelay = false;
      this.releaseWaitTicks = 0;
      this.shootFirst = false;
      this.shootTarget = null;
   }

   @Override
   public void onEnable() {
      this.resetSequence();
      this.triggerWasPressed = this.triggerBind.getValue() != -1 && this.triggerBind.isPressed();
      this.overloadWasPressed = this.overloadBind.getValue() != -1 && this.overloadBind.isPressed();
      this.autoHitTarget = null;
      this.autoHitReady = false;
      this.skipNextPacket = false;
      this.ignoreOwnShot = false;
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.restoreUseKeyState();
      this.resetSequence();
      this.autoHitTarget = null;
      this.autoHitReady = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private void restoreUseKeyState() {
      int keyCode = new KeyBindingAccessor(mc.field_1690.field_1904).getBoundKey().method_1444();
      boolean physicallyPressed;
      if (keyCode < 8) {
         physicallyPressed = GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), keyCode) == 1;
      } else {
         physicallyPressed = GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) == 1;
      }

      mc.field_1690.field_1904.method_23481(physicallyPressed);
   }

   private void finishPlacement() {
      this.waitingOverloadDelay = false;
      if (this.ignitionMode == CartIgnitionMode.BOW && !this.shootFirst) {
         this.delayTicks = this.switchDelay.getValue();
         this.state = AutoCartState.SWITCH_WEAPON;
      } else {
         this.delayTicks = this.bowBackDelay.getValue();
         this.state = AutoCartState.WAIT_BACK;
      }
   }

   private void placeAtPredictedLanding(float power, float yaw, float pitch) {
      class_2338 landing = this.predictArrowLanding(yaw, pitch, power);
      if (landing != null
         && !this.hasTntCartAt(landing.method_10084())
         && !this.hasTntCartAt(landing)
         && mc.field_1687.method_8320(landing.method_10084()).method_45474()
         && this.isTopFaceInReach(landing)) {
         this.landingBlock = landing;
         this.useLandingBlock = true;
         this.state = AutoCartState.SWITCH_RAIL;
         this.delayTicks = 0;
      } else {
         this.resetSequence();
      }
   }

   private void placeAtServerAimLanding(float power) {
      Rotation serverRotation = Prestige.silentRotationManager.getServerRotation();
      this.placeAtPredictedLanding(
         power,
         serverRotation != null ? serverRotation.getYaw() : mc.field_1724.method_36454(),
         serverRotation != null ? serverRotation.getPitch() : mc.field_1724.method_36455()
      );
   }

   private class_2338 predictArrowLanding(float yaw, float pitch, float power) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_243 eyePos = mc.field_1724.method_33571();
         double posX = eyePos.field_1352;
         double posY = eyePos.field_1351 - 0.1;
         double posZ = eyePos.field_1350;
         double yawRad = Math.toRadians(yaw);
         double pitchRad = Math.toRadians(pitch);
         double motionX = -class_3532.method_15374((float)yawRad) * class_3532.method_15362((float)pitchRad);
         double motionY = -class_3532.method_15374((float)pitchRad);
         double motionZ = class_3532.method_15362((float)yawRad) * class_3532.method_15362((float)pitchRad);
         double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
         if (length == 0.0) {
            return null;
         } else {
            motionX /= length;
            motionY /= length;
            motionZ /= length;
            float speed = class_3532.method_15363(power, 0.0F, 1.05F) * 3.0F;
            motionX *= speed;
            motionY *= speed;
            motionZ *= speed;
            motionX += mc.field_1724.method_18798().field_1352;
            motionZ += mc.field_1724.method_18798().field_1350;
            if (!mc.field_1724.method_24828()) {
               motionY += mc.field_1724.method_18798().field_1351;
            }

            for (int step = 0; step < 300; step++) {
               class_243 segmentStart = new class_243(posX, posY, posZ);
               posX += motionX;
               posY += motionY;
               posZ += motionZ;
               motionX *= 0.99;
               motionY *= 0.99;
               motionZ *= 0.99;
               motionY -= 0.05;
               class_243 segmentEnd = new class_243(posX, posY, posZ);
               class_3965 hit = mc.field_1687
                  .method_17742(new class_3959(segmentStart, segmentEnd, class_3960.field_17559, class_242.field_1348, mc.field_1724));
               if (hit != null && hit.method_17783() == class_240.field_1332) {
                  return hit.method_17777();
               }

               if (posY < -65.0) {
                  break;
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private Rotation computeBowAim(class_243 target, float power) {
      class_243 eyePos = mc.field_1724.method_33571();
      float yaw = (float)Math.toDegrees(Math.atan2(target.field_1350 - eyePos.field_1350, target.field_1352 - eyePos.field_1352)) - 90.0F;
      ArrayList candidates = new ArrayList();
      double bestDistSq = Double.MAX_VALUE;

      for (float pitch = -89.0F; pitch <= 60.0F; pitch += 0.5F) {
         class_2338 landing = this.predictArrowLanding(yaw, pitch, power);
         if (landing != null) {
            double distSq = landing.method_46558().method_1025(target);
            candidates.add(new float[]{pitch, (float)distSq});
            if (distSq < bestDistSq) {
               bestDistSq = distSq;
            }
         }
      }

      if (bestDistSq > 4.0) {
         return null;
      } else {
         double maxDistSq = bestDistSq + 0.25;
         candidates.removeIf(candidate -> ((float[])candidate)[1] > maxDistSq);
         float chosenPitch = ((float[])candidates.get(
            Math.min((int)Math.round(this.arc.getValue().intValue() / 100.0 * (candidates.size() - 1)), candidates.size() - 1)
         ))[0];

         for (float finePitch = chosenPitch - 0.5F; finePitch <= chosenPitch + 0.5F; finePitch += 0.05F) {
            class_2338 fineLanding = this.predictArrowLanding(yaw, finePitch, power);
            if (fineLanding != null) {
               double fineDistSq = fineLanding.method_46558().method_1025(target);
               if (fineDistSq < bestDistSq) {
                  bestDistSq = fineDistSq;
                  chosenPitch = finePitch;
               }
            }
         }

         Rotation limitedRotation = Prestige.silentRotationManager.getRotationTowards(target);
         if (limitedRotation == null) {
            return new Rotation(yaw, chosenPitch);
         } else {
            Rotation aim = new Rotation(limitedRotation.getYaw(), chosenPitch);
            aim.setClamped(limitedRotation.isClamped());
            return aim;
         }
      }
   }

   private void interactBlockAndSwing(class_3965 hitResult) {
      if (mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hitResult).method_23665()) {
         mc.field_1724.method_6104(class_1268.field_5808);
         Prestige.silentRotationManager.setActedThisTick(true);
      }
   }

   private boolean isTopFaceInReach(class_2338 pos) {
      class_243 eyePos = mc.field_1724.method_33571();
      double reach = PlayerInteractions.getReachDistance();
      double dx = pos.method_10263() + 0.5 - eyePos.field_1352;
      double dy = pos.method_10264() + 1.0 - eyePos.field_1351;
      double dz = pos.method_10260() + 0.5 - eyePos.field_1350;
      return dx * dx + dy * dy + dz * dz <= reach * reach;
   }

   private boolean isInReach(double targetX, double targetY, double targetZ) {
      class_243 eyePos = mc.field_1724.method_33571();
      double reach = PlayerInteractions.getReachDistance();
      double dx = targetX - eyePos.field_1352;
      double dy = targetY - eyePos.field_1351;
      double dz = targetZ - eyePos.field_1350;
      return dx * dx + dy * dy + dz * dz <= reach * reach;
   }

   private boolean hasTntCartAt(class_2338 pos) {
      if (mc.field_1687 == null) {
         return false;
      } else {
         for (class_1297 entity : mc.field_1687.method_8335(null, new class_238(pos))) {
            if (entity instanceof class_1701) {
               return true;
            }
         }

         return false;
      }
   }

   private class_1701 findAutoHitCart() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_243 eyePos = mc.field_1724.method_33571();
         float maxRange = this.autoHitRange.getValue();
         class_1701 bestCart = null;
         double bestScore = Double.MAX_VALUE;
         class_243 lookVec = mc.field_1724.method_5828(1.0F);

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1701 cart) {
               double distance = eyePos.method_1022(PositionUtil.getEntityPos(cart));
               if (!(distance > maxRange)) {
                  class_243 toCart = PositionUtil.getEntityPos(cart).method_1020(eyePos);
                  if (!(Math.sqrt(toCart.field_1352 * toCart.field_1352 + toCart.field_1350 * toCart.field_1350) < 1.0E-6)) {
                     double score = Math.acos(class_3532.method_15363((float)lookVec.method_1026(toCart.method_1029()), -1.0F, 1.0F)) * 8.0 + distance * 0.05;
                     if (score < bestScore) {
                        bestScore = score;
                        bestCart = cart;
                     }
                  }
               }
            }
         }

         return bestCart;
      } else {
         return null;
      }
   }

   private boolean isDrawingBow() {
      if (mc.field_1724 == null) {
         return false;
      } else {
         return !mc.field_1724.method_6115() ? false : mc.field_1724.method_6030().method_7909() == class_1802.field_8102;
      }
   }

   private int getChargeTicks() {
      return Math.max(this.minCharge.getValue(), 3);
   }

   private boolean isOverloadHeld() {
      return this.overload.getValue() > 1 && this.overloadBind.getValue() != -1 && this.overloadBind.isPressed();
   }

   private float getShotPower() {
      if (this.findChargedCrossbowSlot() != -1) {
         return 1.0500001F;
      } else {
         return InventoryUtil.findHotbarSlot(class_1802.field_8102) != null ? class_1753.method_7722(this.getChargeTicks()) : -1.0F;
      }
   }

   private boolean isHoldingBowOrCrossbow() {
      if (mc.field_1724 == null) {
         return false;
      } else {
         class_1799 heldStack = mc.field_1724.method_6047();
         return heldStack.method_7909() == class_1802.field_8102 ? true : this.isChargedCrossbow(heldStack);
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (this.skipNextPacket) {
         this.skipNextPacket = false;
      } else if (this.onBowShot.getValue() && this.state == AutoCartState.IDLE && !this.ignoreOwnShot && mc.field_1724 != null && mc.field_1687 != null) {
         class_1799 heldStack = mc.field_1724.method_6047();
         class_1792 heldItem = heldStack.method_7909();
         boolean shotFired = false;
         float shotPower = 1.0F;
         if (event.getPacket() instanceof class_2846 actionPacket && actionPacket.method_12363() == class_2847.field_12974 && heldItem == class_1802.field_8102
            )
          {
            int useTicks = mc.field_1724.method_6048();
            if (useTicks < 4) {
               return;
            }

            shotFired = true;
            shotPower = class_1753.method_7722(useTicks);
         } else if (event.getPacket() instanceof class_2886 && this.isChargedCrossbow(heldStack)) {
            shotFired = true;
            shotPower = 1.0500001F;
         }

         if (shotFired && this.findRailSlot() != -1 && this.findOrPullCartSlot() != null) {
            class_2338 landing = null;
            if (this.placeMode.getValue().equals("Trajectory")) {
               landing = this.predictArrowLanding(mc.field_1724.method_36454(), mc.field_1724.method_36455(), shotPower);
               if (landing == null) {
                  return;
               }

               if (this.hasTntCartAt(landing.method_10084()) || this.hasTntCartAt(landing)) {
                  return;
               }

               if (!mc.field_1687.method_8320(landing.method_10084()).method_45474()) {
                  return;
               }

               if (!this.isTopFaceInReach(landing)) {
                  return;
               }
            }

            this.previousSlot = InventoryUtil.getSelectedSlot();
            this.ignitionMode = CartIgnitionMode.PASSIVE;
            if (landing != null) {
               this.landingBlock = landing;
               this.useLandingBlock = true;
            }

            this.overloadActive = this.isOverloadHeld();
            this.cartsPlaced = 0;
            this.state = AutoCartState.SWITCH_RAIL;
            this.delayTicks = 0;
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         boolean triggerPressed = this.triggerBind.getValue() != -1 && this.triggerBind.isPressed();
         boolean triggerJustPressed = triggerPressed && !this.triggerWasPressed;
         this.triggerWasPressed = triggerPressed;
         boolean overloadPressed = this.overloadBind.getValue() != -1 && this.overloadBind.isPressed();
         boolean overloadJustPressed = overloadPressed && !this.overloadWasPressed;
         this.overloadWasPressed = overloadPressed;
         if (!mc.field_1690.field_1904.method_1434()) {
            this.ignoreOwnShot = false;
         }

         if (this.state == AutoCartState.IDLE && (triggerJustPressed || overloadJustPressed)) {
            boolean overloadHeld = this.isOverloadHeld();
            boolean hasWeapon = this.findChargedCrossbowSlot() != -1 || InventoryUtil.findHotbarSlot(class_1802.field_8102) != null;
            if (this.findRailSlot() != -1 && this.findOrPullCartSlot() != null && (!overloadHeld || hasWeapon)) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               this.ignitionMode = CartIgnitionMode.BOW;
               this.shootFirst = overloadHeld;
               this.shootTarget = overloadHeld && mc.field_1765 instanceof class_3965 aimedBlockHit ? aimedBlockHit.method_17777() : null;
               this.landingBlock = null;
               this.useLandingBlock = false;
               this.ignoreOwnShot = true;
               this.overloadActive = this.isOverloadHeld();
               this.cartsPlaced = 0;
               this.state = overloadHeld ? AutoCartState.SWITCH_WEAPON : AutoCartState.SWITCH_RAIL;
               this.delayTicks = 0;
            }
         }

         if (this.autoHitReady && this.state == AutoCartState.IDLE && this.isDrawingBow()) {
            this.skipNextPacket = true;
            mc.field_1690.field_1904.method_23481(false);
            if (mc.field_1724.method_6115()) {
               mc.field_1761.method_2897(mc.field_1724);
            }

            this.autoHitReady = false;
            this.autoHitTarget = null;
         } else {
            if (this.autoHitPlaced.getValue() && this.state == AutoCartState.IDLE && this.isDrawingBow()) {
               class_1701 nearestCart = this.findAutoHitCart();
               this.autoHitTarget = nearestCart;
               if (nearestCart != null && mc.field_1724.method_6048() >= this.autoHitMinCharge.getValue()) {
                  Rotation autoHitRotation = Prestige.silentRotationManager.getActiveRotation();
                  if (autoHitRotation != null && !autoHitRotation.isClamped()) {
                     this.autoHitReady = true;
                  }
               }
            } else {
               this.autoHitTarget = null;
               this.autoHitReady = false;
            }

            if (this.state != AutoCartState.IDLE) {
               switch (this.state) {
                  case SWITCH_RAIL:
                     int railSlot = this.findRailSlot();
                     if (railSlot == -1) {
                        this.resetSequence();
                        return;
                     }

                     class_3965 railHit = this.getRailPlaceHit();
                     if (railHit == null) {
                        if (++this.railRetryTicks > 10) {
                           this.resetSequence();
                        }

                        return;
                     }

                     if (!this.isInReach(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5)) {
                        this.resetSequence();
                        return;
                     }

                     InventoryUtil.selectSlot(railSlot);
                     this.interactBlockAndSwing(railHit);
                     this.delayTicks = this.switchDelay.getValue();
                     this.state = AutoCartState.SWITCH_CART;
                     break;
                  case SWITCH_CART:
                     if (this.delayTicks > 0) {
                        this.delayTicks--;
                        return;
                     }

                     if (this.waitingOverloadDelay) {
                        if (!this.overloadTimer.hasElapsedRandom(this.overloadDelay)) {
                           return;
                        }

                        this.waitingOverloadDelay = false;
                     }

                     Integer cartSlot = this.overloadHotbarOnly.getValue() && this.cartsPlaced > 0
                        ? InventoryUtil.findHotbarSlot(class_1802.field_8069)
                        : this.findOrPullCartSlot();
                     if (cartSlot == null) {
                        if (this.cartsPlaced > 0) {
                           this.finishPlacement();
                        } else {
                           this.resetSequence();
                        }

                        return;
                     }

                     if (mc.field_1724.method_31548().method_5438(cartSlot).method_7909() != class_1802.field_8069) {
                        return;
                     }

                     if (!this.isInReach(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5)) {
                        this.resetSequence();
                        return;
                     }

                     class_3965 cartHit = new class_3965(
                        new class_243(this.railX + 0.5, this.railY + 0.125, this.railZ + 0.5),
                        class_2350.field_11036,
                        new class_2338(this.railX, this.railY, this.railZ),
                        false
                     );
                     if (this.cartsPlaced >= 1) {
                        InventoryUtil.runWithSlot(cartSlot, () -> this.interactBlockAndSwing(cartHit), true);
                     } else {
                        InventoryUtil.selectSlot(cartSlot);
                        PlayerInteractions.interactBlock(cartHit);
                     }

                     this.cartsPlaced++;
                     if ((this.overloadActive || this.isOverloadHeld()) && this.cartsPlaced < this.overload.getValue()) {
                        this.overloadTimer.reset();
                        this.overloadDelay.reroll();
                        this.waitingOverloadDelay = true;
                        return;
                     }

                     if (this.safeBlocks.getValue()) {
                        this.state = AutoCartState.SWITCH_SAFE;
                        this.delayTicks = this.bowBackDelay.getValue();
                     } else {
                        this.finishPlacement();
                     }
                     break;
                  case SWITCH_SAFE:
                     if (this.delayTicks > 0) {
                        this.delayTicks--;
                        return;
                     }

                     int safeBlockSlot = this.findSafeBlockSlot();
                     if (safeBlockSlot == -1) {
                        this.finishPlacement();
                        return;
                     }

                     if (mc.field_1765 instanceof class_3965 safeBlockHit && safeBlockHit.method_17780() == class_2350.field_11036) {
                        class_2338 safeBlockPos = safeBlockHit.method_17777();
                        class_243 playerPos = PositionUtil.getPlayerPos();
                        class_243 cartCenter = new class_243(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5);
                        class_243 safeBlockCenter = new class_243(
                           safeBlockPos.method_10263() + 0.5, safeBlockPos.method_10264() + 0.5, safeBlockPos.method_10260() + 0.5
                        );
                        double cartDistance = playerPos.method_1022(cartCenter);
                        double safeBlockDistance = playerPos.method_1022(safeBlockCenter);
                        if (safeBlockPos.method_10264() <= (int)Math.floor(playerPos.field_1351)
                           && safeBlockDistance < cartDistance
                           && !this.isRailBlock(safeBlockPos)
                           && !mc.field_1687.method_8320(safeBlockPos).method_45474()
                           && this.isInReach(safeBlockPos.method_10263() + 0.5, safeBlockPos.method_10264() + 1.0, safeBlockPos.method_10260() + 0.5)) {
                           InventoryUtil.selectSlot(safeBlockSlot);
                           this.interactBlockAndSwing(safeBlockHit);
                        }
                     }

                     this.finishPlacement();
                     break;
                  case WAIT_BACK:
                     if (!this.switchBackToBow.getValue()) {
                        this.resetSequence();
                        return;
                     }

                     if (this.delayTicks > 0) {
                        this.delayTicks--;
                        return;
                     }

                     if (this.previousSlot != -1) {
                        InventoryUtil.selectSlot(this.previousSlot);
                     }

                     this.resetSequence();
                     break;
                  case SWITCH_WEAPON:
                     if (this.delayTicks > 0) {
                        this.delayTicks--;
                        return;
                     }

                     int crossbowSlot = this.findChargedCrossbowSlot();
                     Integer bowSlot = InventoryUtil.findHotbarSlot(class_1802.field_8102);
                     if (crossbowSlot != -1) {
                        InventoryUtil.selectSlot(crossbowSlot);
                        this.usingCrossbow = true;
                     } else {
                        if (bowSlot == null) {
                           this.resetSequence();
                           return;
                        }

                        InventoryUtil.selectSlot(bowSlot);
                        this.usingCrossbow = false;
                     }

                     this.state = AutoCartState.USE_WEAPON;
                     break;
                  case USE_WEAPON:
                     if (this.usingCrossbow) {
                        this.ignoreOwnShot = true;
                        mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                        if (this.shootFirst) {
                           this.placeAtServerAimLanding(1.0500001F);
                        } else {
                           this.resetSequence();
                        }
                     } else {
                        mc.field_1690.field_1904.method_23481(true);
                        mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                        this.delayTicks = this.minCharge.getValue();
                        this.state = AutoCartState.CHARGE_BOW;
                     }
                     break;
                  case CHARGE_BOW:
                     if (!mc.field_1690.field_1904.method_1434()) {
                        mc.field_1690.field_1904.method_23481(true);
                     }

                     if (mc.field_1724.method_6048() < this.getChargeTicks()) {
                        return;
                     }

                     this.releaseWaitTicks = 0;
                     this.state = AutoCartState.RELEASE_BOW;
                     break;
                  case RELEASE_BOW:
                     Rotation currentRotation = Prestige.silentRotationManager.getActiveRotation();
                     if (this.weaponAim != null && currentRotation != null && currentRotation.isClamped() && this.releaseWaitTicks++ < 10) {
                        if (!mc.field_1690.field_1904.method_1434()) {
                           mc.field_1690.field_1904.method_23481(true);
                        }

                        return;
                     }

                     float pullProgress = class_1753.method_7722(mc.field_1724.method_6048());
                     Rotation serverRotation = Prestige.silentRotationManager.getServerRotation();
                     float shotYaw = serverRotation != null ? serverRotation.getYaw() : mc.field_1724.method_36454();
                     float shotPitch = serverRotation != null ? serverRotation.getPitch() : mc.field_1724.method_36455();
                     this.restoreUseKeyState();
                     if (mc.field_1724.method_6115()) {
                        this.ignoreOwnShot = true;
                        mc.field_1761.method_2897(mc.field_1724);
                     }

                     if (this.shootFirst) {
                        this.placeAtPredictedLanding(pullProgress, shotYaw, shotPitch);
                     } else {
                        this.resetSequence();
                     }
               }
            }
         }
      } else {
         this.resetSequence();
      }
   }

   private class_3965 getRailPlaceHit() {
      if (this.useLandingBlock && this.landingBlock != null) {
         this.railX = this.landingBlock.method_10263();
         this.railY = this.landingBlock.method_10264() + 1;
         this.railZ = this.landingBlock.method_10260();
         return new class_3965(
            new class_243(this.railX + 0.5, this.landingBlock.method_10264() + 1.0, this.railZ + 0.5), class_2350.field_11036, this.landingBlock, false
         );
      } else if (mc.field_1765 instanceof class_3965 crosshairHit) {
         if (crosshairHit.method_17780() != class_2350.field_11036) {
            return null;
         } else {
            class_2338 hitPos = crosshairHit.method_17777();
            this.railX = hitPos.method_10263();
            this.railY = hitPos.method_10264() + 1;
            this.railZ = hitPos.method_10260();
            return crosshairHit;
         }
      } else {
         return null;
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.autoHitPlaced.getValue() && this.state == AutoCartState.IDLE && this.isDrawingBow()) {
            class_1701 targetCart = this.autoHitTarget != null ? this.autoHitTarget : this.findAutoHitCart();
            if (targetCart != null) {
               Rotation autoHitAim = this.computeBowAim(PositionUtil.getEntityPos(targetCart).method_1031(0.0, 0.25, 0.0), 1.0F);
               if (autoHitAim != null && Math.abs(RotationUtil.wrapDegrees(autoHitAim.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()
                  )
                {
                  return autoHitAim;
               }
            }
         }

         if (this.ignitionMode == CartIgnitionMode.BOW
            && this.shootFirst
            && this.shootTarget != null
            && (this.state == AutoCartState.USE_WEAPON || this.state == AutoCartState.CHARGE_BOW || this.state == AutoCartState.RELEASE_BOW)) {
            float shotPower = this.getShotPower();
            Rotation computedShotAim;
            if (shotPower > 0.0F) {
               computedShotAim = this.computeBowAim(this.shootTarget.method_46558(), shotPower);
            } else {
               computedShotAim = null;
            }

            this.weaponAim = computedShotAim;
            if (computedShotAim != null
               && Math.abs(RotationUtil.wrapDegrees(computedShotAim.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
               return computedShotAim;
            }
         }

         if (this.ignitionMode == CartIgnitionMode.BOW
            && !this.shootFirst
            && (
               this.state == AutoCartState.SWITCH_SAFE
                  || this.state == AutoCartState.SWITCH_WEAPON
                  || this.state == AutoCartState.USE_WEAPON
                  || this.state == AutoCartState.CHARGE_BOW
                  || this.state == AutoCartState.RELEASE_BOW
            )) {
            class_243 cartCenter = new class_243(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5);
            float ignitePower = this.getShotPower();
            Rotation computedIgniteAim;
            if (ignitePower > 0.0F) {
               computedIgniteAim = this.computeBowAim(cartCenter, ignitePower);
            } else {
               computedIgniteAim = null;
            }

            this.weaponAim = computedIgniteAim;
            if (computedIgniteAim != null
               && Math.abs(RotationUtil.wrapDegrees(computedIgniteAim.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
               return computedIgniteAim;
            }
         }

         if (this.silentAim.getValue()
            && this.placeMode.getValue().equals("Trajectory")
            && this.useLandingBlock
            && this.landingBlock != null
            && (this.state == AutoCartState.SWITCH_RAIL || this.state == AutoCartState.SWITCH_CART)) {
            class_2338 railPos = this.landingBlock.method_10084();
            class_243 railCenter = new class_243(railPos.method_10263() + 0.5, railPos.method_10264() + 0.5, railPos.method_10260() + 0.5);
            Rotation railAim = Prestige.silentRotationManager.getRotationTowards(railCenter);
            if (railAim != null && Math.abs(RotationUtil.wrapDegrees(railAim.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
               return railAim;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderPath.getValue()
         && this.placeMode.getValue().equals("Trajectory")
         && mc.field_1724 != null
         && mc.field_1687 != null
         && this.isHoldingBowOrCrossbow()) {
         Rotation serverRotation = Prestige.silentRotationManager.getServerRotation();
         float yaw = serverRotation != null ? serverRotation.getYaw() : mc.field_1724.method_36454();
         float pitch = serverRotation != null ? serverRotation.getPitch() : mc.field_1724.method_36455();
         class_1799 heldStack = mc.field_1724.method_6047();
         float power;
         if (heldStack.method_7909() == class_1802.field_8102) {
            if (!mc.field_1724.method_6115()) {
               return;
            }

            power = class_1753.method_7722(mc.field_1724.method_6048());
            if (power < 0.05F) {
               return;
            }
         } else {
            if (!this.isChargedCrossbow(heldStack)) {
               return;
            }

            power = 1.0500001F;
         }

         class_2338 landing = this.predictArrowLanding(yaw, pitch, power);
         if (landing != null) {
            class_2338 railPos = landing.method_10084();
            float minX = railPos.method_10263();
            float minY = railPos.method_10264();
            float minZ = railPos.method_10260();
            float maxX = minX + 1.0F;
            float maxY = minY + 1.0F;
            float maxZ = minZ + 1.0F;
            Color fillColor = this.renderColor.getValue();
            Color outlineColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), Math.min(255, fillColor.getAlpha() + 100));
            ShapeRenderer.drawFilledBox(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
            ShapeRenderer.drawBoxOutline(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, outlineColor);
         }
      }
   }
}
