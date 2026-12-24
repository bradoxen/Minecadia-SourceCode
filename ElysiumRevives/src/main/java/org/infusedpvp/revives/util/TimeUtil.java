package org.infusedpvp.revives.util;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeUtil {
   public static final long MINUTE;
   private static final ThreadLocal<StringBuilder> mmssBuilder;

   public static long parseTime(String input) {
      if (!input.equals("0") && !input.equals("") && !input.equalsIgnoreCase("0s")) {
         String[] lifeMatch = new String[]{"w", "d", "h", "m", "s"};
         long[] lifeInterval = new long[]{TimeUnit.DAYS.toMillis(7L), TimeUnit.DAYS.toMillis(1L), TimeUnit.HOURS.toMillis(1L), TimeUnit.MINUTES.toMillis(1L), TimeUnit.SECONDS.toMillis(1L)};
         long millis = -1L;

         for(int i = 0; i < lifeMatch.length; ++i) {
            Matcher matcher = Pattern.compile("([0-9]+)" + lifeMatch[i]).matcher(input);

            while(matcher.find()) {
               long matched = Long.parseLong(matcher.group(1));
               if (matched >= 0L) {
                  if (millis == -1L) {
                     millis = 0L;
                  }

                  millis += matched * lifeInterval[i];
               }
            }
         }

         return millis;
      } else {
         return 0L;
      }
   }

   public static String formatDetailed(long input) {
      return input != -1L && input != Long.MAX_VALUE ? formatDetailed(input, TimeUnit.MILLISECONDS) : "Permanent";
   }

   public static String formatDetailed(long input, TimeUnit timeUnit) {
      if (input == -1L) {
         return "Permanent";
      } else {
         long secs = timeUnit.toSeconds(input);
         if (secs == 0L) {
            return "0 seconds";
         } else {
            long remainder = secs % 86400L;
            long days = secs / 86400L;
            long hours = remainder / 3600L;
            long minutes = remainder / 60L - hours * 60L;
            long seconds = remainder % 3600L - minutes * 60L;
            String fDays = days > 0L ? " " + days + " day" + (days > 1L ? "s" : "") : "";
            String fHours = hours > 0L ? " " + hours + " hour" + (hours > 1L ? "s" : "") : "";
            String fMinutes = minutes > 0L ? " " + minutes + " minute" + (minutes > 1L ? "s" : "") : "";
            String fSeconds = seconds > 0L ? " " + seconds + " second" + (seconds > 1L ? "s" : "") : "";
            return (fDays + fHours + fMinutes + fSeconds).trim();
         }
      }
   }

   public static String formatTimeAgo(long input) {
      return formatTimeAgo(input, TimeUnit.MILLISECONDS);
   }

   public static String formatTimeAgo(long input, TimeUnit timeUnit) {
      long time = System.currentTimeMillis() - timeUnit.toMillis(input);
      if (time >= TimeUnit.DAYS.toMillis(365L)) {
         time /= TimeUnit.DAYS.toMillis(365L);
         return time + " year" + (time == 1L ? "" : "s") + " ago";
      } else if (time >= TimeUnit.DAYS.toMillis(30L)) {
         time /= TimeUnit.DAYS.toMillis(30L);
         return time + " month" + (time == 1L ? "" : "s") + " ago";
      } else if (time >= TimeUnit.DAYS.toMillis(1L)) {
         time /= TimeUnit.DAYS.toMillis(1L);
         return time + " day" + (time == 1L ? "" : "s") + " ago";
      } else if (time >= TimeUnit.HOURS.toMillis(1L)) {
         time /= TimeUnit.HOURS.toMillis(1L);
         return time + " hour" + (time == 1L ? "" : "s") + " ago";
      } else if (time >= TimeUnit.MINUTES.toMillis(1L)) {
         time /= TimeUnit.MINUTES.toMillis(1L);
         return time + " minute" + (time == 1L ? "" : "s") + " ago";
      } else if (time >= TimeUnit.SECONDS.toMillis(1L)) {
         time /= TimeUnit.SECONDS.toMillis(1L);
         return time + " second" + (time == 1L ? "" : "s") + " ago";
      } else {
         return "now";
      }
   }

   public static String formatHHMMSS(long input) {
      return formatHHMMSS(input, false, TimeUnit.MILLISECONDS);
   }

   public static String formatHHMMSS(long input, TimeUnit timeUnit) {
      return formatHHMMSS(input, false, timeUnit);
   }

   public static String formatHHMMSS(long input, boolean millis) {
      return formatHHMMSS(input, millis, TimeUnit.MILLISECONDS);
   }

   public static String formatHHMMSS(long input, boolean displayMillis, TimeUnit timeUnit) {
      long secs = timeUnit.toSeconds(input);
      long seconds;
      long minutesCount;
      long minutes;
      if (displayMillis && secs < MINUTE) {
         seconds = timeUnit.toMillis(input);
         minutesCount = seconds % 1000L;
         seconds -= minutesCount;
         minutes = seconds / 1000L;
         return minutes + "." + minutesCount / 100L + "s";
      } else {
         seconds = secs % 60L;
         secs -= seconds;
         minutesCount = secs / 60L;
         minutes = minutesCount % 60L;
         minutesCount -= minutes;
         long hours = minutesCount / 60L;
         StringBuilder result = (StringBuilder)mmssBuilder.get();
         result.setLength(0);
         if (hours > 0L) {
            if (hours < 10L) {
               result.append("0");
            }

            result.append(hours);
            result.append(":");
         }

         if (minutes < 10L) {
            result.append("0");
         }

         result.append(minutes);
         result.append(":");
         if (seconds < 10L) {
            result.append("0");
         }

         result.append(seconds);
         return result.toString();
      }
   }

   public static String formatTimeShort(long input) {
      return input == -1L ? "Permanent" : formatTimeShort(input, TimeUnit.MILLISECONDS);
   }

   public static String formatTimeShort(long input, TimeUnit timeUnit) {
      if (input == -1L) {
         return "Permanent";
      } else {
         long secs = timeUnit.toSeconds(input);
         if (secs == 0L) {
            return "0s";
         } else {
            long remainder = secs % 86400L;
            long days = secs / 86400L;
            long hours = remainder / 3600L;
            long minutes = remainder / 60L - hours * 60L;
            long seconds = remainder % 3600L - minutes * 60L;
            String fDays = days > 0L ? " " + days + "d" : "";
            String fHours = hours > 0L ? " " + hours + "h" : "";
            String fMinutes = minutes > 0L ? " " + minutes + "m" : "";
            String fSeconds = seconds > 0L ? " " + seconds + "s" : "";
            return (fDays + fHours + fMinutes + fSeconds).trim();
         }
      }
   }

   public static String formatDate(long input) {
      return formatDate(input, true, TimeZone.getTimeZone("America/New_York"));
   }

   public static String formatDate(long input, boolean time) {
      return formatDate(input, time, TimeZone.getTimeZone("America/New_York"));
   }

   public static String formatDate(long input, TimeZone timeZone) {
      return formatDate(input, true, timeZone);
   }

   public static String formatDate(long input, boolean time, TimeZone timeZone) {
      if (input == -1L) {
         return "Permanent";
      } else {
         DateFormat formatter = new SimpleDateFormat("MM/dd/yy" + (time ? " hh:mm:ss a" : "") + " z");
         formatter.setTimeZone(timeZone);
         return formatter.format(input);
      }
   }

   static {
      MINUTE = TimeUnit.MINUTES.toSeconds(1L);
      mmssBuilder = ThreadLocal.withInitial(StringBuilder::new);
   }
}
