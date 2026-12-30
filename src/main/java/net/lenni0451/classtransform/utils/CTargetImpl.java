package net.lenni0451.classtransform.utils;

import java.lang.annotation.Annotation;
import net.lenni0451.classtransform.annotations.CTarget;

public class CTargetImpl {
   public static CTarget invoke(String methodDeclaration, int ordinal) {
      return of("INVOKE", methodDeclaration, CTarget.Shift.AFTER, ordinal, false);
   }

   public static CTarget getfield(String fieldDeclaration, int ordinal) {
      return of("GETFIELD", fieldDeclaration, CTarget.Shift.AFTER, ordinal, false);
   }

   public static CTarget putfield(String fieldDeclaration, int ordinal) {
      return of("PUTFIELD", fieldDeclaration, CTarget.Shift.AFTER, ordinal, false);
   }

   public static CTarget of(String value, String target, CTarget.Shift shift, int ordinal, boolean optional) {
      return new CTarget() {
         @Override
         public Class<? extends Annotation> annotationType() {
            return CTarget.class;
         }

         @Override
         public String value() {
            return value;
         }

         @Override
         public String target() {
            return target;
         }

         @Override
         public CTarget.Shift shift() {
            return shift;
         }

         @Override
         public int ordinal() {
            return ordinal;
         }

         @Override
         public boolean optional() {
            return optional;
         }
      };
   }
}
