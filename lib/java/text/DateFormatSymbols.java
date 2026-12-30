package java.text;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/** The model of java.text.DateFormatSymbols for Locale.ROOT and English locales. */
public class DateFormatSymbols implements Serializable, Cloneable {
    private static final String DEFAULT_PATTERN_CHARS = "GyMdkHmsSEDFwWahKzZYuXL";

    private String[] eras;
    private String[] months;
    private String[] shortMonths;
    private String[] weekdays;
    private String[] shortWeekdays;
    private String[] ampms;
    private String[][] zoneStrings;
    private String localPatternChars = DEFAULT_PATTERN_CHARS;

    public DateFormatSymbols() {
        this(Locale.ROOT);
    }

    public DateFormatSymbols(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        String lang = locale.getLanguage();
        if (!lang.isEmpty() && !lang.equals("en")) {
            throw new UnsupportedOperationException("DateFormatSymbols for locale " + locale + " is not modelled");
        }
        boolean root = lang.isEmpty();
        this.eras = new String[]{"BC", "AD"};
        this.shortMonths = new String[]{
                "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", ""
        };
        this.months = root
                ? this.shortMonths.clone()
                : new String[]{
                        "January", "February", "March", "April", "May", "June",
                        "July", "August", "September", "October", "November", "December", ""
                };
        this.shortWeekdays = new String[]{"", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        this.weekdays = root
                ? this.shortWeekdays.clone()
                : new String[]{"", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        this.ampms = new String[]{"AM", "PM"};
        this.zoneStrings = defaultZoneStrings();
    }

    private static String[][] defaultZoneStrings() {
        return new String[][]{
                {"UTC", "Coordinated Universal Time", "UTC", "Coordinated Universal Time", "UTC"},
                {"GMT", "Greenwich Mean Time", "GMT", "Greenwich Mean Time", "GMT"},
                {"America/New_York", "Eastern Standard Time", "EST", "Eastern Daylight Time", "EDT"},
                {"America/Chicago", "Central Standard Time", "CST", "Central Daylight Time", "CDT"},
                {"America/Denver", "Mountain Standard Time", "MST", "Mountain Daylight Time", "MDT"},
                {"America/Los_Angeles", "Pacific Standard Time", "PST", "Pacific Daylight Time", "PDT"},
                {"Europe/London", "Greenwich Mean Time", "GMT", "British Summer Time", "BST"},
                {"Europe/Paris", "Central European Standard Time", "CET", "Central European Summer Time", "CEST"},
                {"Europe/Berlin", "Central European Standard Time", "CET", "Central European Summer Time", "CEST"},
                {"Asia/Tokyo", "Japan Standard Time", "JST", "Japan Daylight Time", "JDT"}
        };
    }

    public static DateFormatSymbols getInstance() {
        return new DateFormatSymbols();
    }

    public static DateFormatSymbols getInstance(Locale locale) {
        return new DateFormatSymbols(locale);
    }

    public static Locale[] getAvailableLocales() {
        return new Locale[]{Locale.ROOT, Locale.ENGLISH, Locale.US, Locale.UK};
    }

    public String[] getEras() { return eras.clone(); }

    public void setEras(String[] newEras) { this.eras = newEras.clone(); }

    public String[] getMonths() { return months.clone(); }

    public void setMonths(String[] newMonths) { this.months = newMonths.clone(); }

    public String[] getShortMonths() { return shortMonths.clone(); }

    public void setShortMonths(String[] newShortMonths) { this.shortMonths = newShortMonths.clone(); }

    public String[] getWeekdays() { return weekdays.clone(); }

    public void setWeekdays(String[] newWeekdays) { this.weekdays = newWeekdays.clone(); }

    public String[] getShortWeekdays() { return shortWeekdays.clone(); }

    public void setShortWeekdays(String[] newShortWeekdays) { this.shortWeekdays = newShortWeekdays.clone(); }

    public String[] getAmPmStrings() { return ampms.clone(); }

    public void setAmPmStrings(String[] newAmpms) { this.ampms = newAmpms.clone(); }

    public String[][] getZoneStrings() {
        String[][] copy = new String[zoneStrings.length][];
        for (int i = 0; i < zoneStrings.length; i++) copy[i] = zoneStrings[i].clone();
        return copy;
    }

    public void setZoneStrings(String[][] newZoneStrings) {
        String[][] copy = new String[newZoneStrings.length][];
        for (int i = 0; i < newZoneStrings.length; i++) {
            if (newZoneStrings[i].length < 5) {
                throw new IllegalArgumentException("Zone string entry must have at least 5 elements");
            }
            copy[i] = newZoneStrings[i].clone();
        }
        this.zoneStrings = copy;
    }

    public String getLocalPatternChars() { return localPatternChars; }

    public void setLocalPatternChars(String newLocalPatternChars) {
        this.localPatternChars = Objects.requireNonNull(newLocalPatternChars);
    }

    @Override
    public Object clone() {
        try {
            DateFormatSymbols copy = (DateFormatSymbols) super.clone();
            copy.eras = eras.clone();
            copy.months = months.clone();
            copy.shortMonths = shortMonths.clone();
            copy.weekdays = weekdays.clone();
            copy.shortWeekdays = shortWeekdays.clone();
            copy.ampms = ampms.clone();
            copy.zoneStrings = getZoneStrings();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(eras) ^ Arrays.hashCode(months) ^ Arrays.hashCode(weekdays)
                ^ Arrays.hashCode(ampms) ^ localPatternChars.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DateFormatSymbols o)) return false;
        return Arrays.equals(eras, o.eras)
                && Arrays.equals(months, o.months)
                && Arrays.equals(shortMonths, o.shortMonths)
                && Arrays.equals(weekdays, o.weekdays)
                && Arrays.equals(shortWeekdays, o.shortWeekdays)
                && Arrays.equals(ampms, o.ampms)
                && Arrays.deepEquals(zoneStrings, o.zoneStrings)
                && localPatternChars.equals(o.localPatternChars);
    }
}
