package java.util;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;

/**
 * The model of java.util.TimeZone: wraps ZoneId (fixed offsets, UTC, GMT, system zone, and
 * IANA zone files) plus custom SimpleTimeZone subclasses.
 */
public abstract class TimeZone implements Serializable, Cloneable {
    public static final int SHORT = 0;
    public static final int LONG = 1;

    private static volatile TimeZone defaultZone;
    private String id;

    public TimeZone() {}

    public String getID() {
        return id;
    }

    public void setID(String ID) {
        if (ID == null) throw new NullPointerException();
        this.id = ID;
    }

    public abstract int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds);

    public int getOffset(long date) {
        if (inDaylightTime(new Date(date))) {
            return getRawOffset() + getDSTSavings();
        }
        return getRawOffset();
    }

    public abstract void setRawOffset(int offsetMillis);

    public abstract int getRawOffset();

    public abstract boolean useDaylightTime();

    public boolean observesDaylightTime() {
        return useDaylightTime() || inDaylightTime(new Date());
    }

    public abstract boolean inDaylightTime(Date date);

    public int getDSTSavings() {
        return useDaylightTime() ? 3_600_000 : 0;
    }

    public boolean hasSameRules(TimeZone other) {
        return other != null && getRawOffset() == other.getRawOffset()
                && useDaylightTime() == other.useDaylightTime();
    }

    public final String getDisplayName() {
        return getDisplayName(false, LONG, Locale.US);
    }

    public final String getDisplayName(Locale locale) {
        return getDisplayName(false, LONG, locale);
    }

    public final String getDisplayName(boolean daylight, int style) {
        return getDisplayName(daylight, style, Locale.US);
    }

    public String getDisplayName(boolean daylight, int style, Locale locale) {
        if (style != SHORT && style != LONG) {
            throw new IllegalArgumentException("Illegal style: " + style);
        }
        String zid = getID();
        if (zid != null) {
            String named = knownDisplayName(zid, daylight, style == LONG);
            if (named != null) return named;
        }
        int off = getRawOffset() + (daylight ? getDSTSavings() : 0);
        return formatGmtOffset(off);
    }

    private static String knownDisplayName(String zid, boolean dst, boolean full) {
        return switch (zid) {
            case "UTC", "Etc/UTC" -> full ? "Coordinated Universal Time" : "UTC";
            case "GMT", "Etc/GMT" -> full ? "Greenwich Mean Time" : "GMT";
            case "America/New_York" -> full ? (dst ? "Eastern Daylight Time" : "Eastern Standard Time") : (dst ? "EDT" : "EST");
            case "America/Chicago" -> full ? (dst ? "Central Daylight Time" : "Central Standard Time") : (dst ? "CDT" : "CST");
            case "America/Denver" -> full ? (dst ? "Mountain Daylight Time" : "Mountain Standard Time") : (dst ? "MDT" : "MST");
            case "America/Los_Angeles" -> full ? (dst ? "Pacific Daylight Time" : "Pacific Standard Time") : (dst ? "PDT" : "PST");
            case "Europe/London" -> full ? (dst ? "British Summer Time" : "Greenwich Mean Time") : (dst ? "BST" : "GMT");
            case "Europe/Paris", "Europe/Berlin" -> full ? (dst ? "Central European Summer Time" : "Central European Standard Time") : (dst ? "CEST" : "CET");
            case "Asia/Tokyo" -> full ? "Japan Standard Time" : "JST";
            default -> null;
        };
    }

    static String formatGmtOffset(int offsetMillis) {
        StringBuilder b = new StringBuilder(9);
        b.append("GMT");
        int abs = Math.abs(offsetMillis);
        b.append(offsetMillis < 0 ? '-' : '+');
        int totalMin = abs / 60_000;
        int h = totalMin / 60;
        int m = totalMin % 60;
        b.append((char) ('0' + h / 10)).append((char) ('0' + h % 10));
        b.append(':');
        b.append((char) ('0' + m / 10)).append((char) ('0' + m % 10));
        return b.toString();
    }

    public ZoneId toZoneId() {
        String zid = getID();
        if (zid == null) return ZoneOffset.ofTotalSeconds(getRawOffset() / 1000);
        if (zid.startsWith("GMT+") || zid.startsWith("GMT-")) {
            return ZoneId.of(zid);
        }
        try {
            return ZoneId.of(zid);
        } catch (RuntimeException ex) {
            return ZoneOffset.ofTotalSeconds(getRawOffset() / 1000);
        }
    }

    public static TimeZone getTimeZone(String ID) {
        Objects.requireNonNull(ID, "ID");
        if (ID.startsWith("GMT+") || ID.startsWith("GMT-")) {
            TimeZone custom = parseCustomGmt(ID);
            if (custom != null) return custom;
        }
        if ("GMT".equals(ID)) {
            return new ZoneIdTimeZone("GMT", ZoneId.of("GMT"));
        }
        if ("UTC".equals(ID)) {
            return new ZoneIdTimeZone("UTC", ZoneId.of("UTC"));
        }
        try {
            ZoneId z = ZoneId.of(ID);
            return new ZoneIdTimeZone(ID, z);
        } catch (RuntimeException ex) {
            return new ZoneIdTimeZone("GMT", ZoneId.of("GMT"));
        }
    }

    public static TimeZone getTimeZone(ZoneId zoneId) {
        Objects.requireNonNull(zoneId, "zoneId");
        String id = zoneId.getId();
        if (id.equals("Z")) id = "UTC";
        else if (id.length() > 1 && (id.charAt(0) == '+' || id.charAt(0) == '-')) {
            id = "GMT" + id;
        }
        return new ZoneIdTimeZone(id, zoneId);
    }

    private static TimeZone parseCustomGmt(String spec) {
        char sign = spec.charAt(3);
        int pos = 4;
        int len = spec.length();
        if (pos >= len) return null;
        int h = 0;
        int hDigits = 0;
        while (pos < len && spec.charAt(pos) >= '0' && spec.charAt(pos) <= '9' && hDigits < 2) {
            h = h * 10 + (spec.charAt(pos++) - '0');
            hDigits++;
        }
        if (hDigits == 0 || h > 23) return null;
        int m = 0;
        if (pos < len) {
            if (spec.charAt(pos) == ':') {
                pos++;
                if (pos + 2 != len) return null;
                char m1 = spec.charAt(pos), m2 = spec.charAt(pos + 1);
                if (m1 < '0' || m1 > '9' || m2 < '0' || m2 > '9') return null;
                m = (m1 - '0') * 10 + (m2 - '0');
            } else if (hDigits == 2 && pos + 2 == len) {
                char m1 = spec.charAt(pos), m2 = spec.charAt(pos + 1);
                if (m1 < '0' || m1 > '9' || m2 < '0' || m2 > '9') return null;
                m = (m1 - '0') * 10 + (m2 - '0');
            } else {
                return null;
            }
        }
        if (m > 59) return null;
        int totalSec = (h * 3600 + m * 60) * (sign == '-' ? -1 : 1);
        String canonical = formatGmtOffset(totalSec * 1000);
        return new ZoneIdTimeZone(canonical, ZoneOffset.ofTotalSeconds(totalSec));
    }

    public static synchronized TimeZone getDefault() {
        TimeZone z = defaultZone;
        if (z == null) {
            z = getTimeZone(ZoneId.systemDefault());
            defaultZone = z;
        }
        return (TimeZone) z.clone();
    }

    public static synchronized void setDefault(TimeZone zone) {
        defaultZone = zone == null ? null : (TimeZone) zone.clone();
    }

    public static String[] getAvailableIDs() {
        Set<String> ids = ZoneId.getAvailableZoneIds();
        String[] arr = ids.toArray(new String[0]);
        Arrays.sort(arr);
        return arr;
    }

    public static String[] getAvailableIDs(int rawOffset) {
        ArrayList<String> list = new ArrayList<>();
        for (String id : getAvailableIDs()) {
            if (getTimeZone(id).getRawOffset() == rawOffset) list.add(id);
        }
        return list.toArray(new String[0]);
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    private static final class ZoneIdTimeZone extends TimeZone {
        private final ZoneId zone;
        private final ZoneRules rules;
        private int rawOffsetMillis;
        private final boolean hasDst;

        ZoneIdTimeZone(String id, ZoneId zone) {
            setID(id);
            this.zone = zone;
            this.rules = zone.getRules();
            Instant jan = Instant.ofEpochSecond(1705276800L); // 2024-01-15
            Instant jul = Instant.ofEpochSecond(1721001600L); // 2024-07-15
            int oJan = rules.getOffset(jan).getTotalSeconds() * 1000;
            int oJul = rules.getOffset(jul).getTotalSeconds() * 1000;
            this.rawOffsetMillis = Math.min(oJan, oJul);
            this.hasDst = !rules.isFixedOffset() && (oJan != oJul);
        }

        @Override
        public int getOffset(long date) {
            return rules.getOffset(Instant.ofEpochMilli(date)).getTotalSeconds() * 1000;
        }

        @Override
        public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
            int isoYear = (era == 0) ? 1 - year : year;
            int sec = Math.floorDiv(milliseconds, 1000);
            int h = Math.floorDiv(sec, 3600);
            int m = Math.floorDiv(Math.floorMod(sec, 3600), 60);
            int s = Math.floorMod(sec, 60);
            LocalDateTime ldt = LocalDate.of(isoYear, month + 1, day).atTime(h, m, s);
            return rules.getOffset(ldt).getTotalSeconds() * 1000;
        }

        @Override
        public int getRawOffset() {
            return rawOffsetMillis;
        }

        @Override
        public void setRawOffset(int offsetMillis) {
            this.rawOffsetMillis = offsetMillis;
        }

        @Override
        public boolean useDaylightTime() {
            return hasDst;
        }

        @Override
        public boolean inDaylightTime(Date date) {
            Objects.requireNonNull(date, "date");
            return rules.isDaylightSavings(date.toInstant());
        }

        @Override
        public ZoneId toZoneId() {
            return zone;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof ZoneIdTimeZone o && Objects.equals(getID(), o.getID())
                    && rawOffsetMillis == o.rawOffsetMillis && zone.equals(o.zone);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getID());
        }

        @Override
        public String toString() {
            return getClass().getName() + "[id=\"" + getID() + "\",offset=" + rawOffsetMillis
                    + ",dstSavings=" + getDSTSavings() + ",useDaylight=" + hasDst + "]";
        }
    }
}
