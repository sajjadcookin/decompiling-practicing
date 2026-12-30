package dev.zprestige.prestige.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1959;
import net.minecraft.class_2975;
import net.minecraft.class_310;
import net.minecraft.class_3124;
import net.minecraft.class_5317;
import net.minecraft.class_5321;
import net.minecraft.class_5363;
import net.minecraft.class_5539;
import net.minecraft.class_5868;
import net.minecraft.class_5875;
import net.minecraft.class_6016;
import net.minecraft.class_6017;
import net.minecraft.class_6122;
import net.minecraft.class_6793;
import net.minecraft.class_6795;
import net.minecraft.class_6796;
import net.minecraft.class_6797;
import net.minecraft.class_6799;
import net.minecraft.class_6816;
import net.minecraft.class_6880;
import net.minecraft.class_6885;
import net.minecraft.class_7145;
import net.minecraft.class_7510;
import net.minecraft.class_7887;
import net.minecraft.class_7924;
import net.minecraft.class_7225.class_7226;
import net.minecraft.class_7225.class_7874;
import net.minecraft.class_7510.class_6827;

public class OreDefinition {
   public int step;
   public int index;
   public String name;
   public class_6017 count = class_6016.method_34998(1);
   public class_6122 heightProvider;
   public class_5868 heightContext;
   public float rarity = 1.0F;
   public float discardOnAirChance;
   public int size;
   public List targets = List.of();
   public Color color;
   public boolean scattered;

   public static Map getOresByBiome(String dimension) {
      class_7874 registries = class_7887.method_46817();
      class_7226 placedFeatures = registries.method_46762(class_7924.field_41245);
      Map dimensions = ((class_7145)registries.method_46762(class_7924.field_41250).method_46747(class_5317.field_25050).comp_349()).method_45546().comp_1014();

      Set biomes = (switch (dimension) {
         case "the_nether" -> (class_5363)dimensions.get(class_5363.field_25413);
         case "the_end" -> (class_5363)dimensions.get(class_5363.field_25414);
         default -> (class_5363)dimensions.get(class_5363.field_25412);
      }).comp_1013().method_12098().method_28443();
      List biomeList = biomes.stream().toList();
      List indexedFeatures = class_7510.method_44210(
         biomeList, biomeEntry -> ((class_1959)((class_6880)biomeEntry).comp_349()).method_30970().method_30983(), true
      );
      HashMap oresByFeature = new HashMap();
      class_5321 featureKey = class_6816.field_36070;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Coal", new Color(15, 15, 15));
      featureKey = class_6816.field_36069;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Coal", new Color(15, 15, 15));
      featureKey = class_6816.field_36072;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Iron", new Color(255, 255, 255));
      featureKey = class_6816.field_36073;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Iron", new Color(255, 255, 255));
      featureKey = class_6816.field_36071;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Iron", new Color(255, 255, 255));
      featureKey = class_6816.field_36075;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Gold", new Color(255, 255, 0));
      featureKey = class_6816.field_36076;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Gold", new Color(255, 255, 0));
      featureKey = class_6816.field_36074;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Gold", new Color(255, 255, 0));
      featureKey = class_6816.field_36056;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Gold", new Color(255, 255, 0));
      featureKey = class_6816.field_36054;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Gold", new Color(255, 255, 0));
      featureKey = class_6816.field_36077;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Redstone", new Color(255, 0, 0));
      featureKey = class_6816.field_36039;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Redstone", new Color(255, 0, 0));
      featureKey = class_6816.field_36040;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Diamond", new Color(0, 255, 255));
      featureKey = class_6816.field_36042;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Diamond", new Color(0, 255, 255));
      featureKey = class_6816.field_36041;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Diamond", new Color(0, 255, 255));
      featureKey = class_6816.field_45664;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Diamond", new Color(0, 255, 255));
      featureKey = class_6816.field_36043;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Lapis", new Color(0, 0, 200));
      featureKey = class_6816.field_36044;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Lapis", new Color(0, 0, 200));
      featureKey = class_6816.field_36049;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Copper", new Color(255, 120, 0));
      featureKey = class_6816.field_36050;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Copper", new Color(255, 120, 0));
      featureKey = class_6816.field_36046;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 6, "Emerald", new Color(0, 255, 0));
      featureKey = class_6816.field_36057;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Quartz", new Color(200, 200, 200));
      featureKey = class_6816.field_36055;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Quartz", new Color(200, 200, 200));
      featureKey = class_6816.field_36048;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Ancient Debris", new Color(200, 30, 255));
      featureKey = class_6816.field_36047;
      registerOre(oresByFeature, indexedFeatures, placedFeatures, featureKey, 7, "Ancient Debris", new Color(200, 30, 255));
      HashMap oresByBiome = new HashMap();
      biomeList.forEach(
         biome -> {
            oresByBiome.put((class_5321)((class_6880)biome).method_40230().get(), new ArrayList());
            ((class_1959)((class_6880)biome).comp_349())
               .method_30970()
               .method_30983()
               .stream()
               .flatMap(class_6885::method_40239)
               .<class_6796>map(class_6880::comp_349)
               .filter(oresByFeature::containsKey)
               .forEach(placedFeature -> ((List)oresByBiome.get(((class_6880)biome).method_40230().get())).add((OreDefinition)oresByFeature.get(placedFeature)));
         }
      );
      return oresByBiome;
   }

   private static void registerOre(
      Map oresByFeature, List indexedFeatures, class_7226 placedFeatures, class_5321 featureKey, int generationStep, String oreName, Color oreColor
   ) {
      class_6796 placedFeature = (class_6796)placedFeatures.method_46747(featureKey).comp_349();
      oresByFeature.put(
         placedFeature,
         new OreDefinition(
            placedFeature, generationStep, ((class_6827)indexedFeatures.get(generationStep)).comp_304().applyAsInt(placedFeature), oreName, oreColor
         )
      );
   }

   private OreDefinition(class_6796 placedFeature, int generationStep, int featureIndex, String oreName, Color oreColor) {
      this.step = generationStep;
      this.index = featureIndex;
      this.name = oreName;
      this.color = oreColor;
      this.heightContext = new class_5868(
         null, class_5539.method_39034(class_310.method_1551().field_1687.method_31607(), class_310.method_1551().field_1687.method_8597().comp_653())
      );

      for (class_6797 modifier : placedFeature.comp_335()) {
         if (modifier instanceof class_6793) {
            this.count = new CountPlacementModifierAccessor((class_6793)modifier).getCount();
         } else if (modifier instanceof class_6795) {
            this.heightProvider = new HeightRangePlacementModifierAccessor((class_6795)modifier).getHeight();
         } else if (modifier instanceof class_6799) {
            this.rarity = new RarityFilterPlacementModifierAccessor((class_6799)modifier).getChance();
         }
      }

      if (((class_2975)placedFeature.comp_334().comp_349()).comp_333() instanceof class_3124 oreConfig) {
         this.discardOnAirChance = oreConfig.field_29064;
         this.size = oreConfig.field_13723;
         this.targets = List.copyOf(oreConfig.field_29063);
         if (((class_2975)placedFeature.comp_334().comp_349()).comp_332() instanceof class_5875) {
            this.scattered = true;
         }
      } else {
         throw new IllegalStateException("config for " + placedFeature + "is not OreFeatureConfig.class");
      }
   }
}
