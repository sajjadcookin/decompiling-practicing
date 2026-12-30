package net.lenni0451.classtransform.annotations;

import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

public @interface CStub {
   @AnnotationRemap(RemapType.MEMBER)
   String value();

   CStub.Access access() default CStub.Access.AUTO;

   boolean memberValidation() default true;

   public static enum Access {
      AUTO,
      STATIC,
      NON_STATIC;
   }
}
