// Compares the offsets the translation reads in the system's zone files (src/horizonneo/localtime.rs) with the JDK's,
// which LocalTimeCheck.java writes: "zone instant offset", or "- instant offset" for the default zone (TZ's).
//   java LocalTimeCheck | ./localtime_check
include!("../../src/horizonneo/localtime.rs");

fn main() {
    let input = std::io::read_to_string(std::io::stdin()).expect("the JDK's offsets");
    let (mut same, mut differ, mut missing) = (0, 0, std::collections::BTreeSet::new());
    let mut files = std::collections::HashMap::new();
    for line in input.lines() {
        let parts: Vec<&str> = line.split(' ').collect();
        let (zone, instant, expected): (&str, i64, i32) = (parts[0], parts[1].parse().expect("an instant"), parts[2].parse().expect("an offset"));
        let found = if zone == "-" {
            jlocaltime::offset(instant)
        } else {
            let file = files.entry(zone.to_string()).or_insert_with(|| std::fs::read(format!("/usr/share/zoneinfo/{zone}")).ok());
            match file {
                None => {
                    missing.insert(zone.to_string());
                    continue;
                }
                Some(file) => jlocaltime::offset_in(file, instant).ok_or_else(|| "not read".to_string()),
            }
        };
        if found == Ok(expected) {
            same += 1;
        } else {
            differ += 1;
            if differ <= 20 {
                println!("{zone} at {instant}: {found:?}, the JDK's {expected}");
            }
        }
    }
    println!("{same} offsets the same as the JDK's, {differ} others{}", if missing.is_empty() { String::new() } else { format!("; no file for {missing:?}") });
    std::process::exit(if differ == 0 && same > 0 { 0 } else { 1 });
}
