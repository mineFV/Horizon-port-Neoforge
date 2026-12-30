package java.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** The model of java.util.SimpleTimeZone. */
public class SimpleTimeZone extends TimeZone {
    public static final int WALL_TIME = 0;
    public static final int STANDARD_TIME = 1;
    public static final int UTC_TIME = 2;

    private static final int MODE_DOM = 1;
    private static final int MODE_DOW_IN_MONTH = 2;
    private static final int MODE_DOW_GE_DOM = 3;
    private static final int MODE_DOW_LE_DOM = 4;

    private int rawOffset;
    private int dstSavings = 3_600_000;
    private int startYear;
    private boolean useDaylight;

    private int startMode;
    private int startMonth;
    private int startDay;
    private int startDayOfWeek;
    private int startTime;
    private int startTimeMode;

    private int endMode;
    private int endMonth;
    private int endDay;
    private int endDayOfWeek;
    private int endTime;
    private int endTimeMode;

    public SimpleTimeZone(int rawOffset, String ID) {
        this.rawOffset = rawOffset;
        setID(ID);
    }

    public SimpleTimeZone(int rawOffset, String ID,
                          int startMonth, int startDay, int startDayOfWeek, int startTime,
                          int endMonth, int endDay, int endDayOfWeek, int endTime) {
        this(rawOffset, ID, startMonth, startDay, startDayOfWeek, startTime, WALL_TIME,
                endMonth, endDay, endDayOfWeek, endTime, WALL_TIME, 3_600_000);
    }

    public SimpleTimeZone(int rawOffset, String ID,
                          int startMonth, int startDay, int startDayOfWeek, int startTime,
                          int endMonth, int endDay, int endDayOfWeek, int endTime, int dstSavings) {
        this(rawOffset, ID, startMonth, startDay, startDayOfWeek, startTime, WALL_TIME,
                endMonth, endDay, endDayOfWeek, endTime, WALL_TIME, dstSavings);
    }

    public SimpleTimeZone(int rawOffset, String ID,
                          int startMonth, int startDay, int startDayOfWeek, int startTime, int startTimeMode,
                          int endMonth, int endDay, int endDayOfWeek, int endTime, int endTimeMode,
                          int dstSavings) {
        setID(ID);
        this.rawOffset = rawOffset;
        setDSTSavings(dstSavings);
        setStartRule(startMonth, startDay, startDayOfWeek, startTime, startTimeMode);
        setEndRule(endMonth, endDay, endDayOfWeek, endTime, endTimeMode);
    }

    public void setStartYear(int year) { this.startYear = year; }

    public void setStartRule(int startMonth, int startDay, int startDayOfWeek, int startTime) {
        setStartRule(startMonth, startDay, startDayOfWeek, startTime, WALL_TIME);
    }

    public void setStartRule(int startMonth, int startDay, int startTime) {
        setStartRule(startMonth, startDay, 0, startTime, WALL_TIME);
    }

    public void setStartRule(int startMonth, int startDay, int startDayOfWeek, int startTime, boolean after) {
        if (after) setStartRule(startMonth, startDay, -startDayOfWeek, startTime, WALL_TIME);
        else setStartRule(startMonth, -startDay, -startDayOfWeek, startTime, WALL_TIME);
    }

    private void setStartRule(int month, int day, int dow, int time, int timeMode) {
        validateRule(month, day, dow, time, timeMode);
        this.startMonth = month;
        this.startTime = time;
        this.startTimeMode = timeMode;
        if (dow == 0) {
            this.startMode = MODE_DOM;
            this.startDay = day;
            this.startDayOfWeek = 0;
        } else if (dow > 0) {
            this.startMode = MODE_DOW_IN_MONTH;
            this.startDay = day;
            this.startDayOfWeek = dow;
        } else if (day > 0) {
            this.startMode = MODE_DOW_GE_DOM;
            this.startDay = day;
            this.startDayOfWeek = -dow;
        } else {
            this.startMode = MODE_DOW_LE_DOM;
            this.startDay = -day;
            this.startDayOfWeek = -dow;
        }
        this.useDaylight = (startMode != 0 && endMode != 0);
    }

    public void setEndRule(int endMonth, int endDay, int endDayOfWeek, int endTime) {
        setEndRule(endMonth, endDay, endDayOfWeek, endTime, WALL_TIME);
    }

    public void setEndRule(int endMonth, int endDay, int endTime) {
        setEndRule(endMonth, endDay, 0, endTime, WALL_TIME);
    }

    public void setEndRule(int endMonth, int endDay, int endDayOfWeek, int endTime, boolean after) {
        if (after) setEndRule(endMonth, endDay, -endDayOfWeek, endTime, WALL_TIME);
        else setEndRule(endMonth, -endDay, -endDayOfWeek, endTime, WALL_TIME);
    }

    private void setEndRule(int month, int day, int dow, int time, int timeMode) {
        validateRule(month, day, dow, time, timeMode);
        this.endMonth = month;
        this.endTime = time;
        this.endTimeMode = timeMode;
        if (dow == 0) {
            this.endMode = MODE_DOM;
            this.endDay = day;
            this.endDayOfWeek = 0;
        } else if (dow > 0) {
            this.endMode = MODE_DOW_IN_MONTH;
            this.endDay = day;
            this.endDayOfWeek = dow;
        } else if (day > 0) {
            this.endMode = MODE_DOW_GE_DOM;
            this.endDay = day;
            this.endDayOfWeek = -dow;
        } else {
            this.endMode = MODE_DOW_LE_DOM;
            this.endDay = -day;
            this.endDayOfWeek = -dow;
        }
        this.useDaylight = (startMode != 0 && endMode != 0);
    }

    private static void validateRule(int month, int day, int dow, int time, int timeMode) {
        if (month < 0 || month > 11) throw new IllegalArgumentException("Illegal month " + month);
        if (time < 0 || time >= 86_400_000) throw new IllegalArgumentException("Illegal time " + time);
        if (timeMode < WALL_TIME || timeMode > UTC_TIME) throw new IllegalArgumentException("Illegal time mode " + timeMode);
        if (dow < -7 || dow > 7) throw new IllegalArgumentException("Illegal day of week " + dow);
        if (day == 0 || day < -31 || day > 31) throw new IllegalArgumentException("Illegal day " + day);
    }

    public void setDSTSavings(int millisSavedDuringDST) {
        if (millisSavedDuringDST <= 0) throw new IllegalArgumentException("Illegal daylight saving value: " + millisSavedDuringDST);
        this.dstSavings = millisSavedDuringDST;
    }

    @Override
    public int getDSTSavings() {
        return useDaylight ? dstSavings : 0;
    }

    @Override
    public int getRawOffset() { return rawOffset; }

    @Override
    public void setRawOffset(int offsetMillis) { this.rawOffset = offsetMillis; }

    @Override
    public boolean useDaylightTime() { return useDaylight; }

    @Override
    public boolean inDaylightTime(Date date) {
        return getOffset(date.getTime()) != rawOffset;
    }

    @Override
    public int getOffset(long date) {
        if (!useDaylight) return rawOffset;
        long localStd = date + rawOffset;
        long epochDay = Math.floorDiv(localStd, 86_400_000L);
        int millisOfDay = (int) Math.floorMod(localStd, 86_400_000L);
        LocalDate d = LocalDate.ofEpochDay(epochDay);
        int calDow = (d.getDayOfWeek().getValue() % 7) + 1; // 1=Sun..7=Sat
        return getOffset(1, d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth(), calDow, millisOfDay);
    }

    @Override
    public int getOffset(int era, int year, int month, int day, int dayOfWeek, int millis) {
        if (era != 0 && era != 1) throw new IllegalArgumentException("Illegal era " + era);
        if (month < 0 || month > 11) throw new IllegalArgumentException("Illegal month " + month);
        if (dayOfWeek < 1 || dayOfWeek > 7) throw new IllegalArgumentException("Illegal day of week " + dayOfWeek);
        if (millis < 0 || millis >= 86_400_000) throw new IllegalArgumentException("Illegal millis " + millis);
        if (!useDaylight || era == 0 || year < startYear) return rawOffset;
        long cur = LocalDate.of(year, month + 1, day).toEpochDay() * 86_400_000L + millis;
        long startUtc = transitionUtcMillis(year, startMode, startMonth, startDay, startDayOfWeek, startTime, startTimeMode, false);
        long endUtc = transitionUtcMillis(year, endMode, endMonth, endDay, endDayOfWeek, endTime, endTimeMode, true);
        long curUtc = cur - rawOffset;
        boolean inDst;
        if (startUtc < endUtc) {
            inDst = curUtc >= startUtc && curUtc < endUtc;
        } else {
            inDst = curUtc >= startUtc || curUtc < endUtc;
        }
        return inDst ? rawOffset + dstSavings : rawOffset;
    }

    private long transitionUtcMillis(int year, int mode, int month, int day, int calDow, int time, int timeMode, boolean isEnd) {
        int isoMonth = month + 1;
        LocalDate first = LocalDate.of(year, isoMonth, 1);
        int dom;
        if (mode == MODE_DOM) {
            dom = Math.min(day, first.lengthOfMonth());
        } else if (mode == MODE_DOW_IN_MONTH) {
            int firstCalDow = (first.getDayOfWeek().getValue() % 7) + 1;
            int delta = Math.floorMod(calDow - firstCalDow, 7);
            if (day > 0) {
                dom = 1 + delta + (day - 1) * 7;
            } else {
                int len = first.lengthOfMonth();
                int lastCalDow = (LocalDate.of(year, isoMonth, len).getDayOfWeek().getValue() % 7) + 1;
                int back = Math.floorMod(lastCalDow - calDow, 7);
                dom = len - back + (day + 1) * 7;
            }
        } else if (mode == MODE_DOW_GE_DOM) {
            LocalDate base = LocalDate.of(year, isoMonth, Math.min(day, first.lengthOfMonth()));
            int baseDow = (base.getDayOfWeek().getValue() % 7) + 1;
            dom = base.getDayOfMonth() + Math.floorMod(calDow - baseDow, 7);
        } else {
            LocalDate base = LocalDate.of(year, isoMonth, Math.min(day, first.lengthOfMonth()));
            int baseDow = (base.getDayOfWeek().getValue() % 7) + 1;
            dom = base.getDayOfMonth() - Math.floorMod(baseDow - calDow, 7);
        }
        long epochMillis = LocalDate.of(year, isoMonth, dom).toEpochDay() * 86_400_000L + time;
        if (timeMode == UTC_TIME) return epochMillis;
        if (timeMode == STANDARD_TIME) return epochMillis - rawOffset;
        return epochMillis - rawOffset - (isEnd ? dstSavings : 0);
    }

    @Override
    public boolean hasSameRules(TimeZone other) {
        if (this == other) return true;
        if (!(other instanceof SimpleTimeZone o)) return false;
        return rawOffset == o.rawOffset && useDaylight == o.useDaylight
                && (!useDaylight || (dstSavings == o.dstSavings && startMode == o.startMode
                && startMonth == o.startMonth && startDay == o.startDay
                && startDayOfWeek == o.startDayOfWeek && startTime == o.startTime && startTimeMode == o.startTimeMode
                && endMode == o.endMode && endMonth == o.endMonth && endDay == o.endDay
                && endDayOfWeek == o.endDayOfWeek && endTime == o.endTime && endTimeMode == o.endTimeMode
                && startYear == o.startYear));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof SimpleTimeZone o && Objects.equals(getID(), o.getID()) && hasSameRules(o);
    }

    @Override
    public int hashCode() {
        return rawOffset ^ startMonth ^ startDay ^ endMonth ^ endDay;
    }

    @Override
    public String toString() {
        return getClass().getName() + "[id=" + getID() + ",offset=" + rawOffset
                + ",dstSavings=" + dstSavings + ",useDaylight=" + useDaylight + "]";
    }
}
