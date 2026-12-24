package org.infusedpvp.enchants.util;

import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.infusedpvp.commons.utils.StringUtil;

public class LogUtil {
  public static Logger LOGGER = Bukkit.getLogger();
  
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


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */