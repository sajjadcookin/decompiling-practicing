package net.lenni0451.classtransform.utils.log;

import java.util.Arrays;
import net.lenni0451.classtransform.utils.log.impl.SysoutLogger;

public class Logger {
   public static final String NAME = "ClassTransform";
   public static ILogger LOGGER = new SysoutLogger();

   public static void info(String message, Object... args) {
      LOGGER.info(message, args);
   }

   public static void warn(String message, Object... args) {
      LOGGER.warn(message, args);
   }

   public static void error(String message, Object... args) {
      LOGGER.error(message, args);
   }

   public static Logger.MessageArgs resolve(Object[] args) {
      Logger.MessageArgs messageArgs = new Logger.MessageArgs();
      if (args.length > 0 && args[args.length - 1] instanceof Throwable) {
         messageArgs.exception = (Throwable)args[args.length - 1];
         messageArgs.args = Arrays.copyOfRange(args, 0, args.length - 1);
      } else {
         messageArgs.args = args;
      }

      return messageArgs;
   }

   public static class MessageArgs {
      private Object[] args;
      private Throwable exception;

      public Object[] getArgs() {
         return this.args;
      }

      public Throwable getException() {
         return this.exception;
      }

      public boolean hasException() {
         return this.exception != null;
      }
   }
}
