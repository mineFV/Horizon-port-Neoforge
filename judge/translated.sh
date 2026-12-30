#!/usr/bin/env bash
# One class of tests, run by the JDK, then translated to Rust over lib/ and run: the same texts, or their differences.
#   bash judge/translated.sh [CLASS.java [COUNT]]     CLASS: in package judge, with `public static String run(int n)`; run for n from 0 to COUNT. Needs build/horizon-port-neoforge.jar (bash build.sh).
set -euo pipefail
cd "$(dirname "$0")/.."
file="${1:-judge/Rest.java}"; count="${2:-2400}"; name="$(basename "$file" .java)"; w="build/judge-$name"; rm -rf "${w:?}"; mkdir -p "$w/jdk" "$w/model" "$w/out"
low="$(printf '%s' "$name" | sed 's/\([a-z0-9]\)\([A-Z]\)/\1_\2/g' | tr '[:upper:]' '[:lower:]')"
printf 'package judge;\nfinal class Main { public static void main(String[] a) { StringBuilder all = new StringBuilder(); for (int n = 0; n < %s; n++) all.append(n).append(": ").append(%s.run(n)).append((char) 10); System.out.print(all); } }\n' "$count" "$name" > "$w/Main.java"
javac -nowarn --release 21 -d "$w/jdk" "$file" "$w/Main.java"
# The mods run on Java 21: its answers, not the 25 that builds the tool.
"${JAVA21:-/usr/lib/jvm/java-21-openjdk/bin/java}" -XX:-OmitStackTraceInFastThrow -Dstdout.encoding=UTF-8 -cp "$w/jdk" judge.Main > "$w/java.txt"
javac -nowarn --release 21 -cp build/model -d "$w/model" "$file"
mkdir -p "$w/jar/META-INF"; printf 'modLoader="javafml"\nloaderVersion="[4,)"\nlicense="MIT"\n[[mods]]\nmodId="judge"\nversion="1"\n' > "$w/jar/META-INF/neoforge.mods.toml"
jar --create --file "$w/judge.jar" -C "$w/jar" . -C "$w/model" .
java -Xmx3g -jar build/horizon-port-neoforge.jar translate "$w/judge.jar" --refuse-when-run --out "$w/out" | grep "methods translated"
if ! grep -q "fn ${low}__run(" "$w/out/translated.rs"; then echo "run isn't translated; why, in $w/out/translation.md:"; grep -m 12 -i "judge" "$w/out/translation.md"; exit 1; fi
cat > "$w/main.rs" <<R
include!(concat!(env!("TRANSLATED_DIR"), "/translated.rs"));
fn main() {
    let mut out = String::new();
    for n in 0..$count {
        let said = match ${low}__run(n) { Ok(text) => jstring_text(&text), Err(e) => format!("throws {}", jdescribe(&e)) };
        out.push_str(&format!("{n}: {said}\n"));
    }
    print!("{out}");
}
R
TRANSLATED_DIR="$PWD/$w/out" rustc --edition 2021 -C opt-level=1 -A warnings -o "$w/check" "$w/main.rs"
timeout 60 "$w/check" > "$w/rust.txt" || echo "the translation stopped (exit $?)"
if cmp -s "$w/java.txt" "$w/rust.txt"; then echo "$count asked, 0 differ"; else diff "$w/java.txt" "$w/rust.txt" | head -${SHOW:-24} | cut -c1-400; echo "$count asked, $(diff "$w/java.txt" "$w/rust.txt" | grep -c '^<') differ"; exit 1; fi
