package java.time.format;

import java.time.temporal.ChronoField;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalField;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Text names and localized format patterns for Locale.ROOT and English locales.
 * Other locales throw UnsupportedOperationException where localized names or styles differ.
 */
final class TextCatalog {
    private static final String[] MONTH_FULL_EN = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    private static final String[] MONTH_SHORT = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private static final String[] MONTH_NARROW_EN = {"J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D"};
    private static final String[] MONTH_NARROW_ROOT = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};

    private static final String[] DOW_FULL_EN = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };
    private static final String[] DOW_SHORT = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final String[] DOW_NARROW = {"M", "T", "W", "T", "F", "S", "S"};

    private static final String[] QUARTER_FULL_EN = {"1st quarter", "2nd quarter", "3rd quarter", "4th quarter"};
    private static final String[] QUARTER_SHORT = {"Q1", "Q2", "Q3", "Q4"};
    private static final String[] QUARTER_NARROW = {"1", "2", "3", "4"};

    private static final String[] ERA_FULL_EN = {"Before Christ", "Anno Domini"};
    private static final String[] ERA_SHORT = {"BC", "AD"};
    private static final String[] ERA_NARROW_EN = {"B", "A"};
    private static final String[] ERA_ROOT_FULL = {"BCE", "CE"};

    private static final String[] AMPM_STD = {"AM", "PM"};
    private static final String[] AMPM_NARROW_EN = {"a", "p"};

    private TextCatalog() {}

    static boolean isRoot(Locale locale) {
        return locale.getLanguage().isEmpty();
    }

    static void requireSupportedLocale(Locale locale) {
        String lang = locale.getLanguage();
        if (!lang.isEmpty() && !lang.equals("en")) {
            throw new UnsupportedOperationException("locale " + locale + " is not modelled");
        }
    }

    static String lookupText(TemporalField field, long value, TextStyle style, Locale locale) {
        requireSupportedLocale(locale);
        boolean root = isRoot(locale);
        if (field == ChronoField.MONTH_OF_YEAR) {
            if (value < 1 || value > 12) return null;
            int idx = (int) value - 1;
            return switch (style) {
                case FULL, FULL_STANDALONE -> root ? MONTH_SHORT[idx] : MONTH_FULL_EN[idx];
                case SHORT, SHORT_STANDALONE -> MONTH_SHORT[idx];
                case NARROW, NARROW_STANDALONE -> root ? MONTH_NARROW_ROOT[idx] : MONTH_NARROW_EN[idx];
            };
        }
        if (field == ChronoField.DAY_OF_WEEK) {
            if (value < 1 || value > 7) return null;
            int idx = (int) value - 1;
            return switch (style) {
                case FULL, FULL_STANDALONE -> root ? DOW_SHORT[idx] : DOW_FULL_EN[idx];
                case SHORT, SHORT_STANDALONE -> DOW_SHORT[idx];
                case NARROW, NARROW_STANDALONE -> DOW_NARROW[idx];
            };
        }
        if (field == ChronoField.ERA) {
            if (value < 0 || value > 1) return null;
            int idx = (int) value;
            if (root && style.isStandalone()) return null;
            return switch (style) {
                case FULL, FULL_STANDALONE -> root ? ERA_ROOT_FULL[idx] : ERA_FULL_EN[idx];
                case SHORT, SHORT_STANDALONE -> ERA_SHORT[idx];
                case NARROW, NARROW_STANDALONE -> root ? ERA_ROOT_FULL[idx] : ERA_NARROW_EN[idx];
            };
        }
        if (field == ChronoField.AMPM_OF_DAY) {
            if (value < 0 || value > 1) return null;
            int idx = (int) value;
            if (root && style.isStandalone()) return null;
            return switch (style) {
                case FULL, FULL_STANDALONE, SHORT, SHORT_STANDALONE -> AMPM_STD[idx];
                case NARROW, NARROW_STANDALONE -> root ? AMPM_STD[idx] : AMPM_NARROW_EN[idx];
            };
        }
        if (field == IsoFields.QUARTER_OF_YEAR) {
            if (value < 1 || value > 4) return null;
            int idx = (int) value - 1;
            return switch (style) {
                case FULL, FULL_STANDALONE -> root ? QUARTER_SHORT[idx] : QUARTER_FULL_EN[idx];
                case SHORT -> QUARTER_SHORT[idx];
                case SHORT_STANDALONE -> root ? QUARTER_NARROW[idx] : QUARTER_SHORT[idx];
                case NARROW, NARROW_STANDALONE -> QUARTER_NARROW[idx];
            };
        }
        return null;
    }

    /** Returns text-to-value entries ordered longest-first for greedy parsing. */
    static Map<String, Long> parseTable(TemporalField field, TextStyle style, Locale locale) {
        requireSupportedLocale(locale);
        Map<String, Long> map = new LinkedHashMap<>();
        long min, max;
        if (field == ChronoField.MONTH_OF_YEAR) { min = 1; max = 12; }
        else if (field == ChronoField.DAY_OF_WEEK) { min = 1; max = 7; }
        else if (field == ChronoField.ERA) { min = 0; max = 1; }
        else if (field == ChronoField.AMPM_OF_DAY) { min = 0; max = 1; }
        else if (field == IsoFields.QUARTER_OF_YEAR) { min = 1; max = 4; }
        else return map;

        if (style != null) {
            for (long v = min; v <= max; v++) {
                String t = lookupText(field, v, style, locale);
                if (t != null) map.putIfAbsent(t, v);
            }
        } else {
            TextStyle[] order = {TextStyle.FULL, TextStyle.SHORT, TextStyle.NARROW};
            for (TextStyle s : order) {
                for (long v = min; v <= max; v++) {
                    String t = lookupText(field, v, s, locale);
                    if (t != null) map.putIfAbsent(t, v);
                }
            }
        }
        return map;
    }

    static String localizedPattern(FormatStyle dateStyle, FormatStyle timeStyle, Locale locale) {
        requireSupportedLocale(locale);
        String dPat = null;
        String tPat = null;
        boolean root = isRoot(locale);
        boolean uk = !root && "GB".equals(locale.getCountry());
        if (dateStyle != null) {
            if (root) {
                dPat = switch (dateStyle) {
                    case FULL -> "y MMMM d, EEEE";
                    case LONG -> "y MMMM d";
                    case MEDIUM -> "y MMM d";
                    case SHORT -> "y-MM-dd";
                };
            } else if (uk) {
                dPat = switch (dateStyle) {
                    case FULL -> "EEEE, d MMMM y";
                    case LONG -> "d MMMM y";
                    case MEDIUM -> "d MMM y";
                    case SHORT -> "dd/MM/y";
                };
            } else {
                dPat = switch (dateStyle) {
                    case FULL -> "EEEE, MMMM d, y";
                    case LONG -> "MMMM d, y";
                    case MEDIUM -> "MMM d, y";
                    case SHORT -> "M/d/yy";
                };
            }
        }
        if (timeStyle != null) {
            if (root || uk) {
                tPat = switch (timeStyle) {
                    case FULL -> "HH:mm:ss zzzz";
                    case LONG -> "HH:mm:ss z";
                    case MEDIUM -> "HH:mm:ss";
                    case SHORT -> "HH:mm";
                };
            } else {
                tPat = switch (timeStyle) {
                    case FULL -> "h:mm:ss\u202fa zzzz";
                    case LONG -> "h:mm:ss\u202fa z";
                    case MEDIUM -> "h:mm:ss\u202fa";
                    case SHORT -> "h:mm\u202fa";
                };
            }
        }
        if (dPat != null && tPat != null) {
            return root ? dPat + " " + tPat : dPat + ", " + tPat;
        }
        return dPat != null ? dPat : tPat;
    }

    static String zoneDisplayName(String zoneId, TextStyle style, boolean dst) {
        boolean full = style == TextStyle.FULL || style == TextStyle.FULL_STANDALONE;
        if ("UTC".equals(zoneId) || "Z".equals(zoneId) || "Etc/UTC".equals(zoneId)) {
            return full ? "Coordinated Universal Time" : "UTC";
        }
        if ("GMT".equals(zoneId) || "Etc/GMT".equals(zoneId)) {
            return full ? "Greenwich Mean Time" : "GMT";
        }
        if ("America/New_York".equals(zoneId)) {
            return full ? (dst ? "Eastern Daylight Time" : "Eastern Standard Time") : (dst ? "EDT" : "EST");
        }
        if ("America/Chicago".equals(zoneId)) {
            return full ? (dst ? "Central Daylight Time" : "Central Standard Time") : (dst ? "CDT" : "CST");
        }
        if ("America/Denver".equals(zoneId)) {
            return full ? (dst ? "Mountain Daylight Time" : "Mountain Standard Time") : (dst ? "MDT" : "MST");
        }
        if ("America/Los_Angeles".equals(zoneId)) {
            return full ? (dst ? "Pacific Daylight Time" : "Pacific Standard Time") : (dst ? "PDT" : "PST");
        }
        if ("Europe/London".equals(zoneId)) {
            return full ? (dst ? "British Summer Time" : "Greenwich Mean Time") : (dst ? "BST" : "GMT");
        }
        if ("Europe/Paris".equals(zoneId) || "Europe/Berlin".equals(zoneId)) {
            return full ? (dst ? "Central European Summer Time" : "Central European Standard Time") : (dst ? "CEST" : "CET");
        }
        if ("Asia/Tokyo".equals(zoneId)) {
            return full ? "Japan Standard Time" : "JST";
        }
        return zoneId;
    }
}
