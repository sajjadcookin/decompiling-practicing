package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.CartBlockerPlacement;
import dev.zprestige.prestige.data.CartThreat;
import dev.zprestige.prestige.data.SafeCartPlacement;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1701;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2885;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_6862;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class AutoSafeCart extends Module implements RotationProvider {
   private EnumSetting mode;
   private EnumSetting protect;
   private FloatSetting minDamage;
   private FloatSetting maxDamage;
   private MultiSetting blocks;
   private IntSetting maxBlocks;
   private RangeSetting delay;
   private EnumSetting swap;
   private FloatSetting range;
   private FloatSetting fov;
   private static final String[] BLOCK_OPTIONS = new String[]{"Logs", "Planks", "Cobblestone", "Obsidian"};
   private Map blocksPlacedPerCart = new HashMap();
   private List ownCartPlacements = new ArrayList();
   private class_2338 lastPlacePos;
   private long lastPlaceTime;
   private boolean hadThreats;
   private StopWatch placeTimer = new StopWatch();

   public AutoSafeCart() {
      Bootstrap.pre(this);
      this.fov.visibleWhen(ignored -> this.mode.getValue().equals("Silent"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.blocksPlacedPerCart.clear();
      this.ownCartPlacements.clear();
      this.lastPlacePos = null;
      this.hadThreats = false;
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket
         && (interactPacket.method_12546().equals(class_1268.field_5808) ? mc.field_1724.method_6047() : mc.field_1724.method_6079()).method_7909()
            == class_1802.field_8069) {
         class_3965 hitResult = interactPacket.method_12543();
         long now = System.currentTimeMillis();
         this.ownCartPlacements.add(new SafeCartPlacement(hitResult.method_17777(), now));
         this.ownCartPlacements.add(new SafeCartPlacement(BlockUtil.getPlacePos(hitResult), now));
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.pruneTracking();
      if (this.mode.getValue().equals("Legit")
         && mc.field_1724 != null
         && mc.field_1687 != null
         && !mc.field_1724.method_6115()
         && !Prestige.silentRotationManager.hasActedThisTick()) {
         class_2248 coverBlock = this.findCoverBlock();
         if (coverBlock != null) {
            List threats = this.findThreats();
            this.updateThreatState(threats);
            if (!threats.isEmpty() && this.placeTimer.hasElapsedRandom(this.delay) && mc.field_1765 instanceof class_3965 crosshairHit) {
               class_2338 placePos = !BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_10036)
                     && !BlockUtil.isOf(crosshairHit.method_17777(), BlockUtil.getShortGrass())
                  ? BlockUtil.getPlacePos(crosshairHit)
                  : crosshairHit.method_17777();
               if (mc.field_1687.method_8320(placePos).method_45474()
                  && !BlockUtil.hasEntityAt(placePos)
                  && (this.lastPlacePos == null || !this.lastPlacePos.equals(placePos))) {
                  class_2338 pendingPos = this.getPendingPlacePos();

                  for (CartThreat threat : threats) {
                     double damageAfter = Prestige.damageCalculator
                        .getTntCartDamage(mc.field_1724, threat.explosionPos(), threat.horizontalSpeed(), pendingPos, placePos, coverBlock.method_9564());
                     if (!(damageAfter >= threat.damage() - 0.5)
                        && this.tryPlaceCover(coverBlock, new CartBlockerPlacement(placePos, crosshairHit, damageAfter), threat)) {
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.mode.getValue().equals("Silent") || mc.field_1724 == null || mc.field_1687 == null) {
         return null;
      } else if (!mc.field_1724.method_6115() && !Prestige.silentRotationManager.hasActedThisTick()) {
         class_2248 coverBlock = this.findCoverBlock();
         if (coverBlock == null) {
            return null;
         } else {
            List threats = this.findThreats();
            this.updateThreatState(threats);
            if (!threats.isEmpty() && this.placeTimer.hasElapsedRandom(this.delay)) {
               for (CartThreat threat : threats) {
                  CartBlockerPlacement placement = this.findBestCoverPlacement(threat, coverBlock);
                  if (placement != null) {
                     Rotation rotation = Prestige.silentRotationManager.getRotationTowards(placement.hitResult().method_17784());
                     float yawDelta = class_3532.method_15393(rotation.getYaw() - mc.field_1724.method_36454());
                     if (!(yawDelta > this.fov.getValue()) && !(yawDelta < -this.fov.getValue())) {
                        if (rotation.isClamped()) {
                           return rotation;
                        }

                        if (!(RotationUtil.raycastRotation(rotation).method_17784().method_1022(placement.hitResult().method_17784()) > 0.5)
                           && this.tryPlaceCover(coverBlock, placement, threat)) {
                           return rotation;
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private List findThreats() {
      ArrayList threats = new ArrayList();
      class_243 playerPos = PositionUtil.getPlayerPos();
      class_2338 pendingPos = this.getPendingPlacePos();

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity instanceof class_1701 cart) {
            class_243 cartPos = PositionUtil.getEntityPos(cart);
            if (!(playerPos.method_1022(cartPos) > this.range.getValue().floatValue())
               && this.shouldProtectFrom(cart)
               && this.blocksPlacedPerCart.getOrDefault(cart.method_5667(), 0) < this.maxBlocks.getValue()) {
               double horizontalSpeed = Math.hypot(cart.method_18798().field_1352, cart.method_18798().field_1350);
               double damage = Prestige.damageCalculator.getTntCartDamage(mc.field_1724, cartPos, horizontalSpeed, pendingPos, null, null);
               if (!(damage < this.minDamage.getValue().floatValue()) && !(damage <= this.maxDamage.getValue().floatValue())) {
                  threats.add(new CartThreat(cart, cartPos, horizontalSpeed, damage));
               }
            }
         }
      }

      threats.sort((left, right) -> Double.compare(((CartThreat)right).damage(), ((CartThreat)left).damage()));
      return threats;
   }

   private List getCoverCandidates(class_1701 cart) {
      LinkedHashSet positions = new LinkedHashSet();
      class_2338 playerFeet = mc.field_1724.method_24515();
      class_2338 cartFeet = cart.method_24515();
      class_2338[] anchors = new class_2338[]{playerFeet, playerFeet.method_10084(), cartFeet, cartFeet.method_10084()};

      for (class_2338 anchor : anchors) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (dx != 0 || dz != 0) {
                  positions.add(anchor.method_10069(dx, 0, dz));
               }
            }
         }
      }

      return new ArrayList(positions);
   }

   private CartBlockerPlacement findBestCoverPlacement(CartThreat threat, class_2248 block) {
      class_2338 pendingPos = this.getPendingPlacePos();
      CartBlockerPlacement best = null;

      for (class_2338 pos : this.getCoverCandidates(threat.cart())) {
         class_3965 hit = this.getPlaceHit(pos);
         if (hit != null) {
            double damage = Prestige.damageCalculator
               .getTntCartDamage(mc.field_1724, threat.explosionPos(), threat.horizontalSpeed(), pendingPos, pos, block.method_9564());
            if (!(damage >= threat.damage() - 0.5) && (best == null || damage < best.damage())) {
               best = new CartBlockerPlacement(pos, hit, damage);
            }
         }
      }

      return best;
   }

   private class_3965 getPlaceHit(class_2338 pos) {
      if (mc.field_1687.method_8320(pos).method_45474() && !BlockUtil.hasEntityAt(pos)) {
         if (this.lastPlacePos != null && this.lastPlacePos.equals(pos)) {
            return null;
         } else {
            class_243 eyePos = mc.field_1724.method_33571();
            float reach = PlayerInteractions.getReachDistance();
            class_2350[] directions = new class_2350[]{
               class_2350.field_11033, class_2350.field_11043, class_2350.field_11034, class_2350.field_11035, class_2350.field_11039, class_2350.field_11036
            };

            for (class_2350 direction : directions) {
               class_2338 neighbor = pos.method_10093(direction);
               if (!mc.field_1687.method_8320(neighbor).method_45474()) {
                  class_2350 face = direction.method_10153();
                  class_243 hitVec = neighbor.method_46558().method_1031(face.method_10148() * 0.5, face.method_10164() * 0.5, face.method_10165() * 0.5);
                  if (!(eyePos.method_1022(hitVec) > reach)) {
                     class_3965 raycastHit = mc.field_1687
                        .method_17742(new class_3959(eyePos, hitVec, class_3960.field_17558, class_242.field_1348, mc.field_1724));
                     if (raycastHit != null && !(raycastHit.method_17784().method_1022(hitVec) > 0.1F)) {
                        return new class_3965(hitVec, face, neighbor, false);
                     }
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private boolean tryPlaceCover(class_2248 block, CartBlockerPlacement placement, CartThreat threat) {
      boolean placed;
      if (this.swap.getValue().equals("None")) {
         if (!InventoryUtil.isHolding(block.method_8389())) {
            return false;
         }

         placed = PlayerInteractions.interactBlock(placement.hitResult());
      } else {
         placed = InventoryUtil.runWithBlock(block, () -> PlayerInteractions.interactBlock(placement.hitResult()), this.swap.getValue().equals("Silent"));
      }

      if (placed) {
         this.blocksPlacedPerCart.merge(threat.cart().method_5667(), 1, (oldCount, increment) -> Integer.sum(oldCount, increment));
         this.lastPlacePos = placement.pos();
         this.lastPlaceTime = System.currentTimeMillis();
         this.placeTimer.reset();
         this.delay.reroll();
      }

      return placed;
   }

   private class_2248 findCoverBlock() {
      boolean heldOnly = this.swap.getValue().equals("None");

      for (String option : BLOCK_OPTIONS) {
         if (this.blocks.isSelected(option)) {
            class_2248 block = switch (option) {
               case "Logs" -> {
                  class_6862 logsTag = class_3489.field_15539;
                  yield this.findAvailableTaggedBlock(logsTag, heldOnly);
               }
               case "Planks" -> {
                  class_6862 planksTag = class_3489.field_15537;
                  yield this.findAvailableTaggedBlock(planksTag, heldOnly);
               }
               case "Cobblestone" -> {
                  class_2248 cobblestone = class_2246.field_10445;
                  yield this.findAvailableBlock(cobblestone, heldOnly);
               }
               case "Obsidian" -> {
                  class_2248 obsidian = class_2246.field_10540;
                  yield this.findAvailableBlock(obsidian, heldOnly);
               }
               default -> null;
            };
            if (block != null) {
               return block;
            }
         }
      }

      return null;
   }

   private class_2248 findAvailableBlock(class_2248 block, boolean heldOnly) {
      if (heldOnly) {
         return InventoryUtil.isHolding(block.method_8389()) ? block : null;
      } else {
         return InventoryUtil.findHotbarSlot(block.method_8389()) != null ? block : null;
      }
   }

   private class_2248 findAvailableTaggedBlock(class_6862 tag, boolean heldOnly) {
      if (heldOnly) {
         return this.getTaggedBlock(mc.field_1724.method_6047(), tag);
      } else {
         for (int slot = 0; slot <= 8; slot++) {
            class_2248 block = this.getTaggedBlock(mc.field_1724.method_31548().method_5438(slot), tag);
            if (block != null) {
               return block;
            }
         }

         return null;
      }
   }

   private class_2248 getTaggedBlock(class_1799 stack, class_6862 tag) {
      return !stack.method_7960() && stack.method_31573(tag) && stack.method_7909() instanceof class_1747 blockItem ? blockItem.method_7711() : null;
   }

   private boolean shouldProtectFrom(class_1701 cart) {
      if (this.protect.getValue().equals("Both")) {
         return true;
      } else {
         boolean ownCart = this.isOwnCart(cart);
         return this.protect.getValue().equals("Only Self") ? ownCart : !ownCart;
      }
   }

   private boolean isOwnCart(class_1701 cart) {
      class_243 cartPos = PositionUtil.getEntityPos(cart);
      long now = System.currentTimeMillis();

      for (SafeCartPlacement placement : this.ownCartPlacements) {
         if (now - placement.time() <= 5000L && cartPos.method_24802(placement.pos().method_46558(), 1.5)) {
            return true;
         }
      }

      return false;
   }

   private void updateThreatState(List threats) {
      boolean hasThreats = !threats.isEmpty();
      if (hasThreats && !this.hadThreats) {
         this.placeTimer.reset();
         this.delay.reroll();
      }

      this.hadThreats = hasThreats;
   }

   private class_2338 getPendingPlacePos() {
      if (this.lastPlacePos == null) {
         return null;
      } else if (System.currentTimeMillis() - this.lastPlaceTime <= 1000L && mc.field_1687.method_8320(this.lastPlacePos).method_45474()) {
         return this.lastPlacePos;
      } else {
         this.lastPlacePos = null;
         return null;
      }
   }

   private void pruneTracking() {
      if (mc.field_1687 != null) {
         if (!this.blocksPlacedPerCart.isEmpty()) {
            HashSet aliveCartIds = new HashSet();

            for (class_1297 entity : mc.field_1687.method_18112()) {
               if (entity instanceof class_1701) {
                  aliveCartIds.add(entity.method_5667());
               }
            }

            this.blocksPlacedPerCart.keySet().removeIf(cartId -> !aliveCartIds.contains(cartId));
         }

         long now = System.currentTimeMillis();
         this.ownCartPlacements.removeIf(placement -> now - ((SafeCartPlacement)placement).time() > 5000L);
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.blocksPlacedPerCart.clear();
      this.ownCartPlacements.clear();
      this.lastPlacePos = null;
      this.hadThreats = false;
   }
}
