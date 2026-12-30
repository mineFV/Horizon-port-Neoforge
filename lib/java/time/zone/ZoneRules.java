package java.time.zone;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

/**
 * The model of java.time.zone.ZoneRules: supports fixed offsets and TZif-backed IANA time zones
 * via ZoneId's zone-file offset lookup, locating DST gaps and overlaps by binary search.
 */
public final class ZoneRules implements Serializable {
    private final ZoneOffset fixedOffset;
    /** IANA zone id, or null when fixedOffset != null (or system default when systemDefault==true). */
    private final String zoneName;
    private final boolean systemDefault;

    private ZoneRules(ZoneOffset fixedOffset, String zoneName, boolean systemDefault) {
        this.fixedOffset = fixedOffset;
        this.zoneName = zoneName;
        this.systemDefault = systemDefault;
    }

    public static ZoneRules of(ZoneOffset offset) {
        Objects.requireNonNull(offset, "offset");
        return new ZoneRules(offset, null, false);
    }

    /** Internal factory for named IANA zones (used by ZoneId). */
    public static ZoneRules jForRegion(String id, boolean systemDefault) {
        return new ZoneRules(null, id, systemDefault);
    }

    public boolean isFixedOffset() {
        return fixedOffset != null;
    }

    private int rawOffset(long epochSecond) {
        if (fixedOffset != null) return fixedOffset.getTotalSeconds();
        return ZoneId.jLookupOffset(systemDefault ? null : zoneName, epochSecond);
    }

    public ZoneOffset getOffset(Instant instant) {
        if (fixedOffset != null) return fixedOffset;
        return ZoneOffset.ofTotalSeconds(rawOffset(instant.getEpochSecond()));
    }

    public ZoneOffset getOffset(LocalDateTime localDateTime) {
        if (fixedOffset != null) return fixedOffset;
        ZoneOffsetTransition tr = getTransition(localDateTime);
        if (tr != null) return tr.getOffsetBefore();
        long localSec = localDateTime.toEpochSecond(ZoneOffset.UTC);
        int approx = rawOffset(localSec);
        return ZoneOffset.ofTotalSeconds(rawOffset(localSec - approx));
    }

    public List<ZoneOffset> getValidOffsets(LocalDateTime localDateTime) {
        if (fixedOffset != null) return List.of(fixedOffset);
        ZoneOffsetTransition tr = getTransition(localDateTime);
        if (tr != null) return tr.getValidOffsets();
        return List.of(getOffset(localDateTime));
    }

    public ZoneOffsetTransition getTransition(LocalDateTime localDateTime) {
        if (fixedOffset != null) return null;
        long localSec = localDateTime.toEpochSecond(ZoneOffset.UTC);
        // Probe 1 day before and 1 day after to detect any transition near this local date-time
        long lo = localSec - 86400L;
        long hi = localSec + 86400L;
        int offLo = rawOffset(lo);
        int offHi = rawOffset(hi);
        if (offLo == offHi) return null;
        // Binary search for exact UTC epoch second where offset changes from offLo to offHi
        long a = lo, b = hi;
        while (a + 1L < b) {
            long mid = a + ((b - a) >>> 1);
            if (rawOffset(mid) == offLo) a = mid;
            else b = mid;
        }
        ZoneOffsetTransition tr = new ZoneOffsetTransition(b, ZoneOffset.ofTotalSeconds(offLo), ZoneOffset.ofTotalSeconds(offHi));
        LocalDateTime before = tr.getDateTimeBefore();
        LocalDateTime after = tr.getDateTimeAfter();
        if (tr.isGap()) {
            if (!localDateTime.isBefore(before) && localDateTime.isBefore(after)) return tr;
        } else {
            if (!localDateTime.isBefore(after) && localDateTime.isBefore(before)) return tr;
        }
        return null;
    }

    public ZoneOffset getStandardOffset(Instant instant) {
        if (fixedOffset != null) return fixedOffset;
        long sec = instant.getEpochSecond();
        int cur = rawOffset(sec);
        int jan = rawOffset(sec - 180L * 86400L);
        int jul = rawOffset(sec + 180L * 86400L);
        return ZoneOffset.ofTotalSeconds(Math.min(cur, Math.min(jan, jul)));
    }

    public Duration getDaylightSavings(Instant instant) {
        if (fixedOffset != null) return Duration.ZERO;
        return Duration.ofSeconds(getOffset(instant).getTotalSeconds() - getStandardOffset(instant).getTotalSeconds());
    }

    public boolean isDaylightSavings(Instant instant) {
        return !getDaylightSavings(instant).isZero();
    }

    public boolean isValidOffset(LocalDateTime localDateTime, ZoneOffset offset) {
        return getValidOffsets(localDateTime).contains(offset);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ZoneRules r)) return false;
        if (fixedOffset != null) return fixedOffset.equals(r.fixedOffset);
        return r.fixedOffset == null && systemDefault == r.systemDefault && Objects.equals(zoneName, r.zoneName);
    }

    @Override
    public int hashCode() {
        return fixedOffset != null ? fixedOffset.hashCode() : Objects.hashCode(zoneName);
    }

    @Override
    public String toString() {
        if (fixedOffset != null) return "ZoneRules[currentStandardOffset=".concat(fixedOffset.toString()).concat("]");
        return "ZoneRules[zone=".concat(String.valueOf(zoneName)).concat("]");
    }
}
