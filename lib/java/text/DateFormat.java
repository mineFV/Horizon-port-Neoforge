package java.text;

import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

/** The model of java.text.DateFormat for Locale.ROOT and English locales. */
public abstract class DateFormat extends Format {
    public static final int ERA_FIELD = 0;
    public static final int YEAR_FIELD = 1;
    public static final int MONTH_FIELD = 2;
    public static final int DATE_FIELD = 3;
    public static final int HOUR_OF_DAY1_FIELD = 4;
    public static final int HOUR_OF_DAY0_FIELD = 5;
    public static final int MINUTE_FIELD = 6;
    public static final int SECOND_FIELD = 7;
    public static final int MILLISECOND_FIELD = 8;
    public static final int DAY_OF_WEEK_FIELD = 9;
    public static final int DAY_OF_YEAR_FIELD = 10;
    public static final int DAY_OF_WEEK_IN_MONTH_FIELD = 11;
    public static final int WEEK_OF_YEAR_FIELD = 12;
    public static final int WEEK_OF_MONTH_FIELD = 13;
    public static final int AM_PM_FIELD = 14;
    public static final int HOUR1_FIELD = 15;
    public static final int HOUR0_FIELD = 16;
    public static final int TIMEZONE_FIELD = 17;

    public static final int FULL = 0;
    public static final int LONG = 1;
    public static final int MEDIUM = 2;
    public static final int SHORT = 3;
    public static final int DEFAULT = MEDIUM;

    protected NumberFormat numberFormat;
    TimeZone timeZone = TimeZone.getDefault();
    boolean lenient = true;

    public static class Field extends Format.Field {
        public static final Field ERA = new Field("era", 0);
        public static final Field YEAR = new Field("year", 1);
        public static final Field MONTH = new Field("month", 2);
        public static final Field DAY_OF_MONTH = new Field("day of month", 5);
        public static final Field HOUR_OF_DAY1 = new Field("hour of day 1", -1);
        public static final Field HOUR_OF_DAY0 = new Field("hour of day", 11);
        public static final Field MINUTE = new Field("minute", 12);
        public static final Field SECOND = new Field("second", 13);
        public static final Field MILLISECOND = new Field("millisecond", 14);
        public static final Field DAY_OF_WEEK = new Field("day of week", 7);
        public static final Field DAY_OF_YEAR = new Field("day of year", 6);
        public static final Field DAY_OF_WEEK_IN_MONTH = new Field("day of week in month", 8);
        public static final Field WEEK_OF_YEAR = new Field("week of year", 3);
        public static final Field WEEK_OF_MONTH = new Field("week of month", 4);
        public static final Field AM_PM = new Field("am pm", 9);
        public static final Field HOUR1 = new Field("hour 1", -1);
        public static final Field HOUR0 = new Field("hour", 10);
        public static final Field TIME_ZONE = new Field("time zone", -1);

        private final int calendarField;

        protected Field(String name, int calendarField) {
            super(name);
            this.calendarField = calendarField;
        }

        public int getCalendarField() {
            return calendarField;
        }

        public static Field ofCalendarField(int calendarField) {
            return switch (calendarField) {
                case 0 -> ERA;
                case 1 -> YEAR;
                case 2 -> MONTH;
                case 3 -> WEEK_OF_YEAR;
                case 4 -> WEEK_OF_MONTH;
                case 5 -> DAY_OF_MONTH;
                case 6 -> DAY_OF_YEAR;
                case 7 -> DAY_OF_WEEK;
                case 8 -> DAY_OF_WEEK_IN_MONTH;
                case 9 -> AM_PM;
                case 10 -> HOUR0;
                case 11 -> HOUR_OF_DAY0;
                case 12 -> MINUTE;
                case 13 -> SECOND;
                case 14 -> MILLISECOND;
                default -> throw new IllegalArgumentException("Unknown Calendar constant " + calendarField);
            };
        }
    }

    protected DateFormat() {}

    @Override
    public final StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        if (obj instanceof Date d) return format(d, toAppendTo, fieldPosition);
        if (obj instanceof Number n) return format(new Date(n.longValue()), toAppendTo, fieldPosition);
        throw new IllegalArgumentException("Cannot format given Object as a Date");
    }

    public abstract StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition);

    public final String format(Date date) {
        return format(date, new StringBuffer(), new FieldPosition(0)).toString();
    }

    public Date parse(String source) throws ParseException {
        ParsePosition pos = new ParsePosition(0);
        Date result = parse(source, pos);
        if (pos.getIndex() == 0) {
            throw new ParseException("Unparseable date: \"" + source + "\"", pos.getErrorIndex());
        }
        return result;
    }

    public abstract Date parse(String source, ParsePosition pos);

    @Override
    public Object parseObject(String source, ParsePosition pos) {
        return parse(source, pos);
    }

    public static final DateFormat getTimeInstance() {
        return getTimeInstance(DEFAULT, Locale.ROOT);
    }

    public static final DateFormat getTimeInstance(int style) {
        return getTimeInstance(style, Locale.ROOT);
    }

    public static final DateFormat getTimeInstance(int style, Locale aLocale) {
        checkStyle(style);
        return new SimpleDateFormat(localizedPattern(-1, style, aLocale), aLocale);
    }

    public static final DateFormat getDateInstance() {
        return getDateInstance(DEFAULT, Locale.ROOT);
    }

    public static final DateFormat getDateInstance(int style) {
        return getDateInstance(style, Locale.ROOT);
    }

    public static final DateFormat getDateInstance(int style, Locale aLocale) {
        checkStyle(style);
        return new SimpleDateFormat(localizedPattern(style, -1, aLocale), aLocale);
    }

    public static final DateFormat getDateTimeInstance() {
        return getDateTimeInstance(DEFAULT, DEFAULT, Locale.ROOT);
    }

    public static final DateFormat getDateTimeInstance(int dateStyle, int timeStyle) {
        return getDateTimeInstance(dateStyle, timeStyle, Locale.ROOT);
    }

    public static final DateFormat getDateTimeInstance(int dateStyle, int timeStyle, Locale aLocale) {
        checkStyle(dateStyle);
        checkStyle(timeStyle);
        return new SimpleDateFormat(localizedPattern(dateStyle, timeStyle, aLocale), aLocale);
    }

    public static final DateFormat getInstance() {
        return getDateTimeInstance(SHORT, SHORT);
    }

    public static Locale[] getAvailableLocales() {
        return new Locale[]{Locale.ROOT, Locale.ENGLISH, Locale.US, Locale.UK};
    }

    private static void checkStyle(int style) {
        if (style < FULL || style > SHORT) {
            throw new IllegalArgumentException("Illegal date/time style " + style);
        }
    }

    static String localizedPattern(int dateStyle, int timeStyle, Locale locale) {
        Objects.requireNonNull(locale, "locale");
        String lang = locale.getLanguage();
        if (!lang.isEmpty() && !lang.equals("en")) {
            throw new UnsupportedOperationException("DateFormat for locale " + locale + " is not modelled");
        }
        boolean root = lang.isEmpty();
        boolean uk = !root && "GB".equals(locale.getCountry());
        String dPat = null;
        String tPat = null;
        if (dateStyle >= 0) {
            if (root) {
                dPat = switch (dateStyle) {
                    case FULL -> "y MMMM d, EEEE";
                    case LONG -> "y MMMM d";
                    case MEDIUM -> "y MMM d";
                    default -> "y-MM-dd";
                };
            } else if (uk) {
                dPat = switch (dateStyle) {
                    case FULL -> "EEEE, d MMMM y";
                    case LONG -> "d MMMM y";
                    case MEDIUM -> "d MMM y";
                    default -> "dd/MM/y";
                };
            } else {
                dPat = switch (dateStyle) {
                    case FULL -> "EEEE, MMMM d, y";
                    case LONG -> "MMMM d, y";
                    case MEDIUM -> "MMM d, y";
                    default -> "M/d/yy";
                };
            }
        }
        if (timeStyle >= 0) {
            if (root || uk) {
                tPat = switch (timeStyle) {
                    case FULL -> "HH:mm:ss zzzz";
                    case LONG -> "HH:mm:ss z";
                    case MEDIUM -> "HH:mm:ss";
                    default -> "HH:mm";
                };
            } else {
                tPat = switch (timeStyle) {
                    case FULL -> "h:mm:ss\u202fa zzzz";
                    case LONG -> "h:mm:ss\u202fa z";
                    case MEDIUM -> "h:mm:ss\u202fa";
                    default -> "h:mm\u202fa";
                };
            }
        }
        if (dPat != null && tPat != null) {
            return root ? dPat + " " + tPat : dPat + ", " + tPat;
        }
        return dPat != null ? dPat : tPat;
    }

    public void setNumberFormat(NumberFormat newNumberFormat) { this.numberFormat = newNumberFormat; }

    public NumberFormat getNumberFormat() { return numberFormat; }

    public void setTimeZone(TimeZone zone) {
        this.timeZone = Objects.requireNonNull(zone, "zone");
    }

    public TimeZone getTimeZone() { return timeZone; }

    public void setLenient(boolean lenient) { this.lenient = lenient; }

    public boolean isLenient() { return lenient; }

    @Override
    public int hashCode() {
        return Objects.hashCode(timeZone) ^ (lenient ? 1231 : 1237);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DateFormat o = (DateFormat) obj;
        return lenient == o.lenient && Objects.equals(timeZone, o.timeZone);
    }

    @Override
    public Object clone() {
        DateFormat copy = (DateFormat) super.clone();
        if (timeZone != null) copy.timeZone = (TimeZone) timeZone.clone();
        if (numberFormat != null) copy.numberFormat = (NumberFormat) numberFormat.clone();
        return copy;
    }
}
