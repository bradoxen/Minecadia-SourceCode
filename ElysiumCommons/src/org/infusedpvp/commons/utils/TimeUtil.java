package org.infusedpvp.commons.utils;

import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeUtil {
    private static final Pattern periodPattern = Pattern.compile("([0-9]+)([hdwmy])");

    public TimeUtil() {
    }

    public static String getRemaining(int seconds, TimeFormat type) {
        if (seconds < 60) {
            switch (type) {
                case DAYS:
                case MINUTES:
                case HOURS:
                    return "0";
                case SECONDS:
                default:
                    return String.valueOf(seconds);
            }
        } else {
            int minutes = seconds / 60;
            int s = 60 * minutes;
            int secondsLeft = seconds - s;
            if (minutes < 60) {
                switch (type) {
                    case DAYS:
                        return "0";
                    case MINUTES:
                        return String.valueOf(minutes);
                    case HOURS:
                        return "0";
                    case SECONDS:
                        return String.valueOf(secondsLeft);
                    default:
                        return String.valueOf(seconds);
                }
            } else {
                int days;
                int inMins;
                int leftOver;
                if (minutes < 1440) {
                    days = minutes / 60;
                    inMins = 60 * days;
                    leftOver = minutes - inMins;
                    switch (type) {
                        case DAYS:
                            return "0";
                        case MINUTES:
                            return String.valueOf(leftOver);
                        case HOURS:
                            return String.valueOf(days);
                        case SECONDS:
                            return String.valueOf(secondsLeft);
                        default:
                            return String.valueOf(seconds);
                    }
                } else {
                    days = minutes / 1440;
                    inMins = 1440 * days;
                    leftOver = minutes - inMins;
                    if (leftOver < 60) {
                        switch (type) {
                            case DAYS:
                                return String.valueOf(days);
                            case MINUTES:
                                return String.valueOf(leftOver);
                            case HOURS:
                                return String.valueOf(0);
                            case SECONDS:
                                return String.valueOf(secondsLeft);
                            default:
                                return String.valueOf(seconds);
                        }
                    } else {
                        int hours = leftOver / 60;
                        int hoursInMins = 60 * hours;
                        int minsLeft = leftOver - hoursInMins;
                        switch (type) {
                            case DAYS:
                                return String.valueOf(days);
                            case MINUTES:
                                return String.valueOf(minsLeft);
                            case HOURS:
                                return String.valueOf(hours);
                            case SECONDS:
                                return String.valueOf(secondsLeft);
                            default:
                                return String.valueOf(seconds);
                        }
                    }
                }
            }
        }
    }

    public static String getTime(int seconds) {
        if (seconds < 60) {
            return seconds + "s";
        } else {
            int minutes = seconds / 60;
            int s = 60 * minutes;
            int secondsLeft = seconds - s;
            if (minutes < 60) {
                return secondsLeft > 0 ? minutes + "m " + secondsLeft + "s" : minutes + "m";
            } else {
                String time;
                int days;
                int inMins;
                int leftOver;
                if (minutes < 1440) {
                    days = minutes / 60;
                    time = days + "h";
                    inMins = 60 * days;
                    leftOver = minutes - inMins;
                    if (leftOver >= 1) {
                        time = time + " " + leftOver + "m";
                    }

                    if (secondsLeft > 0) {
                        time = time + " " + secondsLeft + "s";
                    }

                    return time;
                } else {
                    days = minutes / 1440;
                    time = days + "d";
                    inMins = 1440 * days;
                    leftOver = minutes - inMins;
                    if (leftOver >= 1) {
                        if (leftOver < 60) {
                            time = time + " " + leftOver + "m";
                        } else {
                            int hours = leftOver / 60;
                            time = time + " " + hours + "h";
                            int hoursInMins = 60 * hours;
                            int minsLeft = leftOver - hoursInMins;
                            time = time + " " + minsLeft + "m";
                        }
                    }

                    if (secondsLeft > 0) {
                        time = time + " " + secondsLeft + "s";
                    }

                    return time;
                }
            }
        }
    }

    public static String formatTime(int secs) {
        int remainder = secs % 86400;
        int days = secs / 86400;
        int hours = remainder / 3600;
        int minutes = remainder / 60 - hours * 60;
        int seconds = remainder % 3600 - minutes * 60;
        String fDays = days > 0 ? " " + days + " day" + (days > 1 ? "s" : "") : "";
        String fHours = hours > 0 ? " " + hours + " hour" + (hours > 1 ? "s" : "") : "";
        String fMinutes = minutes > 0 ? " " + minutes + " minute" + (minutes > 1 ? "s" : "") : "";
        String fSeconds = seconds > 0 ? " " + seconds + " second" + (seconds > 1 ? "s" : "") : "";
        String result = fDays + fHours + fMinutes + fSeconds;
        return result.isEmpty() ? "0 seconds" : result.substring(1);
    }

    public static String formatTime(long secs) {
        secs /= 1000L;
        long remainder = secs % 86400L;
        long days = secs / 86400L;
        long hours = remainder / 3600L;
        long minutes = remainder / 60L - hours * 60L;
        long seconds = remainder % 3600L - minutes * 60L;
        String fDays = days > 0L ? " " + days + " day" + (days > 1L ? "s" : "") : "";
        String fHours = hours > 0L ? " " + hours + " hour" + (hours > 1L ? "s" : "") : "";
        String fMinutes = minutes > 0L ? " " + minutes + " minute" + (minutes > 1L ? "s" : "") : "";
        String fSeconds = seconds > 0L ? " " + seconds + " second" + (seconds > 1L ? "s" : "") : "";
        String result = fDays + fHours + fMinutes + fSeconds;
        return result.equals("") ? " 0 seconds" : result;
    }

    public static String formatTime(long secs, boolean div) {
        long remainder = secs % 86400L;
        long days = secs / 86400L;
        long hours = remainder / 3600L;
        long minutes = remainder / 60L - hours * 60L;
        long seconds = remainder % 3600L - minutes * 60L;
        String fDays = days > 0L ? " " + days + " day" + (days > 1L ? "s" : "") : "";
        String fHours = hours > 0L ? " " + hours + " hour" + (hours > 1L ? "s" : "") : "";
        String fMinutes = minutes > 0L ? " " + minutes + " minute" + (minutes > 1L ? "s" : "") : "";
        String fSeconds = seconds > 0L ? " " + seconds + " second" + (seconds > 1L ? "s" : "") : "";
        String result = fDays + fHours + fMinutes + fSeconds;
        return result.equals("") ? " 0 seconds" : result;
    }

    public static Long parsePeriod(String period) {
        if (period == null) {
            return null;
        } else {
            period = period.toLowerCase(Locale.ENGLISH);
            Matcher matcher = periodPattern.matcher(period);
            Instant instant = Instant.EPOCH;

            while(matcher.find()) {
                int num = Integer.parseInt(matcher.group(1));
                switch (matcher.group(2)) {
                    case "h":
                        instant = instant.plus(Duration.ofHours((long)num));
                        break;
                    case "d":
                        instant = instant.plus(Duration.ofDays((long)num));
                        break;
                    case "w":
                        instant = instant.plus(Period.ofWeeks(num));
                        break;
                    case "m":
                        instant = instant.plus(Period.ofMonths(num));
                        break;
                    case "y":
                        instant = instant.plus(Period.ofYears(num));
                }
            }

            return instant.toEpochMilli();
        }
    }

    public static String formatFutureTime(long timeInFuture) {
        long timeDifference = timeInFuture - System.currentTimeMillis();
        long seconds = timeDifference / 1000L;
        return formatSeconds(seconds);
    }

    public static String formatSeconds(long seconds) {
        if (seconds == 0L) {
            return "0s";
        } else {
            long day = TimeUnit.SECONDS.toDays(seconds);
            long hours = TimeUnit.SECONDS.toHours(seconds) - day * 24L;
            long minutes = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60L;
            long secs = TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60L;
            StringBuilder sb = new StringBuilder();
            if (day > 0L) {
                sb.append(day).append("d").append(" ");
            }

            if (hours > 0L) {
                sb.append(hours).append("h").append(" ");
            }

            if (minutes > 0L) {
                sb.append(minutes).append("m").append(" ");
            }

            if (secs > 0L) {
                sb.append(secs).append("s");
            }

            String diff = sb.toString();
            return diff.isEmpty() ? "Now" : diff.trim();
        }
    }

    public static enum TimeFormat {
        DAYS,
        HOURS,
        MINUTES,
        SECONDS;

        private TimeFormat() {
        }
    }
}
