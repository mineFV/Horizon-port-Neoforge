package java.time;

import java.io.Serializable;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.time.zone.ZoneRules;
import java.time.zone.ZoneRulesException;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The model of java.time.ZoneId: supports ZoneOffset fixed offsets, UTC/GMT/UT prefixed offsets,
 * the system default zone, and named IANA zones read from /usr/share/zoneinfo/ via localtime.rs.
 */
public abstract class ZoneId implements Serializable {
    public static final Map<String, String> SHORT_IDS = Map.ofEntries(
            Map.entry("ACT", "Australia/Darwin"), Map.entry("AET", "Australia/Sydney"),
            Map.entry("AGT", "America/Argentina/Buenos_Aires"), Map.entry("ART", "Africa/Cairo"),
            Map.entry("AST", "America/Anchorage"), Map.entry("BET", "America/Sao_Paulo"),
            Map.entry("BST", "Asia/Dhaka"), Map.entry("CAT", "Africa/Harare"),
            Map.entry("CNT", "America/St_Johns"), Map.entry("CST", "America/Chicago"),
            Map.entry("CTT", "Asia/Shanghai"), Map.entry("EAT", "Africa/Addis_Ababa"),
            Map.entry("ECT", "Europe/Paris"), Map.entry("IET", "America/Indiana/Indianapolis"),
            Map.entry("IST", "Asia/Kolkata"), Map.entry("JST", "Asia/Tokyo"),
            Map.entry("MIT", "Pacific/Apia"), Map.entry("NET", "Asia/Yerevan"),
            Map.entry("NST", "Pacific/Auckland"), Map.entry("PLT", "Asia/Karachi"),
            Map.entry("PNT", "America/Phoenix"), Map.entry("PRT", "America/Puerto_Rico"),
            Map.entry("PST", "America/Los_Angeles"), Map.entry("SST", "Pacific/Guadalcanal"),
            Map.entry("VST", "Asia/Ho_Chi_Minh"), Map.entry("EST", "-05:00"),
            Map.entry("MST", "-07:00"), Map.entry("HST", "-10:00")
    );

    ZoneId() {}

    public static ZoneId systemDefault() {
        String id = jSystemZoneId();
        if (id != null) {
            try {
                return of(id);
            } catch (DateTimeException ignored) {
            }
        }
        return new NamedRegion("SYSTEM", ZoneRules.jForRegion(null, true));
    }

    public static Set<String> getAvailableZoneIds() {
        return Set.of("UTC", "GMT", "UT", "Etc/UTC", "Etc/GMT", "Europe/London", "Europe/Paris",
                "Europe/Berlin", "America/New_York", "America/Chicago", "America/Denver",
                "America/Los_Angeles", "Asia/Tokyo", "Asia/Shanghai", "Asia/Kolkata", "Australia/Sydney");
    }

    public static ZoneId of(String zoneId, Map<String, String> aliasMap) {
        Objects.requireNonNull(zoneId, "zoneId");
        Objects.requireNonNull(aliasMap, "aliasMap");
        String mapped = aliasMap.get(zoneId);
        return of(mapped != null ? mapped : zoneId);
    }

    public static ZoneId of(String zoneId) {
        Objects.requireNonNull(zoneId, "zoneId");
        if (zoneId.length() <= 1 || zoneId.startsWith("+") || zoneId.startsWith("-")) {
            return ZoneOffset.of(zoneId);
        }
        if (zoneId.startsWith("UTC") || zoneId.startsWith("GMT")) {
            return ofWithPrefix(zoneId, 3);
        }
        if (zoneId.startsWith("UT")) {
            return ofWithPrefix(zoneId, 2);
        }
        return ofRegion(zoneId);
    }

    public static ZoneId ofOffset(String prefix, ZoneOffset offset) {
        Objects.requireNonNull(prefix, "prefix");
        Objects.requireNonNull(offset, "offset");
        if (prefix.isEmpty()) return offset;
        if (!prefix.equals("GMT") && !prefix.equals("UTC") && !prefix.equals("UT")) {
            throw new IllegalArgumentException("prefix should be GMT, UTC or UT, is: ".concat(prefix));
        }
        if (offset.getTotalSeconds() != 0) prefix = prefix.concat(offset.getId());
        return new NamedRegion(prefix, offset.getRules());
    }

    private static ZoneId ofWithPrefix(String zoneId, int prefixLen) {
        String prefix = zoneId.substring(0, prefixLen);
        if (zoneId.length() == prefixLen) {
            return new NamedRegion(prefix, ZoneOffset.UTC.getRules());
        }
        char next = zoneId.charAt(prefixLen);
        if (next != '+' && next != '-') {
            return ofRegion(zoneId);
        }
        ZoneOffset offset = ZoneOffset.of(zoneId.substring(prefixLen));
        if (offset == ZoneOffset.UTC) return new NamedRegion(prefix, offset.getRules());
        return new NamedRegion(prefix.concat(offset.getId()), offset.getRules());
    }

    private static ZoneId ofRegion(String zoneId) {
        validateRegionName(zoneId);
        int check = jZoneOffset(zoneId, 0L);
        if (check == Integer.MIN_VALUE) {
            throw new ZoneRulesException("Unknown time-zone ID: ".concat(zoneId));
        }
        return new NamedRegion(zoneId, ZoneRules.jForRegion(zoneId, false));
    }

    private static void validateRegionName(String id) {
        int n = id.length();
        if (n < 2) throw new DateTimeException("Invalid ID for region-based ZoneId, invalid format: ".concat(id));
        for (int i = 0; i < n; i++) {
            char c = id.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (i > 0 && ((c >= '0' && c <= '9') || c == '/' || c == '~' || c == '.' || c == '_' || c == '+' || c == '-'));
            if (!ok) throw new DateTimeException("Invalid ID for region-based ZoneId, invalid format: ".concat(id));
        }
    }

    public static ZoneId from(TemporalAccessor temporal) {
        ZoneId z = temporal.query(TemporalQueries.zone());
        if (z == null) {
            throw new DateTimeException("Unable to obtain ZoneId from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName());
        }
        return z;
    }

    public abstract String getId();

    public String getDisplayName(TextStyle style, Locale locale) {
        Objects.requireNonNull(style, "style");
        Objects.requireNonNull(locale, "locale");
        return getId();
    }

    public abstract ZoneRules getRules();

    public ZoneId normalized() {
        ZoneRules rules = getRules();
        if (rules.isFixedOffset()) return rules.getOffset(Instant.EPOCH);
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || (obj instanceof ZoneId z && getId().equals(z.getId()));
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return getId();
    }

    /** Internal lookup used by ZoneRules; invokes LocalDate.jOffset when id==null so localtime.rs is always emitted. */
    public static int jLookupOffset(String id, long epochSecond) {
        if (id == null) return LocalDate.jOffset(epochSecond);
        int off = jZoneOffset(id, epochSecond);
        if (off == Integer.MIN_VALUE) throw new ZoneRulesException("Unknown time-zone ID: ".concat(id));
        return off;
    }

    private static native int jZoneOffset(String id, long epochSecond);

    private static native String jSystemZoneId();

    private static final class NamedRegion extends ZoneId {
        private final String id;
        private final ZoneRules rules;

        NamedRegion(String id, ZoneRules rules) {
            this.id = id;
            this.rules = rules;
        }

        @Override
        public String getId() { return id; }

        @Override
        public ZoneRules getRules() { return rules; }
    }
}
