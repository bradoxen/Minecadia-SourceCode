package org.infusedpvp.commons.utils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum TimeUnits {
    SECOND("Second", 1000L, new String[]{"s", "second", "seconds"}),
    MINUTE("Minute", 60000L, new String[]{"m", "min", "minute", "minutes"}),
    HOUR("Hour", 3600000L, new String[]{"h", "hour", "hours"}),
    DAY("Day", 86400000L, new String[]{"d", "day", "days"}),
    MONTH("Month", 2592000000L, new String[]{"mon", "month", "months"}),
    YEAR("Year", 31536000000L, new String[]{"y", "year", "years"});

    private static final Pattern timePattern = Pattern.compile("(?:([0-9]+)\\s*y[a-z]*[,\\s]*)?(?:([0-9]+)\\s*mo[a-z]*[,\\s]*)?(?:([0-9]+)\\s*w[a-z]*[,\\s]*)?(?:([0-9]+)\\s*d[a-z]*[,\\s]*)?(?:([0-9]+)\\s*h[a-z]*[,\\s]*)?(?:([0-9]+)\\s*m[a-z]*[,\\s]*)?(?:([0-9]+)\\s*(?:s[a-z]*)?)?", 2);
    private final String unit;
    private final Long time;
    private final String[] abbreviations;

    private TimeUnits(String unit, long time, String[] abbreviations) {
        this.unit = unit;
        this.time = time;
        this.abbreviations = abbreviations;
    }

    public static Long mulitply(TimeUnits unit, long multiple) {
        return unit.getTime() * multiple;
    }

    public static String convertMillisToString(long millis) {
        return convertMillisToString(millis, false);
    }

    public static String convertMillisToString(long millis, boolean longFormat) {
        return convertMillisToString(millis, longFormat, false);
    }

    public static String convertMillisToString(long millis, boolean longFormat, boolean capUnits) {
        return convertMillisToString(millis, longFormat, capUnits, false);
    }

    public static String convertMillisToString(long millis, boolean longFormat, boolean capUnits, boolean commas) {
        int years = (int)(millis / 31536000000L % 60L);
        int months = (int)(millis / 2678400000L % 12L);
        int days = (int)(millis / 86400000L % 60L);
        int hours = (int)(millis / 3600000L % 24L);
        int minutes = (int)(millis / 60000L % 60L);
        int seconds = (int)(millis / 1000L % 60L);
        List<String> timeArray = new ArrayList();
        String unit;
        if (years > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (years == 1) {
                        unit = " Year";
                    }

                    if (years > 1) {
                        unit = " Years";
                    }
                } else {
                    if (years == 1) {
                        unit = " year";
                    }

                    if (years > 1) {
                        unit = " years";
                    }
                }
            } else if (capUnits) {
                unit = "Y";
            } else {
                unit = "y";
            }

            timeArray.add(years + unit);
        }

        if (months > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (months == 1) {
                        unit = " Month";
                    }

                    if (months > 1) {
                        unit = " Months";
                    }
                } else {
                    if (months == 1) {
                        unit = " month";
                    }

                    if (months > 1) {
                        unit = " months";
                    }
                }
            } else if (capUnits) {
                unit = "Mon";
            } else {
                unit = "mon";
            }

            timeArray.add(months + unit);
        }

        if (days > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (days == 1) {
                        unit = " Day";
                    }

                    if (days > 1) {
                        unit = " Days";
                    }
                } else {
                    if (days == 1) {
                        unit = " day";
                    }

                    if (days > 1) {
                        unit = " days";
                    }
                }
            } else if (capUnits) {
                unit = "D";
            } else {
                unit = "d";
            }

            timeArray.add(days + unit);
        }

        if (hours > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (hours == 1) {
                        unit = " Hour";
                    }

                    if (hours > 1) {
                        unit = " Hours";
                    }
                } else {
                    if (hours == 1) {
                        unit = " hour";
                    }

                    if (hours > 1) {
                        unit = " hours";
                    }
                }
            } else if (capUnits) {
                unit = "H";
            } else {
                unit = "h";
            }

            timeArray.add(hours + unit);
        }

        if (minutes > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (minutes == 1) {
                        unit = " Minute";
                    }

                    if (minutes > 1) {
                        unit = " Minutes";
                    }
                } else {
                    if (minutes == 1) {
                        unit = " minute";
                    }

                    if (minutes > 1) {
                        unit = " minutes";
                    }
                }
            } else if (capUnits) {
                unit = "M";
            } else {
                unit = "m";
            }

            timeArray.add(minutes + unit);
        }

        if (seconds > 0) {
            unit = "";
            if (longFormat) {
                if (capUnits) {
                    if (seconds == 1) {
                        unit = " Second";
                    }

                    if (seconds > 1) {
                        unit = " Seconds";
                    }
                } else {
                    if (seconds == 1) {
                        unit = " second";
                    }

                    if (seconds > 1) {
                        unit = " seconds";
                    }
                }
            } else if (capUnits) {
                unit = "S";
            } else {
                unit = "s";
            }

            timeArray.add(seconds + unit);
        }

        unit = timeArray.toString().replace("[", "").replace("]", "");
        if (!commas) {
            return unit.replace(",", "");
        } else {
            return !unit.isEmpty() && !unit.trim().equals("") && !unit.equals("0") ? unit : "now";
        }
    }

    public static String formatDateDiff(Calendar fromDate, Calendar toDate) {
        boolean future = false;
        if (toDate.equals(fromDate)) {
            return "now";
        } else {
            if (toDate.after(fromDate)) {
                future = true;
            }

            StringBuilder sb = new StringBuilder();
            int[] types = new int[]{1, 2, 5, 11, 12, 13};
            String[] names = new String[]{"year", "years", "month", "months", "day", "days", "hour", "hours", "minute", "minutes", "second", "seconds"};
            int accuracy = 0;

            for(int i = 0; i < types.length && accuracy <= 2; ++i) {
                int diff = dateDiff(types[i], fromDate, toDate, future);
                if (diff > 0) {
                    ++accuracy;
                    sb.append(" ").append(diff).append(" ").append(names[i * 2 + (diff > 1 ? 1 : 0)]);
                }
            }

            return sb.length() == 0 ? "now" : sb.toString().trim();
        }
    }

    private static int dateDiff(int type, Calendar fromDate, Calendar toDate, boolean future) {
        int diff = 0;

        long savedDate;
        for(savedDate = fromDate.getTimeInMillis(); future && !fromDate.after(toDate) || !future && !fromDate.before(toDate); ++diff) {
            savedDate = fromDate.getTimeInMillis();
            fromDate.add(type, future ? 1 : -1);
        }

        --diff;
        fromDate.setTimeInMillis(savedDate);
        return diff;
    }

    public static String getTimeUntil(Timestamp ts) {
        Calendar from = Calendar.getInstance();
        Calendar to = Calendar.getInstance();
        long currentMillis = System.currentTimeMillis();
        from.setTime(new Date(currentMillis));
        to.setTime(new Date(ts.getTime()));
        return formatDateDiff(from, to);
    }

    public static long timeFromString(String time, boolean future) throws Exception {
        Matcher m = timePattern.matcher(time);
        int years = 0;
        int months = 0;
        int weeks = 0;
        int days = 0;
        int hours = 0;
        int minutes = 0;
        int seconds = 0;
        boolean found = false;

        while(m.find()) {
            if (m.group() != null && !m.group().isEmpty()) {
                for(int i = 0; i < m.groupCount(); ++i) {
                    if (m.group(i) != null && !m.group(i).isEmpty()) {
                        found = true;
                        break;
                    }
                }

                if (found) {
                    if (m.group(1) != null && !m.group(1).isEmpty()) {
                        years = Integer.parseInt(m.group(1));
                    }

                    if (m.group(2) != null && !m.group(2).isEmpty()) {
                        months = Integer.parseInt(m.group(2));
                    }

                    if (m.group(3) != null && !m.group(3).isEmpty()) {
                        weeks = Integer.parseInt(m.group(3));
                    }

                    if (m.group(4) != null && !m.group(4).isEmpty()) {
                        days = Integer.parseInt(m.group(4));
                    }

                    if (m.group(5) != null && !m.group(5).isEmpty()) {
                        hours = Integer.parseInt(m.group(5));
                    }

                    if (m.group(6) != null && !m.group(6).isEmpty()) {
                        minutes = Integer.parseInt(m.group(6));
                    }

                    if (m.group(7) != null && !m.group(7).isEmpty()) {
                        seconds = Integer.parseInt(m.group(7));
                    }
                    break;
                }
            }
        }

        if (!found) {
            throw new Exception("Illegal Date");
        } else if (years > 20) {
            throw new Exception("Illegal Date");
        } else {
            Calendar c = new GregorianCalendar();
            if (years > 0) {
                c.add(1, years * (future ? 1 : -1));
            }

            if (months > 0) {
                c.add(2, months * (future ? 1 : -1));
            }

            if (weeks > 0) {
                c.add(3, weeks * (future ? 1 : -1));
            }

            if (days > 0) {
                c.add(5, days * (future ? 1 : -1));
            }

            if (hours > 0) {
                c.add(11, hours * (future ? 1 : -1));
            }

            if (minutes > 0) {
                c.add(12, minutes * (future ? 1 : -1));
            }

            if (seconds > 0) {
                c.add(13, seconds * (future ? 1 : -1));
            }

            return c.getTimeInMillis();
        }
    }

    public static TimeUnits parse(String string) {
        TimeUnits[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            TimeUnits units = var1[var3];
            if (units.getUnit().equalsIgnoreCase(string)) {
                return units;
            }
        }

        return null;
    }

    public static TimeUnits parseAbbreviation(String string) {
        TimeUnits[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            TimeUnits units = var1[var3];
            String[] var5 = units.getAbbreivations();
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                String abbreviation = var5[var7];
                if (abbreviation.equalsIgnoreCase(string)) {
                    return units;
                }
            }
        }

        return null;
    }

    public String getUnit() {
        return this.unit;
    }

    public Long getTime() {
        return this.time;
    }

    public String[] getAbbreivations() {
        return this.abbreviations;
    }
}
