package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TrajectoriesSimulatedPearl;
import dev.zprestige.prestige.data.TrajectoryPath;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.SimulatedBowArrow;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1299;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Trajectories extends Module {
   private static final float[] MULTISHOT_ANGLES = new float[]{0.0F, -10.0F, 10.0F};
   public EnumSetting render;
   public ColorSetting color;
   private ArrayList paths = new ArrayList();
   private boolean cacheValid = false;
   private class_1799 cachedStack;
   private String cachedMode;
   private boolean cachedUsingItem;
   private boolean cachedCrossbowCharged;
   private int cachedUseTime;
   private float cachedPitch;
   private float cachedYaw;
   private double cachedPosX;
   private double cachedPosY;
   private double cachedPosZ;
   private float fadeAlpha = 0.0F;
   private float smoothPitch = 0.0F;
   private float smoothYaw = 0.0F;
   private boolean rotationInitialized = false;
   private long lastFrameTime = 0L;

   public Trajectories() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal, Gamemode.Mace);
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1799 heldStack = mc.field_1724.method_6047();
         String mode = this.render.getValue().toString();
         class_243 playerPos = Render2D.getInterpolatedPos(mc.field_1724);
         boolean usingItem = mc.field_1724.method_6115();
         int useTime = mc.field_1724.method_6048();
         boolean crossbowCharged = heldStack.method_31574(class_1802.field_8399) && class_1764.method_7781(heldStack);
         long now = System.currentTimeMillis();
         float deltaSeconds = this.lastFrameTime == 0L ? 0.016F : (float)(now - this.lastFrameTime) / 1000.0F;
         boolean afterPause = this.lastFrameTime != 0L && now - this.lastFrameTime > 1000L;
         this.lastFrameTime = now;
         deltaSeconds = Math.min(deltaSeconds, 0.1F);
         float pitch = mc.field_1724.method_36455();
         float yaw = mc.field_1724.method_36454();
         if (this.rotationInitialized && !afterPause) {
            this.smoothPitch = smoothTowards(this.smoothPitch, pitch, deltaSeconds, 20.0F);
            this.smoothYaw = this.smoothYaw + angleDifference(this.smoothYaw, yaw) * (1.0F - (float)Math.exp(-20.0F * deltaSeconds));
         } else {
            this.smoothPitch = pitch;
            this.smoothYaw = yaw;
            this.rotationInitialized = true;
         }

         boolean predicting = this.shouldPredict(heldStack, mode);
         this.fadeAlpha = smoothTowards(this.fadeAlpha, predicting ? 1.0F : 0.0F, deltaSeconds, predicting ? 12.0F : 7.0F);
         if (predicting) {
            if (!this.cacheValid
               || heldStack != this.cachedStack
               || !mode.equals(this.cachedMode)
               || usingItem != this.cachedUsingItem
               || crossbowCharged != this.cachedCrossbowCharged
               || useTime != this.cachedUseTime
               || this.smoothPitch != this.cachedPitch
               || this.smoothYaw != this.cachedYaw
               || playerPos.field_1352 != this.cachedPosX
               || playerPos.field_1351 != this.cachedPosY
               || playerPos.field_1350 != this.cachedPosZ) {
               this.rebuildPaths(heldStack, mode);
               this.cachedStack = heldStack;
               this.cachedMode = mode;
               this.cachedUsingItem = usingItem;
               this.cachedCrossbowCharged = crossbowCharged;
               this.cachedUseTime = useTime;
               this.cachedPitch = this.smoothPitch;
               this.cachedYaw = this.smoothYaw;
               this.cachedPosX = playerPos.field_1352;
               this.cachedPosY = playerPos.field_1351;
               this.cachedPosZ = playerPos.field_1350;
               this.cacheValid = true;
            }
         } else if (this.fadeAlpha < 0.005F && !this.paths.isEmpty()) {
            this.paths.clear();
            this.cacheValid = false;
         }

         if (!(this.fadeAlpha < 0.005F)) {
            for (TrajectoryPath path : this.paths) {
               this.renderPath(event, path);
            }
         }
      }
   }

   private boolean shouldPredict(class_1799 stack, String mode) {
      boolean crossbowEnabled = mode.equals("Bows") || mode.equals("Crossbow") || mode.equals("All");
      boolean bowEnabled = mode.equals("Bows") || mode.equals("Bow") || mode.equals("All");
      boolean pearlEnabled = mode.equals("Pearl") || mode.equals("All");
      if (stack.method_31574(class_1802.field_8399) && crossbowEnabled) {
         return class_1764.method_7781(stack);
      } else {
         return stack.method_31574(class_1802.field_8102) && mc.field_1724.method_6115() && bowEnabled
            ? true
            : stack.method_31574(class_1802.field_8634) && pearlEnabled;
      }
   }

   private static float smoothTowards(float current, float target, float deltaTime, float speed) {
      return current + (target - current) * (1.0F - (float)Math.exp(-speed * deltaTime));
   }

   private static float angleDifference(float fromAngle, float toAngle) {
      return ((toAngle - fromAngle) % 360.0F + 540.0F) % 360.0F - 180.0F;
   }

   private void rebuildPaths(class_1799 stack, String mode) {
      this.paths.clear();
      boolean crossbowEnabled = mode.equals("Bows") || mode.equals("Crossbow") || mode.equals("All");
      boolean bowEnabled = mode.equals("Bows") || mode.equals("Bow") || mode.equals("All");
      boolean pearlEnabled = mode.equals("Pearl") || mode.equals("All");
      if (stack.method_31574(class_1802.field_8399) && crossbowEnabled) {
         if (!class_1764.method_7781(stack)) {
            return;
         }

         stack.method_7909();
         if (class_1890.method_8225(
               (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_9108.method_58273()).get())
                  .method_10223(class_1893.field_9108.method_29177())
                  .get(),
               stack
            )
            > 0) {
            this.paths.add(this.simulateArrowPath(MULTISHOT_ANGLES[0], class_1802.field_8107.method_7854(), stack));
            this.paths.add(this.simulateArrowPath(MULTISHOT_ANGLES[1], class_1802.field_8107.method_7854(), stack));
            this.paths.add(this.simulateArrowPath(MULTISHOT_ANGLES[2], class_1802.field_8107.method_7854(), stack));
         } else {
            this.paths.add(this.simulateArrowPath(0.0F, class_1802.field_8107.method_7854(), stack));
         }
      } else if (stack.method_31574(class_1802.field_8102) && mc.field_1724.method_6115() && bowEnabled) {
         this.paths.add(this.simulateArrowPath(0.0F, class_1802.field_8107.method_7854(), stack));
      } else if (stack.method_31574(class_1802.field_8634) && pearlEnabled) {
         this.paths.add(this.simulatePearlPath());
      }
   }

   private void renderPath(Render3DEvent event, TrajectoryPath path) {
      ArrayList points = path.points();
      if (points.size() > 1) {
         Color beamColor = this.color.getValue();
         long now = System.currentTimeMillis();
         this.drawBeam(event, points, beamColor, now);
         this.drawImpactMarker(event, (class_243)points.get(points.size() - 1), beamColor, path.landed(), now);
      }
   }

   private void drawBeam(Render3DEvent event, ArrayList points, Color beamColor, long now) {
      int lastIndex = points.size() - 1;
      int segmentCount = Math.min(28, lastIndex);

      for (int segment = 0; segment < segmentCount; segment++) {
         int segmentAlpha = Math.round(255.0F - (segmentCount == 1 ? 0.0F : (float)segment / (segmentCount - 1)) * 175.0F);
         ShapeRenderer.drawPath(event.context, event.renderer, sliceSegment(points, segment, segmentCount, lastIndex), this.withFade(beamColor, segmentAlpha));
      }

      int pulseHead = (int)((float)(now % 1200L) / 1200.0F * segmentCount);

      for (int trail = 0; trail < 4; trail++) {
         int pulseSegment = pulseHead - trail;
         if (pulseSegment >= 0 && pulseSegment < segmentCount) {
            ShapeRenderer.drawPath(
               event.context, event.renderer, sliceSegment(points, pulseSegment, segmentCount, lastIndex), this.withFade(beamColor, 255 - trail * 55)
            );
         }
      }
   }

   private static ArrayList sliceSegment(ArrayList points, int segmentIndex, int segmentCount, int lastIndex) {
      int startIndex = segmentIndex * lastIndex / segmentCount;
      int endIndex = (segmentIndex + 1) * lastIndex / segmentCount;
      ArrayList slice = new ArrayList(endIndex - startIndex + 1);

      for (int pointIndex = startIndex; pointIndex <= endIndex; pointIndex++) {
         slice.add((class_243)points.get(pointIndex));
      }

      return slice;
   }

   private void drawImpactMarker(Render3DEvent event, class_243 landingPos, Color ringColor, boolean landed, long now) {
      float posX = (float)landingPos.field_1352;
      float posY = (float)landingPos.field_1351;
      float posZ = (float)landingPos.field_1350;
      long pulsePeriod = landed ? 700L : 1500L;
      float discRadius = (landed ? 0.45F : 0.25F)
         + 0.1F * (0.5F * (1.0F + (float)Math.sin((float)(now % pulsePeriod) / (float)pulsePeriod * (float) (Math.PI * 2))));
      Color solidColor = this.withFade(ringColor, 255);
      ShapeRenderer.drawDisc(event.context, event.renderer, posX, posY, posZ, discRadius, solidColor, this.withFade(ringColor, 0));
      ShapeRenderer.drawGlowRing(event.context, event.renderer, posX, posY, posZ, discRadius + 0.08F, 0.02F, 0.06F, solidColor, this.withFade(ringColor, 60));
      if (landed) {
         float ripplePhase = (float)(now % 500L) / 500.0F;
         float rippleRadius = 0.3F + ripplePhase * 0.9F;
         float rippleFade = 1.0F - ripplePhase;
         ShapeRenderer.drawGlowRing(
            event.context,
            event.renderer,
            posX,
            posY,
            posZ,
            rippleRadius,
            0.02F,
            0.05F,
            this.withFade(ringColor, Math.round(255.0F * rippleFade)),
            this.withFade(ringColor, Math.round(60.0F * rippleFade))
         );
      }
   }

   private Color withFade(Color baseColor, int alpha) {
      return new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), class_3532.method_15340(Math.round(alpha * this.fadeAlpha), 0, 255));
   }

   private TrajectoryPath simulatePearlPath() {
      ArrayList points = new ArrayList();
      class_746 player = mc.field_1724;
      class_243 renderPos = Render2D.getInterpolatedPos(mc.field_1724);
      class_243 originalPos = PositionUtil.getPlayerPos();
      player.method_5814(renderPos.field_1352, renderPos.field_1351, renderPos.field_1350);

      try {
         TrajectoriesSimulatedPearl pearl = new TrajectoriesSimulatedPearl(mc.field_1687, player, class_1802.field_8634.method_7854());
         pearl.method_24919(player, this.smoothPitch, this.smoothYaw, 0.0F, 1.5F, 1.0F);
         int steps = 0;

         while (!pearl.landed && steps++ < 1000) {
            points.add(PositionUtil.getEntityPos(pearl));
            pearl.method_5773();
         }
      } finally {
         player.method_33574(originalPos);
      }

      for (int var10 = 0; var10 < points.size() - 1; var10++) {
         class_243 point = (class_243)points.get(var10);
         points.set(var10, new class_243(point.field_1352, point.field_1351 - 0.1F, point.field_1350));
      }

      return new TrajectoryPath(points, true);
   }

   private TrajectoryPath simulateArrowPath(float angleOffset, class_1799 arrowStack, class_1799 weaponStack) {
      ArrayList points = new ArrayList();
      class_1792 weapon = weaponStack.method_7909();
      class_746 player = mc.field_1724;
      class_243 renderPos = Render2D.getInterpolatedPos(mc.field_1724);
      class_243 originalPos = PositionUtil.getPlayerPos();
      float originalPitch = player.method_36455();
      float originalYaw = player.method_36454();

      boolean hitEntity;
      try {
         player.method_5814(renderPos.field_1352, renderPos.field_1351, renderPos.field_1350);
         player.method_36457(this.smoothPitch);
         player.method_36456(this.smoothYaw);
         SimulatedBowArrow arrow = new SimulatedBowArrow(class_1299.field_6122, player, mc.field_1687, arrowStack);
         if (weapon instanceof class_1764) {
            class_243 axis = player.method_18864(1.0F);
            Quaternionf rotation = new Quaternionf().setAngleAxis(angleOffset * (float) (Math.PI / 180.0), axis.field_1352, axis.field_1351, axis.field_1350);
            Vector3f direction = player.method_5828(1.0F).method_46409().rotate(rotation);
            arrow.method_7485(direction.x(), direction.y(), direction.z(), 3.15F, 1.0F);
         } else {
            arrow.method_24919(player, this.smoothPitch, this.smoothYaw, 0.0F, class_1753.method_7722(mc.field_1724.method_6048()) * 3.0F, 1.0F);
         }

         arrow.inFlight = true;
         int steps = 0;

         while (arrow.inFlight && steps++ < 1000) {
            points.add(PositionUtil.getEntityPos(arrow));
            arrow.method_5773();
         }

         hitEntity = arrow.hitEntity;
      } finally {
         player.method_33574(originalPos);
         player.method_36457(originalPitch);
         player.method_36456(originalYaw);
      }

      for (int var19 = 0; var19 < points.size() - 1; var19++) {
         class_243 point = (class_243)points.get(var19);
         points.set(var19, new class_243(point.field_1352, point.field_1351 - 0.1F, point.field_1350));
      }

      return new TrajectoryPath(points, hitEntity);
   }
}
