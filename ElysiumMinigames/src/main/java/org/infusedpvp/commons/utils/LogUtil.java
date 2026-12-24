package org.infusedpvp.commons.utils;

import org.infusedpvp.commons.CommonsPlugin;

public class LogUtil {
   public static final java.util.logging.Logger LOGGER = CommonsPlugin.getInstance().getLogger();

   public static void info(String message, Object... arguments) {
      LOGGER.info(StringUtil.format(message, arguments));
   }

   public static void warning(String message, Object... arguments) {
      LOGGER.warning(StringUtil.format(message, arguments));
   }

   public static void error(String message, Object... arguments) {
      LOGGER.severe(StringUtil.format(message, arguments));
   }
}
