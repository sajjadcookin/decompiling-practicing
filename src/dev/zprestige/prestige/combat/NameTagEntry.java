package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class NameTagEntry {
   public String name;
   public Color nameColor;
   public int pops;
   public String popText;
   public float healthRatio;
   public float displayedHealthRatio;
   public Color healthColor;
   public String healthText;
   public float nameWidth;
   public float popTextWidth;
   public float healthTextWidth;
   public List items = new ArrayList();
   public List enchantLabels = new ArrayList();

   public NameTagEntry() {
      Bootstrap.pre(this);
   }
}
