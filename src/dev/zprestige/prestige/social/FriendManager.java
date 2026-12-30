package dev.zprestige.prestige.social;

import dev.zprestige.prestige.annotation.Chainable;
import dev.zprestige.prestige.module.misc.Teams;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.class_310;
import net.minecraft.class_640;

public class FriendManager {
   private final Set friends = new LinkedHashSet();
   private final Set enemies = new LinkedHashSet();

   @Chainable
   public void addFriend(String name) {
      this.friends.add(name);
   }

   @Chainable
   public void removeFriend(String name) {
      this.friends.remove(name);
   }

   public boolean isFriend(String name) {
      return Teams.isTeammate(name) ? true : this.friends.contains(name);
   }

   @Chainable
   public List getFriends() {
      return new ArrayList(this.friends);
   }

   public List getEnemies() {
      return new ArrayList(this.enemies);
   }

   @Chainable
   public List getNonFriendPlayerNames() {
      if (class_310.method_1551().method_1562() == null) {
         return new ArrayList();
      } else {
         ArrayList names = new ArrayList();

         for (class_640 entry : Objects.requireNonNull(class_310.method_1551().method_1562()).method_2880()) {
            if (entry.method_2966() != null
               && PositionUtil.getProfileName(entry.method_2966()) != null
               && class_310.method_1551().field_1724 != null
               && class_310.method_1551().field_1724.method_5667() != null
               && !entry.method_2966().id().equals(class_310.method_1551().field_1724.method_5667())) {
               String playerName = PositionUtil.getProfileName(entry.method_2966());
               if (!this.isFriend(playerName)) {
                  names.add(playerName);
               }
            }
         }

         return names;
      }
   }
}
