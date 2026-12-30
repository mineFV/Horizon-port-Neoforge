package java.text;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

/** The model of java.text.SimpleDateFormat for Locale.ROOT and English locales. */
public class SimpleDateFormat extends DateFormat {
    private String pattern;
    private DateFormatSymbols symbols;
    private final Locale locale;
    private final WeekFields weekFields;
    private Date twoDigitStart;
    private ArrayList<Token> tokens;

    private static final class Token {
        final char kind; // 0 for literal, otherwise pattern letter
        final int count;
        final String literal;

        Token(char kind, int count, String literal) {
            this.kind = kind;
            this.count = count;
            this.literal = literal;
        }
    }

    public SimpleDateFormat() {
        this(localizedPattern(SHORT, SHORT, Locale.ROOT), Locale.ROOT);
    }

    public SimpleDateFormat(String pattern) {
        this(pattern, Locale.ROOT);
    }

    public SimpleDateFormat(String pattern, Locale locale) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(locale, "locale");
        this.locale = locale;
        this.weekFields = WeekFields.of(locale);
        this.symbols = DateFormatSymbols.getInstance(locale);
        this.twoDigitStart = default2DigitStart();
        applyPattern(pattern);
    }

    public SimpleDateFormat(String pattern, DateFormatSymbols formatSymbols) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(formatSymbols, "formatSymbols");
        this.locale = Locale.ROOT;
        this.weekFields = defaultWeekFields();
        this.symbols = (DateFormatSymbols) formatSymbols.clone();
        this.twoDigitStart = default2DigitStart();
        applyPattern(pattern);
    }

    private static WeekFields defaultWeekFields() {
        String key = NumberFormat.jDefaultKey();
        if (key != null && (key.startsWith("fr") || key.startsWith("de") || key.startsWith("it") || key.endsWith("_GB"))) {
            return WeekFields.ISO;
        }
        return WeekFields.SUNDAY_START;
    }

    private static Date default2DigitStart() {
        ZonedDateTime now = Instant.now().atZone(ZoneId.systemDefault());
        return Date.from(now.minusYears(80).toInstant());
    }

    public void set2DigitYearStart(Date startDate) {
        this.twoDigitStart = new Date(Objects.requireNonNull(startDate, "startDate").getTime());
    }

    public Date get2DigitYearStart() {
        return (Date) twoDigitStart.clone();
    }

    public String toPattern() { return pattern; }

    public String toLocalizedPattern() { return pattern; }

    public void applyPattern(String pattern) {
        Objects.requireNonNull(pattern, "pattern");
        this.tokens = compile(pattern);
        this.pattern = pattern;
    }

    public void applyLocalizedPattern(String pattern) {
        applyPattern(pattern);
    }

    public DateFormatSymbols getDateFormatSymbols() {
        return (DateFormatSymbols) symbols.clone();
    }

    public void setDateFormatSymbols(DateFormatSymbols newFormatSymbols) {
        this.symbols = (DateFormatSymbols) Objects.requireNonNull(newFormatSymbols).clone();
    }

    private static ArrayList<Token> compile(String pat) {
        ArrayList<Token> list = new ArrayList<>();
        int n = pat.length();
        int i = 0;
        StringBuilder lit = new StringBuilder();
        while (i < n) {
            char ch = pat.charAt(i);
            if (ch == '\'') {
                i++;
                if (i < n && pat.charAt(i) == '\'') {
                    lit.append('\'');
                    i++;
                    continue;
                }
                boolean closed = false;
                while (i < n) {
                    char c2 = pat.charAt(i++);
                    if (c2 == '\'') {
                        if (i < n && pat.charAt(i) == '\'') {
                            lit.append('\'');
                            i++;
                        } else {
                            closed = true;
                            break;
                        }
                    } else {
                        lit.append(c2);
                    }
                }
                if (!closed) throw new IllegalArgumentException("Unterminated quote in pattern: " + pat);
            } else if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) {
                if (!lit.isEmpty()) {
                    list.add(new Token((char) 0, 0, lit.toString()));
                    lit.setLength(0);
                }
                if ("GyYMwWDdFEuaHkKhmsSzZX".indexOf(ch) < 0) {
                    throw new IllegalArgumentException("Illegal pattern character '" + ch + "'");
                }
                int start = i;
                while (i < n && pat.charAt(i) == ch) i++;
                int count = i - start;
                if (ch == 'X' && count > 3) {
                    throw new IllegalArgumentException("invalid ISO 8601 format: length=" + count);
                }
                list.add(new Token(ch, count, null));
            } else {
                lit.append(ch);
                i++;
            }
        }
        if (!lit.isEmpty()) list.add(new Token((char) 0, 0, lit.toString()));
        return list;
    }

    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(toAppendTo, "toAppendTo");
        if (pos != null) {
            pos.setBeginIndex(0);
            pos.setEndIndex(0);
        }
        boolean recordedPos = false;
        long ms = date.getTime();
        int offMs = timeZone.getOffset(ms);
        ZoneOffset zo = ZoneOffset.ofTotalSeconds(offMs / 1000);
        Instant inst = Instant.ofEpochMilli(ms);
        ZonedDateTime zdt = inst.atZone(zo);
        int year = zdt.getYear();
        int era = year <= 0 ? 0 : 1;
        int yearOfEra = year <= 0 ? 1 - year : year;
        int month0 = zdt.getMonthValue() - 1;
        int dom = zdt.getDayOfMonth();
        int doy = zdt.getDayOfYear();
        int isoDow = zdt.getDayOfWeek().getValue(); // 1=Mon..7=Sun
        int calDow = (isoDow % 7) + 1; // 1=Sun..7=Sat
        int hour24 = zdt.getHour();
        int min = zdt.getMinute();
        int sec = zdt.getSecond();
        int millis = (int) Math.floorMod(ms, 1000L);
        boolean dst = timeZone.inDaylightTime(date);

        for (Token tok : tokens) {
            if (tok.kind == 0) {
                toAppendTo.append(tok.literal);
                continue;
            }
            int fStart = toAppendTo.length();
            Format.Field attr = null;
            int fid = -1;
            switch (tok.kind) {
                case 'G' -> {
                    attr = Field.ERA; fid = ERA_FIELD;
                    String[] eras = symbols.getEras();
                    toAppendTo.append(era < eras.length ? eras[era] : (era == 0 ? "BC" : "AD"));
                }
                case 'y' -> {
                    attr = Field.YEAR; fid = YEAR_FIELD;
                    if (tok.count == 2) appendZeroPad(toAppendTo, yearOfEra % 100, 2);
                    else appendZeroPad(toAppendTo, yearOfEra, tok.count);
                }
                case 'Y' -> {
                    attr = Field.YEAR; fid = YEAR_FIELD;
                    int wby = zdt.get(IsoFields.WEEK_BASED_YEAR);
                    if (tok.count == 2) appendZeroPad(toAppendTo, Math.abs(wby) % 100, 2);
                    else appendZeroPad(toAppendTo, wby, tok.count);
                }
                case 'M', 'L' -> {
                    attr = Field.MONTH; fid = MONTH_FIELD;
                    if (tok.count >= 4) toAppendTo.append(symbols.getMonths()[month0]);
                    else if (tok.count == 3) toAppendTo.append(symbols.getShortMonths()[month0]);
                    else appendZeroPad(toAppendTo, month0 + 1, tok.count);
                }
                case 'd' -> {
                    attr = Field.DAY_OF_MONTH; fid = DATE_FIELD;
                    appendZeroPad(toAppendTo, dom, tok.count);
                }
                case 'D' -> {
                    attr = Field.DAY_OF_YEAR; fid = DAY_OF_YEAR_FIELD;
                    appendZeroPad(toAppendTo, doy, tok.count);
                }
                case 'F' -> {
                    attr = Field.DAY_OF_WEEK_IN_MONTH; fid = DAY_OF_WEEK_IN_MONTH_FIELD;
                    appendZeroPad(toAppendTo, (dom - 1) / 7 + 1, tok.count);
                }
                case 'E' -> {
                    attr = Field.DAY_OF_WEEK; fid = DAY_OF_WEEK_FIELD;
                    toAppendTo.append(tok.count >= 4 ? symbols.getWeekdays()[calDow] : symbols.getShortWeekdays()[calDow]);
                }
                case 'u' -> {
                    attr = Field.DAY_OF_WEEK; fid = DAY_OF_WEEK_FIELD;
                    appendZeroPad(toAppendTo, isoDow, tok.count);
                }
                case 'w' -> {
                    attr = Field.WEEK_OF_YEAR; fid = WEEK_OF_YEAR_FIELD;
                    appendZeroPad(toAppendTo, zdt.toLocalDate().get(weekFields.weekOfWeekBasedYear()), tok.count);
                }
                case 'W' -> {
                    attr = Field.WEEK_OF_MONTH; fid = WEEK_OF_MONTH_FIELD;
                    appendZeroPad(toAppendTo, zdt.toLocalDate().get(weekFields.weekOfMonth()), tok.count);
                }
                case 'a' -> {
                    attr = Field.AM_PM; fid = AM_PM_FIELD;
                    toAppendTo.append(symbols.getAmPmStrings()[hour24 < 12 ? 0 : 1]);
                }
                case 'H' -> {
                    attr = Field.HOUR_OF_DAY0; fid = HOUR_OF_DAY0_FIELD;
                    appendZeroPad(toAppendTo, hour24, tok.count);
                }
                case 'k' -> {
                    attr = Field.HOUR_OF_DAY1; fid = HOUR_OF_DAY1_FIELD;
                    appendZeroPad(toAppendTo, hour24 == 0 ? 24 : hour24, tok.count);
                }
                case 'K' -> {
                    attr = Field.HOUR0; fid = HOUR0_FIELD;
                    appendZeroPad(toAppendTo, hour24 % 12, tok.count);
                }
                case 'h' -> {
                    attr = Field.HOUR1; fid = HOUR1_FIELD;
                    int h12 = hour24 % 12;
                    appendZeroPad(toAppendTo, h12 == 0 ? 12 : h12, tok.count);
                }
                case 'm' -> {
                    attr = Field.MINUTE; fid = MINUTE_FIELD;
                    appendZeroPad(toAppendTo, min, tok.count);
                }
                case 's' -> {
                    attr = Field.SECOND; fid = SECOND_FIELD;
                    appendZeroPad(toAppendTo, sec, tok.count);
                }
                case 'S' -> {
                    attr = Field.MILLISECOND; fid = MILLISECOND_FIELD;
                    appendZeroPad(toAppendTo, millis, tok.count);
                }
                case 'z' -> {
                    attr = Field.TIME_ZONE; fid = TIMEZONE_FIELD;
                    int style = tok.count >= 4 ? TimeZone.LONG : TimeZone.SHORT;
                    toAppendTo.append(lookupZoneName(timeZone, dst, style));
                }
                case 'Z' -> {
                    attr = Field.TIME_ZONE; fid = TIMEZONE_FIELD;
                    appendRfc822Offset(toAppendTo, offMs);
                }
                case 'X' -> {
                    attr = Field.TIME_ZONE; fid = TIMEZONE_FIELD;
                    appendIsoOffset(toAppendTo, offMs, tok.count);
                }
            }
            if (!recordedPos && pos != null && pos.matches(attr, fid)) {
                pos.setBeginIndex(fStart);
                pos.setEndIndex(toAppendTo.length());
                recordedPos = true;
            }
        }
        return toAppendTo;
    }

    private String lookupZoneName(TimeZone tz, boolean dst, int style) {
        String zid = tz.getID();
        String[][] zs = symbols.getZoneStrings();
        for (String[] row : zs) {
            if (row[0].equals(zid)) {
                if (dst) return style == TimeZone.LONG ? row[3] : row[4];
                return style == TimeZone.LONG ? row[1] : row[2];
            }
        }
        return tz.getDisplayName(dst, style, locale);
    }

    private static void appendZeroPad(StringBuffer b, int val, int width) {
        String s = Integer.toString(val);
        for (int i = s.length(); i < width; i++) b.append('0');
        b.append(s);
    }

    private static void appendRfc822Offset(StringBuffer b, int offMs) {
        int totalMin = Math.abs(offMs) / 60_000;
        b.append(offMs < 0 ? '-' : '+');
        appendZeroPad(b, totalMin / 60, 2);
        appendZeroPad(b, totalMin % 60, 2);
    }

    private static void appendIsoOffset(StringBuffer b, int offMs, int count) {
        if (offMs == 0) {
            b.append('Z');
            return;
        }
        int totalMin = Math.abs(offMs) / 60_000;
        b.append(offMs < 0 ? '-' : '+');
        appendZeroPad(b, totalMin / 60, 2);
        if (count >= 2) {
            if (count == 3) b.append(':');
            appendZeroPad(b, totalMin % 60, 2);
        }
    }

    @Override
    public Date parse(String text, ParsePosition pos) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(pos, "pos");
        int start = pos.getIndex();
        if (start < 0 || start > text.length()) {
            pos.setErrorIndex(start);
            return null;
        }
        int cur = start;
        int era = 1;
        int year = 1970;
        boolean hasYear = false;
        int month = 1;
        int day = 1;
        int doy = -1;
        int hour = 0;
        boolean hasHour12 = false;
        int hour12 = 0;
        int ampm = -1;
        int min = 0;
        int sec = 0;
        int millis = 0;
        Integer parsedOffsetMs = null;
        TimeZone parsedTz = null;

        int nTok = tokens.size();
        for (int ti = 0; ti < nTok; ti++) {
            Token tok = tokens.get(ti);
            if (tok.kind == 0) {
                String lit = tok.literal;
                if (!text.regionMatches(cur, lit, 0, lit.length())) {
                    pos.setErrorIndex(cur);
                    return null;
                }
                cur += lit.length();
                continue;
            }
            boolean obeyCount = (ti + 1 < nTok && isNumericToken(tokens.get(ti + 1)));
            int maxDigits = obeyCount ? tok.count : 19;
            switch (tok.kind) {
                case 'G' -> {
                    int[] matched = matchArray(text, cur, symbols.getEras(), 0);
                    if (matched == null) { pos.setErrorIndex(cur); return null; }
                    era = matched[0];
                    cur = matched[1];
                }
                case 'y', 'Y' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, true);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    int digits = num[2];
                    int val = num[0];
                    if (tok.count == 2 && digits == 2 && val >= 0) {
                        val = resolve2DigitYear(val);
                    }
                    year = val;
                    hasYear = true;
                    cur = num[1];
                }
                case 'M', 'L' -> {
                    if (tok.count >= 3) {
                        int[] m = matchArray(text, cur, symbols.getMonths(), 0);
                        if (m == null) m = matchArray(text, cur, symbols.getShortMonths(), 0);
                        if (m == null) { pos.setErrorIndex(cur); return null; }
                        month = m[0] + 1;
                        cur = m[1];
                    } else {
                        int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                        if (num == null) { pos.setErrorIndex(cur); return null; }
                        month = num[0];
                        cur = num[1];
                    }
                }
                case 'd' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    day = num[0];
                    cur = num[1];
                }
                case 'D' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    doy = num[0];
                    cur = num[1];
                }
                case 'E' -> {
                    int[] m = matchArray(text, cur, symbols.getWeekdays(), 1);
                    if (m == null) m = matchArray(text, cur, symbols.getShortWeekdays(), 1);
                    if (m == null) { pos.setErrorIndex(cur); return null; }
                    cur = m[1];
                }
                case 'u', 'F', 'w', 'W' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    cur = num[1];
                }
                case 'a' -> {
                    int[] m = matchArray(text, cur, symbols.getAmPmStrings(), 0);
                    if (m == null) { pos.setErrorIndex(cur); return null; }
                    ampm = m[0];
                    cur = m[1];
                }
                case 'H' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    hour = num[0];
                    cur = num[1];
                }
                case 'k' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    hour = num[0] == 24 ? 0 : num[0];
                    cur = num[1];
                }
                case 'K' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    hour12 = num[0];
                    hasHour12 = true;
                    cur = num[1];
                }
                case 'h' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    hour12 = num[0] == 12 ? 0 : num[0];
                    hasHour12 = true;
                    cur = num[1];
                }
                case 'm' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    min = num[0];
                    cur = num[1];
                }
                case 's' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    sec = num[0];
                    cur = num[1];
                }
                case 'S' -> {
                    int[] num = readSignedOrUnsigned(text, cur, maxDigits, false);
                    if (num == null) { pos.setErrorIndex(cur); return null; }
                    millis = num[0];
                    cur = num[1];
                }
                case 'Z' -> {
                    int[] off = parseRfc822Offset(text, cur);
                    if (off == null) { pos.setErrorIndex(cur); return null; }
                    parsedOffsetMs = off[0];
                    cur = off[1];
                }
                case 'X' -> {
                    int[] off = parseIsoOffset(text, cur, tok.count);
                    if (off == null) { pos.setErrorIndex(cur); return null; }
                    parsedOffsetMs = off[0];
                    cur = off[1];
                }
                case 'z' -> {
                    int[] tzRes = parseZoneText(text, cur);
                    if (tzRes == null) { pos.setErrorIndex(cur); return null; }
                    parsedOffsetMs = tzRes[0];
                    cur = tzRes[1];
                }
            }
        }
        if (hasHour12) {
            hour = hour12 + (ampm == 1 ? 12 : 0);
        }
        int isoYear = hasYear ? (era == 0 ? 1 - year : year) : 1970;
        try {
            LocalDate ld;
            if (!lenient) {
                if (month < 1 || month > 12) { pos.setErrorIndex(cur); return null; }
                if (hour < 0 || hour > 23 || min < 0 || min > 59 || sec < 0 || sec > 59 || millis < 0 || millis > 999) {
                    pos.setErrorIndex(cur);
                    return null;
                }
                ld = doy >= 0 ? LocalDate.ofYearDay(isoYear, doy) : LocalDate.of(isoYear, month, day);
            } else {
                if (doy >= 0) {
                    ld = LocalDate.of(isoYear, 1, 1).plusDays(doy - 1L);
                } else {
                    ld = LocalDate.of(isoYear, 1, 1).plusMonths(month - 1L).plusDays(day - 1L);
                }
            }
            LocalDateTime ldt = ld.atStartOfDay().plusHours(hour).plusMinutes(min).plusSeconds(sec).plusNanos(millis * 1_000_000L);
            long epochMs;
            if (parsedOffsetMs != null) {
                ZoneOffset zo = ZoneOffset.ofTotalSeconds(parsedOffsetMs / 1000);
                epochMs = ldt.toEpochSecond(zo) * 1000L + (ldt.getNano() / 1_000_000L);
            } else {
                TimeZone tz = parsedTz != null ? parsedTz : timeZone;
                epochMs = ldt.atZone(tz.toZoneId()).toInstant().toEpochMilli();
            }
            pos.setIndex(cur);
            return new Date(epochMs);
        } catch (RuntimeException ex) {
            pos.setErrorIndex(cur);
            return null;
        }
    }

    private int resolve2DigitYear(int twoDigit) {
        int startYear = Instant.ofEpochMilli(twoDigitStart.getTime()).atZone(timeZone.toZoneId()).getYear();
        int century = (startYear / 100) * 100;
        int candidate = century + twoDigit;
        if (candidate < startYear) candidate += 100;
        return candidate;
    }

    private static boolean isNumericToken(Token t) {
        return switch (t.kind) {
            case 'y', 'Y', 'd', 'D', 'F', 'u', 'w', 'W', 'H', 'k', 'K', 'h', 'm', 's', 'S' -> true;
            case 'M', 'L' -> t.count < 3;
            default -> false;
        };
    }

    private static int[] readSignedOrUnsigned(String text, int pos, int maxDigits, boolean allowNeg) {
        int len = text.length();
        int cur = pos;
        boolean neg = false;
        if (allowNeg && cur < len && text.charAt(cur) == '-') {
            neg = true;
            cur++;
        }
        int start = cur;
        int val = 0;
        int count = 0;
        while (cur < len && count < maxDigits) {
            char c = text.charAt(cur);
            if (c < '0' || c > '9') break;
            val = val * 10 + (c - '0');
            cur++;
            count++;
        }
        if (count == 0) return null;
        return new int[]{neg ? -val : val, cur, count};
    }

    private static int[] matchArray(String text, int pos, String[] entries, int startIdx) {
        int bestIdx = -1;
        int bestLen = 0;
        for (int i = startIdx; i < entries.length; i++) {
            String s = entries[i];
            if (s != null && !s.isEmpty() && s.length() > bestLen && text.regionMatches(true, pos, s, 0, s.length())) {
                bestIdx = i;
                bestLen = s.length();
            }
        }
        return bestIdx >= 0 ? new int[]{bestIdx, pos + bestLen} : null;
    }

    private static int[] parseRfc822Offset(String text, int pos) {
        if (pos + 5 > text.length()) return null;
        char sign = text.charAt(pos);
        if (sign != '+' && sign != '-') return null;
        int h = twoDigits(text, pos + 1);
        int m = twoDigits(text, pos + 3);
        if (h < 0 || m < 0 || h > 23 || m > 59) return null;
        int ms = (h * 60 + m) * 60_000 * (sign == '-' ? -1 : 1);
        return new int[]{ms, pos + 5};
    }

    private static int[] parseIsoOffset(String text, int pos, int count) {
        if (pos >= text.length()) return null;
        if (text.charAt(pos) == 'Z') return new int[]{0, pos + 1};
        char sign = text.charAt(pos);
        if (sign != '+' && sign != '-') return null;
        int h = twoDigits(text, pos + 1);
        if (h < 0 || h > 23) return null;
        int cur = pos + 3;
        int m = 0;
        if (count >= 2) {
            if (count == 3) {
                if (cur >= text.length() || text.charAt(cur) != ':') return null;
                cur++;
            }
            m = twoDigits(text, cur);
            if (m < 0 || m > 59) return null;
            cur += 2;
        }
        int ms = (h * 60 + m) * 60_000 * (sign == '-' ? -1 : 1);
        return new int[]{ms, cur};
    }

    private int[] parseZoneText(String text, int pos) {
        if (text.regionMatches(true, pos, "GMT", 0, 3)) {
            int cur = pos + 3;
            if (cur < text.length() && (text.charAt(cur) == '+' || text.charAt(cur) == '-')) {
                char sign = text.charAt(cur++);
                int h = 0;
                int hd = 0;
                while (cur < text.length() && hd < 2 && text.charAt(cur) >= '0' && text.charAt(cur) <= '9') {
                    h = h * 10 + (text.charAt(cur++) - '0');
                    hd++;
                }
                if (hd == 0) return null;
                int m = 0;
                if (cur < text.length() && text.charAt(cur) == ':') {
                    cur++;
                    m = twoDigits(text, cur);
                    if (m < 0) return null;
                    cur += 2;
                }
                int ms = (h * 60 + m) * 60_000 * (sign == '-' ? -1 : 1);
                return new int[]{ms, cur};
            }
            return new int[]{0, cur};
        }
        String[][] zs = symbols.getZoneStrings();
        int bestLen = 0;
        int bestOff = 0;
        for (String[] row : zs) {
            for (int c = 1; c < row.length; c++) {
                String name = row[c];
                if (name != null && name.length() > bestLen && text.regionMatches(true, pos, name, 0, name.length())) {
                    TimeZone tz = TimeZone.getTimeZone(row[0]);
                    bestOff = tz.getRawOffset() + (c >= 3 ? tz.getDSTSavings() : 0);
                    bestLen = name.length();
                }
            }
        }
        if (bestLen > 0) return new int[]{bestOff, pos + bestLen};
        return null;
    }

    private static int twoDigits(String s, int p) {
        if (p + 2 > s.length()) return -1;
        char a = s.charAt(p), b = s.charAt(p + 1);
        if (a < '0' || a > '9' || b < '0' || b > '9') return -1;
        return (a - '0') * 10 + (b - '0');
    }

    @Override
    public Object clone() {
        SimpleDateFormat copy = (SimpleDateFormat) super.clone();
        copy.symbols = (DateFormatSymbols) symbols.clone();
        copy.twoDigitStart = (Date) twoDigitStart.clone();
        return copy;
    }

    @Override
    public int hashCode() {
        return pattern.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        SimpleDateFormat o = (SimpleDateFormat) obj;
        return pattern.equals(o.pattern) && symbols.equals(o.symbols);
    }
}
