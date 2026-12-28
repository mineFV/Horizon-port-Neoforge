#!/usr/bin/env bash
# Builds the tool and the fixture jars, then checks what the tool says about them.
#   bash test/run-test.sh
# Needs a JDK 21 or newer. No real mod and no game file is used, and nothing is downloaded.
# The licence checks run Horizon-Translator's horizon-port.jar: HORIZON_PORT_JAR, or the one built in
# a Horizon-Translator clone beside this folder (bash mod-converter/build.sh there).
# The checks that pack a .hmod run Horizon's own content tools: HORIZON_TOOLS, or the ones cargo built in a
# Horizon clone beside this folder. They are skipped, with a note, when the tools aren't there.
set -euo pipefail
cd "$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

bash build.sh
bash test/make-fixture.sh

B=test/build
F=test/fixture/pocketcompass
rm -rf "$B"
mkdir -p "$B/classes" "$B/stubs" "$B/mod" "$B/odd" "$B/tidy" "$B/stray" "$B/screen" "$B/wrapped" "$B/jars" "$B/over" "$B/out" "$B/tmp"
OUT=$B/out/stdout.txt
ERR=$B/out/stderr.txt
failures=0
# Horizon's own content tools, built in its source with cargo: only the checks that pack a .hmod use them, and
# they are skipped when the tools aren't there. Every other check runs without them, whatever the shell has set.
TOOLS=${HORIZON_TOOLS:-../horizon/target/release}
unset HORIZON_TOOLS

# The made-up mods, compiled against the stand-ins. Their jars hold their own classes and resources only.
javac --release 21 -d "$B/stubs" $(find test/fixture/stubs -name '*.java')
javac --release 21 -cp "$B/stubs" -d "$B/mod" $(find "$F/src" -name '*.java')
javac --release 21 -cp "$B/stubs" -d "$B/odd" $(find test/fixture/oddities/src -name '*.java')
javac --release 21 -cp "$B/stubs" -d "$B/tidy" $(find test/fixture/tidy/src -name '*.java')
# Classes laid over the first mod's, for one test each.
javac --release 21 -cp "$B/stubs:$B/mod" -d "$B/stray" $(find test/fixture/extras/stray -name '*.java')
javac --release 21 -cp "$B/stubs:$B/mod" -d "$B/screen" $(find test/fixture/extras/screen -name '*.java')
javac --release 21 -cp "$B/stubs:$B/mod" -d "$B/wrapped" $(find test/fixture/extras/wrapped -name '*.java')

# The tool, with its temporary files in the build folder, so the tests can see that none is left.
tool() { java -Djava.io.tmpdir="$PWD/$B/tmp" -jar build/horizon-port-neoforge.jar "$@"; }

# What a translated program runs under: one that waits for ever fails, and the tests go on.
WITHIN=
if command -v timeout > /dev/null; then WITHIN="timeout 600"; fi

# exits <code> <command...>: the command ends with that code. What it prints goes to $OUT and $ERR.
exits() {
  local want=$1 got=0
  shift
  "$@" > "$OUT" 2> "$ERR" || got=$?
  if [ "$got" = "$want" ]; then
    echo "  ok: exit $want: $*"
  else
    echo "  FAIL: exit $got instead of $want: $*"
    sed 's/^/        /' "$ERR" | head -5
    failures=$((failures + 1))
  fi
}

# says <file> <text>: the file holds the text.
says() {
  if grep -qF -- "$2" "$1"; then
    echo "  ok: $2"
  else
    echo "  FAIL: '$2' isn't in $1"
    failures=$((failures + 1))
  fi
}

# fixture_jar <name> [<folder laid over the fixture's resources>]: $B/jars/<name>.jar
fixture_jar() {
  local dir="$B/jars/$1.d"
  mkdir -p "$dir"
  cp -r "$F/resources/." "$dir/"
  if [ $# -ge 2 ]; then cp -r "$2/." "$dir/"; fi
  jar --create --file "$B/jars/$1.jar" --manifest "$F/MANIFEST.MF" -C "$B/mod" . -C "$dir" .
}

# is_file <path> / no_file <path>: the file is there, or isn't.
is_file() {
  if [ -f "$1" ]; then
    echo "  ok: $1"
  else
    echo "  FAIL: there is no $1"
    failures=$((failures + 1))
  fi
}
no_file() {
  if [ -e "$1" ]; then
    echo "  FAIL: $1 is there"
    failures=$((failures + 1))
  else
    echo "  ok: no $1"
  fi
}

# none_in <folder> <text>: no file under the folder holds the text.
none_in() {
  if grep -rqF -- "$2" "$1"; then
    echo "  FAIL: '$2' is in $(grep -rlF -- "$2" "$1" | head -3 | tr '\n' ' ')"
    failures=$((failures + 1))
  else
    echo "  ok: no '$2' under $1"
  fi
}

# counts <file> <text> <number> <text>: a line of these two texts with a number between, that number at least so much: what grows with the stand-ins.
counts() {
  local line n
  line=$(grep -F -- "$2" "$1" | grep -F -- "$4" | head -1 || true)
  n=${line#"$2"}; n=${n%%[!0-9]*}
  if [ -n "$n" ] && [ "$n" -ge "$3" ] && [ "$line" = "$2$n$4" ]; then
    echo "  ok: $line"
  else
    echo "  FAIL: no '$2', $3 or more, '$4' in $1: $line"
    failures=$((failures + 1))
  fi
}

# lacks <file> <text>: the file doesn't hold the text.
lacks() {
  if grep -qF -- "$2" "$1"; then
    echo "  FAIL: '$2' is in $1"
    failures=$((failures + 1))
  else
    echo "  ok: no $2"
  fi
}

# same_text <what it is> <text> <the text wanted>
same_text() {
  if [ "$2" = "$3" ]; then
    echo "  ok: $1"
  else
    echo "  FAIL: $1: $2"
    failures=$((failures + 1))
  fi
}

# no_text <file>: the file is empty (nothing was said).
no_text() {
  if [ -s "$1" ]; then
    echo "  FAIL: $1 isn't empty:"; head -5 "$1"
    failures=$((failures + 1))
  else
    echo "  ok: nothing in $1"
  fi
}

# plain_jar <name> <folder>: a jar of that folder alone.
plain_jar() { jar --create --file "$B/jars/$1.jar" -C "$2" .; }

# relicensed <name> <a `license = ...` line, or nothing>: $B/over/<name> holds the fixture's metadata
# with that line as its licence (with none, when the line is empty).
relicensed() {
  mkdir -p "$B/over/$1/META-INF"
  sed "s|^license = .*|$2|" "$F/resources/META-INF/neoforge.mods.toml" > "$B/over/$1/META-INF/neoforge.mods.toml"
}

# The jars most checks use: the two made-up mods, and the stand-ins passed off as NeoForge's own jar.
fixture_jar pocketcompass
J=$B/jars/pocketcompass.jar
jar --create --file "$B/jars/oddities.jar" -C "$B/odd" . -C test/fixture/oddities/resources .
jar --create --file "$B/jars/neoforge-stubs.jar" -C "$B/stubs" .
jar --create --file "$B/jars/tidy.jar" -C "$B/tidy" . -C test/fixture/tidy/resources .

echo; echo "== unit tests"
javac --release 21 -Xlint:all -Werror -cp build/classes -d "$B/classes" test/java/horizonneo/*.java
for t in TomlTest JsonTest MetadataTest LicenceCheckTest ClassDataTest AnalyzerTest ReportTest StandInTest BundleTest EventTableTest WiringTest ContentTest RustTextTest PackTest DumpTest DeclarationsTest MachinesTest TranslatorTest BlockersTest SdkTest DropsTest BoxesTest CellsTest EntitiesTest ScreensTest ServerTagsTest WorldgenTest AdvancementsTest ItemContentTest TintedTest ItemModelsTest ObjTest FluidsTest VibrationsTest TagRemovalsTest EndermenTest ArmsTest AdjustedTest; do
  # Their arguments, for the tests that read them: the first mod's classes, its jar, the stand-ins' jar, the second mod's jar.
  java -cp "build/classes:$B/classes" "horizonneo.$t" "$B/mod" "$J" "$B/jars/neoforge-stubs.jar" "$B/jars/oddities.jar" || failures=$((failures + 1))
done

# Tickers on its own made-up classes (test/tickers/), which the fixture's mod doesn't need.
mkdir -p "$B/tickers"
javac --release 21 -d "$B/tickers" $(find test/tickers -name '*.java')
# The JVM writes the lambdas' classes where it runs, as dump has it do for the oracle's server.
rm -rf "$B/tickers-run" && mkdir -p "$B/tickers-run"
(cd "$B/tickers-run" && java -Djdk.invoke.LambdaMetafactory.dumpProxyClassFiles=true -cp ../tickers com.example.tickers.Dumper > names.txt)
java -cp "build/classes:$B/classes" horizonneo.TickersTest "$B/tickers" "$B/tickers-run/DUMP_LAMBDA_PROXY_CLASS_FILES" "$B/tickers-run/names.txt" || failures=$((failures + 1))

echo; echo "== metadata"
exits 0 tool metadata "$J"
says "$OUT" 'Pocket Compass 1.2.3 (`pocketcompass`), a NeoForge mod: pocketcompass.jar'
says "$OUT" 'licence: MIT'
says "$OUT" 'licence files: none'
says "$OUT" 'authors: Mine, Second Author'
says "$OUT" "description: Shows which way you face on the HUD. Made up for the converter's tests."
says "$OUT" 'Mixin configs: pocketcompass.mixins.json'
says "$OUT" 'access transformers: META-INF/accesstransformer.cfg'
says "$OUT" 'depends on: neoforge (required, [26.3,))'
says "$OUT" 'depends on: jei (optional, *, client only)'
exits 0 tool metadata "$J" --json
says "$OUT" '"id": "pocketcompass"'
says "$OUT" '"version": "1.2.3"'
says "$OUT" '"license": "MIT"'
says "$OUT" '"versionRange": "[26.3,27)"'
says "$OUT" '"warnings": []'

echo; echo "== jars it doesn't read"
mkdir -p "$B/over/forge/META-INF"
cp "$F/resources/META-INF/neoforge.mods.toml" "$B/over/forge/META-INF/mods.toml"
plain_jar forge "$B/over/forge"
exits 1 tool metadata "$B/jars/forge.jar"
says "$ERR" "is Forge's, or NeoForge's before 20.5"

mkdir -p "$B/over/fabric"
echo '{ "schemaVersion": 1, "id": "pocketcompass", "version": "1.2.3", "license": "MIT", "authors": ["Mine"] }' > "$B/over/fabric/fabric.mod.json"
plain_jar fabric "$B/over/fabric"
exits 1 tool metadata "$B/jars/fabric.jar"
says "$ERR" 'is a Fabric mod'

fixture_jar both "$B/over/fabric"
exits 2 tool metadata "$B/jars/both.jar"
says "$ERR" 'made for both NeoForge and Fabric'
exits 0 tool metadata "$B/jars/both.jar" --loader neoforge
says "$OUT" 'also: a fabric.mod.json'

mkdir -p "$B/over/empty"
echo "hello" > "$B/over/empty/readme.txt"
plain_jar empty "$B/over/empty"
exits 1 tool metadata "$B/jars/empty.jar"
says "$ERR" "isn't a NeoForge or Fabric mod"

echo "not a zip" > "$B/jars/text.jar"
exits 1 tool metadata "$B/jars/text.jar"
says "$ERR" "isn't a jar"
exits 1 tool metadata "$B/jars/no-such.jar"
says "$ERR" "isn't a file"

mkdir -p "$B/over/broken/META-INF"
printf 'license = "MIT"\n[[mods]]\nmodId = pocketcompass\n' > "$B/over/broken/META-INF/neoforge.mods.toml"
fixture_jar broken "$B/over/broken"
exits 1 tool metadata "$B/jars/broken.jar"
says "$ERR" 'META-INF/neoforge.mods.toml, line 3:'

echo; echo "== licence"
PORT_JAR=${HORIZON_PORT_JAR:-../Horizon-Translator/mod-converter/build/horizon-port.jar}
if [ ! -f "$PORT_JAR" ]; then
  echo "  FAIL: no horizon-port.jar at $PORT_JAR: build it in Horizon-Translator's clone (bash mod-converter/build.sh) or set HORIZON_PORT_JAR"
  failures=$((failures + 1))
else
  HORIZON_PORT_JAR="$(cd "$(dirname "$PORT_JAR")" && pwd)/$(basename "$PORT_JAR")"
  export HORIZON_PORT_JAR

  # An open licence: allowed, and the report names the mod's own metadata file.
  exits 0 tool license "$J"
  says "$OUT" '# Licence check: pocketcompass.jar'
  says "$OUT" '**Allowed**'
  says "$OUT" 'Declared in META-INF/neoforge.mods.toml: `MIT`'
  says "$OUT" '- Authors: Mine, Second Author'
  says "$OUT" "Checked by horizon-port's licence rules"
  lacks "$OUT" 'fabric.mod.json'
  relicensed gpl 'license = "GPL-3.0-or-later"'
  fixture_jar gpl "$B/over/gpl"
  exits 0 tool license "$B/jars/gpl.jar"
  says "$OUT" 'Conditions for the port'

  # A closed one: refused, unless one of the mod's authors says it is theirs.
  relicensed arr 'license = "All Rights Reserved"'
  fixture_jar arr "$B/over/arr"
  exits 3 tool license "$B/jars/arr.jar"
  says "$OUT" '**Not allowed**'
  says "$OUT" '(Mine, Second Author)'
  exits 3 tool license "$B/jars/arr.jar" --i-am-the-author Somebody
  exits 0 tool license "$B/jars/arr.jar" --i-am-the-author "second author"
  says "$OUT" '**Allowed**'
  exits 0 tool license "$B/jars/arr.jar" --i-am-the-author "Mine, Second Author"

  # No licence to go by: a placeholder nobody filled in, or no `license` at all.
  relicensed placeholder 'license = "${mod_license}"'
  fixture_jar placeholder "$B/over/placeholder"
  exits 3 tool license "$B/jars/placeholder.jar"
  says "$OUT" 'Declared in META-INF/neoforge.mods.toml: nothing'
  says "$OUT" 'build placeholder nobody filled in'
  relicensed missing ''
  fixture_jar missing "$B/over/missing"
  exits 3 tool license "$B/jars/missing.jar"
  says "$OUT" 'no `license`, which NeoForge requires'

  # The jar's licence files count too, and the strictest wins.
  relicensed closedfile 'license = "MIT"'
  echo "Copyright (c) 2026 Mine. All rights reserved." > "$B/over/closedfile/LICENSE"
  fixture_jar closedfile "$B/over/closedfile"
  exits 3 tool license "$B/jars/closedfile.jar"
  says "$OUT" 'Licence file LICENSE'
  relicensed openfile ''
  printf 'MIT License\n\nPermission is hereby granted, free of charge, to any person obtaining a copy of this software.\n' > "$B/over/openfile/LICENSE.txt"
  fixture_jar openfile "$B/over/openfile"
  exits 0 tool license "$B/jars/openfile.jar"
  says "$OUT" 'Licence file LICENSE.txt'

  # A jar made for both loaders: both sets of metadata have to allow it.
  exits 2 tool license "$B/jars/both.jar"
  exits 0 tool license "$B/jars/both.jar" --loader neoforge
  says "$OUT" 'Both have to allow it: **allowed**'
  mkdir -p "$B/over/botharr"
  echo '{ "schemaVersion": 1, "id": "pocketcompass", "version": "1.2.3", "license": "ARR", "authors": ["Mine"] }' > "$B/over/botharr/fabric.mod.json"
  fixture_jar botharr "$B/over/botharr"
  exits 3 tool license "$B/jars/botharr.jar" --loader neoforge
  says "$OUT" 'Both have to allow it: **not allowed**'

  # A Fabric jar is horizon-port's: its answer, as it is.
  exits 0 tool license "$B/jars/fabric.jar"
  says "$OUT" 'Declared in fabric.mod.json: `MIT`'
  exits 0 tool license "$B/jars/both.jar" --loader fabric

  # Jars it doesn't read, and a horizon-port it can't find.
  exits 1 tool license "$B/jars/forge.jar"
  exits 1 tool license "$B/jars/broken.jar"
  exits 1 tool license "$J" --translator "$B/jars/no-such.jar"
  says "$ERR" "isn't a file (from --translator)"
  exits 1 env HORIZON_PORT_JAR="$B/nowhere.jar" java -jar build/horizon-port-neoforge.jar license "$J"
  says "$ERR" "isn't a file (from HORIZON_PORT_JAR)"
fi

echo; echo "== analyze"
exits 0 tool analyze "$J" --out "$B/report"
says "$OUT" 'Pocket Compass 1.2.3: 13 classes, 2 @Mod classes, 14 event listeners, 6 registrations, 2 Mixin classes'
says "$OUT" "Report: $B/report/report.md"
R=$B/report/report.json
says "$R" '"tool": "horizon-port-neoforge"'
says "$R" '"class": "com.example.pocketcompass.PocketCompassClient"'
says "$R" '"event": "net.neoforged.neoforge.client.event.ClientTickEvent$Post"'
says "$R" '"registeredBy": "addListener in PocketCompass'"'"'s constructor"'
says "$R" '"busFrom": "it is added to NeoForge.EVENT_BUS"'
says "$R" '"id": "pocketcompass:spinning_block"'
says "$R" '"class": "com.example.pocketcompass.SpinningBlock"'
says "$R" '"spec": "Config.SPEC"'
says "$R" '"annotation": "Redirect"'
says "$R" '"needs-mapping": 15'
says "$R" '"neoforgeJars": false'
M=$B/report/report.md
says "$M" '# Pocket Compass 1.2.3: what it does, and what converts to Horizon'
says "$M" 'Nothing was decompiled, and nothing of the mod was run.'
says "$M" '| `ClientTickEvent.Post` | not known | client | `ClientEvents.onClientTick` | @EventBusSubscriber on ClientEvents | needs-mapping |'
says "$M" '| `BlockEvent.BreakEvent` | game | common | `PocketCompass.onBreak` |'
says "$M" "The bus of 5 listeners isn't known."
says "$M" '| BLOCK | `pocketcompass:spinning_block` | `SpinningBlock` | `register` | `ModRegistry.SPINNING_BLOCK` | needs-translation |'
says "$M" '| `MinecraftMixin` | `Minecraft` | @Inject(HEAD) on tick, cancellable | `pocketcompass.mixins.json` (client) |'
says "$M" '- `public-f net.minecraft.client.Minecraft otherField`'
lacks "$M" '## Warnings'

# With NeoForge's own jars (here the stand-ins), each event's bus is read, not left unknown.
exits 0 tool analyze "$J" --out "$B/report-jars" --neoforge-jar "$B/jars/neoforge-stubs.jar"
says "$B/report-jars/report.md" '| `ClientTickEvent.Post` | game | client | `ClientEvents.onClientTick` |'
says "$B/report-jars/report.json" '"neoforgeJars": true'
lacks "$B/report-jars/report.md" "isn't known."

# Without --out, the report goes to out/<mod id> in the current folder.
mkdir -p "$B/cwd"
( cd "$B/cwd" && java -jar ../../../build/horizon-port-neoforge.jar analyze ../jars/pocketcompass.jar > /dev/null )
if [ -f "$B/cwd/out/pocketcompass/report.md" ] && [ -f "$B/cwd/out/pocketcompass/report.json" ]; then
  echo "  ok: the default folder is out/<mod id>"
else
  echo "  FAIL: no report in $B/cwd/out/pocketcompass"
  failures=$((failures + 1))
fi

# What can't be read is said in the report.
exits 0 tool analyze "$B/jars/oddities.jar" --out "$B/report-odd"
says "$B/report-odd/report.md" '## Warnings'
says "$B/report-odd/report.md" '- @Mod("somethingelse") on Oddities names no mod of META-INF/neoforge.mods.toml.'
says "$B/report-odd/report.md" "The handler isn't a lambda or a method reference written at the call, so it wasn't read."
says "$B/report-odd/report.md" 'in the jar, but the metadata doesn'"'"'t list it'

exits 1 tool analyze "$J" --out "$B/report-x" --neoforge-jar "$B/jars/no-such.jar"
says "$ERR" "--neoforge-jar: "
exits 1 tool analyze "$B/jars/forge.jar" --out "$B/report-x"
exits 1 tool analyze "$B/jars/broken.jar" --out "$B/report-x"
exits 2 tool analyze
if [ -f "${HORIZON_PORT_JAR:-}" ]; then
  # A Fabric jar is horizon-port's: its own report (it gives a verdict, this tool's doesn't), written where asked.
  exits 0 tool analyze "$B/jars/fabric.jar" --out "$B/report-fabric"
  says "$B/report-fabric/report.json" '"verdict":'
  lacks "$B/report-fabric/report.json" '"tool": "horizon-port-neoforge"'
fi

# The older way to name a Mixin config, in the jar's manifest: said, not acted on.
printf 'Implementation-Version: 1.2.3\nMixinConfigs: legacy.mixins.json, pocketcompass.mixins.json\n' > "$B/over/manifest.mf"
jar --create --file "$B/jars/manifestmixins.jar" --manifest "$B/over/manifest.mf" -C "$B/mod" . -C "$F/resources" .
exits 0 tool analyze "$B/jars/manifestmixins.jar" --out "$B/report-manifest"
says "$B/report-manifest/report.md" "the jar's manifest names the Mixin config legacy.mixins.json"
lacks "$B/report-manifest/report.md" "names the Mixin config pocketcompass.mixins.json"

echo; echo "== port"
H=test/fixture/horizon-src
P=$B/port
exits 2 tool port "$J"
says "$ERR" 'needs --horizon-src'
if [ -f "${HORIZON_PORT_JAR:-}" ]; then
  # The made-up mod, against the stand-in for Horizon's source.
  exits 0 tool port "$J" --horizon-src "$H" --out "$P/pc"
  says "$OUT" "Pocket Compass 1.2.3, a NeoForge mod: bundle written to $P/pc"
  says "$OUT" 'Horizon: commit 0123456789abcdef0123456789abcdef01234567 (its .horizon-revision)'
  says "$OUT" 'Injections: 3 on (list, tick, destroy-block), 13 written commented out (settings, click, minecraft-mixin-no-screen, client-events-on-hud,'
  says "$OUT" 'Mixin handlers: 2, 1 of them on'
  says "$OUT" 'Java translated to Rust: 3 of 21 methods, 1 of 14 static fields'
  says "$OUT" 'Event listeners: 12, 2 on a hook point, 10 written commented out'
  says "$OUT" "Content: no content mod: Horizon's tools for it aren't built"
  says "$OUT" 'Not handed to horizon-port: the Mixin class UnlistedMixin'
  says "$OUT" 'have been deleted. Nothing was compiled or run.'
  M=$P/pc/mixins/pocketcompass
  for f in PORTING.md Cargo.toml compatibility.json report/report.md report/report.json report/translation.md report/horizon-port-report.md \
           mixins/pocketcompass/horizon-mixin.toml mixins/pocketcompass/runtime.rs mixins/pocketcompass/tick.rs mixins/pocketcompass/list.rs \
           mixins/pocketcompass/destroy-block.rs \
           todo/settings.rs todo/click.rs todo/minecraft-mixin-no-screen.rs; do
    is_file "$P/pc/$f"
  done
  # The decompiled Java: not in the bundle, in comments or as files, and not left anywhere else.
  says "$M/tick.rs" "Its Java is com/example/pocketcompass/mixin/MinecraftMixin.java in the mod (decompiled code isn't kept in this bundle)."
  none_in "$P/pc" '// |'
  none_in "$P/pc" 'CallbackInfo'
  none_in "$P/pc" 'Decompiled Java,'
  left=$(find "$B" \( -name '*.java' -o -name '*-src' -o -name '*.hnmod' \) | wc -l)
  if [ "$left" = 0 ]; then echo "  ok: no Java source, decompiled folder or .hnmod under $B"; else echo "  FAIL: $left of them under $B"; failures=$((failures + 1)); fi
  # What horizon-port switched on by a class's name is commented out, with why.
  no_file "$M/settings.rs"
  says "$M/horizon-mixin.toml" '# Off: the `settings` hook point (the mod'"'"'s settings page), turned off by horizon-port-neoforge.'
  says "$M/horizon-mixin.toml" '# id = "click"'
  says "$M/horizon-mixin.toml" 'target = "horizon_client::game::native_hooks::Game<'"'"'_>::native_tick"'
  says "$P/pc/PORTING.md" 'generated by horizon-port from `pocketcompass.jar`'
  says "$P/pc/PORTING.md" '3 injections are on; 13 are written commented out'
  says "$P/pc/PORTING.md" '| hook `settings` | off | Commented out by horizon-port-neoforge'
  says "$P/pc/PORTING.md" '| hook `tick` | on |'
  says "$P/pc/PORTING.md" '## From a NeoForge mod'
  says "$P/pc/PORTING.md" "**No content mod was made**: Horizon's tools for it aren't built"
  says "$P/pc/PORTING.md" "- 2 event listeners are on hook points, but their handlers aren't ported"
  says "$P/pc/PORTING.md" "- 10 event listeners aren't on a hook point"
  says "$P/pc/PORTING.md" '- 6 things registered with `DeferredRegister`'
  says "$P/pc/PORTING.md" 'TODO: if the mod has settings to show, fill in todo/settings.rs'
  says "$P/pc/PORTING.md" 'Declared in META-INF/neoforge.mods.toml: `MIT`'
  says "$P/pc/PORTING.md" '- Authors: Mine, Second Author'
  lacks "$P/pc/PORTING.md" 'fabric.mod.json'
  lacks "$P/pc/PORTING.md" 'mixins/pocketcompass/settings.rs'
  says "$P/pc/Cargo.toml" 'ported from NeoForge to a Horizon native mod'
  says "$P/pc/report/report.md" '| `MinecraftMixin.pocketcompass$onTick` | auto | HEAD on hook `tick` | on, in `tick` |'
  says "$P/pc/report/report.md" '| `MinecraftMixin.pocketcompass$noScreen` | needs-translation | WRAP_OPERATION on hook `tick` | commented out, as `minecraft-mixin-no-screen` |'
  says "$P/pc/report/report.md" 'Java translated to Rust: 3 of 21 methods and 1 of 14 static fields'
  says "$P/pc/report/report.md" 'the source it decompiled for that has been deleted'
  says "$P/pc/report/report.json" '"injectionsOn": ['
  says "$P/pc/report/report.json" '"bundle": "on"'
  says "$P/pc/report/report.json" '"tool": "horizon-port-neoforge"'

  # The listeners. On: the catalogue names one hook point for the event, with nothing more to read.
  says "$M/horizon-mixin.toml" 'target = "horizon_client::game::native_hooks::Game<'"'"'_>::native_destroy_block"'
  says "$M/destroy-block.rs" "fn pocketcompass_destroy_block(game: &mut crate::game::Game<'_>, pos: [i32; 3], canceled: &mut bool) {"
  says "$M/destroy-block.rs" '//   PocketCompass.onBreak, which listens to BlockEvent.BreakEvent (addListener in PocketCompass'"'"'s constructor)'
  says "$M/destroy-block.rs" '    // TODO: port PocketCompass.onBreak here.'
  says "$M/destroy-block.rs" '    let _ = (game, pos, canceled, &m::ID);'
  # A hook point a Mixin is on already keeps its one injection.
  says "$M/tick.rs" "// Added by horizon-port-neoforge: Horizon's hook catalogue names this hook point for ClientTickEvent.Post too."
  says "$M/tick.rs" '// TODO: port ClientEvents.onClientTick here as well.'
  # Off, each with its reason: a note to read, a shared hook point, another phase only, one being prepared,
  # one said not to be its counterpart, one with no function in the source, and nothing at all.
  says "$M/horizon-mixin.toml" "# Off: ServerEvents.onLogin listens to NeoForge's PlayerEvent.PlayerLoggedInEvent."
  says "$M/horizon-mixin.toml" 'with a note to read first: "once the player is in the world, not before". `--allow-approximate` switches such listeners on.'
  says "$M/horizon-mixin.toml" 'and for other events too ("ServerTickEvent.Pre / .Post")'
  says "$M/horizon-mixin.toml" 'only for RenderGuiEvent.Pre (`gui_render_pre`)'
  says "$M/horizon-mixin.toml" 'Horizon is preparing `client_chat_received` for it (tools/native-hook-fragments/client_chat.json)'
  says "$M/horizon-mixin.toml" '`key_press` is "none (InputEvent.Key hears every key'
  says "$M/horizon-mixin.toml" 'but horizon-port read no signature for `register_key_mappings` in this Horizon source'
  says "$M/horizon-mixin.toml" "# Off: ClientEvents.onClientSetup listens to NeoForge's FMLClientSetupEvent."
  says "$M/horizon-mixin.toml" '# id = "pocket-compass-client-listener"'
  no_file "$M/server-tick.rs"
  no_file "$M/player-logged-in.rs"
  lacks "$M/horizon-mixin.toml" 'ClientEvents.notStatic'
  says "$P/pc/PORTING.md" '| `PocketCompass.onBreak` | BlockEvent.BreakEvent | `destroy_block` | on, in `destroy-block` |'
  says "$P/pc/PORTING.md" '| `ClientEvents.onClientTick` | ClientTickEvent.Post | `tick` | on, in `tick` |'
  says "$P/pc/PORTING.md" '| `ClientEvents.onHud` | RenderGuiEvent.Post |  | off, as `client-events-on-hud` |'
  says "$P/pc/report/report.md" 'Event listeners on a hook point: 2 of 12'
  says "$P/pc/report/report.md" '| `PocketCompass.onBreak` | BlockEvent.BreakEvent | exact | `destroy_block` | on, in `destroy-block` |'
  says "$P/pc/report/report.md" '| `ServerEvents.onLogin` | PlayerEvent.PlayerLoggedInEvent | approximate | `player_logged_in` | commented out, as `server-events-on-login` |'
  says "$P/pc/report/report.md" '| `ClientEvents.onChat` | ClientChatReceivedEvent | pending | `client_chat_received` |'
  says "$P/pc/report/report.json" '"level": "exact"'
  says "$P/pc/report/report.json" '"listenersOn": 2'

  # With --allow-approximate, the two whose hook point comes with something to read are on too.
  exits 0 tool port "$J" --horizon-src "$H" --out "$P/loose" --allow-approximate
  says "$OUT" 'Event listeners: 12, 4 on a hook point, 8 written commented out'
  says "$P/loose/mixins/pocketcompass/player-logged-in.rs" "fn pocketcompass_player_logged_in(game: &crate::game::Game<'_>, name: &str) {"
  says "$P/loose/mixins/pocketcompass/server-tick.rs" "fn pocketcompass_server_tick(game: &mut crate::game::Game<'_>, after: bool) {"
  says "$P/loose/report/report.md" '| `ServerEvents.onLogin` | PlayerEvent.PlayerLoggedInEvent | approximate | `player_logged_in` | on, in `player-logged-in` |'
  none_in "$P/loose" '// |'

  # A Horizon source with no hook catalogue: the listeners are left, and it says so.
  cp -r "$H" "$B/horizon-bare"
  rm "$B/horizon-bare/native-hooks.json"
  exits 0 tool port "$J" --horizon-src "$B/horizon-bare" --out "$P/bare"
  says "$OUT" 'Event listeners: 12, none on a hook point (this Horizon source has no native-hooks.json)'
  says "$OUT" 'Injections: 2 on (list, tick), 3 written commented out (settings, click, minecraft-mixin-no-screen)'
  says "$P/bare/PORTING.md" "- 12 event listeners aren't on a hook point: the Horizon source given has no hook catalogue"

  # A bundle that is there isn't written over.
  echo "edited by hand" >> "$M/tick.rs"
  exits 1 tool port "$J" --horizon-src "$H" --out "$P/pc"
  says "$ERR" 'is already there'
  says "$M/tick.rs" 'edited by hand'

  # A licence that doesn't allow it: refused before anything is decompiled, and nothing is written.
  exits 3 tool port "$B/jars/arr.jar" --horizon-src "$H" --out "$P/arr"
  says "$OUT" '**Not allowed**'
  says "$OUT" 'Nothing was decompiled and nothing was written.'
  no_file "$P/arr"
  exits 0 tool port "$B/jars/arr.jar" --horizon-src "$H" --out "$P/arr-author" --i-am-the-author "second author"
  is_file "$P/arr-author/PORTING.md"

  # A Mixin class no config lists is never applied, so it isn't converted either.
  fixture_jar stray "$B/stray"
  exits 0 tool port "$B/jars/stray.jar" --horizon-src "$H" --out "$P/stray"
  says "$OUT" 'Not handed to horizon-port: the Mixin classes StrayMixin, UnlistedMixin'
  says "$OUT" 'Injections: 3 on (list, tick, destroy-block), 13 written commented out'
  none_in "$P/stray/mixins" 'pocketcompass$stray'
  none_in "$P/stray/todo" 'pocketcompass$stray'
  says "$P/stray/report/report.md" 'StrayMixin'

  # The mod says it has a config screen: the settings page stays on.
  fixture_jar screen "$B/screen"
  exits 0 tool port "$B/jars/screen.jar" --horizon-src "$H" --out "$P/screen"
  says "$OUT" 'Injections: 5 on (list, tick, settings, click, destroy-block), 11 written commented out (minecraft-mixin-no-screen,'
  says "$OUT" 'is left on: the mod names NeoForge'"'"'s `IConfigScreenFactory` in ConfigScreens'
  is_file "$P/screen/mixins/pocketcompass/settings.rs"
  says "$P/screen/PORTING.md" '| hook `settings` | on |'

  # A Horizon that doesn't have the hook point horizon-port's table names: off, with why. And no commit known.
  cp -r "$H" "$B/horizon-other"
  rm "$B/horizon-other/.horizon-revision"
  sed -i '/fn native_tick/d' "$B/horizon-other/crates/horizon-client/src/game/native_hooks.rs"
  exits 0 tool port "$J" --horizon-src "$B/horizon-other" --out "$P/other"
  says "$OUT" "Horizon: its commit isn't known"
  says "$OUT" 'Injections: 2 on (list, destroy-block), 15 written commented out (tick, settings, click, minecraft-mixin-no-screen,'
  says "$OUT" 'Event listeners: 12, 1 on a hook point, 11 written commented out'
  says "$P/other/mixins/pocketcompass/horizon-mixin.toml" 'but horizon-port read no signature for `tick` in this Horizon source'
  says "$OUT" 'Mixin handlers: 2, 0 of them on'
  says "$OUT" 'The injection `tick` is commented out'
  says "$P/other/mixins/pocketcompass/horizon-mixin.toml" 'crates/horizon-client/src/game/native_hooks.rs` has no `fn native_tick`'
  is_file "$P/other/todo/tick.rs"
  no_file "$P/other/mixins/pocketcompass/tick.rs"
  says "$P/other/PORTING.md" '| hook `tick` | off |'
  says "$P/other/report/report.md" '| `MinecraftMixin.pocketcompass$onTick` | auto | HEAD on hook `tick` | commented out, as `tick` |'
  says "$P/other/report/report.md" '| needs-translation | Written commented out, as `tick`.'

  # The commit: given, wrong, or git's.
  exits 0 tool port "$J" --horizon-src "$B/horizon-other" --out "$P/given" --horizon-revision 1111111111111111111111111111111111111111
  says "$OUT" 'Horizon: commit 1111111111111111111111111111111111111111 (given)'
  says "$P/given/compatibility.json" '"horizon_revision": "1111111111111111111111111111111111111111"'
  exits 1 tool port "$J" --horizon-src "$H" --out "$P/short" --horizon-revision abc123
  says "$ERR" 'takes a full commit'
  no_file "$P/short"
  if command -v git > /dev/null; then
    cp -r "$B/horizon-other" "$B/horizon-git"
    git -C "$B/horizon-git" init -q
    git -C "$B/horizon-git" add -A
    git -C "$B/horizon-git" -c user.name=test -c user.email=test@example.com commit -q -m "a stand-in"
    head=$(git -C "$B/horizon-git" rev-parse HEAD)
    exits 0 tool port "$J" --horizon-src "$B/horizon-git" --out "$P/git"
    says "$OUT" "Horizon: commit $head (git's HEAD of that folder)"
    says "$P/git/compatibility.json" "\"horizon_revision\": \"$head\""
    echo "// changed" >> "$B/horizon-git/crates/horizon-client/src/game.rs"
    exits 0 tool port "$J" --horizon-src "$B/horizon-git" --out "$P/git-changed"
    says "$OUT" "it has changes that aren't committed"
  fi

  # A mod horizon-port sees nothing left to do in: its .hnmod isn't kept.
  exits 0 tool port "$B/jars/tidy.jar" --horizon-src "$H" --out "$P/tidy"
  says "$OUT" 'Injections: 1 on (list), 0 written commented out'
  says "$OUT" 'Event listeners: none'
  says "$OUT" 'Content: no content mod, the jar holds no `assets/` and no `data/`'
  says "$P/tidy/PORTING.md" '**Not packed.**'
  lacks "$P/tidy/PORTING.md" 'Yes: this is a full port'
  says "$P/tidy/PORTING.md" "Nothing of the mod's NeoForge side is known to be left out."
  no_file "$P/tidy/tidy.hnmod"

  # The second mod: a jar inside the jar isn't handed over.
  exits 0 tool port "$B/jars/oddities.jar" --horizon-src "$H" --out "$P/odd"
  says "$OUT" 'Not handed to horizon-port: 1 jar inside the jar (META-INF/jarjar/library-1.0.jar)'

  # Not Horizon's source, not a jar.
  exits 1 tool port "$J" --horizon-src "$B/no-such-folder" --out "$P/nowhere"
  says "$ERR" "isn't Horizon's source folder"
  exits 1 tool port "$B/jars/forge.jar" --horizon-src "$H" --out "$P/nowhere"
  no_file "$P/nowhere"

  # A Fabric jar is horizon-port's own job, as it is: its bundle, with nothing of this tool's in it.
  mkdir -p "$B/cwd-fabric"
  (cd "$B/cwd-fabric" && exits_here=0 && java -Djava.io.tmpdir="$OLDPWD/$B/tmp" -jar "$OLDPWD/build/horizon-port-neoforge.jar" port "$OLDPWD/$B/jars/fabric.jar" \
      --horizon-src "$OLDPWD/$H" --out fabric-bundle > stdout.txt 2> stderr.txt) && echo "  ok: exit 0: port of a Fabric jar" || { echo "  FAIL: port of a Fabric jar"; failures=$((failures + 1)); }
  says "$B/cwd-fabric/stdout.txt" 'Bundle: fabric-bundle'
  lacks "$B/cwd-fabric/stdout.txt" 'a NeoForge mod'
  lacks "$B/cwd-fabric/fabric-bundle/PORTING.md" '## From a NeoForge mod'
  rm -rf "$B/cwd-fabric"
fi

echo; echo "== content"
if [ -f "${HORIZON_PORT_JAR:-}" ]; then
  # A carry that fails: the bundle is still written, and says why it has no content mod.
  mkdir -p "$B/tools-broken" "$B/tools-none"
  printf '#!/bin/sh\necho "error: boom" >&2\nexit 1\n' > "$B/tools-broken/horizon-port-pack"
  cp "$B/tools-broken/horizon-port-pack" "$B/tools-broken/cargo-horizon-mod"
  chmod +x "$B/tools-broken/horizon-port-pack" "$B/tools-broken/cargo-horizon-mod"
  exits 0 tool port "$J" --horizon-src "$H" --out "$P/broken-tools" --horizon-tools "$B/tools-broken"
  says "$OUT" 'Content: no content mod: horizon-port-pack refused the jar: boom'
  says "$P/broken-tools/PORTING.md" '**No `.hmod` was made**: horizon-port-pack refused the jar: boom.'
  # A folder that is named and doesn't hold the tools: refused before anything is done.
  exits 1 tool port "$J" --horizon-src "$H" --out "$P/no-tools" --horizon-tools "$B/tools-none"
  says "$ERR" "doesn't hold horizon-port-pack and cargo-horizon-mod"
  no_file "$P/no-tools"

  if [ -x "$TOOLS/horizon-port-pack" ] && [ -x "$TOOLS/cargo-horizon-mod" ]; then
    T=$(cd "$TOOLS" && pwd)
    # Data and assets only: packed, and nothing in it is a guess.
    exits 0 tool port "$J" --horizon-src "$H" --out "$P/content" --horizon-tools "$T"
    says "$OUT" 'Content: pocketcompass.hmod (1 file), packed and checked by `cargo horizon-mod`; it declares no block or item, so nothing in it is a guess'
    is_file "$P/content/pocketcompass.hmod"
    is_file "$P/content/content/horizon-mod.toml"
    is_file "$P/content/content/assets/pocketcompass/lang/en_us.json"
    no_file "$P/content/content/target"
    jar tf "$P/content/pocketcompass.hmod" > "$B/out/hmod.txt"
    says "$B/out/hmod.txt" 'horizon-mod.toml'
    says "$B/out/hmod.txt" 'assets/pocketcompass/lang/en_us.json'
    lacks "$B/out/hmod.txt" '.class'
    # Its recipe makes an item the content mod doesn't declare: the carry keeps it out, and that is said.
    lacks "$B/out/hmod.txt" 'recipe'
    is_file "$P/content/todo/content-left-out/data/pocketcompass/recipe/pocket_compass.json"
    says "$P/content/PORTING.md" "The mod's data and assets are in **\`pocketcompass.hmod\`**, a content mod (1 file; its folder is \`content/\`)"
    says "$P/content/PORTING.md" "a recipe whose result is an item of the mod's that the content mod doesn't declare"
    says "$P/content/PORTING.md" 'need a content mod (.hmod): `pocketcompass.hmod` (see "From a NeoForge mod").'
    says "$P/content/PORTING.md" 'block `pocketcompass:spinning_block`'
    says "$P/content/report/report.json" '"state": "packed"'
    says "$P/content/report/report.md" '- Content: `pocketcompass.hmod`, packed and checked'

    # A carry that declares a block and an item copies vanilla ones by guess: left as a folder to check.
    fixture_jar content test/fixture/extras/content
    exits 0 tool port "$B/jars/content.jar" --horizon-src "$H" --out "$P/guessed" --horizon-tools "$T"
    says "$OUT" "Content: not packed: it declares 1 block and 1 item, each copying a vanilla one that is Horizon's guess."
    no_file "$P/guessed/pocketcompass.hmod"
    no_file "$P/guessed/content"
    is_file "$P/guessed/todo/content/horizon-mod.toml"
    is_file "$P/guessed/todo/content/data/pocketcompass/horizon/block/plain_block.json"
    is_file "$P/guessed/todo/content/data/pocketcompass/recipe/pocket_compass.json"
    says "$P/guessed/PORTING.md" '| block `pocketcompass:plain_block` | `minecraft:stone` | yes |'
    says "$P/guessed/PORTING.md" '| item `pocketcompass:pocket_compass` | `minecraft:stick` | yes |'
    says "$P/guessed/PORTING.md" 'TODO: check each declaration below against the mod'
    says "$P/guessed/PORTING.md" "- The content mod isn't packed: its folder is \`todo/content/\`, with declarations to check first."
    says "$P/guessed/PORTING.md" 'need a content mod (.hmod), which isn'"'"'t made (see "From a NeoForge mod").'
    says "$P/guessed/report/report.md" "| needs-mapping | Declared in \`todo/content/\`, which isn't packed, as a copy of \`minecraft:stone\`: Horizon's guess"
    says "$P/guessed/report/report.md" "| needs-translation | The content mod doesn't declare it"
    says "$P/guessed/report/report.json" '"state": "todo"'

    # A block registered through the mod's own register wrapper: whether the code registers it isn't known.
    mkdir -p "$B/wrapped-content"
    cp -r test/fixture/extras/content/. test/fixture/extras/wrapped-assets/. "$B/wrapped/." "$B/wrapped-content/"
    fixture_jar wrapped "$B/wrapped-content"
    exits 0 tool port "$B/jars/wrapped.jar" --horizon-src "$H" --out "$P/wrapped" --horizon-tools "$T"
    says "$P/wrapped/PORTING.md" '| block `pocketcompass:wrapped_block` | `minecraft:stone` | not read: some of the mod'"'"'s registers weren'"'"'t read'
    says "$P/wrapped/PORTING.md" '| block `pocketcompass:plain_block` | `minecraft:stone` | yes |'
    lacks "$P/wrapped/PORTING.md" "the code doesn't register it"
    says "$P/wrapped/report/report.md" "makes a DeferredRegister that isn't kept in a static field"

    # With the mod's facts, horizon-port-pack's pipeline declares each block and item from them: packed, nothing guessed.
    mkdir -p "$B/machine-content"
    cp -r test/fixture/extras/content/. test/fixture/extras/machine/. "$B/machine-content/"
    fixture_jar machine "$B/machine-content"
    exits 0 tool port "$B/jars/machine.jar" --horizon-src "$H" --out "$P/facts" --horizon-tools "$T" --facts test/fixture/facts/pocketcompass.json
    says "$OUT" 'Content: pocketcompass.hmod'
    says "$OUT" "it declares 2 blocks and 1 item, each from the mod's facts in NeoForge"
    is_file "$P/facts/pocketcompass.hmod"
    no_file "$P/facts/todo/content/horizon-mod.toml"
    says "$P/facts/content/data/pocketcompass/horizon/block/plain_block.json" '"hardness": 5.0'
    says "$P/facts/content/data/pocketcompass/horizon/block/plain_block.json" '"light": 7'
    says "$P/facts/content/data/pocketcompass/horizon/item/pocket_compass.json" '"max_stack_size": 1'
    says "$P/facts/PORTING.md" '| block `pocketcompass:plain_block` | `minecraft:stone` | yes |'
    lacks "$P/facts/PORTING.md" "Horizon's guess"
    # The machine no vanilla template takes: declared with state properties of its own, its recipe back.
    says "$P/facts/content/data/pocketcompass/horizon/block/machine_block.json" '"state_properties"'
    says "$P/facts/content/data/pocketcompass/horizon/block/machine_block.json" '"active": "false"'
    says "$P/facts/content/data/pocketcompass/horizon/block/machine_block.json" '"state_light"'
    says "$P/facts/content/data/pocketcompass/horizon/block/machine_block.json" '"minecraft:rarity": "uncommon"'
    is_file "$P/facts/content/data/pocketcompass/recipe/machine_block.json"
    no_file "$P/facts/todo/content-left-out/data/pocketcompass/recipe/machine_block.json"
    says "$P/facts/PORTING.md" '| block `pocketcompass:machine_block` | `minecraft:stone` | yes |'
    says "$P/facts/PORTING.md" '- `pocketcompass:machine_block`: declared by this tool on minecraft:stone, with state properties of its own (active, facing)'
    says "$P/facts/PORTING.md" 'class com.example.pocketcompass.MachineBlock (behaviour beyond net.minecraft.world.level.block.Block): its code isn'"'"'t ported'
    lacks "$P/facts/PORTING.md" "aren't declared. horizon-port-pack declares only"
    # The machines file beside the facts: the block entity on the hook points the fixture's Horizon has, what was measured, the rest said.
    says "$OUT" "Machines: 1 blocks with a block entity; 5 block-entity hook points on, 1 written commented out"
    M="$P/facts/mixins/pocketcompass"
    says "$M/block-entity.rs" '"pocketcompass:machine_block" => "pocketcompass:machine",'
    says "$M/block-entity.rs" 'horizon_world::nbt::Compound::new()'
    says "$M/block-entity-ticks.rs" '*ticks = true;'
    says "$M/block-entity-tick.rs" "TODO: port each block entity's tick"
    says "$M/block-entity-tick.rs" "pocketcompass:machine: com.example.pocketcompass.MachineBlockEntity; it saves energy, progress"
    says "$M/block-entity-container.rs" 'faces: [vec![2], vec![0], Vec::new(), Vec::new(), Vec::new(), Vec::new()],'
    says "$M/block-entity-container.rs" 'inputs: vec![0],'
    says "$M/block-entity-container.rs" 'outputs: vec![2],'
    says "$M/block-entity-energy.rs" 'max_insert: 500,'
    says "$M/block-entity-energy.rs" 'insert_faces: [false, false, false, true, false, false],'
    says "$M/horizon-mixin.toml" 'target = "horizon_client::game::native_hooks::Game<'"'"'_>::native_block_entity_container"'
    says "$M/horizon-mixin.toml" "# Off: the mod's machines on \`block_entity_fluids\`"
    says "$M/horizon-mixin.toml" "This Horizon source's catalogue has no \`block_entity_fluids\`"
    says "$P/facts/compatibility.json" '"hooks": 142'
    says "$P/facts/PORTING.md" '| `block_entity_container` | 1 | on, in `block-entity-container` |'
    says "$P/facts/report/machines.md" '| `pocketcompass:machine_block` | `pocketcompass:machine` | yes | not certain: the ticker is a lambda made in com.example.pocketcompass.MachineBlock, which isn'"'"'t the mod'"'"'s | energy, progress |'
    says "$P/facts/report/machines.md" "1 face slot took none of the items tried"
    says "$P/facts/report/machines.md" "neither the block nor its block entity hands NeoForge a MenuProvider"
    exits 0 tool check "$P/facts" --horizon-src "$H"
    says "$OUT" "every target is in this Horizon's source"

    # With --allow-approximate it is packed as it is, and each guess is still listed.
    exits 0 tool port "$B/jars/content.jar" --horizon-src "$H" --out "$P/guessed-packed" --horizon-tools "$T" --allow-approximate
    says "$OUT" 'Content: pocketcompass.hmod (8 files), packed and checked by `cargo horizon-mod`; it declares 1 block and 1 item'
    jar tf "$P/guessed-packed/pocketcompass.hmod" > "$B/out/hmod.txt"
    says "$B/out/hmod.txt" 'data/pocketcompass/horizon/block/plain_block.json'
    says "$B/out/hmod.txt" 'data/pocketcompass/horizon/item/pocket_compass.json'
    says "$B/out/hmod.txt" 'data/pocketcompass/recipe/pocket_compass.json'
    no_file "$P/guessed-packed/todo/content"
    says "$P/guessed-packed/PORTING.md" '| block `pocketcompass:plain_block` | `minecraft:stone` | yes |'
    says "$P/guessed-packed/PORTING.md" '6 things are registered with `DeferredRegister`: 2 are declared in `pocketcompass.hmod`, copying a vanilla template to check'
    says "$P/guessed-packed/report/report.md" "| \`pocketcompass.hmod\` | content | Declared in \`pocketcompass.hmod\`, as a copy of \`minecraft:stick\`: Horizon's guess"

    # The packing tool refuses: no .hmod, the folder is kept to pack by hand.
    mkdir -p "$B/tools-half"
    ln -sf "$T/horizon-port-pack" "$B/tools-half/horizon-port-pack"
    cp "$B/tools-broken/cargo-horizon-mod" "$B/tools-half/cargo-horizon-mod"
    exits 0 tool port "$J" --horizon-src "$H" --out "$P/half" --horizon-tools "$B/tools-half"
    says "$OUT" 'Content: no content mod: cargo horizon-mod build refused it: boom'
    no_file "$P/half/pocketcompass.hmod"
    is_file "$P/half/todo/content/horizon-mod.toml"
    says "$P/half/PORTING.md" 'The folder it was to be packed from is `todo/content/`.'
  else
    echo "  (skipped: the checks that pack a .hmod. Horizon's content tools aren't in $TOOLS: build them in Horizon's source,"
    echo "   cargo build --release -p horizon-port-pack -p cargo-horizon-mod, or set HORIZON_TOOLS to their folder)"
  fi
fi

echo; echo "== check"
exits 2 tool check "$B/port/pc"
says "$ERR" 'needs --horizon-src'
exits 1 tool check "$B/nowhere" --horizon-src "$H"
says "$ERR" "isn't a folder"
if [ -f "${HORIZON_PORT_JAR:-}" ]; then
  C=$B/check
  mkdir -p "$C" "$B/fake"
  # The bundle `port` wrote, by reading alone: nothing is compiled, and nothing is written into it.
  exits 0 tool check "$P/pc" --horizon-src "$H"
  says "$OUT" 'the mod `pocketcompass`, 3 injections on, 13 written commented out'
  says "$OUT" 'ok: 2 modules: each file is there, with nothing horizon-mixins refuses in a module'
  says "$OUT" 'ok: 3 injections on: each has its helper, one function with a parameter for each binding'
  says "$OUT" "ok: every target is in this Horizon's source: 3 hook points, each binding naming something it takes"
  says "$OUT" 'ok: hooks API 1 covers its hook points (they need 1; this Horizon has 142)'
  says "$OUT" 'ok: it was made for this Horizon commit (0123456789abcdef0123456789abcdef01234567)'
  says "$OUT" 'ok: the brackets pair up in the 5 Rust files that are on'
  says "$OUT" 'ok: no decompiled Java, class file or jar is in it'
  says "$OUT" 'Left to do: 3 TODOs in 2 files of the code that is on, 13 injections written commented out'
  says "$OUT" 'Nothing was compiled.'
  says "$OUT" 'RESULT: ok, not compiled'
  lacks "$OUT" 'problem:'
  no_file "$P/pc/target"

  # broken <name>: a copy of that bundle to spoil, in $C/<name>.
  broken() { rm -rf "$C/$1"; cp -r "$P/pc" "$C/$1"; }
  CM=mixins/pocketcompass

  broken helper-gone
  rm "$C/helper-gone/$CM/tick.rs"
  exits 1 tool check "$C/helper-gone" --horizon-src "$H"
  says "$OUT" 'problem: the injection `tick` names the helper tick.rs, which isn'"'"'t there'
  says "$OUT" 'RESULT: failed (1 problem)'

  broken two-functions
  printf '\nfn another() {}\n' >> "$C/two-functions/$CM/tick.rs"
  exits 1 tool check "$C/two-functions" --horizon-src "$H"
  says "$OUT" 'problem: tick.rs holds 2 functions outside any block: a helper is one function'

  broken parameter
  sed -i 's/^fn pocketcompass_tick(game: /fn pocketcompass_tick(extra: u8, game: /' "$C/parameter/$CM/tick.rs"
  exits 1 tool check "$C/parameter" --horizon-src "$H"
  says "$OUT" 'problem: tick.rs: `fn pocketcompass_tick` takes 2 parameters, and the injection `tick` has 1 binding'

  broken bracket
  printf '\nfn open() {\n' >> "$C/bracket/$CM/runtime.rs"
  exits 1 tool check "$C/bracket" --horizon-src "$H"
  says "$OUT" "problem: $CM/runtime.rs, line "
  says "$OUT" '`{` is never closed'

  broken target
  sed -i 's/::native_tick"/::native_tock"/' "$C/target/$CM/horizon-mixin.toml"
  exits 1 tool check "$C/target" --horizon-src "$H"
  says "$OUT" 'problem: the injection `tick` goes into `horizon_client::game::native_hooks::Game<'"'"'_>::native_tock`, and `crates/horizon-client/src/game/native_hooks.rs` has no `fn native_tock`'

  broken binding
  sed -i 's/value = "&mut \*canceled"/value = "\&mut *cancelled"/' "$C/binding/$CM/horizon-mixin.toml"
  exits 1 tool check "$C/binding" --horizon-src "$H"
  says "$OUT" 'problem: the injection `destroy-block` binds `&mut *cancelled`, and its hook point takes no `cancelled` in this Horizon (it takes self, pos, canceled)'

  broken api
  sed -i 's/"hooks": 1,/"hooks": 700,/' "$C/api/compatibility.json"
  exits 1 tool check "$C/api" --horizon-src "$H"
  says "$OUT" 'problem: compatibility.json asks for hooks API 700, and this Horizon has API 142'

  broken module
  printf '\nmod other;\n' >> "$C/module/$CM/runtime.rs"
  exits 1 tool check "$C/module" --horizon-src "$H"
  says "$OUT" 'problem: runtime.rs has a `mod x;` naming another file: only inline `mod x { ... }` works in a module'

  broken java
  printf '    // | this.minecraft.setScreen(null);\n' >> "$C/java/$CM/tick.rs"
  printf 'x' > "$C/java/Mod.class"
  exits 1 tool check "$C/java" --horizon-src "$H"
  says "$OUT" "problem: $CM/tick.rs quotes decompiled Java (1 line starting with \`// |\`)"
  says "$OUT" "problem: Mod.class: the mod's own code doesn't belong in a bundle"
  says "$OUT" 'RESULT: failed (2 problems)'
  rm "$C/java/Mod.class"

  broken manifest
  printf '\n[[injection\n' >> "$C/manifest/$CM/horizon-mixin.toml"
  exits 1 tool check "$C/manifest" --horizon-src "$H"
  says "$OUT" "problem: horizon-mixin.toml can't be read"
  exits 1 tool check "$B/out" --horizon-src "$H"
  says "$OUT" "problem: it has no mixins/<mod id>/horizon-mixin.toml: it isn't a native-mod bundle"

  # Another commit of Horizon than the bundle names: said, and not a problem.
  cp -r "$H" "$B/horizon-moved"
  echo "89abcdef0123456789abcdef0123456789abcdef" > "$B/horizon-moved/.horizon-revision"
  exits 0 tool check "$P/pc" --horizon-src "$B/horizon-moved"
  says "$OUT" 'note: the bundle was made for Horizon 0123456789abcdef0123456789abcdef01234567, and this source is 89abcdef0123456789abcdef0123456789abcdef'

  # --compile hands the bundle to horizon-port's own check. Here a stand-in for it: nothing is compiled.
  javac --release 21 -d "$B/fake" test/fixture/fake-port/FakePort.java
  jar --create --file "$B/jars/fake-port.jar" --main-class FakePort -C "$B/fake" .
  exits 0 tool check "$P/pc" --horizon-src "$H" --compile --translator "$B/jars/fake-port.jar"
  says "$OUT" "not checked: the hook points' bindings and API (horizon-port couldn't list that source's hook points: fake horizon-port: it only checks)"
  says "$OUT" "    fake horizon-port: check $PWD/$P/pc --horizon-src $PWD/$H"
  says "$OUT" '    its stack: -Xss512m'
  says "$OUT" "ok: horizon-port's check passes"
  says "$OUT" 'RESULT: ok (1 not checked, above)'
  lacks "$OUT" 'Nothing was compiled.'
  exits 1 env FAKE_PORT=fail java -Djava.io.tmpdir="$PWD/$B/tmp" -jar build/horizon-port-neoforge.jar check "$P/pc" --horizon-src "$H" --compile --translator "$B/jars/fake-port.jar"
  says "$OUT" '    src/lib.rs:3:5: error[E0425]: cannot find value `x` in this scope'
  says "$OUT" "problem: horizon-port's check failed (exit 1, above)"
  says "$OUT" 'RESULT: failed (1 problem)'
  # What cargo prints as errors comes before the line that points up at it.
  if [ "$(grep -n 'error\[E0425\]' "$OUT" | cut -d: -f1)" -lt "$(grep -n "doesn't compile (above)" "$OUT" | cut -d: -f1)" ]; then
    echo "  ok: cargo's errors come before the line that follows them"
  else
    echo "  FAIL: cargo's errors come after the line that says they are above"
    failures=$((failures + 1))
  fi
  # horizon-port's check doesn't know that Horizon: said as what it is, not as a fault in the bundle's Rust.
  exits 1 env FAKE_PORT=other-horizon java -Djava.io.tmpdir="$PWD/$B/tmp" -jar build/horizon-port-neoforge.jar check "$P/pc" --horizon-src "$H" --compile --translator "$B/jars/fake-port.jar"
  says "$OUT" '      Horizon changed: `fn items(&self) -> &Items {`'
  says "$OUT" "problem: horizon-port's check stopped before compiling anything"
  lacks "$OUT" "It fails on code that uses the game's own types"
  exits 0 env FAKE_PORT=no-cargo java -Djava.io.tmpdir="$PWD/$B/tmp" -jar build/horizon-port-neoforge.jar check "$P/pc" --horizon-src "$H" --compile --translator "$B/jars/fake-port.jar"
  says "$OUT" 'not checked: the compile: there is no cargo on this machine'
  says "$OUT" 'RESULT: ok, not compiled (2 not checked, above)'
  rm -rf "$B/fake"

  # The content mod: its .hmod goes through Horizon's own check.
  if [ -x "$TOOLS/horizon-port-pack" ] && [ -x "$TOOLS/cargo-horizon-mod" ]; then
    exits 0 tool check "$P/content" --horizon-src "$H" --horizon-tools "$T"
    says "$OUT" 'ok: pocketcompass.hmod passes `cargo horizon-mod check`'
    exits 0 tool check "$P/content" --horizon-src "$H"
    says "$OUT" "not checked: pocketcompass.hmod (Horizon's cargo-horizon-mod isn't built"
    exits 0 tool check "$P/guessed" --horizon-src "$H" --horizon-tools "$T"
    says "$OUT" "note: the mod's content is a folder under todo/content/, not packed: PORTING.md says why"
    rm -rf "$C/hmod"; cp -r "$P/content" "$C/hmod"
    echo "not a zip" > "$C/hmod/pocketcompass.hmod"
    exits 1 tool check "$C/hmod" --horizon-src "$H" --horizon-tools "$T"
    says "$OUT" "problem: pocketcompass.hmod doesn't pass \`cargo horizon-mod check\`"
  else
    echo "  (skipped: the checks of a .hmod, as above)"
  fi
fi

echo; echo "== pack"
exits 2 tool pack "$B/port/pc"
says "$ERR" 'needs --horizon-src'
if [ -f "${HORIZON_PORT_JAR:-}" ]; then
  K=$B/pack
  mkdir -p "$K"
  # The bundle `port` wrote, as a .hnmod: Horizon's manifest, then the files of mixins/<id>/, the commit pinned.
  rm -rf "$K/pc"; cp -r "$P/pc" "$K/pc"
  exits 0 tool pack "$K/pc" --horizon-src "$H"
  says "$OUT" "Packed $PWD/$K/pc/pocketcompass.hnmod: 6 files of mixins/pocketcompass/, for Horizon 0123456789abcdef0123456789abcdef01234567."
  says "$OUT" 'It touches hook points only (API 1): the launcher also builds it on a later Horizon that has that API.'
  says "$OUT" "It isn't a finished port: 3 TODOs in the code that is on, 13 injections commented out."
  says "$OUT" "horizon-launcher native-build \"$PWD/$K/pc/mixins/pocketcompass\" --instance <name> --trust-native-code"
  says "$K/pc/PORTING.md" 'horizon-launcher native-build "<this folder>/mixins/pocketcompass" --instance <name> --trust-native-code'
  says "$OUT" 'Nothing was compiled or installed here.'
  says "$OUT" "not checked: the file, by Horizon's own check"
  is_file "$K/pc/pocketcompass.hnmod"
  no_file "$K/pc/pocketcompass.hnmod.part"
  no_file "$K/pc/target"
  jar tf "$K/pc/pocketcompass.hnmod" > "$B/out/hnmod.txt"
  says "$B/out/hnmod.txt" 'horizon-native.json'
  for f in horizon-mixin.toml runtime.rs game_side.rs tick.rs list.rs destroy-block.rs; do says "$B/out/hnmod.txt" "mixins/pocketcompass/$f"; done
  lacks "$B/out/hnmod.txt" 'todo/'
  lacks "$B/out/hnmod.txt" 'report/'
  lacks "$B/out/hnmod.txt" 'PORTING.md'
  if [ "$(head -1 "$B/out/hnmod.txt")" = "horizon-native.json" ]; then echo "  ok: the manifest comes first"; else echo "  FAIL: the manifest isn't the first entry"; failures=$((failures + 1)); fi
  unzip -p "$K/pc/pocketcompass.hnmod" horizon-native.json > "$B/out/native.json"
  says "$B/out/native.json" '"schema": 1'
  says "$B/out/native.json" '"id": "pocketcompass"'
  says "$B/out/native.json" '"version": "1.2.3"'
  says "$B/out/native.json" '"game": "26.3"'
  says "$B/out/native.json" '"horizon": "0123456789abcdef0123456789abcdef01234567"'
  says "$B/out/native.json" '"mixins": "89abcdef0123456789abcdef0123456789abcdef"'
  says "$B/out/native.json" '"hooks": 1'
  unzip -p "$K/pc/pocketcompass.hnmod" mixins/pocketcompass/horizon-mixin.toml > "$B/out/packed.toml"
  says "$B/out/packed.toml" '[compatibility]'
  says "$B/out/packed.toml" 'horizon_revision = "0123456789abcdef0123456789abcdef01234567"'
  # The bundle's own manifest isn't touched, and the same bundle packs to the same file.
  lacks "$K/pc/mixins/pocketcompass/horizon-mixin.toml" '[compatibility]'
  exits 0 tool pack "$K/pc" --horizon-src "$H" --out "$K/again/pc.hnmod"
  if cmp -s "$K/pc/pocketcompass.hnmod" "$K/again/pc.hnmod"; then echo "  ok: packed twice, the same file"; else echo "  FAIL: packed twice, two different files"; failures=$((failures + 1)); fi
  # It still passes `check` with its .hnmod beside it.
  exits 0 tool check "$K/pc" --horizon-src "$H"

  # Not packed: a bundle with a problem, a file Horizon doesn't take, no Horizon commit.
  rm -rf "$K/broken"; cp -r "$P/pc" "$K/broken"; rm "$K/broken/mixins/pocketcompass/tick.rs"
  exits 1 tool pack "$K/broken" --horizon-src "$H"
  says "$OUT" 'Not packed: 1 problem above.'
  no_file "$K/broken/pocketcompass.hnmod"
  rm -rf "$K/extra"; cp -r "$P/pc" "$K/extra"; echo "notes" > "$K/extra/mixins/pocketcompass/notes.txt"
  exits 1 tool pack "$K/extra" --horizon-src "$H"
  says "$OUT" "mixins/pocketcompass/ holds 1 file Horizon doesn't take in a native file (notes.txt)"
  no_file "$K/extra/pocketcompass.hnmod"
  rm -rf "$K/nocommit"; cp -r "$P/pc" "$K/nocommit"; sed -i '/"horizon_revision"/d' "$K/nocommit/compatibility.json"
  exits 1 tool pack "$K/nocommit" --horizon-src "$H"
  says "$OUT" 'the bundle names no Horizon commit (compatibility.json, `horizon_revision`)'
  no_file "$K/nocommit/pocketcompass.hnmod"

  # Horizon's own check of the file, when its tools are built.
  if [ -x "$TOOLS/horizon-port-pack" ] && [ -x "$TOOLS/cargo-horizon-mod" ]; then
    rm -rf "$K/checked"; cp -r "$P/pc" "$K/checked"
    exits 0 tool pack "$K/checked" --horizon-src "$H" --horizon-tools "$T"
    says "$OUT" "ok: Horizon's own check takes the file (\`cargo horizon-mod check\`)"
    is_file "$K/checked/pocketcompass.hnmod"
    # A mod id Horizon doesn't take in a native file.
    exits 1 tool pack "$K/checked" --horizon-src "$H" --horizon-tools "$B/tools-broken"
    says "$OUT" "Not packed: Horizon's own check refuses the file: error: boom."
  else
    echo "  (skipped: Horizon's own check of a .hnmod, as above)"
  fi
fi

echo; echo "== pack --sdk"
# An SDK package (SdkPack): a bundle made by hand, as `port` writes one with the bridge (content/, sdk/bridge.rs and
# types.json, mixins/<id>/java.rs), and a stand-in for an SDK's folder (sdk.json). Nothing is compiled.
K2=$B/sdkpack
rm -rf "$K2" && mkdir -p "$K2/b/content/data/m/horizon/block" "$K2/b/content/assets/m/lang" "$K2/b/content/data/c/tags/item" "$K2/b/sdk" "$K2/b/mixins/m" "$K2/sdk"
printf '# Carried over by hand\nid = "m"\nname = "Machines"\nversion = "1.2.3"\napi = "0.2"\nside = "both"\ncapabilities = ["registries"]\n' > "$K2/b/content/horizon-mod.toml"
echo '{}' > "$K2/b/content/data/m/horizon/block/cube.json"
echo '{}' > "$K2/b/content/data/m/horizon/block/press.json"
echo '{"block.m.cube": "Cube"}' > "$K2/b/content/assets/m/lang/en_us.json"
echo '{"values": []}' > "$K2/b/content/data/c/tags/item/ingots.json"
echo '// the bridge' > "$K2/b/sdk/bridge.rs"
printf '{"schema": 1, "types": [\n {"id": "m:cube", "blocks": ["m:cube"], "ticker": "m:cube"},\n {"id": "m:press", "blocks": ["m:big_press", "m:press"], "ticker": null},\n {"id": "m:stolen", "blocks": ["minecraft:furnace"], "ticker": null}\n]}\n' > "$K2/b/sdk/types.json"
printf '// the translation\n    mod translation {}\n' > "$K2/b/mixins/m/java.rs"
# A recipe of the mod's serializer whose type is the mod's (registered raw), one whose type is the game's crafting (a crafting kind of
# the mod's own), one whose type is the game's smelting, a placed feature of the game's and a structure: the third and the last left out; the serializers' types as `port` writes them from the facts.
mkdir -p "$K2/b/content/data/m/recipe" "$K2/b/content/data/m/worldgen/placed_feature" "$K2/b/content/data/m/worldgen/structure"
echo '{"type": "m:crushing", "input": {}}' > "$K2/b/content/data/m/recipe/crush.json"
echo '{"type": "m:mek_data"}' > "$K2/b/content/data/m/recipe/kit.json"
echo '{"type": "m:melting"}' > "$K2/b/content/data/m/recipe/melt.json"
echo '{"feature": "minecraft:ore_dirt", "placement": []}' > "$K2/b/content/data/m/worldgen/placed_feature/dirt.json"
echo '{}' > "$K2/b/content/data/m/worldgen/structure/ore.json"
echo '{"schema": 1, "serializers": {"m:crushing": "m:crushing", "m:mek_data": "minecraft:crafting", "m:melting": "minecraft:smelting"}}' > "$K2/b/sdk/recipes.json"
# Its loot tables, in Minecraft 26.3's form as the carry writes them: one copying of the block entity what its item keeps, one
# with a loot function of the mod's.
mkdir -p "$K2/b/content/data/m/loot_table/blocks"
echo '{"pools": [{"entries": [{"type": "minecraft:item", "name": "m:cube", "modifier": {"type": "minecraft:copy_components", "source": "block_entity", "include": ["m:energy"]}}]}]}' > "$K2/b/content/data/m/loot_table/blocks/cube.json"
echo '{"pools": [{"entries": [{"type": "minecraft:item", "name": "m:press", "modifier": [{"type": "m:contents"}]}]}]}' > "$K2/b/content/data/m/loot_table/blocks/press.json"
# Its creative tab as NeoForge built it (`port` writes it from the machines file): one item the content doesn't declare.
echo '{"schema": 1, "tabs": {"m:main": {"title": "Machines", "icon": "m:cube", "items": ["m:cube", "m:odd"], "variants": 2}}}' > "$K2/b/sdk/creative_tabs.json"
SDKC=0123456789abcdef0123456789abcdef01234567 SDKM=89abcdef0123456789abcdef0123456789abcdef
printf '{"schema": 1, "build": {"commit": "%s", "game": "26.3", "date": "2026-11-22"}, "mixins": {"rev": "%s", "patch": "x"}, "content_api": "0.2"}\n' "$SDKC" "$SDKM" > "$K2/sdk/sdk.json"
exits 0 tool pack "$K2/b" --sdk "$K2/sdk"
says "$OUT" "Packed $PWD/$K2/b/sdk/m.hmod and its folder $PWD/$K2/b/sdk/m: an SDK package for Horizon $SDKC (game 26.3)."
says "$OUT" "1 block entity type declared, 1 ticked by the mod's own Java, translated; 2 left out (src/types.rs says why); 9 content files."
says "$OUT" "1 recipe serializer of the mod's registered raw (their recipes kept as JSON for the mod); 1 crafting kind of its own, whose recipes its Java crafts."
says "$OUT" "Creative tab data/m/horizon/creative_tab/main.json, as NeoForge builds it; 1 item the content doesn't declare left out; 2 variants with components of their own left out (a tab lists ids)."
says "$OUT" "note: 1 content file left out: recipes of m:melting, whose type is minecraft:smelting: a kind of the mod's own for a type of the game's, not ported (README.md lists them)."
says "$OUT" "note: 1 content file left out: data/<namespace>/worldgen/: its types are NeoForge's or the mod's, which nothing registers in Horizon yet (README.md lists them)."
says "$OUT" "note: 1 content file: loot tables written without m:contents, which only the mod registers: what they drop lacks what it does (README.md lists them)."
says "$OUT" "note: m:press left out: its block m:big_press isn't declared in the content."
says "$OUT" "note: m:stolen left out: its block minecraft:furnace isn't the mod's, and the game refuses a type that claims another's block."
says "$OUT" "horizon-launcher native-build \"$PWD/$K2/b/sdk/m\" --instance <name> --trust-native-code"
says "$OUT" "Nothing was compiled or installed here."
for f in horizon-mod.toml Cargo.toml src/lib.rs src/bridge.rs src/types.rs src/java.rs assets/m/lang/en_us.json data/m/horizon/block/cube.json data/c/tags/item/ingots.json; do is_file "$K2/b/sdk/m/$f"; done
no_file "$K2/b/sdk/m.part"
no_file "$K2/b/sdk/m.hmod.part"
says "$K2/b/sdk/m/horizon-mod.toml" 'api = "0.2"'
says "$K2/b/sdk/m/horizon-mod.toml" "[native]"
says "$K2/b/sdk/m/horizon-mod.toml" 'game = "26.3"'
says "$K2/b/sdk/m/horizon-mod.toml" "horizon = \"$SDKC\""
says "$K2/b/sdk/m/horizon-mod.toml" "mixins = \"$SDKM\""
says "$K2/b/sdk/m/Cargo.toml" 'horizon-mod-api = { path = ".horizon/sdk/api/crates/horizon-mod-api" }'
says "$K2/b/sdk/m/Cargo.toml" 'version = "1.2.3"'
says "$K2/b/sdk/m/src/types.rs" '("m:cube", &["m:cube"], Some("m:cube")),'
says "$K2/b/sdk/m/src/types.rs" "//   m:press: its block m:big_press isn't declared in the content"
lacks "$K2/b/sdk/m/src/types.rs" '("m:press"'
says "$K2/b/sdk/m/src/types.rs" '    ("m:cube", "m:cube", "m:cube", "m:energy"),'
says "$K2/b/sdk/m/data/m/loot_table/blocks/cube.json" 'm:energy'
says "$K2/b/sdk/m/data/m/loot_table/blocks/press.json" '"m:press"'
lacks "$K2/b/sdk/m/data/m/loot_table/blocks/press.json" 'm:contents'
says "$K2/b/sdk/m/src/lib.rs" "//! Machines 1.2.3 for Horizon"
says "$K2/b/sdk/m/src/types.rs" '("m:crushing", "m:crushing"),'
is_file "$K2/b/sdk/m/data/m/recipe/crush.json"
is_file "$K2/b/sdk/m/data/m/recipe/kit.json"
says "$K2/b/sdk/m/src/types.rs" '("m:mek_data", "minecraft:crafting"),'
no_file "$K2/b/sdk/m/data/m/recipe/melt.json"
no_file "$K2/b/sdk/m/data/m/worldgen/structure/ore.json"
is_file "$K2/b/sdk/m/data/m/worldgen/placed_feature/dirt.json"
says "$K2/b/sdk/m/README.md" '  - `data/m/recipe/melt.json`'
says "$K2/b/sdk/m/data/m/horizon/creative_tab/main.json" '"title": "Machines"'
says "$K2/b/sdk/m/README.md" "Left out, not declared in the content: m:odd."
says "$K2/b/sdk/m/README.md" '  - `data/m/worldgen/structure/ore.json`'
# The translation, without its comments nor its indents: Horizon takes 64 MiB of sources.
if [ "$(cat "$K2/b/sdk/m/src/java.rs")" = "mod translation {}" ]; then echo "  ok: the translation, its comments and indents left out"; else echo "  FAIL: the translation is otherwise: $(head -3 "$K2/b/sdk/m/src/java.rs")"; failures=$((failures + 1)); fi
# The file: the same entries, the manifest first and the crate's next; the bundle's own content left as it was.
jar tf "$K2/b/sdk/m.hmod" > "$B/out/sdk-hmod.txt"
if [ "$(head -2 "$B/out/sdk-hmod.txt" | tr '\n' ' ')" = "horizon-mod.toml Cargo.toml " ]; then echo "  ok: the manifest first, the crate's next"; else echo "  FAIL: the entries begin otherwise"; failures=$((failures + 1)); fi
for f in src/lib.rs src/java.rs data/m/horizon/block/press.json assets/m/lang/en_us.json; do says "$B/out/sdk-hmod.txt" "$f"; done
unzip -p "$K2/b/sdk/m.hmod" horizon-mod.toml > "$B/out/sdk-manifest.toml"
if cmp -s "$B/out/sdk-manifest.toml" "$K2/b/sdk/m/horizon-mod.toml"; then echo "  ok: the file's manifest is the folder's"; else echo "  FAIL: the file's manifest isn't the folder's"; failures=$((failures + 1)); fi
lacks "$K2/b/content/horizon-mod.toml" "[native]"
# Packed again: the same file, the folder it wrote replaced.
cp "$K2/b/sdk/m.hmod" "$B/out/sdk-first.hmod"
exits 0 tool pack "$K2/b" --sdk "$K2/sdk"
if cmp -s "$K2/b/sdk/m.hmod" "$B/out/sdk-first.hmod"; then echo "  ok: packed twice, the same file"; else echo "  FAIL: packed twice, two different files"; failures=$((failures + 1)); fi
# The tags a NeoForge server gives the mod that its own files don't (ServerTags; `port --server` writes sdk/tags.json):
# without that file, said; with it, NeoForge's entries after the mod's, and those of a tag the later game dropped before
# them, which the game's own jar tells, kept by the launcher beside its SDKs. What the mod takes out (`remove`) is out; of what
# the game itself puts there, it stays in, said.
says "$OUT" "note: the bundle has no sdk/tags.json (\`port\` writes it with --server): NeoForge's convention tags hold what the mod puts in them alone, and a tag the game dropped since the mod's Minecraft holds nothing."
rm -rf "$K2/tagged" && cp -r "$K2/b" "$K2/tagged" && rm -rf "$K2/tagged/sdk/m" "$K2/tagged/sdk/m.hmod"
mkdir -p "$K2/tagged/content/data/minecraft/tags/item" "$K2/tagged/content/data/m/data_maps/item" "$K2/launcher/native/sdk/$SDKC" "$K2/launcher/minecraft/versions/26.3" "$K2/game/data/minecraft/tags/item"
echo '{"values": ["m:cube"]}' > "$K2/tagged/content/data/c/tags/item/ingots.json"
echo '{"values": ["m:cube", "m:weed"], "remove": ["m:weed"]}' > "$K2/tagged/content/data/minecraft/tags/item/flowers.json"
echo '{"values": [], "remove": ["minecraft:oak_log"]}' > "$K2/tagged/content/data/minecraft/tags/item/logs.json"
echo '{"values": {"m:cube": 1}}' > "$K2/tagged/content/data/m/data_maps/item/worth.json"
echo '{"schema": 1, "loader": {"item": {"c:gems": ["minecraft:diamond"], "c:ingots": ["minecraft:iron_ingot"]}}, "mod": {"item": ["c:ingots"]}, "game": {"item": {"minecraft:flowers": ["minecraft:poppy"], "minecraft:planks": ["minecraft:oak_planks"]}}}' > "$K2/tagged/sdk/tags.json"
echo '{"values": ["minecraft:oak_planks"]}' > "$K2/game/data/minecraft/tags/item/planks.json"
echo '{"values": ["minecraft:oak_log"]}' > "$K2/game/data/minecraft/tags/item/logs.json"
jar --create --file "$K2/launcher/minecraft/versions/26.3/26.3.jar" -C "$K2/game" data
cp "$K2/sdk/sdk.json" "$K2/launcher/native/sdk/$SDKC/"
exits 0 tool pack "$K2/tagged" --sdk "$K2/launcher/native/sdk/$SDKC"
says "$OUT" "Tags: 2 of NeoForge's convention tags, as its own files and the mod's fill them; 1 of the mod's Minecraft that 26.3 has no more."
says "$OUT" "note: 1 content file: tags that take members out (\`remove\`, NeoForge's), which Horizon's tag loader doesn't read, of members the game itself puts there: they stay in (README.md lists them)."
says "$OUT" "note: 1 content file left out: data maps of the mod's own types, which its Java reads itself (src/bridge.rs has them) (README.md lists them)."
lacks "$OUT" "has no sdk/tags.json"
TAGS=$(cd "$K2/tagged/sdk/m/data" && for f in c/tags/item/ingots c/tags/item/gems minecraft/tags/item/flowers; do echo "$f $(tr -d ' \n' < $f.json)"; done)
if [ "$TAGS" = 'c/tags/item/ingots {"values":["m:cube","minecraft:iron_ingot"]}
c/tags/item/gems {"values":["minecraft:diamond"]}
minecraft/tags/item/flowers {"values":["minecraft:poppy","m:cube"]}' ]; then
  echo "  ok: the package's tags hold what a NeoForge server's do, in its order"
else
  echo "  FAIL: the package's tags hold otherwise: $TAGS"; failures=$((failures + 1))
fi
no_file "$K2/tagged/sdk/m/data/minecraft/tags/item/planks.json"
says "$K2/tagged/sdk/m/README.md" "Tags of the mod's Minecraft that the game Horizon follows has no more, with what they held: minecraft:flowers (item)."
exits 0 tool pack "$K2/tagged" --sdk "$K2/sdk"
says "$OUT" "note: the game's own jar isn't beside that SDK"
exits 0 tool pack "$K2/b" --sdk "$K2/sdk" --out "$K2/elsewhere"
is_file "$K2/elsewhere/m.hmod"
is_file "$K2/elsewhere/m/src/lib.rs"
# Not packed: a folder there that isn't one it wrote, no sdk.json, another content API, no code from `port`, a content
# file Horizon refuses; and the options of the other pack.
mkdir -p "$K2/mine/m" && echo "mine" > "$K2/mine/m/notes.txt"
exits 1 tool pack "$K2/b" --sdk "$K2/sdk" --out "$K2/mine"
says "$OUT" "is there and isn't a package this tool wrote"
says "$K2/mine/m/notes.txt" "mine"
exits 1 tool pack "$K2/b" --sdk "$K2/b"
says "$OUT" "has no sdk.json: give the SDK's folder"
mkdir -p "$K2/sdk3" && sed 's/"content_api": "0.2"/"content_api": "0.3"/' "$K2/sdk/sdk.json" > "$K2/sdk3/sdk.json"
exits 1 tool pack "$K2/b" --sdk "$K2/sdk3"
says "$OUT" "the content is for the content API 0.2 and this SDK's is 0.3"
rm -rf "$K2/nocode" && cp -r "$K2/b" "$K2/nocode" && rm -rf "$K2/nocode/sdk"
exits 1 tool pack "$K2/nocode" --sdk "$K2/sdk"
says "$OUT" "the bundle has no sdk/bridge.rs and types.json"
rm -rf "$K2/bad" && cp -r "$K2/b" "$K2/bad" && rm -rf "$K2/bad/sdk/m" "$K2/bad/sdk/m.hmod" && echo '{}' > "$K2/bad/content/data/m/Bad.json"
exits 1 tool pack "$K2/bad" --sdk "$K2/sdk"
says "$OUT" "data/m/Bad.json is not a plain assets/ or data/ path"
no_file "$K2/bad/sdk/m.hmod"
exits 2 tool pack "$K2/b" --sdk "$K2/sdk" --horizon-src "$H"
says "$ERR" "\`pack --sdk\` reads the SDK's folder alone"

echo; echo "== the local time"
# A time zone's offset from UTC as the translation reads it in the system's zone files (src/horizonneo/localtime.rs):
# zones of every kind, at instants of many years and at each change of theirs, compared with this JDK's rules.
LT=$B/localtime
mkdir -p "$LT/classes"
javac --release 21 -d "$LT/classes" test/localtime/LocalTimeCheck.java
if [ ! -d /usr/share/zoneinfo ]; then
  echo "  (skipped: the time zones: this system has no zone files in /usr/share/zoneinfo)"
elif command -v rustc > /dev/null; then
  if rustc --edition 2021 -O -o "$LT/check" test/localtime/localtime_check.rs > "$LT/rustc.txt" 2>&1; then
    lacks "$LT/rustc.txt" "warning"
    if java -cp "$LT/classes" LocalTimeCheck | "$LT/check" > "$LT/out.txt"; then
      echo "  ok: $(cat "$LT/out.txt")"
    else
      echo "  FAIL: the time zones' offsets differ from the JDK's:"; head -20 "$LT/out.txt"; failures=$((failures + 1))
    fi
  else
    echo "  FAIL: localtime.rs doesn't compile:"; head -20 "$LT/rustc.txt"; failures=$((failures + 1))
  fi
else
  echo "  (skipped: the time zones: there is no rustc here)"
fi

echo; echo "== fdlibm"
# Math's and StrictMath's transcendental functions in the translation: fdlibm 5.3 ported (src/horizonneo/fdlibm.rs),
# run on the inputs FdlibmCheck.java makes, its results compared with this JDK's StrictMath, bit for bit.
FD=$B/fdlibm
mkdir -p "$FD/classes"
javac --release 21 -d "$FD/classes" test/fdlibm/FdlibmCheck.java
if command -v rustc > /dev/null; then
  if rustc --edition 2021 -O -o "$FD/check" test/fdlibm/fdlibm_check.rs > "$FD/rustc.txt" 2>&1; then
    lacks "$FD/rustc.txt" "warning"
    if java -cp "$FD/classes" FdlibmCheck "$FD/math.txt" | "$FD/check" > "$FD/out.txt"; then
      echo "  ok: $(cat "$FD/out.txt")"
    else
      echo "  FAIL: fdlibm's results differ from StrictMath's:"; head -20 "$FD/out.txt"; failures=$((failures + 1))
    fi
    # For information: how often HotSpot's Math differs from StrictMath, whose results the translation gives for both.
    sed 's/^/  (/; s/$/)/' "$FD/math.txt"
  else
    echo "  FAIL: fdlibm.rs doesn't compile:"; head -20 "$FD/rustc.txt"; failures=$((failures + 1))
  fi
else
  echo "  (skipped: fdlibm's results: there is no rustc here)"
fi

echo; echo "== translate"
# This tool's own translator on a made-up class (test/translate/): what it translates, what it refuses and why,
# and, where rustc is, the translation run on the same inputs as the Java: the outputs must be the same.
TR=$B/translate
mkdir -p "$TR/classes" "$TR/jar/META-INF"
# The game's stand-ins (game/) are what the made-up classes are built against, and what the Java reference runs with.
javac --release 21 -cp build/model -d "$TR/classes" test/translate/src/com/example/numbers/*.java
javac --release 21 -cp "$TR/classes" -d "$TR/classes" test/translate/NumbersCheck.java
# A services file (ServiceLoader): the jar's, and the Java reference's, which runs from the classes.
mkdir -p "$TR/jar/META-INF/services" "$TR/classes/META-INF/services"
printf '# the greeters\ncom.example.numbers.Services$Plain\n com.example.numbers.Services$Broken \ncom.example.numbers.Services$Plain\ncom.example.numbers.Services$Last # last\n' > "$TR/jar/META-INF/services/com.example.numbers.Services\$Greeter"
cp "$TR/jar/META-INF/services/com.example.numbers.Services\$Greeter" "$TR/classes/META-INF/services/"
printf 'modLoader = "javafml"\nloaderVersion = "[4,)"\nlicense = "MIT"\n[[mods]]\nmodId = "numbers"\nversion = "1.0"\ndisplayName = "Numbers"\n' > "$TR/jar/META-INF/neoforge.mods.toml"
jar --create --file "$B/jars/numbers.jar" -C "$TR/jar" . -C "$TR/classes" com
exits 0 tool translate "$B/jars/numbers.jar" --out "$TR/out"
says "$OUT" "numbers.jar: 731 of 733 methods translated from their bytecode"
# A lambda whose method isn't translated is made all the same (its class initializer is translated), and refuses when run.
says "$TR/out/translation.md" '- `com.example.numbers.Lazy.<clinit>()V` as `lazy__clinit`'
says "$TR/out/translation.md" '## Lambdas made whose method isn'"'"'t translated'
says "$TR/out/translation.md" '- `com.example.numbers.Lazy.lambda$static$0()Ljava/lang/String;`: it splits a text by a regular expression'
# The server's side: a method whose client branches can't be translated is, those branches left out.
says "$TR/out/translation.md" '- `com.example.numbers.Sides.side(Lnet/minecraft/world/level/Level;)Ljava/lang/String;` as `sides__side`'
says "$TR/out/translation.md" '`com.example.numbers.Sides.client(Ljava/lang/String;)Ljava/lang/String;`: it splits a text by a regular expression' 
# An array of several dimensions made at once: each dimension's own class, the counts from the outermost.
says "$TR/out/translation.md" '- `com.example.numbers.Grids.grid(II)Ljava/lang/String;` as `grids__grid`'
says "$TR/out/translated.rs" 'fn jmultinewarray(classes: &[u32], kind: u8, counts: &[i32]) -> JR<Ref> {'
# ServiceLoader: the providers the jar lists, made from a table (each once, in order).
says "$TR/out/translated.rs" 'fn jservice_make(c: u32, i: i32) -> JR<Ref> {'
says "$TR/out/translated.rs" ', 2) => "com.example.numbers.Services$Last",'
# Class objects: an enum's valueOf (Enum.valueOf with a class constant), and their tables.
says "$TR/out/translation.md" '- `com.example.numbers.Boxes$Color.valueOf(Ljava/lang/String;)Lcom/example/numbers/Boxes$Color;` as'
says "$TR/out/translated.rs" 'fn jinstance_of(t: u32, a: u32) -> bool {'
says "$TR/out/translated.rs" 'fn jnative_object_get_class(this: Ref) -> JR<Ref> {'
# A static method initializes its class first, as invokestatic does: here, for its assertions' flag.
if grep -A1 'pub fn gathered__checked(mut l0: i32) -> JR<Ref> {' "$TR/out/translated.rs" | grep -q '^    jinit_[0-9]*()?;$'; then
  echo "  ok: gathered__checked initializes its class first"
else
  echo "  FAIL: gathered__checked doesn't initialize its class first"; failures=$((failures + 1))
fi
says "$OUT" "Nothing was compiled or run"
# The game's stand-ins (game/), translated with the mod where it reaches them.
counts "$OUT" "Stand-ins for the game: " 2170 " classes, not checked against the game's (no --server)."
says "$TR/out/translation.md" '- `com.example.numbers.Places.keys(I)Ljava/lang/String;` as `places__keys`'
says "$TR/out/translated.rs" '/// `net.minecraft.core.Vec3i.compareTo(Lnet/minecraft/core/Vec3i;)I`, translated from its bytecode.'
says "$TR/out/translated.rs" 'pub fn numbers__collatz(mut l0: i64) -> JR<i64> {'
says "$TR/out/translated.rs" 'pub fn numbers__is_digit(p0: u16) -> JR<bool> {'
# Math's and StrictMath's transcendental functions: fdlibm, its module written once beside its helpers.
says "$TR/out/translated.rs" 'fn jfd_sin(a: f64) -> f64 {'
says "$TR/out/translated.rs" 'fn jfd_pow(a: f64, b: f64) -> f64 {'
says "$TR/out/translated.rs" 'mod jfdlibm {'
says "$TR/out/translated.rs" 'fn jcmpg_f32(a: f32, b: f32) -> i32 {'
says "$TR/out/translated.rs" 'pub fn numbers__instance(mut l0: Ref) -> JR<i32> {'
says "$TR/out/translated.rs" 'static JINIT_'
says "$TR/out/translated.rs" '/// `com.example.numbers.Shapes$Area.twiceArea()I`, called virtually: the method each class selects.'
says "$TR/out/translated.rs" 'that runs `com.example.numbers.Shapes$Square.<init>(I)V`'
# Exceptions, texts, and the library model translated with the mod where it reaches it.
says "$TR/out/translated.rs" 'pub fn texts__divide(mut l0: i32, mut l1: i32) -> JR<Ref> {'
says "$TR/out/translated.rs" 'Err(e) => {'
says "$TR/out/translated.rs" '/// `java.lang.String.concat(Ljava/lang/String;)Ljava/lang/String;`, translated from its bytecode.'
says "$TR/out/translated.rs" 'fn jnative_double_text(d: f64) -> JR<Ref> {'
lacks "$TR/out/translated.rs" '/// `java.lang.String.repeat'"'"'(Ljava'
# Collections: the model's HashMap (the JDK's order), and Object's methods first on a lambda of Comparator.
says "$TR/out/translated.rs" '/// `java.util.HashMap.putVal(ILjava/lang/Object;Ljava/lang/Object;ZZ)Ljava/lang/Object;`, translated from its bytecode.'
says "$TR/out/translated.rs" 'fn jnative_array_like(a: Ref, length: i32) -> JR<Ref> {'
# The flow as Rust's own loops and labelled blocks (Ramsey's structuring), not a match on the block in a loop.
says "$TR/out/translated.rs" ": loop {"
says "$TR/out/translated.rs" "break 'b"
# A negative constant of the class file, as a whole argument: no parentheses (rustc warns of them).
says "$TR/out/translated.rs" 'Value::F(-2.5f32)'
lacks "$TR/out/translation.md" 'nothing implements equals(Ljava/lang/Object;)Z on java.util.Comparator'
lacks "$TR/out/translation.md" 'several default methods could be getFirst'
# --server: the supertypes of the game's classes, read from a server's libraries (a stand-in here).
mkdir -p "$TR/game" "$TR/gamey/META-INF" "$TR/server/libraries/net/neoforged/neoforge/21.1.1"
javac --release 21 -d "$TR/game" test/translate/game/net/minecraft/world/Named.java test/translate/game/net/minecraft/world/Light.java test/translate/game/net/minecraft/core/*.java test/translate/game/net/minecraft/server/MinecraftServer.java
jar --create --file "$TR/server/libraries/net/neoforged/neoforge/21.1.1/neoforge-21.1.1-server.jar" -C "$TR/game" .
rm -rf "$TR/gamey/com"
mkdir -p "$TR/client"
javac --release 21 -d "$TR/client" test/translate/client/net/minecraft/client/Screenish.java test/translate/client/net/minecraft/client/Soundish.java
javac --release 21 -cp "$TR/game:$TR/client" -d "$TR/gamey" test/translate/gamey/com/example/gamey/Tagged.java
sed 's/numbers/gamey/g; s/Numbers/Gamey/' "$TR/jar/META-INF/neoforge.mods.toml" > "$TR/gamey/META-INF/neoforge.mods.toml"
jar --create --file "$B/jars/gamey.jar" -C "$TR/gamey" .
exits 0 tool translate "$B/jars/gamey.jar" --out "$TR/gamey-out"
# A helper nothing of it uses isn't written.
lacks "$TR/gamey-out/translated.rs" 'fn jsignum_f32'
# What keeps the methods out, piece by piece: each untranslated method's reasons, followed through what it calls.
exits 0 tool translate "$B/jars/gamey.jar" --out "$TR/gamey-blockers" --blockers
says "$OUT" "blockers.md, what keeps the mod's methods out, piece by piece (an estimate)."
says "$TR/gamey-blockers/blockers.md" "## Pieces that alone keep methods out (each would bring that many in)"
says "$TR/gamey-blockers/blockers.md" "| it splits a text by a regular expression"
# The same, for a few methods named: each one translated or not, and every piece that keeps it out.
exits 0 tool translate "$B/jars/gamey.jar" --out "$TR/gamey-for" --blockers-for com.example.gamey.Tagged.words,com.example.gamey.Tagged.pick,com.example.gamey.Tagged.nothing
says "$OUT" "blockers-for.md, what keeps the methods named out, piece by piece (an estimate)."
says "$TR/gamey-for/blockers-for.md" "## com.example.gamey.Tagged.words(Ljava/lang/String;)I"
says "$TR/gamey-for/blockers-for.md" "- it splits a text by a regular expression"
says "$TR/gamey-for/blockers-for.md" "Translated, as \`tagged__pick\`."
says "$TR/gamey-for/blockers-for.md" "## com.example.gamey.Tagged.nothing"
says "$TR/gamey-for/blockers-for.md" "No method of that name with a body."
says "$OUT" "no --server: the supertypes of the game's classes aren't known"
says "$TR/gamey-out/translation.md" '`com.example.gamey.Tagged.size(I)I`: it makes an object whose supertypes aren'"'"'t all known: com.example.gamey.Tagged$Tag is a net.minecraft.world.Named'
# A method dropped while something it needs may hold, back once what dropped it is gone.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.pick(Ljava/lang/String;)I` as `tagged__pick`'
says "$TR/gamey-out/translation.md" '`com.example.gamey.Tagged$Stuck.valueOf(Ljava/lang/String;)Lcom/example/gamey/Tagged$Stuck;`: it initializes com.example.gamey.Tagged$Stuck'
# String.split with a regular expression for separator isn't translated (only the JDK's fast path is modelled).
says "$TR/gamey-out/translation.md" '`com.example.gamey.Tagged.words(Ljava/lang/String;)I`: it splits a text by a regular expression'
# A class of the mod that a virtual call may reach, whose method isn't translated: its makers drop, not the callers.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.total(Ljava/util/List;)I` as `tagged__total`'
says "$TR/gamey-out/translation.md" '`com.example.gamey.Tagged.lit()Ljava/lang/Object;`: it makes an object of com.example.gamey.Tagged$Lit that a virtual call may reach, and it calls java.util.function.Consumer.accept'
exits 0 tool translate "$B/jars/gamey.jar" --server "$TR/server" --out "$TR/gamey-out"
says "$OUT" "Read: the supertypes of 5 classes of the game, NeoForge and their libraries, from 1 jars in"
# A class of the client, which the server doesn't have: naming it throws NoClassDefFoundError there, as the JVM does.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.screens(Z)I` as `tagged__screens`'
says "$TR/gamey-out/translated.rs" 'return Err(jno_class("net/minecraft/client/Screenish", "net.minecraft.client.Screenish"));'
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.screenArray(Z)I` as `tagged__screen_array`'
# A class of the mod extending the client's can't be loaded there: making an array of it throws as naming the client's does.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.sounds()I` as `tagged__sounds`'
says "$TR/gamey-out/translated.rs" 'return Err(jno_class("net/minecraft/client/Soundish", "net.minecraft.client.Soundish"));'
# Each stand-in checked against the server's class: one whose interfaces differ, one that would inherit a method the
# game's declares, are left out.
counts "$OUT" "Stand-ins for the game: " 2167 " classes, checked against the game's."
says "$OUT" "- left out: net.minecraft.core.Vec3i: its superclass or interfaces aren't the game's"
# The test's own made-up MinecraftServer isn't the refusing stand-in's shape (that one's superclass is the game's loop).
says "$OUT" "- left out: net.minecraft.server.MinecraftServer: its superclass or interfaces aren't the game's"
# The libraries a server runs with are those its launch arguments name (unix_args.txt), with NeoForge's own jars: the
# installer's beside them (Guava 20 beside the game's 32, in a real server) aren't read.
rm -rf "$TR/server-args" "$TR/lib-classes"
mkdir -p "$TR/server-args/libraries/net/neoforged/neoforge/21.1.1" "$TR/server-args/libraries/org/example/lib/1.0" "$TR/server-args/libraries/org/example/lib/2.0" "$TR/lib-classes"
cp "$TR/server/libraries/net/neoforged/neoforge/21.1.1/neoforge-21.1.1-server.jar" "$TR/server-args/libraries/net/neoforged/neoforge/21.1.1/"
printf 'package org.example;\npublic class Thing {}\n' > "$TR/lib-classes/Thing.java"
javac --release 21 -d "$TR/lib-classes" "$TR/lib-classes/Thing.java"
jar --create --file "$TR/server-args/libraries/org/example/lib/1.0/lib-1.0.jar" -C "$TR/lib-classes" org
jar --create --file "$TR/server-args/libraries/org/example/lib/2.0/lib-2.0.jar" -C "$TR/lib-classes" org
printf -- '-p libraries/org/example/lib/2.0/lib-2.0.jar\n-DignoreList=lib-1.0.jar\ncpw.mods.bootstraplauncher.BootstrapLauncher\n' > "$TR/server-args/libraries/net/neoforged/neoforge/21.1.1/unix_args.txt"
exits 0 tool translate "$B/jars/gamey.jar" --server "$TR/server-args" --out "$TR/gamey-args"
says "$OUT" "Read: the supertypes of 6 classes of the game, NeoForge and their libraries, from 2 jars in"
rm "$TR/server-args/libraries/net/neoforged/neoforge/21.1.1/unix_args.txt"
exits 0 tool translate "$B/jars/gamey.jar" --server "$TR/server-args" --out "$TR/gamey-args"
says "$OUT" "Read: the supertypes of 6 classes of the game, NeoForge and their libraries, from 3 jars in"
says "$OUT" "- left out: net.minecraft.core.BlockPos: the game's class declares getX()I, which the stand-in would take from net.minecraft.core.Vec3i"
says "$TR/gamey-out/translation.md" "- left out: net.minecraft.core.Vec3i"
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.size(I)I` as `tagged__size`'
says "$TR/gamey-out/translation.md" '`com.example.gamey.Tagged.weight()I`: it makes an object of com.example.gamey.Tagged$Badge that a virtual call may reach, and a virtual call isn'"'"'t certain: com.example.gamey.Tagged$Badge.weight on com.example.gamey.Tagged$Badge it is a default method of net.minecraft.world.Named, outside the jar'
# The mod's interface overriding that default: the mod's runs, not the game's it hides.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.heavier()I` as `tagged__heavier`'
# A constructor's reference to a class that can't be made here (its superclass the game's): made, refusing when run.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.spotMaker()Ljava/lang/String;` as `tagged__spot_maker`'
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged$Spot.<init>()V`'
# A constructor's reference whose constructor isn't translated makes no object: the class's methods aren't asked for.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.stuckMaker()Ljava/lang/String;` as `tagged__stuck_maker`'
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.supplied(Ljava/util/function/Supplier;)Ljava/lang/String;` as `tagged__supplied`'
# A reference to a method of a class the server has but that isn't modelled: the lambda is made, refusing when run (Mekanism
# makes a map of fastutil's so in a packet's class initializer, which stopped its loading). Without --server, no one knows.
says "$TR/gamey-out/translation.md" '- `com.example.gamey.Tagged.lightMaker()Ljava/lang/String;` as `tagged__light_maker`'
says "$TR/gamey-out/translated.rs" "a lambda's method isn't translated: net.minecraft.world.Light.level()I (horizon-port-neoforge)"
says "$TR/gamey-blockers/translation.md" '`com.example.gamey.Tagged.lightMaker()Ljava/lang/String;`: it makes a lambda that runs the game: net.minecraft.world.Light.level'
exits 2 tool translate "$B/jars/gamey.jar" --server "$TR/game"
says "$ERR" "isn't a NeoForge server: it has no libraries/ folder"
exits 2 tool translate "$B/jars/fabric.jar"
says "$ERR" '`translate` takes a NeoForge mod'
# Another mod's class, which the server doesn't have (--server): Guarded is compiled against it, and it is left out of
# the jar and of Java's run. Each instruction naming it throws when it runs, and only then, as the JVM resolves it.
rm -rf "$TR/absent" "$TR/othermod" "$TR/absent-check-classes"
mkdir -p "$TR/absent/META-INF" "$TR/othermod" "$TR/absent-check-classes"
javac --release 21 -d "$TR/othermod" test/translate/absent/com/othermod/*.java
javac --release 21 -cp "$TR/othermod" -d "$TR/absent" test/translate/absent/com/example/absent/*.java
javac --release 21 -cp "$TR/absent" -d "$TR/absent-check-classes" test/translate/AbsentCheck.java
sed 's/numbers/absent/g; s/Numbers/Absent/' "$TR/jar/META-INF/neoforge.mods.toml" > "$TR/absent/META-INF/neoforge.mods.toml"
jar --create --file "$B/jars/absent.jar" -C "$TR/absent" .
exits 0 tool translate "$B/jars/absent.jar" --server "$TR/server" --out "$TR/absent-out"
says "$OUT" "absent.jar: 70 of 70 methods translated from their bytecode"
says "$TR/absent-out/translated.rs" 'return Err(jno_class("com/othermod/Gadget", "com.othermod.Gadget"));'
says "$TR/absent-out/translated.rs" 'return Err(jno_class("[[Lcom/othermod/Gadget;", "com.othermod.Gadget"));'
# A class of the mod whose interface is another mod's can't be loaded: naming it throws as naming the interface does.
says "$TR/absent-out/translated.rs" 'return Err(jno_class("com/othermod/Face", "com.othermod.Face"));'
# One whose methods catch an exception of another mod's can't be linked: its first use throws what loading that exception does.
says "$TR/absent-out/translated.rs" 'return Err(jno_class("com/othermod/Trouble", "com.othermod.Trouble"));'
# Without --server, what the mod runs with isn't known: another mod's class isn't taken for absent.
exits 0 tool translate "$B/jars/absent.jar" --out "$TR/absent-plain"
says "$OUT" "absent.jar: 49 of 70 methods translated from their bytecode"
says "$TR/absent-plain/translation.md" '- `com.example.absent.Guarded.call()Ljava/lang/Object;`: it calls another library or mod: com.othermod.Gadget.value()I'
# An array of arrays of a class that isn't read isn't made: a store into an array would never be certain (an Adapter[]).
says "$TR/absent-plain/translation.md" '- `com.example.absent.Guarded.arrays()Ljava/lang/Object;`: it makes an array of arrays of a class that isn'"'"'t read: com.othermod.Gadget (another mod'"'"'s, or the game'"'"'s without --server)'
says "$TR/absent-plain/translation.md" '- `com.example.absent.Guarded.array()Ljava/lang/Object;` as `guarded__array`'
says "$TR/absent-plain/translation.md" '- `com.example.absent.Guarded.adapterMake()Ljava/lang/Object;`: it makes an object whose supertypes aren'"'"'t all known: com.example.absent.Adapter is a com.othermod.Face, which isn'"'"'t read (another mod'"'"'s, or the game'"'"'s without --server)'
# --refuse-when-run: what can't be translated refuses when it runs, and only then; the rest is translated as ever.
exits 0 tool translate "$B/jars/absent.jar" --refuse-when-run --out "$TR/absent-refusing"
says "$OUT" "absent.jar: 69 of 70 methods translated from their bytecode"
says "$OUT" "  refusing when run: 1 methods written all the same, refusing when called; 17 instructions in 16 translated methods (translation.md lists them)"
says "$TR/absent-refusing/translation.md" '- `com.example.absent.Catcher.caught()I`: it catches an exception of another library or mod: com.othermod.Trouble'
says "$TR/absent-refusing/translation.md" '- `com.example.absent.Guarded.call()Ljava/lang/Object;` at 0: it calls another library or mod: com.othermod.Gadget.value()I'
exits 0 tool translate "$B/jars/numbers.jar" --refuse-when-run --out "$TR/out-refusing"
says "$OUT" "numbers.jar: 731 of 733 methods translated from their bytecode"
says "$OUT" "  refusing when run: 2 methods written all the same, refusing when called; 0 instructions in 0 translated methods (translation.md lists them)"
says "$TR/out-refusing/translation.md" '## Methods written all the same, refusing when called'
# A virtual call that selects no translated method on the class of its object refuses there when it runs, though no
# instruction of its caller refuses: translation.md lists the call apart, with the mod's methods that make it (Mekanism's
# capability registration called RegisterCapabilitiesEvent.registerEntity so, and the mod didn't load in Horizon).
rm -rf "$TR/calls"
mkdir -p "$TR/calls/META-INF"
javac --release 21 -d "$TR/calls" test/translate/calls/com/example/calls/Permits.java
sed 's/numbers/calls/g; s/Numbers/Calls/' "$TR/jar/META-INF/neoforge.mods.toml" > "$TR/calls/META-INF/neoforge.mods.toml"
jar --create --file "$B/jars/calls.jar" -C "$TR/calls" .
exits 0 tool translate "$B/jars/calls.jar" --refuse-when-run --out "$TR/calls-refusing"
says "$OUT" "  refusing when run: 0 methods written all the same, refusing when called; 0 instructions in 0 translated methods (translation.md lists them)"
says "$OUT" "  refusing when run: 1 virtual call on some classes (1 made by the mod's own code; translation.md lists them)"
says "$TR/calls-refusing/translation.md" '## Virtual calls refusing on some classes'
says "$TR/calls-refusing/translation.md" '- `java.lang.Class.getPermittedSubclasses()[Ljava/lang/Class;` on java.lang.Class: nothing implements getPermittedSubclasses()[Ljava/lang/Class; on java.lang.Class; made by `com.example.calls.Permits.permitted(Ljava/lang/Class;)Ljava/lang/Object;`'
exits 0 tool translate "$B/jars/calls.jar" --out "$TR/calls-plain"
lacks "$TR/calls-plain/translation.md" '## Virtual calls refusing on some classes'
if command -v rustc > /dev/null; then
  # Debug build: an overflow the translation didn't mean to wrap panics.
  if TRANSLATED_DIR="$PWD/$TR/out" rustc --edition 2021 -o "$TR/check" test/translate/numbers_check.rs > "$TR/rustc.txt" 2>&1; then
    echo "  ok: the translation compiles"
    lacks "$TR/rustc.txt" "warning"
    # HotSpot throws a JVM exception it raised often at one place without its message (OmitStackTraceInFastThrow):
    # the reference is the JVM's semantics, which give one.
    # Each side makes its folders under a folder of its own, which isn't there yet (Folders.made).
    rm -rf "$TR/made-java" "$TR/made-rust"
    HORIZONNEO_MADE="$PWD/$TR/made-java" java -Dstdout.encoding=UTF-8 -XX:-OmitStackTraceInFastThrow -cp "$TR/classes:build/model" NumbersCheck > "$TR/java.txt"
    if HORIZONNEO_MADE="$PWD/$TR/made-rust" $WITHIN "$TR/check" > "$TR/rust.txt" 2> "$TR/rust-said.txt" && cmp -s "$TR/java.txt" "$TR/rust.txt"; then
      echo "  ok: Java and the translation give the same $(wc -l < "$TR/java.txt") results"
      # Objects that hold only one another, which counting references would keep, let go; none that something else holds.
      says "$TR/rust-said.txt" "cycles: let go of"
    else
      echo "  FAIL: Java and the translation differ:"; diff "$TR/java.txt" "$TR/rust.txt" | head -20 || true; failures=$((failures + 1))
    fi
    # Another mod's class that isn't there: the same throws, at the same places, as the JVM's (observed in a server).
    if TRANSLATED_DIR="$PWD/$TR/absent-out" rustc --edition 2021 -o "$TR/absent-check" test/translate/absent_check.rs > "$TR/absent-rustc.txt" 2>&1; then
      lacks "$TR/absent-rustc.txt" "warning"
      java -cp "$TR/absent:$TR/absent-check-classes" AbsentCheck > "$TR/absent-java.txt"
      if $WITHIN "$TR/absent-check" > "$TR/absent-rust.txt" && cmp -s "$TR/absent-java.txt" "$TR/absent-rust.txt"; then
        echo "  ok: Java and the translation give the same $(wc -l < "$TR/absent-java.txt") results naming a class that isn't there"
      else
        echo "  FAIL: naming a class that isn't there, Java and the translation differ:"; diff "$TR/absent-java.txt" "$TR/absent-rust.txt" | head -20 || true; failures=$((failures + 1))
      fi
      says "$TR/absent-java.txt" "call -> java.lang.NoClassDefFoundError: com/othermod/Gadget | cause java.lang.ClassNotFoundException: com.othermod.Gadget | its cause null"
      says "$TR/absent-java.txt" "castNull -> gives null"
      says "$TR/absent-java.txt" "guarded -> gives not run"
      says "$TR/absent-java.txt" "adapterMake -> java.lang.NoClassDefFoundError: com/othermod/Face | cause java.lang.ClassNotFoundException: com.othermod.Face | its cause null"
      says "$TR/absent-java.txt" "adapterArrayConstant -> java.lang.NoClassDefFoundError: com/othermod/Face | cause java.lang.ClassNotFoundException: com.othermod.Face | its cause null"
      says "$TR/absent-java.txt" "mixedMake -> java.lang.NoClassDefFoundError: com/othermod/Face | cause java.lang.ClassNotFoundException: com.othermod.Face | its cause null"
      says "$TR/absent-java.txt" "adapterCastNull -> gives null"
    else
      echo "  FAIL: the translation naming a class that isn't there doesn't compile:"; head -30 "$TR/absent-rustc.txt"; failures=$((failures + 1))
    fi
    # What the translation alone runs (Java runs the lambda): a lambda whose method isn't translated refuses, saying so.
    $WITHIN "$TR/check" refusals > "$TR/rust-refusals.txt"
    says "$TR/rust-refusals.txt" 'lazyRun  -> refused: a lambda'"'"'s method isn'"'"'t translated: com.example.numbers.Lazy.lambda$static$0()Ljava/lang/String; (horizon-port-neoforge)'
    # Refusing when run (--refuse-when-run): what is translated gives Java's results; what isn't refuses when it runs.
    if TRANSLATED_DIR="$PWD/$TR/out-refusing" rustc --edition 2021 -o "$TR/check-refusing" test/translate/numbers_check.rs > "$TR/rustc-refusing.txt" 2>&1; then
      lacks "$TR/rustc-refusing.txt" "warning"
      rm -rf "$TR/made-refusing"
      if HORIZONNEO_MADE="$PWD/$TR/made-refusing" $WITHIN "$TR/check-refusing" > "$TR/rust-refusing.txt" && cmp -s "$TR/java.txt" "$TR/rust-refusing.txt"; then
        echo "  ok: refusing when run, Java and the translation give the same $(wc -l < "$TR/java.txt") results"
      else
        echo "  FAIL: refusing when run, Java and the translation differ:"; diff "$TR/java.txt" "$TR/rust-refusing.txt" | head -20 || true; failures=$((failures + 1))
      fi
      $WITHIN "$TR/check-refusing" refusals > "$TR/rust-refusing-refusals.txt"
      says "$TR/rust-refusing-refusals.txt" 'lazyRun  -> refused: com.example.numbers.Lazy.lambda$static$0()Ljava/lang/String; isn'"'"'t translated there: it splits a text by a regular expression (only a constant separator of one plain character is translated) (horizon-port-neoforge)'
    else
      echo "  FAIL: the translation refusing when run doesn't compile:"; head -30 "$TR/rustc-refusing.txt"; failures=$((failures + 1))
    fi
    if TRANSLATED_DIR="$PWD/$TR/absent-refusing" rustc --edition 2021 -o "$TR/absent-refusing-check" test/translate/absent_check.rs > "$TR/absent-refusing-rustc.txt" 2>&1; then
      lacks "$TR/absent-refusing-rustc.txt" "warning"
      $WITHIN "$TR/absent-refusing-check" > "$TR/absent-refusing.txt"
      says "$TR/absent-refusing.txt" "call -> java.lang.UnsupportedOperationException: com.example.absent.Guarded.call()Ljava/lang/Object; isn't translated there: it calls another library or mod: com.othermod.Gadget.value()I (horizon-port-neoforge) | cause null"
      says "$TR/absent-refusing.txt" "guarded -> gives not run"
      says "$TR/absent-refusing.txt" "adapterGuarded -> gives not run"
      says "$TR/absent-refusing.txt" "castNull -> gives null"
    else
      echo "  FAIL: the absent test refusing when run doesn't compile:"; head -30 "$TR/absent-refusing-rustc.txt"; failures=$((failures + 1))
    fi
    # NumberFormat's default locale (lib/README.md), in several environments: the JDK's texts and the model's alike,
    # or the model refusing, which a machine's own setup may make it do (skipped then, saying why).
    # And paths that aren't ASCII, which depend on the system's charset (LC_CTYPE's).
    for setting in inherited "LANG=C" "LANG=POSIX" "LANG=C.UTF-8" "LANG=xx_YY.UTF-8" "LANG=C.UTF-8 LC_CTYPE=C" "LANG=C LC_MESSAGES=xx_YY.UTF-8" "LANG=C.UTF-8 LC_MESSAGES=C" "LANG=C.utf8 LC_PAPER=xx_YY.UTF-8"; do
      if [ "$setting" = inherited ]; then prefix=(); else read -r -a prefix <<< "env -i PATH=$PATH $setting"; fi
      for mode in default paths; do
        what=$([ "$mode" = default ] && echo "the default locale's number formats" || echo "paths that aren't ASCII")
        ${prefix[@]+"${prefix[@]}"} $WITHIN "$TR/check" "$mode" > "$TR/rust-$mode.txt" 2>&1 || true
        if grep -q "(horizon-port-neoforge)" "$TR/rust-$mode.txt"; then
          echo "  (skipped: $what, $setting: the model refuses: $(grep -o "UnsupportedOperationException: [^|;]*" "$TR/rust-$mode.txt" | head -1 | cut -d' ' -f2-))"
          continue
        fi
        # The JVM writes in the locale's charset (ASCII for C): in UTF-8 here, as the translation does.
        ${prefix[@]+"${prefix[@]}"} java -Dstdout.encoding=UTF-8 -XX:-OmitStackTraceInFastThrow -cp "$TR/classes:build/model" NumbersCheck "$mode" > "$TR/java-$mode.txt"
        if cmp -s "$TR/java-$mode.txt" "$TR/rust-$mode.txt"; then
          echo "  ok: $what alike ($setting, $(wc -l < "$TR/java-$mode.txt") results)"
        else
          echo "  FAIL: $what differ ($setting):"; diff "$TR/java-$mode.txt" "$TR/rust-$mode.txt" | head -10; failures=$((failures + 1))
        fi
      done
    done
    # Now's date and time under several time zones, TZ's or the system's: the JDK's offset from UTC, or the model refusing.
    for zone in system "" UTC Asia/Kolkata :America/St_Johns posix/Australia/Sydney; do
      if [ "$zone" = system ]; then prefix=(env -u TZ); else prefix=(env "TZ=$zone"); fi
      "${prefix[@]}" $WITHIN "$TR/check" today > "$TR/rust-today.txt" 2>&1 || true
      if grep -q "(horizon-port-neoforge)" "$TR/rust-today.txt"; then
        echo "  (skipped: the local time, TZ=$zone: the model refuses: $(cut -d' ' -f4- "$TR/rust-today.txt" | head -1))"
        continue
      fi
      "${prefix[@]}" java -cp "$TR/classes:build/model" NumbersCheck today > "$TR/java-today.txt"
      if cmp -s "$TR/java-today.txt" "$TR/rust-today.txt"; then
        echo "  ok: the local time alike (TZ=$zone: $(cut -d' ' -f4- "$TR/java-today.txt"))"
      else
        echo "  FAIL: the local time differs (TZ=$zone):"; diff "$TR/java-today.txt" "$TR/rust-today.txt" | head -5; failures=$((failures + 1))
      fi
    done
    TZ=CET-1CEST $WITHIN "$TR/check" today > "$TR/rust-today.txt" 2>&1 || true
    says "$TR/rust-today.txt" "the local time isn't modelled here: /usr/share/zoneinfo/CET-1CEST: "
    # The stand-ins against Horizon's own answers (game/README.md): its test of the packed form, an offset that
    # wraps as Java's int does, a position's text and hash (a HashMap's order), north's opposite, normal and name.
    says "$TR/java.txt" "packed limits -> -9223371899415824384"
    says "$TR/java.txt" "eastX 2147483647 -> -2147483648"
    says "$TR/java.txt" "keys 1 -> {BlockPos{x=0, y=-20, z=0}=100}"
    says "$TR/java.txt" "opposite 2 -> 3"
    says "$TR/java.txt" "steps 2 -> -1"
    says "$TR/java.txt" "nameLength 2 -> 5"
  else
    echo "  FAIL: the translation doesn't compile:"; head -30 "$TR/rustc.txt"; failures=$((failures + 1))
  fi
else
  echo "  (skipped: running the translation: there is no rustc here)"
fi

echo; echo "== standins"
# The stand-ins (game/) against a made-up server whose game is a copy of them: the same answers; then a copy whose
# Direction.toString is in upper case: the probe finds it. Nothing of the real game is in the fixture.
SI=$B/standins
for v in same upper; do
  rm -rf "$SI/$v-src" "$SI/$v-classes"
  mkdir -p "$SI/$v-src" "$SI/$v-classes" "$SI/$v/libraries/net/neoforged/neoforge/21.1.1"
  cp -r game/*/ "$SI/$v-src/"
done
perl -0pi -e 's/(public String toString\(\) \{\n\s*return serializedName)/$1.toUpperCase()/' "$SI/upper-src/net/minecraft/core/Direction.java"
for v in same upper; do
  # The glue for Mekanism's API (HorizonMekanism) compiles against its signatures (apis/), which aren't the game's: they
  # stay out of the server, as build.sh leaves them out of the model.
  javac --release 21 -d "$SI/$v-classes" $(find "$SI/$v-src" apis -name '*.java')
  rm -rf "$SI/$v-classes/mekanism"
  # A server has none of the client's own classes, but NeoForge's: they are in a made-up launcher's libraries folder.
  NF=net/neoforged/neoforge/21.1.1
  mkdir -p "$SI/$v-client/$NF"
  jar --create --file "$SI/$v-client/$NF/neoforge-21.1.1-client.jar" -C "$SI/$v-classes" .
  rm -rf "$SI/$v-classes/net/minecraft/client" "$SI/$v-classes/com/mojang/blaze3d"
  jar --create --file "$SI/$v/libraries/$NF/neoforge-21.1.1-server.jar" -C "$SI/$v-classes" .
done
exits 0 tool standins --server "$SI/same"
counts "$OUT" "ok: the " 1900 " stand-ins have the supertypes and the methods of the server's classes"
counts "$OUT" "not checked: " 130 " stand-ins of the client's own classes, which a server doesn't have (--client gives them)"
counts "$OUT" "ok: the game and the stand-ins give the same " 26500 " answers to the probe"
says "$OUT" "no server, no world, no mod"
# --client: the client's own classes too. This made-up client can't be drawn on as the game's is (the probe's canvas is made
# of the game's own letters and buffers), and that is said; the real run is by hand (CLAUDE.md).
exits 1 tool standins --server "$SI/same" --client "$SI/same-client"
counts "$OUT" "ok: the " 1900 " stand-ins have the supertypes and the methods of the server's classes"
counts "$OUT" "ok: the " 130 " stand-ins of the client's own classes have the supertypes and the methods of the client's classes"
says "$OUT" "problem: the client's probe doesn't run against the client's jars: it doesn't compile"
says "$OUT" "no window, no game started"
exits 1 tool standins --server "$SI/same" --client "$SI/upper/libraries"
says "$ERR" "has no NeoForge client of the server's version: net/neoforged/neoforge/21.1.1/neoforge-21.1.1-client.jar isn't there"
exits 2 tool standins --server "$SI/same" --client "$SI"
says "$ERR" "isn't a launcher's libraries folder with NeoForge in it"
no_file logs
exits 1 tool standins --server "$SI/upper"
says "$OUT" 'problem: the game gives `direction 0 toString -> DOWN`, the stand-ins `direction 0 toString -> down`'
exits 1 tool standins --server "$SI/upper/libraries/.."
exits 2 tool standins
says "$ERR" '`standins` needs --server'
exits 2 tool standins --server "$SI/same-src"
says "$ERR" "isn't a NeoForge server: it has no libraries/ folder"
# --horizon-src: the probe as a mod in the server, through dump's path; this made-up server's game has no NeoForge
# events, so the mod doesn't compile, and says so (the real run is by hand: CLAUDE.md).
exits 1 tool standins --server "$SI/same" --horizon-src "$H"
says "$OUT" "problem: the probe doesn't compile as a mod against the server's jars"
says "$OUT" "ok: the game and the stand-ins give the same"
exits 2 tool standins "$J" --server "$SI/same"
says "$ERR" '`standins` takes no file, only --server'

echo; echo "== bridge"
# The made-up Counter mod (testmod/counter) built against the stand-ins (game/), translated with Horizon's side of the
# bridge (--bridge); where rustc is, that bridge compiled against a stand-in for Horizon's NBT (test/bridge/) and run
# as Horizon's block-entity tick runs it: the mod's own Java counts the ticks and saves them.
BR=$B/bridge
rm -rf "$BR" && mkdir -p "$BR/stubs" "$BR/classes" "$BR/jar"
javac --release 21 -cp build/model -d "$BR/stubs" $(find test/bridge/stubs -name '*.java')
# What reads fields of the game's own, compiled against the game's class having them.
mkdir -p "$BR/fields"; javac --release 21 -cp build/model -d "$BR/fields" $(find test/bridge/fields -name '*.java')
javac --release 21 -cp "$BR/fields:build/model" -d "$BR/classes" $(find testmod/counter/fields -name '*.java')
javac --release 21 -cp "$BR/classes:build/model:$BR/stubs" -d "$BR/classes" $(find testmod/counter/src testmod/counter/client -name '*.java')
cp -r testmod/counter/resources/. "$BR/jar/"
jar --create --file "$B/jars/counter.jar" -C "$BR/jar" . -C "$BR/classes" com
exits 0 tool translate "$B/jars/counter.jar" --out "$BR/out" --bridge super::java
# All but Counter.chance, which calls Math.random: the model refuses it, its method reference refusing when run.
says "$OUT" "counter.jar: 345 of 346 methods translated from their bytecode"
says "$OUT" "bridge.rs, Horizon's side of the bridge, which reaches the translation as super::java."
says "$BR/out/translated.rs" "pub fn jexport_mod(bus: Ref, container: Ref) -> JR<Ref> {"
# The mod's object is its @Mod class for a server's side: its client's @Mod class (dist = CLIENT) isn't made there.
says "$BR/out/translated.rs" "/// The mod's object (com.example.counter.Counter), made as NeoForge makes it when it loads the mod: its class"
says "$BR/out/bridge.rs" "use super::java as j;"
# The game's fluid ids, observed in a server, are given to the stand-ins before the mod loads (ItemStack.parse needs the items', from the facts).
says "$BR/out/bridge.rs" 'text("minecraft:empty,minecraft:flowing_lava,minecraft:flowing_water,minecraft:lava,minecraft:water")'
exits 0 tool translate "$B/jars/numbers.jar" --out "$BR/numbers" --bridge super::java
says "$OUT" "problem: no bridge: the translation lacks the mod's own object"
if command -v rustc > /dev/null; then
  if rustc --edition 2024 --crate-type lib --crate-name horizon_world -o "$BR/libhorizon_world.rlib" test/bridge/horizon_world.rs > "$BR/rustc.txt" 2>&1 \
     && TRANSLATED_DIR="$PWD/$BR/out" rustc --edition 2024 --extern horizon_world="$BR/libhorizon_world.rlib" -o "$BR/check" test/bridge/bridge_check.rs >> "$BR/rustc.txt" 2>&1; then
    echo "  ok: the bridge compiles (edition 2024, as Horizon's)"
    lacks "$BR/rustc.txt" "warning"
    $WITHIN "$BR/check" > "$BR/ran.txt" 2> "$BR/said.txt"
    # A new block entity: 45 ticks, 2 seconds; Horizon's own key kept; the capabilities registered once, by the mod's
    # listener given as a method reference (HorizonEventBus.post, the lambda's event class), after the items' RegisterEvent
    # came once, the counter's item made by then (HorizonBridge.capabilities fires them in NeoForge's order).
    says "$BR/ran.txt" 'new: 45 changes; below=String(JavaString([66, 108, 111, 99, 107, 123, 109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 115, 116, 111, 110, 101, 125])) capabilities=Int(1) horizon=Int(7) seconds=Long(2) ticks=Int(45)'
    # Loaded elsewhere from that compound: it goes on counting.
    says "$BR/ran.txt" 'loaded: below=String(JavaString([66, 108, 111, 99, 107, 123, 109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 97, 105, 114, 125])) capabilities=Int(1) horizon=Int(7) seconds=Long(3) ticks=Int(70)'
    # Its compound changed by something else: made again from it.
    says "$BR/ran.txt" "seconds=Long(2) ticks=Int(1005)"
    # Each tick, the state there (the ticker gets the world's), and once more for each of the three made, which looks itself up
    # as it is loaded; each second, the block below and the state again, then lit switched: at 20 and 40 ticks, then at 60
    # elsewhere. 89 questions (two for what states stone and air have); lit twice, put out once.
    says "$BR/ran.txt" "asked: 158; lit 2 times; lit now at (1, 2, 3): Some(false)"
    says "$BR/ran.txt" "round trip: true"
    # Its config file as Horizon writes a new one (NeoForge's text), then read again with 10 ticks a second: 45 ticks, 4 seconds.
    says "$BR/ran.txt" 'config: common counter-common.toml "#Ticks in a second\n# Default: 20\n# Range: 1 ~ 1000\nticks_per_second = 20\n"'
    says "$BR/ran.txt" "configs kept at: counter/screens.toml counter-common.toml counter/other.toml"
    says "$BR/ran.txt" "reloaded: true false; "
    says "$BR/ran.txt" "seconds=Long(4) ticks=Int(45)"
    # Its two item slots, kept by Horizon: three diamonds put in the first go to its Java, which moves one a second to the
    # second; what it changed comes back (and isn't given to it again), a slot emptied in Horizon is given to it, and
    # its compound saves no items: they are Horizon's slots.
    says "$BR/ran.txt" "slots at 9: 0=count=Int(2) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100])) 1=count=Int(1) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100]))"
    says "$BR/ran.txt" "slots at 19: 0=count=Int(1) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100])) 1=count=Int(2) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100]))"
    says "$BR/ran.txt" "slots at 29: 0=none 1=count=Int(1) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100]))"
    says "$BR/ran.txt" 'slots: [None, Some("count=Int(1) id=String(JavaString([109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 100, 105, 97, 109, 111, 110, 100]))")]; saved: below=String(JavaString([66, 108, 111, 99, 107, 123, 109, 105, 110, 101, 99, 114, 97, 102, 116, 58, 97, 105, 114, 125])) capabilities=Int(1) horizon:slots=Byte(1) seconds=Long(4) ticks=Int(45)'
    lacks "$BR/ran.txt" "slots at 39"
    # Two diamonds with a name, a lore, enchantments and a component of Minecraft 26.3's alone, one moved to the other slot
    # by its Java: each has them still, to the last tag, though the Java reads none but a part of the name and the lore.
    says "$BR/ran.txt" "carried: Some(Int(1)) true, Some(Int(1)) true"
    # What its slots take: no answer without the glue for a mod's own API (Mekanism's alone has one).
    says "$BR/ran.txt" "takes: None"
    # Placed from a stack with the mod's start component, read by its codec: 100 seconds, its note "placed" (the codec's
    # default); a start the codec refuses (below 0) left out of the stack: afresh.
    says "$BR/ran.txt" 'placed 100: below=String(JavaString([112, 108, 97, 99, 101, 100])) capabilities=Int(1) seconds=Long(100) ticks=Int(1)'
    says "$BR/ran.txt" 'placed -5: below=String(JavaString([])) capabilities=Int(1) seconds=Long(0) ticks=Int(1)'
    # The counter's item draws its own looks (CounterItem): its bar from its start's seconds (13 at most), green (the
    # item uncommon by default: the mod patched it in ModifyDefaultComponentsEvent, after the capabilities), none without
    # a start; its tooltip's own lines as the game's JSON texts, their translations left to Horizon's language.
    says "$BR/ran.txt" 'item bar, started at 100: Some(Some((13, 5635925))); at 5: Some(Some((5, 5635925))); without a start: Some(None)'
    # Counter.chance, a ModifyDefaultComponentsEvent listener before the one that makes the item uncommon, refuses: the
    # bridge passes it by and says so, and the next one ran (the bar above is green).
    says "$BR/said.txt" 'ModifyDefaultComponentsEvent: 1 listener passed by, the others ran: '
    says "$BR/ran.txt" 'item tooltip: {"translate":"counter.starts","with":[{"text":"100"}],"color":"green"}'
    says "$BR/ran.txt" 'item tooltip: {"translate":"counter.unnamed","color":"gray","italic":true}'
    # Neighbours: a Pusher below a Counter that ticked once, five diamonds in its first slot, finds its block entity
    # (Level.getBlockEntity: the one the bridge keeps) and its item handler from below (BlockCapabilityCache); the Counter's
    # block gone, or its chunk not loaded, neither (above "none", no handler: -1); back, both. The level answers that the
    # block above is in the world's bounds and height (Horizon's heights, LevelHeightAccessor's defaults). Horizon saying
    # the Counter was removed lets it go at the next tick, which invalidates the capabilities there (the Pusher's cache
    # told once, as it asked since); a new Counter there, made at its first tick, tells it again and is found, empty.
    # Whether the block above has a block entity ("entity") is its state's; for a block of the game's (a chest, stone),
    # Horizon's answer, asked once for each block; a chest's block entity isn't the mod's: none found, no handler.
    # Its texts ("text") in the language its world gives ("text key"): one key's, with what it found; one with none, its key.
    says "$BR/ran.txt" 'pusher, the counter there: above=String(JavaString([99, 111, 117, 110, 116, 101, 114])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([116, 114, 117, 101])) first=Int(5) inchunk=String(JavaString([99, 111, 117, 110, 116, 101, 114, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(0) loaded=Byte(1) slots=Int(2) text=String(JavaString([70, 111, 117, 110, 100, 32, 99, 111, 117, 110, 116, 101, 114, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, the counter gone: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([102, 97, 108, 115, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(0) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, the counter unloaded: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([117, 110, 108, 111, 97, 100, 101, 100])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(0) loaded=Byte(0) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, the counter back: above=String(JavaString([99, 111, 117, 110, 116, 101, 114])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([116, 114, 117, 101])) first=Int(5) inchunk=String(JavaString([99, 111, 117, 110, 116, 101, 114, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(0) loaded=Byte(1) slots=Int(2) text=String(JavaString([70, 111, 117, 110, 100, 32, 99, 111, 117, 110, 116, 101, 114, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, the counter removed: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([102, 97, 108, 115, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(1) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher told the comparators beside it 10 times'
    says "$BR/ran.txt" 'pusher, the counter placed again: above=String(JavaString([99, 111, 117, 110, 116, 101, 114])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([116, 114, 117, 101])) first=Int(0) inchunk=String(JavaString([99, 111, 117, 110, 116, 101, 114, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(2) loaded=Byte(1) slots=Int(2) text=String(JavaString([70, 111, 117, 110, 100, 32, 99, 111, 117, 110, 116, 101, 114, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, a chest above: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([116, 114, 117, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(2) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, a chest above still: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([116, 114, 117, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(2) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, stone above: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([102, 97, 108, 115, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(2) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'pusher, stone above still: above=String(JavaString([110, 111, 110, 101])) bounded=Byte(1) chunk=String(JavaString([49, 44, 49, 44, 116, 114, 117, 101, 44, 116, 114, 117, 101])) entity=String(JavaString([102, 97, 108, 115, 101])) first=Int(-1) inchunk=String(JavaString([110, 111, 110, 101, 44, 116, 114, 117, 101, 44, 110, 111, 110, 101, 44, 110, 111, 110, 101])) invalidated=Int(2) loaded=Byte(1) slots=Int(-1) text=String(JavaString([70, 111, 117, 110, 100, 32, 110, 111, 110, 101, 32, 97, 98, 111, 118, 101, 124, 99, 111, 117, 110, 116, 101, 114, 46, 112, 117, 115, 104, 101, 114, 46, 110, 111, 110, 101]))'
    says "$BR/ran.txt" 'asked whether a block has a block entity: ["minecraft:air", "minecraft:chest", "minecraft:stone"]'
    says "$BR/ran.txt" "energy text without the mod's glue: None"
    # The server's ticks on the game's bus, Pre then Post, three times (the world frozen at the third): at Post's HIGH
    # first, then at NORMAL the object the mod's constructor registered (counted once, though registered twice and an
    # equal one once more; the one taken away never), then the @EventBusSubscriber class's method, which FML registers
    # after the constructor. It reads the server's tick rate manager (Horizon's world_running), hasTime, the current
    # server, no players, the view distance, and the mod's bus subscriber's count of RegisterCapabilitiesEvent (1: it was
    # registered before the event), and NeoForge's effective side: the server's, as on its server's thread. Another mod's
    # subscriber, the client's alone, and the two of one class on one event at one priority (their order unknown) never
    # ran; the one asking for the overworld refused, passed by. Before them, where the mod noted its effective side first:
    # the client's while it loads (made, its capabilities), as on NeoForge's loading threads; the server's at its block
    # entity's tick; refused on a thread made there (NeoForge: the server's, a thread made on its thread being in its group).
    says "$BR/ran.txt" "server ticks: sides:{made=CLIENT, capabilities=CLIENT, tick=SERVER, thread=refused} pre early watcher post:true,true,true,0,10,1,SERVER late:[ServerLevel[world], ServerLevel[world]] pre early watcher post:true,true,true,0,10,1,SERVER late:[ServerLevel[world], ServerLevel[world]] pre early watcher post:false,true,true,0,10,1,SERVER late:[ServerLevel[world], ServerLevel[world]] "
    # A pump over blocks of the game's (PumpBlockEntity): the fluid each holds, what a bucket takes from it, the block left; a
    # block of the mod's put in its place, then broken: word for word what the mod built against NeoForge does and finds in
    # a server (observed 2026-12-22: essais' explore CounterPump). Then what Horizon's world was asked to do for it.
    PUMP='pump: Block{minecraft:water}[level=0]: minecraft:water 8 source liquid, taken 1 minecraft:water_bucket of minecraft:water endless -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{minecraft:oak_stairs}[facing=east,half=top,shape=straight,waterlogged=true]: minecraft:water 8 source, taken 1 minecraft:water_bucket of minecraft:water endless -> Block{minecraft:oak_stairs}[facing=east,half=top,shape=straight,waterlogged=false]
pump: Block{minecraft:oak_stairs}[facing=east,half=top,shape=straight,waterlogged=false]: minecraft:empty 0, hard 2.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:lava}[level=0]: minecraft:lava 8 source liquid, taken 1 minecraft:lava_bucket of minecraft:lava -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{minecraft:water}[level=11]: minecraft:flowing_water 8 liquid, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:bubble_column}[drag=false]: minecraft:water 8 source liquid, taken 1 minecraft:water_bucket of minecraft:water endless -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}
pump: Block{counter:pusher}: minecraft:empty 0, hard 0.0 light 0, broken true false -> Block{minecraft:air}
pump: Block{minecraft:air}: minecraft:empty 0 air, replaced true false -> Block{counter:pusher}'
    if [ "$(grep '^pump: ' "$BR/ran.txt")" = "$PUMP" ]; then
      echo "  ok: a pump takes the game's fluids and puts blocks in their place as in NeoForge"
    else
      echo "  FAIL: a pump finds otherwise:"; grep '^pump: ' "$BR/ran.txt" | head -20 || true; failures=$((failures + 1))
    fi
    says "$BR/ran.txt" "set 30 99 30 waterlogged false 3; gameevent minecraft:fluid_pickup 30.5 99.5 30.5; destroyblock 30 99 30 false; destroyblock 30 99 30 false; setblock 30 99 30 counter:pusher 3; neighbours 30 99 30 counter:pusher; neighbours 30 99 30 counter:pusher up;"
    # A counter that comes and goes (CounterBlock, CounterBlockEntity's goings): what it is told, in NeoForge's order (a
    # server gives the same words, observed 2026-12-22 with the mod built against NeoForge: essais' explore CounterGoings):
    # made, given its level, told it isn't removed, its stack's components, its block told who placed it, told it is loaded
    # at its first tick; the blocks beside it that change, with the redstone that reaches it then; its block
    # told it goes, the new state in the level and the block entity still found, then that let go: told it is removed,
    # its capabilities invalidated, no longer found; its chunk's unloading told first; read from its save, with no level
    # yet. Its broken item takes what its loot table copies, how many items its first slot holds among them: that slot is
    # in the item, its second would spill. A slot that spilt already isn't in it.
    GOINGS='goings, another beside it: made level cleared invalidated:false loaded:true 
goings, placed: made level cleared invalidated:false given placedBy:41c82c87-7afb-4024-ba57-13d2c99cae77,[Minecraft],true,1,counter,true,true loaded:true 
broken: slots in its item Some([0, 1]); it takes {"counter:start":{note:"held [3+1]",seconds:1L}}; again None
broken: slots in its item Some([0]); it takes {"counter:start":{note:"holding 3",seconds:100L}}; again None
goings, being broken: 
goings, broken: onRemove:air,false,true removed:false invalidated:true after:false 
goings, placed again: made level cleared invalidated:false given placedBy:41c82c87-7afb-4024-ba57-13d2c99cae77,[Minecraft],true,1,counter,true,true loaded:true 
broken: slots in its item Some([]); it takes {"counter:start":{note:"holding 0",seconds:100L}}; again None
goings, replaced by stone, its slots spilt: onRemove:stone,false,true removed:false invalidated:true after:false 
broken: slots in its item Some([]); it takes {"counter:start":{note:"holding 0",seconds:100L}}; again None
goings, placed and broken at once: made level cleared invalidated:false given placedBy:41c82c87-7afb-4024-ba57-13d2c99cae77,[Minecraft],true,1,counter,true,true onRemove:air,false,true removed:false invalidated:true after:false 
goings, placed once more: made level cleared invalidated:false given placedBy:41c82c87-7afb-4024-ba57-13d2c99cae77,[Minecraft],true,1,counter,true,true loaded:true 
goings, a stone beside it: beside:air,1/0/0,false,false,0 
goings, a redstone block above it: beside:air,0/1/0,false,true,15 
goings, that taken away: beside:redstone_block,0/1/0,false,false,0 
goings, the north told it too, as a lever: beside:lever,0/0/-1,false,false,0 
goings, its chunk unloaded: unloaded:false removed:false invalidated:true 
goings, its chunk back: made read:false level cleared invalidated:false loaded:true 
goings, replaced by a pusher, as if pushed: onRemove:pusher,true,true removed:false invalidated:true after:true 
broken: slots in its item Some([0]); it takes {"counter:start":{note:"holding 2",seconds:100L}}; again None'
    if [ "$(grep '^goings\|^broken' "$BR/ran.txt")" = "$GOINGS" ]; then
      echo "  ok: a counter comes and goes as in NeoForge, and its broken item takes what its loot table copies"
    else
      echo "  FAIL: a counter comes and goes otherwise:"; grep '^goings\|^broken' "$BR/ran.txt" | head -20 || true; failures=$((failures + 1))
    fi
    # Horizon calling the bridge while the Java waits for its answer: not run (it would wait for ever), the tick going on.
    says "$BR/ran.txt" "called back while it waits: None"
    says "$BR/ran.txt" "called back: below=String(JavaString([])) capabilities=Int(1) seconds=Long(0) ticks=Int(1)"
    # A block with a menu and a screen of its own (DialBlock, DialScreen): opened by its own code, drawn, its button, its field and its
    # keys used, its message to the server handled at the server's next tick, a slot Horizon's menu has none of clicked, closed.
    if grep '^dial' "$BR/ran.txt" | diff - test/bridge/dial.txt > "$BR/dial.diff"; then
      echo "  ok: the dial's screen is drawn, pressed, written in and closed as it was"
    else
      echo "  FAIL: the dial's screen does otherwise:"; head -10 "$BR/dial.diff"; failures=$((failures + 1))
    fi
    # The loading's last steps and the game's data (DataWatch): the set-up (its config loaded, the items' RegisterEvent
    # over) before the work it leaves, that before the capabilities, its data map's type after them; a message to itself read, one to no mod lost. Then
    # the data read as the world opens: a reload listener asked for on a loading thread, the manager it is given empty;
    # when it runs, full, a recipe its serializer refuses left out, in the order a server of 1294 recipe files gives them,
    # and no tag holding anything yet: a recipe whose items it asks then takes none ("barrier") for good. The tags after,
    # its data map on items (diamond, copper nugget, counter) still the one before, then filled from its file with them.
    # A level's end: its recipes are that manager's, a diamond counts for none so, and smelting's, read from Minecraft
    # 26.3's form, take their tag's items. Read again (/reload), on the server's thread: a new manager, the tag still what
    # it was for the listener. The listeners' event asks the mod's own object its id, as Mekanism's code asks its own for its
    # managers: made by the bridge alone, it counts among the objects there are. A NeoForge server gives the same, but for the recipe of an item 1.21.1 hasn't (observed
    # 2026-12-22 with the mod built against NeoForge and these files: essais' explore CounterData). What isn't Horizon's
    # to know (the mod's own item, none of its items here) stays in the tag as the mod's files have it.
    says "$BR/ran.txt" "data: setup:20,1 work:0 types:1 sent:1 message:counter,to itself listeners:counter,CLIENT,[] reload:CLIENT,[counter:nugget=2(copper_nugget);counter:nothing=4(barrier);counter:tagged=3(barrier)] tags:SERVER_DATA_LOAD,true,(diamond,counter),null,null,null maps:SERVER_RELOAD,5,null,7 level:minecraft:the_nether,true recipes:true,true,none,nugget(diamond,counter)(copper_nugget) listeners:counter,CLIENT,[] reload:SERVER,[counter:tagged=5(diamond,counter)] tags:SERVER_DATA_LOAD,true,(copper_nugget,counter),5,null,7 maps:SERVER_RELOAD,null,5,7 level:minecraft:the_nether,true recipes:true,true,tagged,nugget(diamond,copper_nugget,counter)(copper_nugget) "
    # Asked once each time the data is read: the recipes of the mod's type and smelting's, a tag's members; an item the
    # stand-ins weren't given, once.
    says "$BR/ran.txt" "asked of the data: items; item minecraft:copper_nugget minecraft:lore,minecraft:max_stack_size,minecraft:rarity; recipes counter:counting; recipes minecraft:smelting; recipes minecraft:crafting; tag item counter:counted; registered item counter:counter; items; recipes counter:counting; recipes minecraft:smelting; recipes minecraft:crafting; tag item counter:counted; registered item counter:counter"
    # Saved as the game saves a chunk: together, now and then; one that ticks no more; one whose chunk goes and comes back; the
    # server that stops, and its world opened again, with what the mod keeps in it (testmod/counter's Worlds).
    # What the mod adds to the game's creative tabs, a stack's data with it: to the one it names alone, by who looks.
    says "$BR/ran.txt" 'a tab: minecraft:ingredients {stacks:[{count:Int(1),id:"counter:counter"},{components:{"counter:start":{note:"in a tab",seconds:5L}},count:Int(1),id:"counter:counter"}]}'
    says "$BR/ran.txt" 'a tab: minecraft:combat {stacks:[]}'
    says "$BR/ran.txt" 'a tab: minecraft:ingredients {stacks:[{count:Int(1),id:"counter:counter"},{components:{"counter:start":{note:"in a tab",seconds:7L}},count:Int(1),id:"counter:counter"}]}'
    # Two counters at one position of two levels: each has its own ticks, one's chunk gone (it goes on from its save) leaves the other.
    says "$BR/ran.txt" "at one place of two levels: [1, 1, 2, 3, 2], one gone [4, 3, 5]"
    says "$BR/ran.txt" "a world opened: about:true load:true load:false starting started:1 "
    says "$BR/ran.txt" "saved: at 5 and 6 together true; first at 2, then every [100, 100]; far first at 2, then every [100, 100]"
    says "$BR/ran.txt" "saved: each holds the ticks before the one that writes it: true"
    says "$BR/ran.txt" 'no longer ticked: Some("=6 330")'
    says "$BR/ran.txt" "its chunk gone: 37 64 5 minecraft:overworld was saved 98 behind (true)"
    says "$BR/ran.txt" 'its chunk back: Some("+37 331")'
    says "$BR/ran.txt" 'refused as its chunk goes: [(331, false)], at once again false, then kept from what it was true'
    says "$BR/ran.txt" 'its chunk back too: Some("+6 331")'
    says "$BR/ran.txt" "the server stops: 496, 332 and 432 ticks"
    says "$BR/ran.txt" 'the world keeps: {counter_opened:{times:Int(2)},"horizon:names":{00000000-0000-0000-0000-000000000007:"Somebody",00000000-0000-0001-0000-000000000002:"Drover",00000000-0000-0005-0000-000000000006:"Clicker",41c82c87-7afb-4024-ba57-13d2c99cae77:"Turner"},"horizon:players":{00000000-0000-0005-0000-000000000006:{"counter:times":Int(2)}}}; 0 late'
    says "$BR/ran.txt" "the world opened again: stopping:2 unload unload stopped:true about:true load:true load:false starting started:3 "
    says "$BR/ran.txt" "ticked twice: 497, 333 and 433 ticks written"
    # What the player's tallies attached to them: through a death what says it stays, above; back in the next world, and through a return from the End, all.
    says "$BR/ran.txt" 'kept of the player: {00000000-0000-0005-0000-000000000006:{"counter:last":"in the air","counter:times":Int(3)}}'
    # Most ticks find the block entity as the last one left it, and copy nothing of it.
    # Entities (Herd): the very stacks it was given, changed in place, go back before it harms them and as its turn ends.
    says "$BR/ran.txt" "herd: 7 100 item 2true; 8 100 living 5truetrue17.5true; 9 100 other true; 1073741825 100 player 8truetrue30.0 45.0; drops truefalse2; spark truetruetrue; notes TYPE com.example.counter.Notes of com.example.counter.Notes value=the class ; METHOD count(J)I of com.example.counter.Notes\$Kept names=[] ; FIELD said of com.example.counter.Notes\$Kept  holds kept; FIELD counted of com.example.counter.Notes\$Kept first=EnumHolder[desc=Lnet/neoforged/bus/api/EventPriority;, value=HIGH] many=3 names=[a, b] of=Lcom/example/counter/Counter; parts=[0.5, 2.0] value=two"
    says "$BR/ran.txt" 'herd   equip 8 mainhand {count:5,id:"counter:counter"}'
    says "$BR/ran.txt" 'herd   setslot p00000000-0000-0001-0000-000000000002 0 {count:8,id:"counter:counter"}'
    says "$BR/ran.txt" 'herd   setitem 11 {count:1,id:"counter:counter"}'
    # The mod's own entities (Beings): one it made falls by its own tick, its place told as each ends, and goes; one saved goes on from what it was
    # saved with; one that lives says what it means to do, its body the world's. As the server stops, what they save.
    # One that doesn't live is its Java's alone: Horizon isn't told of it, and it goes on as its own level ticks, until its fourth.
    lacks "$BR/ran.txt" "addown counter:spark"
    # What it draws over a body (PlumeLayer): nothing over the player, bare-headed; a plume at the head of a zombie that wears something there.
    says "$BR/ran.txt" 'drawn: over the player: hidden [], arms [], 0 pieces'
    says "$BR/ran.txt" 'drawn: over the zombie: hidden [], arms [], 1 pieces'
    says "$BR/ran.txt" 'drawn: over the zombie: 20 "counter:textures/entity/glow.png" stack None under  at 64.000 -0.500 0.000 0.000 0.000 64.000 -1.500 0.000 0.000 1.000 64.000 -1.500 1.000 1.000 1.000 64.000 -0.500 1.000 1.000 0.000 with [c, ffffffff, f000f0, ffffffff, f000f0, ffffffff, f000f0, ffffffff, f000f0]'
    says "$BR/ran.txt" "drawn: the next: by itself 20 \"counter:textures/entity/glow.png\" stack None under  at 952.000 38.000 942.500 0.000 0.000 952.000 38.000 943.500"
    same_text "one that is its Java's alone goes on as its own level ticks, until it goes" "$(grep "^spark, " "$BR/ran.txt" | sed 's/^spark, //' | tr '\n' ';')" \
      "minecraft:the_nether ticks: ;minecraft:overworld ticks: levelevent 1501 1012 102 1000 10225;minecraft:overworld ticks: levelevent 1502 1012 102 1000 10225;minecraft:overworld ticks: levelevent 1503 1012 102 1000 10200;minecraft:overworld ticks: levelevent 1504 1013 101 1000 10150;minecraft:overworld ticks: ;"
    says "$BR/ran.txt" "beings, the helper ticks, saves {trips:Int(1)}: nogoals 52; navfloat 52 true; navto 52 7.5 50 4.5 1.0"
    says "$BR/ran.txt" "beings, the helper ticks, saves {trips:Int(2)}: navto 52 7.5 50 4.5 1.0"
    says "$BR/ran.txt" "beings there: [52]"
    # A thread the mod starts looks through a chunk (Searcher), answered as the server ticks, a chunk's blocks sixteen high at a time.
    says "$BR/ran.txt" "4351 stone, 3840 air, 1 others from BlockPos{x=16, y=31, z=26} Block{minecraft:lever}[face=floor,facing=east,powered=true] true true"
    says "$BR/ran.txt" "sections asked: sectionempty 16 16 16, sectionempty 16 64 16, sectionempty 16 80 16, section 16 16 16, section 16 32 16"
    says "$BR/ran.txt" "ticked as they were left: 1478; not so after all: 35"
    # A block entity the mod asks for before it ticks, blocks it sets, replaces and takes away itself (the same notes in a NeoForge
    # server: essais' explore Piles), items used by their own code and the block's, and a slot of more than a stack.
    says "$BR/ran.txt" 'pile: {"horizon:slots":Byte(1),notes:"north 7 again true; built true true true [made level cleared invalidated:false]; there 40; replaced true true true [onRemove:pump,false,true removed:false invalidated:true after:true]; taken true true true true",ticks:Int(5)}'
    says "$BR/ran.txt" 'tally first, crouching: 3 nothing changed'
    says "$BR/ran.txt" 'tally first: 0 nothing changed'
    says "$BR/ran.txt" 'tally on a counter: 1 0={count:Int(2),id:"counter:tally"}, told bar {"text":"now 12"}'
    says "$BR/ran.txt" 'the last one: 1 0=nothing, told bar {"text":"now 17"}'
    says "$BR/ran.txt" 'tally on the pile: 0 nothing changed'
    says "$BR/ran.txt" 'tally in the air: 2 0={count:Int(5),id:"counter:tally"}'
    says "$BR/ran.txt" 'nothing on the pile: 4 nothing changed'
    says "$BR/ran.txt" 'diamonds on the pile: 1 0=nothing'
    says "$BR/ran.txt" 'nuggets on the pile: 2 nothing changed'
    says "$BR/ran.txt" 'diamonds on the pile, crouching: 3 nothing changed'
    says "$BR/ran.txt" 'the pile holds 192, Horizon'\''s slot {count:Int(63),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'one taken: 191, {count:Int(63),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'one put in: 192, {count:Int(63),id:"minecraft:diamond"}, sent back 1; as it is: sent back 0'
    says "$BR/ran.txt" 'made again, one taken: 191, {count:Int(63),id:"minecraft:diamond"}'
    # Through its top, as a hopper of Horizon's reaches it: Horizon's slot stays the truth, whole piles of it.
    says "$BR/ran.txt" 'its side: none; its top: 1, 191 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'a diamond fits: 1, room 64; a nugget: 0'
    says "$BR/ran.txt" 'ten taken: 10, -10 of {count:Int(1),id:"minecraft:diamond"} in the slot 0; three put in: 3, 3 of {count:Int(1),id:"minecraft:diamond"} in the slot 0'
    says "$BR/ran.txt" 'nothing changed: 1, 191 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'ten fewer in the slot: 1, 181 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'taken back: 1, 191 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'given by its Java: 3, 1, 194 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'shown by its Java: 5, drawn: 5, 1, 189 of {count:Int(1),id:"minecraft:diamond"}'
    says "$BR/ran.txt" 'nowhere: true'
    says "$BR/ran.txt" 'the counter beside it: Some(Long(17))'
    says "$BR/ran.txt" 'written: counter:counter'
    # A crafting recipe of a kind of the mod's own (KitRecipe), its ingredients a tag of the world's: matched as the game matches a shaped one, its result its Java's.
    says "$BR/ran.txt" 'a kit: {components:{"counter:start":{note:"from a kit",seconds:42L}},count:Int(2),id:"counter:counter"}, 0 left'
    says "$BR/ran.txt" 'a kit again: {components:{"counter:start":{note:"from a kit",seconds:42L}},count:Int(2),id:"counter:counter"}, 0 left'
    says "$BR/ran.txt" 'a kit mirrored, at the grid'\''s end: {components:{"counter:start":{note:"from a kit",seconds:42L}},count:Int(2),id:"counter:counter"}, 0 left'
    says "$BR/ran.txt" 'a kit of a counter that starts from nothing: {count:Int(2),id:"counter:counter"}, 0 left'
    says "$BR/ran.txt" 'a kit upside down: nothing'
    says "$BR/ran.txt" 'one nugget short: nothing'
    says "$BR/ran.txt" 'a recipe that can'\''t be read: nothing'
    # The bridge's words: Counter's listener whose lambda refuses (Counter.chance), passed by; the stack whose start its
    # codec refuses, as the game says it reading such a stack (ItemStack.parse); the call made while it waited, of an item whose bar is Horizon's; the server ticks' two of one class whose
    # order is unknown, said once; the armour's boxes over a mob, which this test's client doesn't give; a menu left open by one the test's world says nothing of as it stops; the recipe its serializer refuses and
    # the item its data map names that isn't there, each time they are read, as the game says them, how many recipes were read, and the crafting recipe that can't be. Nothing else.
    SAID="[WARN] ModifyDefaultComponentsEvent: 1 listener passed by, the others ran: a lambda's method isn't translated: com.example.counter.Counter.chance(Lnet/neoforged/neoforge/event/ModifyDefaultComponentsEvent;)V (horizon-port-neoforge)
[ERROR] Tried to load invalid item: 'seconds below 0: -5 missed input: {\"counter:start\":{seconds:-5L}}'
[counter] an item: its bar couldn't be drawn: java.lang.UnsupportedOperationException: an item's own bar is Horizon's: isBarVisible (horizon-port-neoforge)
[WARN] ServerTickEvent.Pre: passed by, the others ran: two @SubscribeEvent methods of com.example.counter.ServerTicks\$Twins listen to net.neoforged.neoforge.event.tick.ServerTickEvent\$Pre at NORMAL: NeoForge calls them in the order getDeclaredMethods gives, which isn't known (horizon-port-neoforge)
[WARN] the mod's plain armour isn't drawn over a zombie: java.lang.UnsupportedOperationException: the boxes of the game's model layer minecraft:zombie#chestplate isn't modelled (horizon-port-neoforge)
[ERROR] Parsing error loading recipe counter:broken: Value 0 outside of range [1:1000]
[ERROR] Object with ID counter:lost specified in data map for registry minecraft:item doesn't exist
[WARN] 4 of 5 recipes read
[ERROR] Object with ID counter:lost specified in data map for registry minecraft:item doesn't exist
[WARN] a menu open as the server stops isn't closed: java.lang.UnsupportedOperationException: Horizon doesn't say where or how Clicker is (horizon-port-neoforge)
[ERROR] Object with ID counter:lost specified in data map for registry minecraft:item doesn't exist
[ERROR] Parsing error loading a recipe of counter:kit: Pattern references symbol 'n' but it's not defined in the key ({\"pattern\":[\"nn\"],\"key\":{},\"result\":{\"id\":\"counter:counter\"}})"
    if [ "$(cat "$BR/said.txt")" = "$SAID" ]; then
      echo "  ok: the bridge said those alone"
    else
      echo "  FAIL: the bridge said otherwise:"; head -5 "$BR/said.txt"; failures=$((failures + 1))
    fi
  else
    echo "  FAIL: the bridge doesn't compile:"; head -30 "$BR/rustc.txt"; failures=$((failures + 1))
  fi
  # The same bridge for an SDK package (--sdk-bridge): its NBT from mod_api (here a stand-in re-exporting the stand-in
  # Horizon's), JavaString reached as Compound's key type. It runs the same, to the byte.
  exits 0 tool translate "$B/jars/counter.jar" --out "$BR/sdk-out" --bridge crate::java --sdk-bridge
  says "$OUT" "which reaches the translation as crate::java, for an SDK package (its NBT from mod_api)."
  says "$BR/sdk-out/bridge.rs" "use mod_api::{Compound, Tag};"
  lacks "$BR/sdk-out/bridge.rs" "horizon_world"
  if rustc --edition 2024 --crate-type lib --crate-name mod_api --extern horizon_world="$BR/libhorizon_world.rlib" -o "$BR/libmod_api.rlib" test/bridge/mod_api.rs > "$BR/rustc-sdk.txt" 2>&1 \
     && TRANSLATED_DIR="$PWD/$BR/sdk-out" rustc --edition 2024 --extern horizon_world="$BR/libhorizon_world.rlib" --extern mod_api="$BR/libmod_api.rlib" -L "$BR" \
          -o "$BR/check-sdk" test/bridge/bridge_check.rs >> "$BR/rustc-sdk.txt" 2>&1; then
    echo "  ok: the SDK package's bridge compiles"
    lacks "$BR/rustc-sdk.txt" "warning"
    "$BR/check-sdk" > "$BR/ran-sdk.txt" 2> "$BR/said-sdk.txt"
    if cmp -s "$BR/ran.txt" "$BR/ran-sdk.txt"; then echo "  ok: it runs as the other bridge does, to the byte"; else echo "  FAIL: the SDK package's bridge runs otherwise:"; diff "$BR/ran.txt" "$BR/ran-sdk.txt" | head -10; failures=$((failures + 1)); fi
    if cmp -s "$BR/said.txt" "$BR/said-sdk.txt"; then echo "  ok: and says the same"; else echo "  FAIL: the SDK package's bridge says otherwise:"; head -5 "$BR/said-sdk.txt"; failures=$((failures + 1)); fi
  else
    echo "  FAIL: the SDK package's bridge doesn't compile:"; head -30 "$BR/rustc-sdk.txt"; failures=$((failures + 1))
  fi
else
  echo "  (skipped: running the bridge: there is no rustc here)"
fi

echo; echo "== dump"
# Against a stand-in server and a stand-in for Horizon's oracle (test/fixture/horizon-src/tools): nothing starts.
D=$B/dump
exits 2 tool dump "$J" --horizon-src "$H"
says "$ERR" '`dump` needs --server'
exits 2 tool dump "$J" --server "$D/server"
says "$ERR" '`dump` needs --horizon-src'
exits 1 tool dump "$J" --server "$D/nothing" --horizon-src "$H" --out "$D/facts.json"
says "$OUT" "isn't a NeoForge server: there is no libraries/net/neoforged/neoforge/<version>/"
no_file "$D/facts.json"
mkdir -p "$D/server/libraries/net/neoforged/neoforge/21.1.1"
echo '-p libraries/a.jar' > "$D/server/libraries/net/neoforged/neoforge/21.1.1/unix_args.txt"
exits 1 tool dump "$J" --server "$D/server" --horizon-src "$H" --out "$D/facts.json"
says "$OUT" "doesn't say eula=true. Minecraft's EULA is yours to read and accept"
says "$OUT" "this tool never does"
no_file "$D/server/eula.txt"
no_file "$D/facts.json"
echo 'eula=false' > "$D/server/eula.txt"
exits 1 tool dump "$J" --server "$D/server" --horizon-src "$H"
says "$OUT" "doesn't say eula=true"
says "$D/server/eula.txt" 'eula=false'
echo 'eula=true' > "$D/server/eula.txt"
mkdir -p "$D/no-oracle"
exits 1 tool dump "$J" --server "$D/server" --horizon-src "$D/no-oracle"
says "$OUT" "ok: NeoForge 21.1.1, and its EULA is accepted"
says "$OUT" "has no tools/neoforge_oracle.py"
if command -v python3 > /dev/null; then
  exits 0 tool dump "$J" --server "$D/server" --horizon-src "$H" --out "$D/facts.json"
  says "$OUT" "ok: the oracle uses this server for NeoForge 21.1.1"
  says "$OUT" "problem: the machines exporter doesn't compile against this server's jars, so the mod's block entities won't be read"
  says "$OUT" "ok: 1 blocks of the mod's"
  says "$OUT" "port --facts"
  says "$D/facts.json" '"pocketcompass:plain_block"'
  says "$D/facts.json" '"pocketcompass.jar"'
  says "$D/facts.log" "fake oracle, NeoForge 21.1.1"
  if [ -L "$H/.local/neoforge-oracle/21.1.1" ]; then echo "  ok: the oracle's folder for 21.1.1 links to the server"; else echo "  FAIL: no link in $H/.local/neoforge-oracle/"; failures=$((failures + 1)); fi
  exits 1 env FAKE_ORACLE=fail java -Djava.io.tmpdir="$PWD/$B/tmp" -jar build/horizon-port-neoforge.jar dump "$J" --server "$D/server" --horizon-src "$H" --out "$D/failed.json"
  says "$OUT" "problem: the oracle failed (exit 1)"
  says "$OUT" "the mod crashed the server"
  no_file "$D/failed.json"
  mkdir -p "$D/server2/libraries/net/neoforged/neoforge/21.1.1"
  cp "$D/server/libraries/net/neoforged/neoforge/21.1.1/unix_args.txt" "$D/server2/libraries/net/neoforged/neoforge/21.1.1/"
  echo 'eula=true' > "$D/server2/eula.txt"
  exits 1 tool dump "$J" --server "$D/server2" --horizon-src "$H"
  says "$OUT" "already links to another folder"
else
  echo "  (skipped: a dump through the stand-in oracle: there is no python3 here)"
fi
exits 2 tool dump "$B/jars/fabric.jar" --server "$D/server" --horizon-src "$H"
says "$ERR" '`dump` takes a NeoForge mod'
exits 2 tool port "$J" --horizon-src "$H" --out "$P/no-facts" --facts "$D/none.json"
says "$ERR" "which isn't a file"

echo; echo "== the command line"
exits 0 tool --help
exits 2 tool
exits 2 tool metadata
exits 2 tool metadata "$J" --nope
exits 2 tool metadata "$J" --loader quilt
exits 2 tool nope

echo
left=$(find "$B/tmp" -mindepth 1 | wc -l)
if [ "$left" = 0 ]; then
  echo "  ok: no temporary file left behind"
else
  echo "  FAIL: $left temporary files left in $B/tmp"
  failures=$((failures + 1))
fi

echo
if [ "$failures" = 0 ]; then
  echo "Everything passed."
else
  echo "$failures checks failed."
  exit 1
fi
