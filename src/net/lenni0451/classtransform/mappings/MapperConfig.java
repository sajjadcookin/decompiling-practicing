package net.lenni0451.classtransform.mappings;

import net.lenni0451.classtransform.utils.FailStrategy;

public class MapperConfig {
   protected boolean fillSuperMappings = false;
   protected FailStrategy superMappingsFailStrategy;
   protected boolean remapTransformer = false;

   public static MapperConfig create() {
      return new MapperConfig();
   }

   private MapperConfig() {
   }

   public MapperConfig fillSuperMappings(boolean fillSuperMappings) {
      return this.fillSuperMappings(fillSuperMappings, FailStrategy.CONTINUE);
   }

   public MapperConfig fillSuperMappings(boolean fillSuperMappings, FailStrategy superMappingsFailStrategy) {
      this.fillSuperMappings = fillSuperMappings;
      this.superMappingsFailStrategy = superMappingsFailStrategy;
      return this;
   }

   public MapperConfig remapTransformer(boolean remapTransformer) {
      this.remapTransformer = remapTransformer;
      return this;
   }

   public void setFillSuperMappings(boolean fillSuperMappings) {
      this.fillSuperMappings = fillSuperMappings;
   }
}
