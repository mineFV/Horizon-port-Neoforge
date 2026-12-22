/// The offset of the system's local time from UTC, for java.time's now(): in the zone a JDK takes as its default on
/// Linux and macOS (observed on Java 21 and 25, 2026-12-22): the one TZ names, a ":" or "posix/" before its name left
/// out, else the one /etc/localtime is. Its rules are read in the system's zone files (TZif, RFC 8536), made from the
/// same IANA database as the JDK's own, of another version maybe. Any other TZ (a POSIX rule, a path, a zone of the
/// "right" files, a name there is no file of) says it can't be told: the JDK makes a fixed offset of some, GMT of others.
#[allow(dead_code)]
mod jlocaltime {
    /// Where the system's zone files are.
    const ZONES: &str = "/usr/share/zoneinfo/";

    /// The local time's offset at an instant (seconds since 1970), in seconds east of UTC; else why it can't be told.
    pub fn offset(seconds: i64) -> Result<i32, String> {
        if !cfg!(unix) {
            return Err("the system's time zone can't be read on this system".to_string());
        }
        let path = match std::env::var_os("TZ") {
            None => "/etc/localtime".to_string(),
            Some(tz) if tz.is_empty() => "/etc/localtime".to_string(),
            Some(tz) => {
                let tz = tz.to_string_lossy().into_owned();
                zone(&tz).map(|name| format!("{ZONES}{name}")).ok_or_else(|| format!("TZ={tz} isn't the plain name of a time zone"))?
            }
        };
        let file = std::fs::read(&path).map_err(|e| format!("{path}: {e}"))?;
        offset_in(&file, seconds).ok_or_else(|| format!("{path} isn't a time zone's file as RFC 8536 has them"))
    }

    /// The zone a TZ names, when it is a plain name ("Europe/Paris", "UTC").
    fn zone(tz: &str) -> Option<&str> {
        let name = tz.strip_prefix(':').unwrap_or(tz);
        let name = name.strip_prefix("posix/").unwrap_or(name);
        let plain = name.split('/').all(|part| {
            part.starts_with(|c: char| c.is_ascii_alphabetic()) && part.chars().all(|c| c.is_ascii_alphanumeric() || matches!(c, '_' | '-' | '+'))
        });
        // Files there that name no zone of the JDK's.
        let other = name.starts_with("right/") || matches!(name, "Factory" | "localtime" | "posixrules" | "leapseconds" | "SECURITY");
        // GMT+2 and the like are offsets to the JDK, not files.
        let offset = name.starts_with("GMT") && name.len() > 3 && name.contains(['+', '-']);
        (plain && !other && !offset).then_some(name)
    }

    /// A big-endian number of 4 or 8 bytes, signed.
    fn number(file: &[u8], at: usize, bytes: usize) -> Option<i64> {
        let mut n = 0i64;
        for b in file.get(at..at.checked_add(bytes)?)? {
            n = (n << 8) | i64::from(*b);
        }
        Some(if bytes == 4 { i64::from(n as i32) } else { n })
    }

    /// The offset a zone's file (TZif) gives at an instant; None when it isn't of that form, or counts leap seconds.
    pub fn offset_in(file: &[u8], seconds: i64) -> Option<i32> {
        // The counts of a header: UT/local and standard/wall indicators, leap seconds, transitions, types, characters.
        let counts = |at: usize| -> Option<[usize; 6]> {
            let mut counts = [0; 6];
            for (i, count) in counts.iter_mut().enumerate() {
                *count = usize::try_from(number(file, at + 20 + 4 * i, 4)?).ok()?;
            }
            (file.get(at..at + 4)? == b"TZif").then_some(counts)
        };
        let after = |at: usize, c: [usize; 6], time: usize| at + 44 + c[3] * (time + 1) + c[4] * 6 + c[5] + c[2] * (time + 4) + c[1] + c[0];
        let (mut at, mut time, mut c) = (0, 4, counts(0)?);
        let later = *file.get(4)? >= b'2';
        if later {
            // Its second part, of 8-byte times, and the rule for what comes after its last transition.
            at = after(0, c, 4);
            time = 8;
            c = counts(at)?;
        }
        if c[2] > 0 || c[4] == 0 {
            return None;
        }
        let (times, kinds) = (at + 44, at + 44 + c[3] * time);
        let types = kinds + c[3];
        let of_type = |kind: usize| if kind < c[4] { number(file, types + 6 * kind, 4).map(|o| o as i32) } else { None };
        // How many of its transitions are at that instant or before.
        let (mut from, mut to) = (0, c[3]);
        while from < to {
            let middle = (from + to) / 2;
            if number(file, times + middle * time, time)? <= seconds {
                from = middle + 1;
            } else {
                to = middle;
            }
        }
        if from == c[3] && later {
            let rest = file.get(after(at, c, 8)..)?.strip_prefix(b"\n")?;
            let rule = rest.split(|b| *b == b'\n').next()?;
            if !rule.is_empty() {
                return offset_by(rule, seconds);
            }
        }
        // Before the first one, the first type (RFC 8536, 3.2).
        if from == 0 { of_type(0) } else { of_type(usize::from(*file.get(kinds + from - 1)?)) }
    }

    /// A rule's text being read (POSIX's TZ: "CET-1CEST,M3.5.0,M10.5.0/3").
    struct Rule<'a>(&'a [u8]);

    impl Rule<'_> {
        fn take(&mut self, byte: u8) -> bool {
            let here = self.0.first() == Some(&byte);
            if here {
                self.0 = &self.0[1..];
            }
            here
        }

        fn digits(&mut self) -> Option<i64> {
            let n = self.0.iter().take_while(|b| b.is_ascii_digit()).count();
            if n == 0 || n > 4 {
                return None;
            }
            let value = self.0[..n].iter().fold(0, |v, b| v * 10 + i64::from(b - b'0'));
            self.0 = &self.0[n..];
            Some(value)
        }

        /// A zone's abbreviation: letters, or anything between < and >.
        fn name(&mut self) -> Option<()> {
            let n = if self.take(b'<') {
                self.0.iter().position(|b| *b == b'>')? + 1
            } else {
                self.0.iter().take_while(|b| b.is_ascii_alphabetic()).count()
            };
            self.0 = &self.0[n..];
            (n >= 3).then_some(())
        }

        /// Hours, minutes and seconds ("[+-]hh[:mm[:ss]]"), in seconds.
        fn time(&mut self) -> Option<i64> {
            let negative = self.take(b'-');
            if !negative {
                self.take(b'+');
            }
            let mut time = self.digits()? * 3600;
            if self.take(b':') {
                time += self.digits()? * 60;
                if self.take(b':') {
                    time += self.digits()?;
                }
            }
            Some(if negative { -time } else { time })
        }

        /// A change's day and time in a year, in seconds since 1970 as if local time were UTC.
        fn change(&mut self, year: i64) -> Option<i64> {
            let first = days(year, 1);
            let leap = days(year + 1, 1) - first == 366;
            let day = if self.take(b'M') {
                // The w-th day d of the week (0: Sunday) of a month, the last for 5.
                let month = self.digits()?;
                if !(1..=12).contains(&month) || !self.take(b'.') {
                    return None;
                }
                let week = self.digits()?;
                if !(1..=5).contains(&week) || !self.take(b'.') {
                    return None;
                }
                let weekday = self.digits()?;
                let (start, end) = (days(year, month), if month == 12 { days(year + 1, 1) } else { days(year, month + 1) });
                // 1970 began on a Thursday.
                let mut day = start + (weekday - (start + 4)).rem_euclid(7) + (week - 1) * 7;
                if day >= end {
                    day -= 7;
                }
                day
            } else if self.take(b'J') {
                // The n-th day, 29 February never counted.
                let n = self.digits()?;
                first + n - 1 + i64::from(leap && n >= 60)
            } else {
                first + self.digits()?
            };
            let time = if self.take(b'/') { self.time()? } else { 7200 };
            Some(day * 86400 + time)
        }
    }

    /// The days from 1970-01-01 to a month's first day.
    fn days(year: i64, month: i64) -> i64 {
        const BEFORE: [i64; 12] = [0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334];
        let leap = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
        let earlier = year - 1;
        365 * (year - 1970) + (earlier.div_euclid(4) - 492) - (earlier.div_euclid(100) - 19) + (earlier.div_euclid(400) - 4)
            + BEFORE[(month - 1) as usize]
            + i64::from(leap && month > 2)
    }

    /// The offset a rule gives at an instant.
    fn offset_by(rule: &[u8], seconds: i64) -> Option<i32> {
        let mut rule = Rule(rule);
        rule.name()?;
        let standard = -rule.time()?;
        if rule.0.is_empty() {
            return i32::try_from(standard).ok();
        }
        rule.name()?;
        let summer = if rule.0.first() == Some(&b',') { standard + 3600 } else { -rule.time()? };
        // The year it is there.
        let day = (seconds + standard).div_euclid(86400);
        let mut year = 1970 + day.div_euclid(366);
        while days(year + 1, 1) <= day {
            year += 1;
        }
        while days(year, 1) > day {
            year -= 1;
        }
        if !rule.take(b',') {
            return None;
        }
        let start = rule.change(year)? - standard;
        if !rule.take(b',') {
            return None;
        }
        let end = rule.change(year)? - summer;
        if !rule.0.is_empty() {
            return None;
        }
        let in_summer = if start < end { start <= seconds && seconds < end } else { !(end <= seconds && seconds < start) };
        i32::try_from(if in_summer { summer } else { standard }).ok()
    }
}
