package net.lenni0451.classtransform.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import net.lenni0451.classtransform.mappings.dynamic.TargetRemapper;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.PARAMETER})
public @interface CTarget {
   String value();

   @AnnotationRemap(
      value = RemapType.DYNAMIC,
      dynamicRemapper = TargetRemapper.class
   )
   String target() default "";

   CTarget.Shift shift() default CTarget.Shift.BEFORE;

   int ordinal() default -1;

   boolean optional() default false;

   public static enum Shift {
      BEFORE,
      AFTER;
   }
}
