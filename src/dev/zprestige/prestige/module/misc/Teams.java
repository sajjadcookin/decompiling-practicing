package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.class_1657;

public class Teams extends Module {
   private static volatile Set teammates = new HashSet();

   public Teams() {
      Bootstrap.pre(this);
   }

   public static boolean isTeammate(String playerName) {
      for (class_1657 teammate : teammates) {
         if (teammate.method_5477().getString().equals(playerName)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onEnable() {
      teammates = new HashSet();
   }

   @Override
   public void onDisable() {
      teammates = new HashSet();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         HashSet currentTeammates = new HashSet();

         for (class_1657 player : mc.field_1687.method_18456()) {
            if (player != mc.field_1724 && this.sharesTeamColor(player)) {
               currentTeammates.add(player);
            }
         }

         teammates = currentTeammates;
      } else {
         teammates = new HashSet();
      }
   }

   private boolean sharesTeamColor(class_1657 player) {
      boolean[] sameColor = new boolean[]{false};
      player.method_5476()
         .method_30937()
         .accept(
            (index, style, codePoint) -> {
               mc.field_1724
                  .method_5476()
                  .method_30937()
                  .accept(
                     (selfIndex, selfStyle, selfCodePoint) -> {
                        if (selfStyle != null
                           && selfStyle.method_10973() != null
                           && style.method_10973() != null
                           && style.method_10973().equals(selfStyle.method_10973())) {
                           sameColor[0] = true;
                        }

                        return false;
                     }
                  );
               return false;
            }
         );
      return sameColor[0];
   }
}
