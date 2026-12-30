package net.lenni0451.classtransform.annotations.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.FIELD})
public @interface CRecordComponent {
   boolean addRecordComponent() default true;

   boolean addConstructor() default true;

   boolean addGetter() default true;

   boolean addToString() default true;

   boolean addEquals() default true;

   boolean addHashCode() default true;
}
