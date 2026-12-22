import java.time.Instant;
import java.time.ZoneId;
import java.time.zone.ZoneRules;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;

/**
 * What the JDK gives as a zone's offset from UTC, for localtime_check to compare with what jlocaltime reads in the
 * system's zone files, a line each: "zone instant offset". With --default, the offsets of the JVM's default zone (TZ
 * decides it), "- instant offset". With --all, every zone the JDK has, but in the years the two databases may differ
 * (by hand: a zone's rules change with the database's version).
 */
public final class LocalTimeCheck {
    /** Zones of all kinds: half hours, a summer time of half an hour, one that is winter's, both hemispheres, none, rules long settled. */
    private static final List<String> ZONES = List.of("Europe/Paris", "Europe/London", "Europe/Dublin", "America/New_York", "America/St_Johns", "America/Los_Angeles",
            "America/Sao_Paulo", "America/Santiago", "Australia/Sydney", "Australia/Lord_Howe", "Asia/Kolkata", "Asia/Kathmandu", "Asia/Tokyo", "Asia/Tehran",
            "Pacific/Auckland", "Pacific/Chatham", "Pacific/Apia", "Pacific/Kiritimati", "Antarctica/Troll", "Africa/Johannesburg", "Etc/GMT+5", "UTC");

    private LocalTimeCheck() {}

    public static void main(String[] args) {
        String how = args.length > 0 ? args[0] : "";
        Random random = new Random(20261222);
        StringBuilder out = new StringBuilder();
        if (how.equals("--default")) {
            TimeZone zone = TimeZone.getDefault();
            for (int i = 0; i < 200; i++) {
                long t = 1_500_000_000L + (long) (random.nextDouble() * 600_000_000L);
                out.append("- ").append(t).append(' ').append(zone.getOffset(t * 1000) / 1000).append('\n');
            }
        } else {
            for (String name : how.equals("--all") ? ZoneId.getAvailableZoneIds().stream().sorted().toList() : ZONES) {
                ZoneRules rules = ZoneId.of(name).getRules();
                // From 1980 to 2100 (what is older is rounded otherwise in places); the days a change comes, its hours.
                for (int i = 0; i < 400; i++) line(out, name, rules, 315_532_800L + (long) (random.nextDouble() * 3_786_912_000L));
                Instant at = Instant.ofEpochSecond(1_000_000_000L);
                for (int i = 0; i < 60; i++) {
                    java.time.zone.ZoneOffsetTransition next = rules.nextTransition(at);
                    if (next == null) break;
                    at = next.getInstant();
                    for (long d : new long[] {-3600, -1, 0, 1, 3600}) line(out, name, rules, at.getEpochSecond() + d);
                }
            }
        }
        System.out.print(out);
    }

    private static void line(StringBuilder out, String name, ZoneRules rules, long t) {
        out.append(name).append(' ').append(t).append(' ').append(rules.getOffset(Instant.ofEpochSecond(t)).getTotalSeconds()).append('\n');
    }
}
