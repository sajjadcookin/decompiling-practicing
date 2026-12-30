package net.lenni0451.classtransform.annotations.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.FillType;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface CASM {
   @AnnotationRemap(
      value = RemapType.SHORT_MEMBER,
      fill = FillType.KEEP_EMPTY
   )
   String[] value() default {};

   CASM.Shift shift() default CASM.Shift.TOP;

   public static enum Shift {
      TOP,
      BOTTOM;
   }
}
