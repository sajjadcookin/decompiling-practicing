package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1657;
import net.minecraft.class_3966;

public class MiddleClickFriend extends Module {
   private boolean middleClickHandled = false;

   public MiddleClickFriend() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1755 == null) {
         if (!mc.field_1729.method_35707()) {
            this.middleClickHandled = false;
         }

         if (!this.middleClickHandled && mc.field_1729.method_35707() && mc.field_1765 instanceof class_3966 entityHit) {
            if (entityHit.method_17782() instanceof class_1657) {
               String playerName = ((class_1657)entityHit.method_17782()).method_5477().getString();
               if (Prestige.friendManager.isFriend(playerName)) {
                  Prestige.friendManager.removeFriend(playerName);
                  ModuleNotificationsElement.postNotification(this, "Removed friend: " + playerName, NotificationType.INFO);
               } else {
                  Prestige.friendManager.addFriend(playerName);
                  ModuleNotificationsElement.postNotification(this, "Added friend: " + playerName, NotificationType.INFO);
               }
            }

            this.middleClickHandled = true;
         }
      }
   }
}
