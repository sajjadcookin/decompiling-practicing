package dev.zprestige.prestige.module.misc;

import com.mojang.authlib.GameProfile;
import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.TextSetting;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.LabelTextEvent;
import dev.zprestige.prestige.event.SkinTexturesEvent;
import dev.zprestige.prestige.event.TextReplaceEvent;
import dev.zprestige.prestige.social.MojangApi;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_3545;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_8685;
import net.minecraft.class_1297.class_5529;

public class EnemyFaker extends Module {
   private TextSetting fakeName;
   private TextSetting gamemode;
   private EnumSetting tier;
   private BoolSetting update;
   private class_8685 fakeSkin = null;
   private class_1657 target;

   public EnemyFaker() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onSkinTextures(SkinTexturesEvent event) {
      if (this.target != null
         && this.fakeSkin != null
         && event.getPlayerName() != null
         && event.getSkinTextures() != null
         && !this.fakeName.getValue().isEmpty()
         && mc.method_1562() != null
         && mc.method_1562().method_2871(this.target.method_5667()) != null
         && mc.method_1562().method_2871(this.target.method_5667()).method_2966() != null
         && event.getPlayerName().equals(PositionUtil.getProfileName(mc.method_1562().method_2871(this.target.method_5667()).method_2966()))) {
         event.setSkinTextures(this.fakeSkin);
         event.cancel();
      }
   }

   @Subscribe
   public void onLabelText(LabelTextEvent event) {
      if (this.target != null && event.getEntity().equals(this.target)) {
         class_5250 iconText = class_2561.method_43470(String.valueOf(this.getGamemodeIcon().method_15442()));
         class_5250 tierText = class_2561.method_43470(this.tier.getValue().toString())
            .method_27694(style -> style.method_36139(getTierColor(this.tier.getValue().toString())));
         class_5250 separatorText = class_2561.method_43470(" | ").method_27694(style -> style.method_10977(class_124.field_1080));
         class_5250 nameText = class_2561.method_43470(this.fakeName.getValue().toString()).method_27694(style -> style.method_27706(class_124.field_1068));
         if (this.fakeName.getValue().isEmpty()) {
            nameText = class_2561.method_43470(event.getEntity().method_5477().getString()).method_27694(style -> style.method_27706(class_124.field_1068));
         }

         event.setText(
            (this.tier.getValue().equals("None") ? class_2561.method_43473() : iconText.method_10852(tierText).method_10852(separatorText))
               .method_10852(nameText)
         );
         event.cancel();
      }
   }

   @Subscribe
   public void onTextReplace(TextReplaceEvent event) {
      if (this.target != null && !this.fakeName.getValue().isEmpty() && event.getText().contains(this.target.method_5477().getString())) {
         event.setTarget(this.target.method_5477().getString());
         event.setText(this.fakeName.getValue().toString());
         event.cancel();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         for (class_1657 player : new ArrayList(mc.field_1687.method_18456())) {
            if (!player.equals(mc.field_1724) && (player.method_29504() || !player.method_5805())) {
               mc.field_1687.method_2945(player.method_5628(), class_5529.field_26999);
            }
         }

         this.target = findClosestEnemy();
         if (this.update.getValue()) {
            this.update.setValue(false);
            if (!this.fakeName.getValue().isEmpty()) {
               String requestedName = this.fakeName.getValue().toString();
               Thread lookup = new Thread(() -> {
                  UUID uuid = MojangApi.fetchUuid(requestedName);
                  GameProfile profile = uuid == null ? null : MojangApi.fetchProfile(uuid);
                  if (profile != null) {
                     mc.execute(() -> this.applyFakeSkin(profile, requestedName));
                  }
               }, "Prestige-SkinLookup");
               lookup.setDaemon(true);
               lookup.start();
            }
         }
      } else {
         this.target = null;
      }
   }

   private void applyFakeSkin(GameProfile profile, String requestedName) {
      if (this.isEnabled()) {
         CompletableFuture skinFuture = mc.method_1582().method_52863(profile);
         skinFuture.thenAccept(skinResult -> {
            if (((Optional)skinResult).isPresent()) {
               this.fakeSkin = (class_8685)((Optional)skinResult).get();
               if (mc.field_1724 != null) {
                  mc.field_1724.method_7353(class_2561.method_30163("Fake skin updated to: " + requestedName), false);
               }
            } else if (mc.field_1724 != null) {
               mc.field_1724.method_7353(class_2561.method_30163("Failed to fetch skin for: " + requestedName), false);
            }
         });
      }
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.fakeSkin = null;
   }

   public static class_1657 findClosestEnemy() {
      class_1657 closest = null;
      if (mc.field_1687 != null && mc.field_1724 != null) {
         for (class_1657 player : new ArrayList(mc.field_1687.method_18456())) {
            if (!player.equals(mc.field_1724)
               && !Prestige.friendManager.isFriend(player.method_5477().getString())
               && player.method_5477().getString().length() >= 3
               && Prestige.botFilter.isValidTarget(player)
               && (closest == null || mc.field_1724.method_5858(player) < mc.field_1724.method_5858(closest))) {
               closest = player;
            }
         }

         return closest;
      } else {
         return null;
      }
   }

   private static int getTierColor(String tierName) {
      return switch (tierName) {
         case "HT1" -> 15252026;
         case "LT1" -> 14005077;
         case "HT2" -> 12899303;
         case "LT2" -> 10528690;
         case "HT3" -> 16293722;
         case "LT3" -> 13007682;
         case "HT4" -> 8483994;
         case "LT4" -> 6642553;
         case "HT5" -> 9405096;
         case "LT5" -> 6642553;
         default -> 13882323;
      };
   }

   private class_3545 getGamemodeIcon() {
      String var1 = this.gamemode.getValue().toLowerCase();

      return switch (var1) {
         case "axe" -> new class_3545('\ue701', class_5251.method_27718(class_124.field_1060));
         case "mace" -> new class_3545('\ue702', class_5251.method_27718(class_124.field_1080));
         case "nethop", "neth_pot" -> new class_3545('\ue703', class_5251.method_27717(8211008));
         case "pot" -> new class_3545('\ue704', class_5251.method_27717(16711680));
         case "smp" -> new class_3545('\ue705', class_5251.method_27717(15518533));
         case "sword" -> new class_3545('\ue706', class_5251.method_27717(10812912));
         case "uhc" -> new class_3545('\ue707', class_5251.method_27718(class_124.field_1061));
         case "vanilla" -> new class_3545('\ue708', class_5251.method_27718(class_124.field_1076));
         case "bed" -> new class_3545('\ue801', class_5251.method_27717(16711680));
         case "bow" -> new class_3545('\ue802', class_5251.method_27717(6700304));
         case "creeper" -> new class_3545('\ue803', class_5251.method_27718(class_124.field_1060));
         case "debuff" -> new class_3545('\ue804', class_5251.method_27718(class_124.field_1063));
         case "dia_crystal" -> new class_3545('\ue805', class_5251.method_27718(class_124.field_1075));
         case "dia_smp" -> new class_3545('\ue806', class_5251.method_27717(9201291));
         case "elytra" -> new class_3545('\ue807', class_5251.method_27717(9276849));
         case "manhunt" -> new class_3545('\ue808', class_5251.method_27718(class_124.field_1061));
         case "minecart" -> new class_3545('\ue809', class_5251.method_27718(class_124.field_1080));
         case "og_vanilla" -> new class_3545('\ue810', class_5251.method_27718(class_124.field_1065));
         case "speed" -> new class_3545('\ue811', class_5251.method_27717(4434385));
         case "trident" -> new class_3545('\ue812', class_5251.method_27717(5741452));
         default -> new class_3545('•', class_5251.method_27718(class_124.field_1068));
      };
   }
}
