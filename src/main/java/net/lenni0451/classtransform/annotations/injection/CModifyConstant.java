package net.lenni0451.classtransform.annotations.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface CModifyConstant {
   @AnnotationRemap(
      value = RemapType.SHORT_MEMBER,
      allowClassPrefix = true
   )
   String[] method();

   int ordinal() default -1;

   @AnnotationRemap(RemapType.ANNOTATION)
   CSlice slice() default @CSlice;

   boolean optional() default false;

   boolean nullValue() default false;

   int intValue() default 0;

   long longValue() default 0L;

   float floatValue() default 0.0F;

   double doubleValue() default 0.0;

   String stringValue() default "";

   Class<?> typeValue() default Object.class;
}
