package net.lenni0451.classtransform.mappings.dynamic;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import org.objectweb.asm.tree.ClassNode;

public class TargetRemapper implements IDynamicRemapper {
   @Override
   public RemapType dynamicRemap(
      AMapper mapper,
      Class<?> annotation,
      Map<String, Object> values,
      Method remappedMethod,
      TransformerManager transformerManager,
      ClassNode target,
      ClassNode transformer
   ) {
      String injectionTargetName = (String)values.get("value");
      Optional<IInjectionTarget> injectionTarget = transformerManager.getInjectionTarget(injectionTargetName);
      return !injectionTarget.isPresent()
         ? RemapType.MEMBER
         : injectionTarget.get().dynamicRemap(mapper, annotation, values, remappedMethod, transformerManager, target, transformer);
   }
}
