package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.TextSetting;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.DimensionChunkKey;
import dev.zprestige.prestige.event.BlockStateUpdateEvent;
import dev.zprestige.prestige.event.ChunkDataEvent;
import dev.zprestige.prestige.event.FrustumSetupEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.LoadedChunkIterator;
import dev.zprestige.prestige.world.OreDefinition;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2791;
import net.minecraft.class_2806;
import net.minecraft.class_2826;
import net.minecraft.class_2919;
import net.minecraft.class_3532;
import net.minecraft.class_4604;
import net.minecraft.class_5321;
import net.minecraft.class_5742;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_2919.class_6675;
import net.minecraft.class_3124.class_5876;

public class OreSimulation extends Module {
   private MultiSetting ores;
   private TextSetting seed;
   private IntSetting chunks;
   public Map chunkOres = new ConcurrentHashMap();
   private long parsedSeed;
   private boolean seedLoaded;
   private Map oresByBiome;
   private class_5321 cachedDimension;
   private class_638 cachedWorld;
   private class_4604 frustum;
   private long lastPrune;

   public OreSimulation() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (mc.field_1724 != null && this.seedLoaded && this.ensureWorldReady()) {
         int centerChunkX = mc.field_1724.method_31476().field_9181;
         int centerChunkZ = mc.field_1724.method_31476().field_9180;
         int radius = this.chunks.getValue();
         this.pruneUnloadedChunks();

         for (int ring = 0; ring <= radius; ring++) {
            for (int chunkX = -ring + centerChunkX; chunkX <= ring + centerChunkX; chunkX++) {
               this.renderChunk(event, chunkX, centerChunkZ + ring - radius);
            }

            for (int mirroredChunkX = -ring + 1 + centerChunkX; mirroredChunkX < ring + centerChunkX; mirroredChunkX++) {
               this.renderChunk(event, mirroredChunkX, centerChunkZ - ring + radius + 1);
            }
         }
      }
   }

   private void pruneUnloadedChunks() {
      long now = System.currentTimeMillis();
      class_638 world = mc.field_1687;
      if (world != null && now - this.lastPrune >= 5000L) {
         this.lastPrune = now;
         class_5321 dimension = world.method_27983();
         this.chunkOres
            .keySet()
            .removeIf(
               key -> {
                  DimensionChunkKey chunkKey = (DimensionChunkKey)key;
                  return !chunkKey.dimension().equals(dimension)
                     || world.method_8402(
                           class_1923.method_8325(chunkKey.chunkPos()), class_1923.method_8332(chunkKey.chunkPos()), class_2806.field_12803, false
                        )
                        == null;
               }
            );
      }
   }

   private void renderChunk(Render3DEvent event, int chunkX, int chunkZ) {
      if (this.frustum == null || this.frustum.method_23093(new class_238(chunkX << 4, -64.0, chunkZ << 4, (chunkX << 4) + 16, 320.0, (chunkZ << 4) + 16))) {
         class_638 world = mc.field_1687;
         if (world != null) {
            DimensionChunkKey chunkKey = new DimensionChunkKey(world.method_27983(), class_1923.method_8331(chunkX, chunkZ));
            if (this.chunkOres.containsKey(chunkKey)) {
               Map oreMap = (Map)this.chunkOres.get(chunkKey);

               for (Entry entry : oreMap.entrySet()) {
                  if (this.ores.isSelected(((OreDefinition)entry.getKey()).name)) {
                     for (class_243 pos : (Set)entry.getValue()) {
                        ShapeRenderer.drawBoxOutline(
                           event.context,
                           event.renderer,
                           (float)pos.field_1352,
                           (float)pos.field_1351,
                           (float)pos.field_1350,
                           (float)(pos.field_1352 + 1.0),
                           (float)(pos.field_1351 + 1.0),
                           (float)(pos.field_1350 + 1.0),
                           ((OreDefinition)entry.getKey()).color
                        );
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onFrustumSetup(FrustumSetupEvent event) {
      this.frustum = event.getFrustum();
   }

   @Subscribe
   public void onBlockStateUpdate(BlockStateUpdateEvent event) {
      if (!event.getState().method_26225() && mc.field_1687 != null) {
         DimensionChunkKey chunkKey = new DimensionChunkKey(mc.field_1687.method_27983(), class_1923.method_37232(event.getPos()));
         if (this.chunkOres.containsKey(chunkKey)) {
            class_243 blockVec = class_243.method_24954(event.getPos());

            for (Set positions : ((Map)this.chunkOres.get(chunkKey)).values()) {
               positions.remove(blockVec);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (this.seed.getValue().isEmpty()) {
         mc.field_1724.method_7353(class_2561.method_30163("Please set a seed"), false);
         this.toggle();
      } else {
         this.loadSeed();
      }
   }

   @Override
   public void onDisable() {
      this.chunkOres.clear();
      this.oresByBiome = null;
      this.cachedDimension = null;
      this.cachedWorld = null;
      this.seedLoaded = false;
   }

   private void simulateLoadedChunks() {
      if (mc.field_1724 != null) {
         for (class_2791 chunk : getLoadedChunks(false)) {
            this.simulateChunk(chunk);
         }
      }
   }

   public static Iterable getLoadedChunks(boolean requireLoadedNeighbours) {
      return () -> new LoadedChunkIterator(requireLoadedNeighbours);
   }

   private void loadSeed() {
      long parsed;
      try {
         parsed = Long.parseLong(this.seed.getValue().toString());
      } catch (NumberFormatException var4) {
         this.seedLoaded = false;
         this.chunkOres.clear();
         this.oresByBiome = null;
         this.cachedDimension = null;
         this.cachedWorld = null;
         Prestige.notificationManager.addNotification("Ore Simulation", "Invalid seed!", 6000L, NotificationType.ERROR);
         return;
      }

      this.parsedSeed = parsed;
      this.seedLoaded = true;
      this.cachedDimension = null;
      this.cachedWorld = null;
      this.ensureWorldReady();
   }

   private boolean ensureWorldReady() {
      class_638 world = mc.field_1687;
      if (this.seedLoaded && world != null) {
         class_5321 dimension = world.method_27983();
         if (world == this.cachedWorld && dimension.equals(this.cachedDimension) && this.oresByBiome != null) {
            return true;
         } else {
            Map biomeOres = OreDefinition.getOresByBiome(dimension.method_29177().method_12832());
            if (biomeOres != null && !biomeOres.isEmpty()) {
               this.oresByBiome = biomeOres;
               this.cachedDimension = dimension;
               this.cachedWorld = world;
               this.chunkOres.clear();
               this.simulateLoadedChunks();
               return true;
            } else {
               Prestige.notificationManager.addNotification("Ore Simulation", "No ores registered for this dimension", 6000L, NotificationType.ERROR);
               this.toggle();
               return false;
            }
         }
      } else {
         return false;
      }
   }

   @Subscribe
   public void onChunkData(ChunkDataEvent event) {
      if (this.ensureWorldReady()) {
         this.simulateChunk(event.getChunk());
      }
   }

   private void simulateChunk(class_2791 chunk) {
      class_638 world = mc.field_1687;
      if (world != null && world == this.cachedWorld && this.seedLoaded && this.oresByBiome != null && world.method_27983().equals(this.cachedDimension)) {
         class_1923 chunkPos = chunk.method_12004();
         DimensionChunkKey chunkKey = new DimensionChunkKey(world.method_27983(), chunkPos.method_8324());
         if (!this.chunkOres.containsKey(chunkKey)) {
            HashSet biomeKeys = new HashSet();
            class_1923.method_19280(chunkPos, 1).forEach(neighborPos -> {
               class_2791 neighborChunk = world.method_8402(neighborPos.field_9181, neighborPos.field_9180, class_2806.field_12794, false);
               if (neighborChunk != null) {
                  for (class_2826 section : neighborChunk.method_12006()) {
                     section.method_38294().method_39793(biomeEntry -> biomeKeys.add(biomeEntry.method_40230().get()));
                  }
               }
            });
            Set candidateOres = biomeKeys.stream().flatMap(biomeKey -> this.getOresForBiome((class_5321)biomeKey).stream()).collect(Collectors.toSet());
            int chunkBlockX = chunkPos.field_9181 << 4;
            int chunkBlockZ = chunkPos.field_9180 << 4;
            class_2919 random = new class_2919(class_6675.field_35143.method_39006(0L));
            long populationSeed = random.method_12661(this.parsedSeed, chunkBlockX, chunkBlockZ);
            HashMap oresInChunk = new HashMap();

            for (OreDefinition ore : candidateOres) {
               HashSet positions = new HashSet();
               random.method_12664(populationSeed, ore.index, ore.step);
               int count = ore.count.method_35008(random);

               for (int attempt = 0; attempt < count; attempt++) {
                  if (ore.rarity == 1.0F || !(random.method_43057() >= 1.0F / ore.rarity)) {
                     int oreX = random.method_43048(16) + chunkBlockX;
                     int oreZ = random.method_43048(16) + chunkBlockZ;
                     int oreY = ore.heightProvider.method_35391(random, ore.heightContext);
                     class_2338 origin = new class_2338(oreX, oreY, oreZ);
                     class_5321 originBiome = (class_5321)chunk.method_16359(
                           class_5742.method_33100(oreX), class_5742.method_33100(oreY), class_5742.method_33100(oreZ)
                        )
                        .method_40230()
                        .get();
                     if (this.getOresForBiome(originBiome).contains(ore)) {
                        if (ore.scattered) {
                           positions.addAll(this.generateScatteredOre(world, random, origin, ore));
                        } else {
                           positions.addAll(this.generateVein(world, random, origin, ore));
                        }
                     }
                  }
               }

               if (!positions.isEmpty()) {
                  oresInChunk.put(ore, positions);
               }
            }

            this.chunkOres.put(chunkKey, oresInChunk);
         }
      }
   }

   private List getOresForBiome(class_5321 biome) {
      return this.oresByBiome == null ? Collections.emptyList() : this.oresByBiome.getOrDefault(biome, Collections.emptyList());
   }

   private ArrayList generateVein(class_638 world, class_2919 random, class_2338 origin, OreDefinition ore) {
      int veinSize = ore.size;
      float angle = random.method_43057() * (float) Math.PI;
      float halfLength = veinSize / 8.0F;
      int maxRadius = class_3532.method_15386((veinSize / 16.0F * 2.0F + 1.0F) / 2.0F);
      double startX = origin.method_10263() + Math.sin(angle) * halfLength;
      double endX = origin.method_10263() - Math.sin(angle) * halfLength;
      double startZ = origin.method_10260() + Math.cos(angle) * halfLength;
      double endZ = origin.method_10260() - Math.cos(angle) * halfLength;
      double startY = origin.method_10264() + random.method_43048(3) - 2;
      double endY = origin.method_10264() + random.method_43048(3) - 2;
      int minX = origin.method_10263() - class_3532.method_15386(halfLength) - maxRadius;
      int minY = origin.method_10264() - 2 - maxRadius;
      int minZ = origin.method_10260() - class_3532.method_15386(halfLength) - maxRadius;
      int horizontalSize = 2 * (class_3532.method_15386(halfLength) + maxRadius);
      int verticalSize = 2 * (2 + maxRadius);

      for (int columnX = minX; columnX <= minX + horizontalSize; columnX++) {
         for (int columnZ = minZ; columnZ <= minZ + horizontalSize; columnZ++) {
            if (minY <= world.method_8624(class_2903.field_13197, columnX, columnZ)) {
               return this.generateVeinPart(
                  world, random, veinSize, startX, endX, startZ, endZ, startY, endY, minX, minY, minZ, horizontalSize, verticalSize, ore
               );
            }
         }
      }

      return new ArrayList();
   }

   private ArrayList generateVeinPart(
      class_638 world,
      class_2919 random,
      int veinSize,
      double startX,
      double endX,
      double startZ,
      double endZ,
      double startY,
      double endY,
      int minX,
      int minY,
      int minZ,
      int horizontalSize,
      int verticalSize,
      OreDefinition ore
   ) {
      BitSet visited = new BitSet(horizontalSize * verticalSize * horizontalSize);
      class_2339 mutablePos = new class_2339();
      double[] spheres = new double[veinSize * 4];
      ArrayList positions = new ArrayList();

      for (int sphereIndex = 0; sphereIndex < veinSize; sphereIndex++) {
         float progress = (float)sphereIndex / veinSize;
         double sphereX = class_3532.method_16436(progress, startX, endX);
         double sphereY = class_3532.method_16436(progress, startY, endY);
         double sphereZ = class_3532.method_16436(progress, startZ, endZ);
         double randomScale = random.method_43058() * veinSize / 16.0;
         double sphereRadius = ((class_3532.method_15374((float) Math.PI * progress) + 1.0F) * randomScale + 1.0) / 2.0;
         spheres[sphereIndex * 4] = sphereX;
         spheres[sphereIndex * 4 + 1] = sphereY;
         spheres[sphereIndex * 4 + 2] = sphereZ;
         spheres[sphereIndex * 4 + 3] = sphereRadius;
      }

      for (int firstIndex = 0; firstIndex < veinSize - 1; firstIndex++) {
         if (!(spheres[firstIndex * 4 + 3] <= 0.0)) {
            for (int secondIndex = firstIndex + 1; secondIndex < veinSize; secondIndex++) {
               if (!(spheres[secondIndex * 4 + 3] <= 0.0)) {
                  double deltaX = spheres[firstIndex * 4] - spheres[secondIndex * 4];
                  double deltaY = spheres[firstIndex * 4 + 1] - spheres[secondIndex * 4 + 1];
                  double deltaZ = spheres[firstIndex * 4 + 2] - spheres[secondIndex * 4 + 2];
                  double deltaRadius = spheres[firstIndex * 4 + 3] - spheres[secondIndex * 4 + 3];
                  if (deltaRadius * deltaRadius > deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ) {
                     if (deltaRadius > 0.0) {
                        spheres[secondIndex * 4 + 3] = -1.0;
                     } else {
                        spheres[firstIndex * 4 + 3] = -1.0;
                     }
                  }
               }
            }
         }
      }

      for (int index = 0; index < veinSize; index++) {
         double radius = spheres[index * 4 + 3];
         if (!(radius < 0.0)) {
            double centerX = spheres[index * 4];
            double centerY = spheres[index * 4 + 1];
            double centerZ = spheres[index * 4 + 2];
            int fromX = Math.max(class_3532.method_15357(centerX - radius), minX);
            int fromY = Math.max(class_3532.method_15357(centerY - radius), minY);
            int fromZ = Math.max(class_3532.method_15357(centerZ - radius), minZ);
            int toX = Math.max(class_3532.method_15357(centerX + radius), fromX);
            int toY = Math.max(class_3532.method_15357(centerY + radius), fromY);
            int toZ = Math.max(class_3532.method_15357(centerZ + radius), fromZ);

            for (int blockX = fromX; blockX <= toX; blockX++) {
               double normX = (blockX + 0.5 - centerX) / radius;
               if (normX * normX < 1.0) {
                  for (int blockY = fromY; blockY <= toY; blockY++) {
                     double normY = (blockY + 0.5 - centerY) / radius;
                     if (normX * normX + normY * normY < 1.0) {
                        for (int blockZ = fromZ; blockZ <= toZ; blockZ++) {
                           double normZ = (blockZ + 0.5 - centerZ) / radius;
                           if (normX * normX + normY * normY + normZ * normZ < 1.0) {
                              int bitIndex = blockX - minX + (blockY - minY) * horizontalSize + (blockZ - minZ) * horizontalSize * verticalSize;
                              if (!visited.get(bitIndex)) {
                                 visited.set(bitIndex);
                                 mutablePos.method_10103(blockX, blockY, blockZ);
                                 if (blockY >= -64 && blockY < 320 && this.shouldPlaceOre(world, mutablePos, ore, random)) {
                                    positions.add(new class_243(blockX, blockY, blockZ));
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return positions;
   }

   private boolean shouldPlaceOre(class_638 world, class_2338 pos, OreDefinition ore, class_2919 random) {
      class_2680 state = world.method_8320(pos);

      for (class_5876 target : ore.targets) {
         if ((state.method_27852(target.field_29069.method_26204()) || target.field_29068.method_16768(state, random))
            && (this.shouldNotDiscard(random, ore.discardOnAirChance) || !this.isExposedToAir(world, pos))) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldNotDiscard(class_2919 random, float discardChance) {
      if (discardChance <= 0.0F) {
         return true;
      } else {
         return discardChance >= 1.0F ? false : random.method_43057() >= discardChance;
      }
   }

   private boolean isExposedToAir(class_638 world, class_2338 pos) {
      class_2350[] directions = class_2350.values();
      int directionCount = directions.length;

      for (int directionIndex = 0; directionIndex < directionCount; directionIndex++) {
         if (world.method_8320(pos.method_10093(directions[directionIndex])).method_26215()) {
            return true;
         }
      }

      return false;
   }

   private ArrayList generateScatteredOre(class_638 world, class_2919 random, class_2338 origin, OreDefinition ore) {
      ArrayList positions = new ArrayList();
      int attempts = random.method_43048(ore.size + 1);

      for (int attempt = 0; attempt < attempts; attempt++) {
         int spread = Math.min(attempt, 7);
         int oreX = this.getSpread(random, spread) + origin.method_10263();
         int oreY = this.getSpread(random, spread) + origin.method_10264();
         int oreZ = this.getSpread(random, spread) + origin.method_10260();
         if (this.shouldPlaceOre(world, new class_2338(oreX, oreY, oreZ), ore, random)) {
            positions.add(new class_243(oreX, oreY, oreZ));
         }
      }

      return positions;
   }

   private int getSpread(class_2919 random, int spread) {
      return Math.round((random.method_43057() - random.method_43057()) * spread);
   }
}
