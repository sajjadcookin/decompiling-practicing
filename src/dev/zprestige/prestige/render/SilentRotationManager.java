package dev.zprestige.prestige.render;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.MovementYawEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.PreTickEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.event.TravelEvent;
import dev.zprestige.prestige.module.movement.Freecam;
import dev.zprestige.prestige.network.InteractItemPacketAccessor;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_243;
import net.minecraft.class_2886;

public class SilentRotationManager implements MinecraftAccess {
   private final CopyOnWriteArrayList rotationProviders = new CopyOnWriteArrayList();
   private Rotation activeRotation;
   private Rotation serverRotation;
   private Rotation lastSentRotation;
   private static float yawWrapStep = 300.0F;
   private static float maxRotationStep = 90.0F;
   private Rotation resyncRotation = null;
   boolean actedThisTick;
   private Object lockOwner;
   private Rotation lockedRotation;
   private Object lockWorld;
   final List scheduledTasks = new CopyOnWriteArrayList();

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.actedThisTick = false;
      if (!this.scheduledTasks.isEmpty()) {
         ArrayList tasks = new ArrayList(this.scheduledTasks);
         this.scheduledTasks.clear();

         for (Runnable task : tasks) {
            try {
               task.run();
            } catch (Throwable var7) {
            }
         }
      }

      if (mc.field_1724 == null) {
         this.serverRotation = null;
         this.lastSentRotation = null;
      } else if (this.rotationProviders.isEmpty() && this.activeRotation == null && this.resyncRotation == null) {
         this.serverRotation = null;
         this.lastSentRotation = null;
      } else {
         if (this.serverRotation == null) {
            this.serverRotation = new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455());
         }

         boolean requested = false;
         boolean hadActiveRotation = this.activeRotation != null;

         for (RotationProvider provider : this.rotationProviders) {
            Rotation requestedRotation = provider.provideRotation();
            if (requestedRotation != null) {
               this.activeRotation = requestedRotation;
               requested = true;
            }
         }

         if (!requested && this.activeRotation != null) {
            if (Math.abs(this.activeRotation.getYaw() - mc.field_1724.method_36454()) > yawWrapStep) {
               this.activeRotation = new Rotation(
                  this.activeRotation.getYaw() - yawWrapStep * Math.signum(this.activeRotation.getYaw() - mc.field_1724.method_36454()),
                  this.activeRotation.getPitch()
               );
            } else {
               this.activeRotation = null;
            }
         }

         if (hadActiveRotation && this.activeRotation == null) {
            this.resyncRotation = new Rotation(
               mc.field_1724.method_36454() + (float)(Math.random() * 0.06 - 0.03), mc.field_1724.method_36455() + (float)(Math.random() * 0.06 - 0.03)
            );
         } else if (this.activeRotation != null) {
            this.resyncRotation = null;
         }

         this.serverRotation = this.activeRotation != null ? this.activeRotation : (this.resyncRotation != null ? this.resyncRotation : null);
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (this.activeRotation != null) {
         event.setYaw(this.activeRotation.getYaw());
         event.setPitch(this.activeRotation.getPitch());
      } else if (this.resyncRotation != null) {
         event.setYaw(this.resyncRotation.getYaw());
         event.setPitch(this.resyncRotation.getPitch());
         this.resyncRotation = null;
      }

      this.lastSentRotation = this.activeRotation;
      event.cancel();
   }

   @Subscribe
   public void onMovementYaw(MovementYawEvent event) {
      if (this.activeRotation != null) {
         event.setYaw(this.activeRotation.getYaw());
      }

      event.cancel();
   }

   @Subscribe
   public void onTravel(TravelEvent event) {
      if (this.activeRotation != null) {
         event.yaw = this.activeRotation.getYaw();
         event.pitch = this.activeRotation.getPitch();
      }

      event.cancel();
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2886 packet) {
         Rotation rotation = this.getLockedRotation();
         if (rotation == null) {
            rotation = this.activeRotation != null ? this.activeRotation : this.resyncRotation;
         }

         if (rotation != null) {
            InteractItemPacketAccessor packetAccessor = new InteractItemPacketAccessor(packet);
            packetAccessor.setYaw(rotation.getYaw());
            packetAccessor.setPitch(rotation.getPitch());
         }
      }
   }

   public void setActiveRotation(Rotation rotation) {
      this.activeRotation = rotation;
   }

   public void clearRotation() {
      this.activeRotation = null;
      this.resyncRotation = null;
   }

   public Rotation getRotationTowards(class_243 target) {
      return RotationUtil.getLimitedRotationTo(
         this.serverRotation != null ? this.serverRotation : new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455()), target, maxRotationStep
      );
   }

   public Rotation getServerRotation() {
      return this.serverRotation;
   }

   public Rotation getActiveRotation() {
      return this.activeRotation;
   }

   public synchronized boolean tryLockRotation(Object owner, Rotation rotation) {
      if (owner == null || rotation == null) {
         return false;
      } else if (!this.canRotate()) {
         this.clearLock();
         return false;
      } else {
         if (this.lockWorld != mc.field_1687) {
            this.clearLock();
         }

         if (this.lockOwner != null && this.lockOwner != owner) {
            return false;
         } else {
            this.lockOwner = owner;
            this.lockedRotation = new Rotation(rotation.getYaw(), rotation.getPitch());
            this.lockWorld = mc.field_1687;
            return true;
         }
      }
   }

   public synchronized boolean isLockHeldBy(Object owner) {
      if (owner != null && this.lockedRotation != null) {
         if (this.lockWorld != mc.field_1687 || !this.canRotate()) {
            this.clearLock();
         }

         return this.lockOwner == owner && this.lockedRotation != null;
      } else {
         return false;
      }
   }

   public synchronized Rotation getLockedRotation() {
      if (this.lockedRotation == null) {
         return null;
      } else {
         if (this.lockWorld != mc.field_1687 || !this.canRotate()) {
            this.clearLock();
         }

         return this.lockedRotation == null ? null : new Rotation(this.lockedRotation.getYaw(), this.lockedRotation.getPitch());
      }
   }

   public synchronized void releaseLock(Object owner) {
      if (owner != null && this.lockOwner == owner) {
         this.clearLock();
      }
   }

   public boolean canRotate() {
      if (mc.field_1724 != null && mc.field_1687 != null && !mc.field_1724.method_5765() && mc.method_1560() == mc.field_1724) {
         if (Prestige.moduleManager != null && Prestige.moduleManager.getModules() != null) {
            for (Module mod : Prestige.moduleManager.getModules()) {
               if (mod instanceof Freecam && mod.isEnabled()) {
                  return false;
               }
            }

            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Subscribe
   public synchronized void onGameJoin(GameJoinEvent event) {
      this.clearLock();
   }

   @Subscribe
   public synchronized void onPreTick(PreTickEvent event) {
      if (this.lockWorld != null && this.lockWorld != mc.field_1687) {
         this.clearLock();
      }
   }

   private void clearLock() {
      this.lockOwner = null;
      this.lockedRotation = null;
      this.lockWorld = null;
   }

   public SilentRotationManager() {
      Prestige.eventBus.register(this);
   }

   public void addRotationProvider(RotationProvider provider) {
      if (this.rotationProviders.addIfAbsent(provider)) {
         this.rotationProviders.sort(Comparator.comparingInt(RotationProvider::getRotationPriority).reversed());
      }
   }

   public void removeRotationProvider(RotationProvider provider) {
      this.rotationProviders.remove(provider);
   }

   public boolean hasActedThisTick() {
      return this.actedThisTick;
   }

   public void setActedThisTick(boolean acted) {
      this.actedThisTick = acted;
   }

   public void scheduleTask(Runnable task) {
      if (task != null) {
         this.scheduledTasks.add(task);
      }
   }

   public void scheduleSlotSwitch(int slot) {
      this.scheduledTasks.add(new QueuedSlotSelect(this, slot));
   }
}
