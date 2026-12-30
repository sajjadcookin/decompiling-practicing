package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AntiBotQueryEvent;
import dev.zprestige.prestige.event.BotCheckEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.render.MinecraftAccess;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public class BotFilter implements MinecraftAccess {
   private final Set validatedPlayers = new HashSet();
   private final Map validityCache = new IdentityHashMap();

   public BotFilter() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.validityCache.clear();
      if (!this.validatedPlayers.isEmpty()) {
         this.validatedPlayers.removeIf(player -> !((class_1297)player).method_5805() || ((class_1297)player).method_31481());
      }
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.validatedPlayers.clear();
   }

   public void markValidated(class_1657 player) {
      this.validatedPlayers.add(player);
   }

   public Set getValidatedPlayers() {
      return this.validatedPlayers;
   }

   public boolean isValidTarget(class_1297 entity) {
      if (entity == mc.field_1724) {
         return false;
      } else {
         Boolean cached = (Boolean)this.validityCache.get(entity);
         if (cached != null) {
            return cached;
         } else {
            boolean valid = this.checkValidTarget(entity);
            this.validityCache.put(entity, valid);
            return valid;
         }
      }
   }

   private boolean checkValidTarget(class_1297 entity) {
      if (!(entity instanceof class_1657)) {
         return true;
      } else if (!Prestige.eventBus.hasListeners(AntiBotQueryEvent.class)) {
         return true;
      } else if (!new AntiBotQueryEvent().post()) {
         return true;
      } else {
         return Prestige.eventBus.hasListeners(BotCheckEvent.class) && new BotCheckEvent((class_1657)entity).post()
            ? false
            : this.validatedPlayers.contains(entity) && entity.method_5805();
      }
   }
}
