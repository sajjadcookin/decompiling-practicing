package net.lenni0451.classtransform.transformer;

import java.util.List;
import net.lenni0451.classtransform.transformer.impl.CInlineAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.general.SyntheticMethodGeneralHandler;

public enum HandlerPosition {
   PRE(SyntheticMethodGeneralHandler.class, HandlerPosition.InsertPosition.AFTER),
   POST(CInlineAnnotationHandler.class, HandlerPosition.InsertPosition.BEFORE);

   private final Class<? extends AnnotationHandler> target;
   private final HandlerPosition.InsertPosition insertPosition;

   private HandlerPosition(final Class<? extends AnnotationHandler> target, final HandlerPosition.InsertPosition insertPosition) {
      this.target = target;
      this.insertPosition = insertPosition;
   }

   public void add(List<AnnotationHandler> handler, AnnotationHandler newHandler) {
      for (int i = 0; i < handler.size(); i++) {
         if (handler.get(i).getClass().equals(this.target)) {
            if (HandlerPosition.InsertPosition.BEFORE.equals(this.insertPosition)) {
               handler.add(i, newHandler);
            } else if (HandlerPosition.InsertPosition.AFTER.equals(this.insertPosition)) {
               handler.add(i + 1, newHandler);
            }

            return;
         }
      }

      throw new RuntimeException("Unable to find target handler '" + this.target.getName() + "'");
   }

   private static enum InsertPosition {
      BEFORE,
      AFTER;
   }
}
