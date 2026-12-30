package dev.zprestige.prestige.event;

import java.awt.Color;
import net.minecraft.class_243;

public class ShieldRenderSettingsEvent extends Event {
   public boolean enabled;
   public boolean overlay;
   public boolean renderSelf;
   public class_243 offset;
   public class_243 scale;
   public String renderMode;
   public Color defaultColor;
   public Color brokenColor;
}
