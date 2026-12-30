package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.ExplosionDamageKey;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.math.Vec3dMutator;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.world.DifficultySwitchMap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RaycastContextAccessor;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1280;
import net.minecraft.class_1282;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_1934;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_8103;
import net.minecraft.class_9274;
import net.minecraft.class_9304;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class ExplosionDamageCalculator implements MinecraftAccess {
   private final class_243 scratchPos = new class_243(0.0, 0.0, 0.0);
   private class_3959 raycastContext;
   private volatile long cacheTime = Long.MIN_VALUE;
   private final ConcurrentHashMap damageCache = new ConcurrentHashMap();
   private static final ThreadLocal ENCHANTMENT_BUFFER = ThreadLocal.withInitial(Object2IntOpenHashMap::new);
   private static final long NO_CACHE_TIME = Long.MIN_VALUE;

   public ExplosionDamageCalculator() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.raycastContext = new class_3959(null, null, class_3960.field_17558, class_242.field_1347, mc.field_1724);
   }

   public double getCrystalDamage(class_1309 target, class_243 crystalPos) {
      return this.getCrystalDamage(target, crystalPos, false, null, false);
   }

   public double getCrystalDamage(class_1309 target, class_243 crystalPos, boolean predictMotion, class_2338 obsidianPos, boolean ignoreTerrain) {
      if (mc.field_1687 != null && mc.field_1724 != null && mc.method_1562() != null) {
         long worldTime = mc.field_1687.method_75260();
         if (worldTime != this.cacheTime) {
            this.damageCache.clear();
            this.cacheTime = worldTime;
         }

         ExplosionDamageKey cacheKey = new ExplosionDamageKey(
            target, crystalPos.field_1352, crystalPos.field_1351, crystalPos.field_1350, predictMotion, obsidianPos, ignoreTerrain
         );
         Double cached = (Double)this.damageCache.get(cacheKey);
         if (cached != null) {
            return cached;
         } else {
            double damage = this.computeCrystalDamage(target, crystalPos, predictMotion, obsidianPos, ignoreTerrain);
            this.damageCache.put(cacheKey, damage);
            return damage;
         }
      } else {
         return 0.0;
      }
   }

   private double computeCrystalDamage(class_1309 target, class_243 crystalPos, boolean predictMotion, class_2338 obsidianPos, boolean ignoreTerrain) {
      if (target instanceof class_1657
         && mc.method_1562().method_2871(target.method_5667()) != null
         && mc.method_1562().method_2871(target.method_5667()).method_2958() == class_1934.field_9220) {
         return 0.0;
      } else {
         class_243 targetPos = PositionUtil.getEntityPos(target);
         new Vec3dMutator(this.scratchPos).set(targetPos.field_1352, targetPos.field_1351, targetPos.field_1350);
         if (predictMotion) {
            new Vec3dMutator(this.scratchPos)
               .set(
                  this.scratchPos.field_1352 + target.method_18798().field_1352,
                  this.scratchPos.field_1351 + target.method_18798().field_1351,
                  this.scratchPos.field_1350 + target.method_18798().field_1350
               );
         }

         double distance = Math.sqrt(this.scratchPos.method_1025(crystalPos));
         if (distance > 12.0) {
            return 0.0;
         } else {
            double exposure = this.getExposure(crystalPos, target, predictMotion, this.raycastContext, obsidianPos, ignoreTerrain, null, null, null);
            double impact = (1.0 - distance / 12.0) * exposure;
            double damage = (impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0;
            damage = this.scaleByDifficulty(damage);
            damage = class_1280.method_5496(
               target,
               (float)damage,
               mc.field_1687.method_48963().method_48807(null),
               target.method_6096(),
               (float)target.method_5996(class_5134.field_23725).method_6194()
            );
            damage = this.applyResistance(target, damage);
            damage = applyProtectionEnchantments(target, damage, mc.field_1687.method_48963().method_48807(null));
            return damage < 0.0 ? 0.0 : damage;
         }
      }
   }

   public double getCrystalDamageAt(class_1309 target, class_243 crystalPos, class_243 predictedPos, class_2338 obsidianPos) {
      if (target instanceof class_1657
         && mc.method_1562().method_2871(target.method_5667()) != null
         && mc.method_1562().method_2871(target.method_5667()).method_2958() == class_1934.field_9220) {
         return 0.0;
      } else {
         new Vec3dMutator(this.scratchPos).set(predictedPos.field_1352, predictedPos.field_1351, predictedPos.field_1350);
         double distance = Math.sqrt(this.scratchPos.method_1025(crystalPos));
         if (distance > 12.0) {
            return 0.0;
         } else {
            double exposure = this.getExposureWithOffset(
               crystalPos, target, predictedPos.method_1020(PositionUtil.getEntityPos(target)), this.raycastContext, obsidianPos, false, null, null, null
            );
            double impact = (1.0 - distance / 12.0) * exposure;
            double damage = (impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0;
            damage = this.scaleByDifficulty(damage);
            damage = class_1280.method_5496(
               target,
               (float)damage,
               mc.field_1687.method_48963().method_48807(null),
               target.method_6096(),
               (float)target.method_5996(class_5134.field_23725).method_6194()
            );
            damage = this.applyResistance(target, damage);
            damage = applyProtectionEnchantments(target, damage, mc.field_1687.method_48963().method_48807(null));
            return damage < 0.0 ? 0.0 : damage;
         }
      }
   }

   private double computeAnchorDamage(class_1309 target, class_243 anchorPos, class_2338 anchorBlockPos, class_2338 placedBlockPos, class_2680 placedBlockState) {
      if (target instanceof class_1657 && ((class_1657)target).method_31549().field_7477) {
         return 0.0;
      } else {
         double distance = Math.sqrt(target.method_5707(anchorPos));
         if (distance > 10.0) {
            return 0.0;
         } else {
            double exposure = this.getExposure(anchorPos, target, false, this.raycastContext, null, false, anchorBlockPos, placedBlockPos, placedBlockState);
            double impact = (1.0 - distance / 10.0) * exposure;
            double damage = (impact * impact + impact) / 2.0 * 7.0 * 10.0 + 1.0;
            damage = this.scaleByDifficulty(damage);
            damage = this.applyResistance(target, damage);
            damage = class_1280.method_5496(
               target,
               (float)damage,
               mc.field_1687.method_48963().method_48807(null),
               target.method_6096(),
               (float)target.method_5996(class_5134.field_23725).method_6194()
            );
            damage = applyProtectionEnchantments(target, damage, mc.field_1687.method_48963().method_48807(null));
            return damage < 0.0 ? 0.0 : damage;
         }
      }
   }

   public double getTntCartDamage(class_1309 target, class_243 cartPos, double cartSpeed) {
      return this.computeTntCartDamage(target, cartPos, cartSpeed, null, null, null);
   }

   public double getTntCartDamage(
      class_1309 target, class_243 cartPos, double cartSpeed, class_2338 obsidianPos, class_2338 placedBlockPos, class_2680 placedBlockState
   ) {
      return this.computeTntCartDamage(target, cartPos, cartSpeed, obsidianPos, placedBlockPos, placedBlockState);
   }

   private double computeTntCartDamage(
      class_1309 target, class_243 cartPos, double cartSpeed, class_2338 obsidianPos, class_2338 placedBlockPos, class_2680 placedBlockState
   ) {
      if (target instanceof class_1657 && ((class_1657)target).method_31549().field_7477) {
         return 0.0;
      } else {
         double power = 4.0 + 1.5 * Math.min(cartSpeed, 5.0);
         double distance = Math.sqrt(target.method_5707(cartPos));
         if (distance > power * 2.0) {
            return 0.0;
         } else {
            double exposure = this.getExposure(cartPos, target, false, this.raycastContext, obsidianPos, false, null, placedBlockPos, placedBlockState);
            double impact = (1.0 - distance / (power * 2.0)) * exposure;
            double damage = (impact * impact + impact) / 2.0 * 7.0 * (power * 2.0) + 1.0;
            damage = this.scaleByDifficulty(damage);
            damage = this.applyResistance(target, damage);
            damage = class_1280.method_5496(
               target,
               (float)damage,
               mc.field_1687.method_48963().method_48807(null),
               target.method_6096(),
               (float)target.method_5996(class_5134.field_23725).method_6194()
            );
            damage = applyProtectionEnchantments(target, damage, mc.field_1687.method_48963().method_48807(null));
            return damage < 0.0 ? 0.0 : damage;
         }
      }
   }

   private static double applyProtectionEnchantments(class_1309 target, double damage, class_1282 source) {
      if (source.method_48789(class_8103.field_42242)) {
         return damage;
      } else {
         int protectionFactor = 0;
         Object2IntMap enchantments = (Object2IntMap)ENCHANTMENT_BUFFER.get();

         for (class_1304 slot : class_9274.field_49224) {
            collectEnchantments(target.method_6118(slot), enchantments);
            int protection = getEnchantmentLevel(enchantments, class_1893.field_9111);
            if (protection > 0) {
               protectionFactor += protection;
            }

            int fireProtection = getEnchantmentLevel(enchantments, class_1893.field_9095);
            if (fireProtection > 0 && source.method_48789(class_8103.field_42246)) {
               protectionFactor += 2 * fireProtection;
            }

            int blastProtection = getEnchantmentLevel(enchantments, class_1893.field_9107);
            if (blastProtection > 0 && source.method_48789(class_8103.field_42249)) {
               protectionFactor += 2 * blastProtection;
            }

            int projectileProtection = getEnchantmentLevel(enchantments, class_1893.field_9096);
            if (projectileProtection > 0 && source.method_48789(class_8103.field_42247)) {
               protectionFactor += 2 * projectileProtection;
            }

            int featherFalling = getEnchantmentLevel(enchantments, class_1893.field_9129);
            if (featherFalling > 0 && source.method_48789(class_8103.field_42250)) {
               protectionFactor += 3 * featherFalling;
            }
         }

         return class_1280.method_5497((float)damage, protectionFactor);
      }
   }

   public static void collectEnchantments(class_1799 stack, Object2IntMap enchantments) {
      enchantments.clear();
      if (!stack.method_7960()) {
         for (Entry entry : stack.method_7909() == class_1802.field_8598
            ? ((class_9304)stack.method_58695(class_9334.field_49643, class_9304.field_49385)).method_57539()
            : stack.method_58657().method_57539()) {
            enchantments.put((class_6880)entry.getKey(), entry.getIntValue());
         }
      }
   }

   public static int getEnchantmentLevel(Object2IntMap enchantments, class_5321 enchantmentKey) {
      for (Entry entry : Object2IntMaps.fastIterable(enchantments)) {
         if (((class_6880)entry.getKey()).method_40225(enchantmentKey)) {
            return entry.getIntValue();
         }
      }

      return 0;
   }

   public double getAnchorDamage(class_1309 target, class_243 anchorPos) {
      return this.computeAnchorDamage(target, anchorPos, class_2338.method_49638(anchorPos), null, null);
   }

   public double getAnchorDamage(class_1309 target, class_243 anchorPos, class_2338 placedBlockPos, class_2680 placedBlockState) {
      return this.computeAnchorDamage(target, anchorPos, class_2338.method_49638(anchorPos), placedBlockPos, placedBlockState);
   }

   private double scaleByDifficulty(double damage) {
      return switch (DifficultySwitchMap.CASE_BY_ORDINAL[mc.field_1687.method_8407().ordinal()]) {
         case 1 -> 0.0;
         case 2 -> Math.min(damage / 2.0 + 1.0, damage);
         case 3 -> damage * 3.0 / 2.0;
         default -> damage;
      };
   }

   private double applyResistance(class_1309 target, double damage) {
      double reduced = damage;
      if (target.method_6059(class_1294.field_5907)) {
         reduced = damage * (1.0 - (target.method_6112(class_1294.field_5907).method_5578() + 1) * 0.2);
      }

      return reduced < 0.0 ? 0.0 : reduced;
   }

   private double getExposure(
      class_243 source,
      class_1297 entity,
      boolean predictMotion,
      class_3959 context,
      class_2338 obsidianPos,
      boolean ignoreTerrain,
      class_2338 airPos,
      class_2338 placedBlockPos,
      class_2680 placedBlockState
   ) {
      return this.getExposureWithOffset(
         source, entity, predictMotion ? entity.method_18798() : null, context, obsidianPos, ignoreTerrain, airPos, placedBlockPos, placedBlockState
      );
   }

   private double getExposureWithOffset(
      class_243 source,
      class_1297 entity,
      class_243 boxOffset,
      class_3959 context,
      class_2338 obsidianPos,
      boolean ignoreTerrain,
      class_2338 airPos,
      class_2338 placedBlockPos,
      class_2680 placedBlockState
   ) {
      if (context == null) {
         context = this.raycastContext = new class_3959(null, null, class_3960.field_17558, class_242.field_1347, mc.field_1724);
      }

      class_238 box = entity.method_5829();
      if (boxOffset != null) {
         box = box.method_989(boxOffset.field_1352, boxOffset.field_1351, boxOffset.field_1350);
      }

      double stepX = 1.0 / ((box.field_1320 - box.field_1323) * 2.0 + 1.0);
      double stepY = 1.0 / ((box.field_1325 - box.field_1322) * 2.0 + 1.0);
      double stepZ = 1.0 / ((box.field_1324 - box.field_1321) * 2.0 + 1.0);
      double offsetX = (1.0 - Math.floor(1.0 / stepX) * stepX) / 2.0;
      double offsetZ = (1.0 - Math.floor(1.0 / stepZ) * stepZ) / 2.0;
      if (stepX >= 0.0 && stepY >= 0.0 && stepZ >= 0.0) {
         int unobstructed = 0;
         int samples = 0;
         Vec3dMutator sampleSetter = new Vec3dMutator(this.scratchPos);
         RaycastContextAccessor contextSetter = new RaycastContextAccessor(context);

         for (double fracX = 0.0; fracX <= 1.0; fracX += stepX) {
            for (double fracY = 0.0; fracY <= 1.0; fracY += stepY) {
               for (double fracZ = 0.0; fracZ <= 1.0; fracZ += stepZ) {
                  sampleSetter.set(
                     class_3532.method_16436(fracX, box.field_1323, box.field_1320) + offsetX,
                     class_3532.method_16436(fracY, box.field_1322, box.field_1325),
                     class_3532.method_16436(fracZ, box.field_1321, box.field_1324) + offsetZ
                  );
                  contextSetter.setAll(this.scratchPos, source, class_3960.field_17558, class_242.field_1348, entity);
                  if (this.raycastWithOverrides(context, obsidianPos, ignoreTerrain, airPos, placedBlockPos, placedBlockState).method_17783()
                     == class_240.field_1333) {
                     unobstructed++;
                  }

                  samples++;
               }
            }
         }

         return (double)unobstructed / samples;
      } else {
         return 0.0;
      }
   }

   private class_3965 raycastWithOverrides(
      class_3959 context, class_2338 obsidianPos, boolean ignoreTerrain, class_2338 airPos, class_2338 placedBlockPos, class_2680 placedBlockState
   ) {
      return (class_3965)class_1922.method_17744(
         context.method_17750(),
         context.method_17747(),
         context,
         (ctx, blockPos) -> {
            class_2680 state;
            if (airPos != null && blockPos.equals(airPos)) {
               state = class_2246.field_10124.method_9564();
            } else if (placedBlockPos != null && blockPos.equals(placedBlockPos)) {
               state = placedBlockState;
            } else if (blockPos.equals(obsidianPos)) {
               state = class_2246.field_10540.method_9564();
            } else {
               state = mc.field_1687.method_8320(blockPos);
               if (state.method_26204().method_9520() < 600.0F && ignoreTerrain) {
                  state = class_2246.field_10124.method_9564();
               }
            }

            class_243 start = ctx.method_17750();
            class_243 end = ctx.method_17747();
            class_265 shape = ctx.method_17748(state, mc.field_1687, blockPos);
            class_3965 blockHit = mc.field_1687.method_17745(start, end, blockPos, shape, state);
            class_3965 emptyHit = class_259.method_1073().method_1092(start, end, blockPos);
            return (blockHit == null ? Double.MAX_VALUE : ctx.method_17750().method_1025(blockHit.method_17784()))
                  <= (emptyHit == null ? Double.MAX_VALUE : ctx.method_17750().method_1025(emptyHit.method_17784()))
               ? blockHit
               : emptyHit;
         },
         missCtx -> {
            class_243 delta = missCtx.method_17750().method_1020(missCtx.method_17747());
            return class_3965.method_17778(
               missCtx.method_17747(),
               class_2350.method_10142(delta.field_1352, delta.field_1351, delta.field_1350),
               class_2338.method_49638(missCtx.method_17747())
            );
         }
      );
   }
}
