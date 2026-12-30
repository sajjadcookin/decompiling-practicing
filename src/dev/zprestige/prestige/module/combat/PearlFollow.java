package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.PearlFollowSimulatedPearl;
import dev.zprestige.prestige.data.PearlFollowLanding;
import dev.zprestige.prestige.data.PearlThrowOption;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1684;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public class PearlFollow extends Module implements RotationProvider {
   public static boolean active;
   private FloatSetting throwerRange;
   private FloatSetting minLandingDistance;
   private FloatSetting landingRange;
   private FloatSetting maxError;
   private RangeSetting delay;
   private RangeSetting swapBackDelay;
   private BoolSetting onlyOnGround;
   private BoolSetting targetOnly;
   private Set seenPearlIds = new HashSet();
   private StopWatch throwTimer = new StopWatch();
   private StopWatch swapBackTimer = new StopWatch();
   private int previousSlot = -1;
   private class_243 pendingLanding = null;

   public PearlFollow() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal, Gamemode.Sword, Gamemode.UHC, Gamemode.Mace);
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
      this.seenPearlIds.clear();
      this.pendingLanding = null;
      this.previousSlot = -1;
      active = false;
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      if (this.previousSlot != -1 && mc.field_1724 != null) {
         InventoryUtil.selectSlot(this.previousSlot);
      }

      this.seenPearlIds.clear();
      this.pendingLanding = null;
      this.previousSlot = -1;
      active = false;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (this.previousSlot != -1 && this.swapBackTimer.hasElapsedRandom(this.swapBackDelay)) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.previousSlot = -1;
         }

         active = this.previousSlot != -1 || this.pendingLanding != null;
         HashSet currentIds = new HashSet();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684 pearl) {
               currentIds.add(pearl.method_5628());
               if (!this.seenPearlIds.contains(pearl.method_5628())) {
                  this.seenPearlIds.add(pearl.method_5628());
                  if (pearl.method_24921() instanceof class_1657 thrower
                     && !thrower.equals(mc.field_1724)
                     && !Prestige.friendManager.isFriend(thrower.method_5477().getString())) {
                     if (this.targetOnly.getValue()) {
                        class_1657 target = Prestige.targetTracker.getTarget();
                        if (target == null || !thrower.method_5667().equals(target.method_5667())) {
                           continue;
                        }
                     } else if (mc.field_1724.method_5739(thrower) > this.throwerRange.getValue()) {
                        continue;
                     }

                     class_243 landing = this.predictLanding(pearl);
                     if (landing != null) {
                        double landingDistance = mc.field_1724.method_33571().method_1022(landing);
                        if (!(landingDistance < this.minLandingDistance.getValue().floatValue())
                           && !(landingDistance > this.landingRange.getValue().floatValue())) {
                           this.pendingLanding = landing;
                           this.throwTimer.reset();
                           this.delay.reroll();
                           break;
                        }
                     }
                  }
               }
            }
         }

         this.seenPearlIds.retainAll(currentIds);
      }
   }

   @Override
   public Rotation provideRotation() {
      if (this.pendingLanding == null) {
         return null;
      } else if (mc.field_1724 == null || mc.field_1687 == null) {
         return null;
      } else if (mc.field_1755 != null || !mc.method_1569()) {
         return null;
      } else if (this.onlyOnGround.getValue() && !mc.field_1724.method_24828()) {
         return null;
      } else if (!this.throwTimer.hasElapsedRandom(this.delay)) {
         return null;
      } else if (InventoryUtil.findHotbarSlot(class_1802.field_8634) == null) {
         this.pendingLanding = null;
         return null;
      } else {
         Rotation throwRotation = this.findThrowRotation(mc.field_1724.method_33571(), this.pendingLanding);
         if (throwRotation == null) {
            this.pendingLanding = null;
            return null;
         } else {
            float yaw = throwRotation.getYaw();
            float pitch = throwRotation.getPitch();
            Integer pearlSlot = InventoryUtil.findHotbarSlot(class_1802.field_8634);
            if (pearlSlot == null) {
               this.pendingLanding = null;
               return null;
            } else {
               int selectedSlot = InventoryUtil.getSelectedSlot();
               boolean swapped = selectedSlot != pearlSlot;
               if (swapped) {
                  InventoryUtil.selectSlot(pearlSlot);
               }

               float oldYaw = mc.field_1724.method_36454();
               float oldPitch = mc.field_1724.method_36455();
               mc.field_1724.method_36456(yaw);
               mc.field_1724.method_36457(pitch);
               PlayerInteractions.interactItem(class_1268.field_5808);
               mc.field_1724.method_36456(oldYaw);
               mc.field_1724.method_36457(oldPitch);
               if (swapped && this.previousSlot == -1) {
                  this.previousSlot = selectedSlot;
               }

               if (this.previousSlot != -1) {
                  this.swapBackTimer.reset();
                  this.swapBackDelay.reroll();
               }

               this.pendingLanding = null;
               return new Rotation(yaw, pitch);
            }
         }
      }
   }

   private class_243 predictLanding(class_1684 pearl) {
      PearlFollowSimulatedPearl simulated = new PearlFollowSimulatedPearl(mc.field_1687, mc.field_1724, class_1802.field_8634.method_7854());
      simulated.method_5814(pearl.method_23317(), pearl.method_23318(), pearl.method_23321());
      simulated.method_18799(pearl.method_18798());
      int ticks = 0;

      while (!simulated.landed && ticks++ < 400) {
         simulated.method_5773();
      }

      return simulated.landed ? new class_243(simulated.method_23317(), simulated.method_23318(), simulated.method_23321()) : null;
   }

   private Rotation findThrowRotation(class_243 origin, class_243 target) {
      float yaw = (float)Math.toDegrees(Math.atan2(-(target.field_1352 - origin.field_1352), target.field_1350 - origin.field_1350));
      ArrayList sweep = new ArrayList();
      ArrayList candidates = new ArrayList();

      for (float pitch = -85.0F; pitch <= 85.0F; pitch += 2.0F) {
         PearlThrowOption option = this.evaluateThrow(origin, target, yaw, pitch);
         sweep.add(option);
         if (option != null) {
            candidates.add(option);
         }
      }

      if (candidates.isEmpty()) {
         return null;
      } else {
         double errorLimit = this.maxError.getValue().floatValue();
         List minima = this.selectBestMinima(sweep);
         PearlThrowOption fastest = this.pickFastestOption(candidates, errorLimit);

         for (PearlThrowOption minimum : minima) {
            this.refineAroundPitch(origin, target, yaw, minimum, candidates);
         }

         if (fastest != null && !this.containsPitch(minima, fastest)) {
            this.refineAroundPitch(origin, target, yaw, fastest, candidates);
         }

         PearlThrowOption best = this.pickBestOption(candidates, errorLimit);
         return best == null ? null : new Rotation(yaw, best.pitch());
      }
   }

   private List selectBestMinima(List sweep) {
      ArrayList minima = new ArrayList();

      for (int index = 0; index < sweep.size(); index++) {
         PearlThrowOption option = (PearlThrowOption)sweep.get(index);
         if (option != null) {
            double prevDistance = index > 0 && sweep.get(index - 1) != null
               ? ((PearlThrowOption)sweep.get(index - 1)).distanceToTarget()
               : Double.POSITIVE_INFINITY;
            double nextDistance = index + 1 < sweep.size() && sweep.get(index + 1) != null
               ? ((PearlThrowOption)sweep.get(index + 1)).distanceToTarget()
               : Double.POSITIVE_INFINITY;
            if (option.distanceToTarget() <= prevDistance && option.distanceToTarget() <= nextDistance) {
               minima.add(option);
            }
         }
      }

      ArrayList selected = new ArrayList();

      while (selected.size() < 3) {
         PearlThrowOption best = null;

         for (PearlThrowOption candidate : minima) {
            if (!this.hasNearbyPitch(selected, candidate) && (best == null || candidate.distanceToTarget() < best.distanceToTarget())) {
               best = candidate;
            }
         }

         if (best == null) {
            break;
         }

         selected.add(best);
      }

      return selected;
   }

   private void refineAroundPitch(class_243 origin, class_243 target, float yaw, PearlThrowOption seed, List candidates) {
      int steps = (int)Math.ceil(11.0);

      for (int step = -steps; step <= steps; step++) {
         float pitch = seed.pitch() + step * 0.2F;
         if (!(pitch < -85.0F) && !(pitch > 85.0F)) {
            PearlThrowOption option = this.evaluateThrow(origin, target, yaw, pitch);
            if (option != null) {
               candidates.add(option);
            }
         }
      }
   }

   private PearlThrowOption evaluateThrow(class_243 origin, class_243 target, float yaw, float pitch) {
      PearlFollowLanding landing = this.simulateThrow(origin, yaw, pitch);
      return landing == null ? null : new PearlThrowOption(pitch, landing.landingPos().method_1022(target), landing.flightTicks(), landing.peakY());
   }

   private PearlThrowOption pickBestOption(List candidates, double errorLimit) {
      double minDistance = Double.POSITIVE_INFINITY;

      for (PearlThrowOption option : candidates) {
         if (option.distanceToTarget() <= errorLimit) {
            minDistance = Math.min(minDistance, option.distanceToTarget());
         }
      }

      if (!Double.isFinite(minDistance)) {
         return null;
      } else {
         double threshold = Math.min(errorLimit, minDistance + 0.25);
         PearlThrowOption best = null;

         for (PearlThrowOption candidate : candidates) {
            if (candidate.distanceToTarget() <= threshold) {
               best = this.choosePreferred(best, candidate);
            }
         }

         return best;
      }
   }

   private PearlThrowOption pickFastestOption(List candidates, double errorLimit) {
      PearlThrowOption best = null;

      for (PearlThrowOption option : candidates) {
         if (option.distanceToTarget() <= errorLimit) {
            best = this.choosePreferred(best, option);
         }
      }

      return best;
   }

   private PearlThrowOption choosePreferred(PearlThrowOption current, PearlThrowOption challenger) {
      if (current == null) {
         return challenger;
      } else {
         int tickCompare = Integer.compare(challenger.flightTicks(), current.flightTicks());
         if (tickCompare != 0) {
            return tickCompare < 0 ? challenger : current;
         } else {
            int peakCompare = Double.compare(challenger.peakY(), current.peakY());
            if (peakCompare != 0) {
               return peakCompare < 0 ? challenger : current;
            } else {
               int distanceCompare = Double.compare(challenger.distanceToTarget(), current.distanceToTarget());
               if (distanceCompare != 0) {
                  return distanceCompare < 0 ? challenger : current;
               } else {
                  return challenger.pitch() > current.pitch() ? challenger : current;
               }
            }
         }
      }
   }

   private boolean hasNearbyPitch(List selected, PearlThrowOption option) {
      for (PearlThrowOption existing : selected) {
         if (this.arePitchesClose(existing, option)) {
            return true;
         }
      }

      return false;
   }

   private boolean containsPitch(List options, PearlThrowOption option) {
      for (PearlThrowOption existing : options) {
         if (Math.abs(existing.pitch() - option.pitch()) < 0.1F) {
            return true;
         }
      }

      return false;
   }

   private boolean arePitchesClose(PearlThrowOption first, PearlThrowOption second) {
      return first != null && second != null && Math.abs(first.pitch() - second.pitch()) < 6.0F;
   }

   private PearlFollowLanding simulateThrow(class_243 origin, float yaw, float pitch) {
      float yawRad = yaw * (float) (Math.PI / 180.0);
      float pitchRad = pitch * (float) (Math.PI / 180.0);
      double dirX = -class_3532.method_15374(yawRad) * class_3532.method_15362(pitchRad);
      double dirY = -class_3532.method_15374(pitchRad);
      double dirZ = class_3532.method_15362(yawRad) * class_3532.method_15362(pitchRad);
      class_243 velocity = new class_243(dirX, dirY, dirZ).method_1029().method_1021(1.5);
      PearlFollowSimulatedPearl simulated = new PearlFollowSimulatedPearl(mc.field_1687, mc.field_1724, class_1802.field_8634.method_7854());
      simulated.method_5814(origin.field_1352, origin.field_1351, origin.field_1350);
      simulated.method_18799(velocity);
      int ticks = 0;

      double peakY;
      for (peakY = origin.field_1351; !simulated.landed && ticks < 400; peakY = Math.max(peakY, simulated.method_23318())) {
         simulated.method_5773();
         ticks++;
      }

      return simulated.landed
         ? new PearlFollowLanding(new class_243(simulated.method_23317(), simulated.method_23318(), simulated.method_23321()), ticks, peakY)
         : null;
   }
}
