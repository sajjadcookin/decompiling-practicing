package net.lenni0451.classtransform.mappings.impl;

import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.MapperConfig;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;

public class RawMapper extends AMapper {
   private final MapRemapper remapper;

   public RawMapper(MapperConfig config, MapRemapper remapper) {
      super(config);
      this.remapper = remapper;
   }

   @Override
   protected void init() {
      super.remapper.copy(this.remapper);
   }
}
