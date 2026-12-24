#!/usr/bin/env bash
# Builds build/horizon-port-neoforge.jar from src/. Needs a JDK 21 or newer (javac and jar), nothing else.
set -euo pipefail
cd "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

for tool in javac jar; do
  command -v "$tool" > /dev/null || { echo "build.sh: $tool not found (install a JDK 21 or newer)" >&2; exit 1; }
done

out=build
rm -rf "$out/classes"
mkdir -p "$out/classes"
find src -name '*.java' | sort > "$out/sources.txt"
# Warnings are errors: the tool has no dependencies to blame them on.
javac --release 21 -Xlint:all -Werror -d "$out/classes" @"$out/sources.txt"
# The translator's model of Java's library (lib/): our own java.lang and java.util, compiled in their place; and its
# stand-ins for the game (game/), compiled against it.
rm -rf "$out/model"
mkdir -p "$out/model" "$out/classes/model"
# The mods' APIs the bridge's glue calls (apis/: signatures alone) are compiled with them and dropped: never in the model.
javac --patch-module java.base=lib -d "$out/model" $(find lib game apis -name '*.java' | sort)
rm -rf "$out/model/mekanism"
(cd "$out/model" && find . -name '*.class' | sed 's|^\./||' | sort) > "$out/model/index.txt"
# Unicode's tables for the model's Character and String, from this JDK (data of its Unicode version, no code).
java --add-opens java.base/java.lang=ALL-UNNAMED tools/UnicodeTables.java "$out/classes/horizonneo/unicode.rs"
# Each locale's number formats for the model's NumberFormat, from this JDK (data of its CLDR version, no code).
java tools/NumberFormats.java "$out/classes/horizonneo/numbers.rs"
# fdlibm 5.3 in Rust, for Math's and StrictMath's transcendental functions (src/horizonneo/fdlibm.rs, ported by hand).
cp src/horizonneo/fdlibm.rs "$out/classes/horizonneo/fdlibm.rs"
# The system's time zone, for java.time's now() (src/horizonneo/localtime.rs).
cp src/horizonneo/localtime.rs "$out/classes/horizonneo/localtime.rs"
# What a world's level.dat says, for an SDK package (src/horizonneo/leveldat.rs).
cp src/horizonneo/leveldat.rs "$out/classes/horizonneo/leveldat.rs"
cp -r "$out/model/." "$out/classes/model/"
# The machines exporter isn't compiled here (it needs NeoForge's jars): `dump` compiles it against a server's own.
# The stand-ins' probe (probe/) isn't compiled here either: `standins` compiles it against a server's jars and the stand-ins.
mkdir -p "$out/classes/probe"
cp -r probe/. "$out/classes/probe/"
mkdir -p "$out/classes/exporter"
cp -r exporter/src/. exporter/resources/. "$out/classes/exporter/"
jar --create --file "$out/horizon-port-neoforge.jar" --main-class horizonneo.Main -C "$out/classes" .
echo "Built $out/horizon-port-neoforge.jar"
