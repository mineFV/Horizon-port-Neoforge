#!/usr/bin/env bash
# Tests open library translation: server open packages, nested jarjar carried jars with version resolution,
# model precedence and refusals, Java-vs-Rust equivalence (200+ lines), port licence copying & SdkPack README,
# and 5 000-class on-demand scaling.
#   bash test/translate/library.sh
set -euo pipefail
cd "$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

if [ ! -f build/horizon-port-neoforge.jar ] || [ ! -d build/model ]; then
  bash build.sh
fi

L=test/build/library
SRC=test/translate/library
rm -rf "$L"
mkdir -p "$L/openlib" "$L/fakejoml" "$L/nested1" "$L/nested2" "$L/carried" "$L/mod" "$L/check" \
         "$L/server/libraries/net/neoforged/neoforge/21.1.1" \
         "$L/server/libraries/org/example/openlib/1.0" \
         "$L/server/libraries/org/joml/fakejoml/1.0" \
         "$L/jars" "$L/out" "$L/tmp"
OUT=$L/out/stdout.txt
ERR=$L/out/stderr.txt
failures=0

WITHIN=
if command -v timeout > /dev/null; then WITHIN="timeout 600"; fi

tool() {
  java -Djava.io.tmpdir="$PWD/$L/tmp" -Dhorizonneo.open.packages=org/example/openlib/=MIT \
       -jar build/horizon-port-neoforge.jar "$@"
}

exits() {
  local want=$1 got=0
  shift
  "$@" > "$OUT" 2> "$ERR" || got=$?
  if [ "$got" = "$want" ]; then
    echo "  ok: exit $want: $*"
  else
    echo "  FAIL: exit $got instead of $want: $*"
    sed 's/^/        /' "$ERR" | head -10
    failures=$((failures + 1))
  fi
}

says() {
  if grep -qF -- "$2" "$1"; then
    echo "  ok: $2"
  else
    echo "  FAIL: '$2' isn't in $1"
    failures=$((failures + 1))
  fi
}

lacks() {
  if grep -qF -- "$2" "$1"; then
    echo "  FAIL: '$2' is in $1"
    failures=$((failures + 1))
  else
    echo "  ok: no $2"
  fi
}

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

echo "== open libraries"

# 1. Compile openlib (with licence & notice files) into the made-up NeoForge server folder.
javac --release 21 -d "$L/openlib" $(find "$SRC/openlib" -name '*.java' | sort)
mkdir -p "$L/openlib/META-INF"
printf 'MIT License\nCopyright (c) Example OpenLib\n' > "$L/openlib/LICENSE"
printf 'OpenLib Notice File\n' > "$L/openlib/META-INF/NOTICE.txt"
jar --create --file "$L/server/libraries/org/example/openlib/1.0/openlib-1.0.jar" -C "$L/openlib" .

# 2. Compile fakejoml (Vector2i matching model's supertypes + extra sum(), and VectorHelper calling both).
javac --release 21 -cp build/model -d "$L/fakejoml" $(find "$SRC/fakejoml" -name '*.java' | sort)
mkdir -p "$L/fakejoml/META-INF"
printf 'MIT License (Fake JOML)\n' > "$L/fakejoml/META-INF/LICENSE.md"
jar --create --file "$L/server/libraries/org/joml/fakejoml/1.0/fakejoml-1.0.jar" -C "$L/fakejoml" .

# Minimal NeoForge server jar + unix_args.txt as Dump.classpath reads one.
mkdir -p "$L/nf-empty/META-INF"
printf 'Manifest-Version: 1.0\n' > "$L/nf-empty/META-INF/MANIFEST.MF"
jar --create --file "$L/server/libraries/net/neoforged/neoforge/21.1.1/neoforge-21.1.1-server.jar" -C "$L/nf-empty" .
printf -- '-p libraries/org/example/openlib/1.0/openlib-1.0.jar:libraries/org/joml/fakejoml/1.0/fakejoml-1.0.jar\n' \
  > "$L/server/libraries/net/neoforged/neoforge/21.1.1/unix_args.txt"

# 3. Compile nested v1.0 and v2.0, then carried-1.0.jar (carrying nested-2.0.jar + META-INF/services).
javac --release 21 -d "$L/nested1" "$SRC/nested1/org/example/nested/NestedMath.java"
printf 'Nested v1 License\n' > "$L/nested1/LICENSE"
jar --create --file "$L/jars/nested-1.0.jar" -C "$L/nested1" .

javac --release 21 -d "$L/nested2" "$SRC/nested2/org/example/nested/NestedMath.java"
printf 'Nested v2 Notice\n' > "$L/nested2/NOTICE"
jar --create --file "$L/jars/nested-2.0.jar" -C "$L/nested2" .

javac --release 21 -cp "$L/nested2" -d "$L/carried" $(find "$SRC/carried" -name '*.java' | sort)
mkdir -p "$L/carried/META-INF/services" "$L/carried/META-INF/jarjar"
printf 'org.example.carried.CarriedProvider\n' > "$L/carried/META-INF/services/org.example.carried.CarriedService"
printf 'Carried License\n' > "$L/carried/LICENSE.txt"
cp "$L/jars/nested-2.0.jar" "$L/carried/META-INF/jarjar/nested-2.0.jar"
cat > "$L/carried/META-INF/jarjar/metadata.json" <<'EOF'
{
  "jars": [
    {
      "identifier": { "group": "org.example", "artifact": "nested" },
      "version": { "range": "[2.0,)", "artifactVersion": "2.0" },
      "path": "META-INF/jarjar/nested-2.0.jar"
    }
  ]
}
EOF
jar --create --file "$L/jars/carried-1.0.jar" -C "$L/carried" .

# 4. Compile the test mod against openlib, fakejoml, carried, bridge stubs, and build/model; package carrying carried-1.0 + nested-1.0.
mkdir -p "$L/stubs"
javac --release 21 -cp build/model -d "$L/stubs" $(find test/bridge/stubs -name '*.java')
javac --release 21 -cp "$L/openlib:$L/fakejoml:$L/carried:$L/stubs:build/model" -d "$L/mod" $(find "$SRC/mod" -name '*.java' | sort)
mkdir -p "$L/mod/META-INF/jarjar"
printf 'modLoader = "javafml"\nloaderVersion = "[4,)"\nlicense = "MIT"\n[[mods]]\nmodId = "libmod"\nversion = "1.0.0"\ndisplayName = "LibMod"\n' \
  > "$L/mod/META-INF/neoforge.mods.toml"
cp "$L/jars/carried-1.0.jar" "$L/mod/META-INF/jarjar/carried-1.0.jar"
cp "$L/jars/nested-1.0.jar" "$L/mod/META-INF/jarjar/nested-1.0.jar"
cat > "$L/mod/META-INF/jarjar/metadata.json" <<'EOF'
{
  "jars": [
    {
      "identifier": { "group": "org.example", "artifact": "carried" },
      "version": { "range": "[1.0,)", "artifactVersion": "1.0" },
      "path": "META-INF/jarjar/carried-1.0.jar"
    },
    {
      "identifier": { "group": "org.example", "artifact": "nested" },
      "version": { "range": "[1.0,)", "artifactVersion": "1.0" },
      "path": "META-INF/jarjar/nested-1.0.jar"
    }
  ]
}
EOF
jar --create --file "$L/jars/libmod.jar" -C "$L/mod" .
javac --release 21 -cp "$L/mod" -d "$L/check" "$SRC/LibraryCheck.java"

# 5. Translate with --server and --refuse-when-run.
exits 0 tool translate "$L/jars/libmod.jar" --server "$L/server" --refuse-when-run --out "$L/out-refuse"
says "$L/out-refuse/translation.md" '## Libraries translated with it'
says "$L/out-refuse/translation.md" '| `openlib-1.0.jar` | MIT |'
says "$L/out-refuse/translation.md" '| `fakejoml-1.0.jar` | MIT |'
says "$L/out-refuse/translation.md" '| `carried-1.0.jar` |'
says "$L/out-refuse/translation.md" '| `nested-2.0.jar` |'
lacks "$L/out-refuse/translation.md" 'nested-1.0.jar'
says "$L/out-refuse/translation.md" 'it calls a native method'
says "$L/out-refuse/translation.md" "it calls Java's library"

# Determinism: translating a second time gives the exact same Rust module byte-for-byte.
exits 0 tool translate "$L/jars/libmod.jar" --server "$L/server" --refuse-when-run --out "$L/out-refuse-2"
if cmp -s "$L/out-refuse/translated.rs" "$L/out-refuse-2/translated.rs"; then
  echo "  ok: two runs produce byte-for-byte identical translated.rs"
else
  echo "  FAIL: two runs differ"
  failures=$((failures + 1))
fi

# 6. Translate WITHOUT --refuse-when-run (strict mode): all() translates, native/reflect/missing drop.
exits 0 tool translate "$L/jars/libmod.jar" --server "$L/server" --out "$L/out-strict"
says "$L/out-strict/translation.md" '- `com.example.libmod.LibMod.all()Ljava/lang/String;` as `lib_mod__all`'
says "$L/out-strict/translation.md" '- `com.example.libmod.LibMod.nativeRun(I)I`:'
says "$L/out-strict/translation.md" '- `com.example.libmod.LibMod.reflectRun(I)I`:'
says "$L/out-strict/translation.md" '- `com.example.libmod.LibMod.missingModelMethod(II)I`:'

# 7. Run Java reference and Rust translation, comparing outputs (200+ lines) and testing refusals.
if command -v rustc > /dev/null; then
  # Put build/model before fakejoml so Java also runs with the model's Vector2i (returning x, not 999).
  java -Dstdout.encoding=UTF-8 -XX:-OmitStackTraceInFastThrow \
    -cp "$L/check:$L/mod:$L/openlib:$L/carried:$L/nested2:build/model:$L/fakejoml" \
    LibraryCheck > "$L/java.txt"
  lines=$(wc -l < "$L/java.txt")
  if [ "$lines" -ge 200 ]; then
    echo "  ok: LibraryCheck printed $lines lines (>= 200)"
  else
    echo "  FAIL: LibraryCheck printed only $lines lines (< 200)"
    failures=$((failures + 1))
  fi
  says "$L/java.txt" 'carried=2.0/72|svc@2.0:72'

  if TRANSLATED_DIR="$PWD/$L/out-refuse" rustc --edition 2021 -o "$L/check-refuse" "$SRC/library_check.rs" > "$L/rustc-refuse.txt" 2>&1; then
    echo "  ok: --refuse-when-run translation compiles"
    lacks "$L/rustc-refuse.txt" "warning"
    if $WITHIN "$L/check-refuse" > "$L/rust-refuse.txt" && cmp -s "$L/java.txt" "$L/rust-refuse.txt"; then
      echo "  ok: Java and --refuse-when-run translation give the same $lines results"
    else
      echo "  FAIL: Java and --refuse-when-run translation differ:"
      diff -u "$L/java.txt" "$L/rust-refuse.txt" | head -30 || true
      failures=$((failures + 1))
    fi
    $WITHIN "$L/check-refuse" refusals > "$L/rust-refusals.txt"
    says "$L/rust-refusals.txt" 'nativeSafe -> Ok(21)'
    says "$L/rust-refusals.txt" 'nativeRun -> refused: java.lang.UnsupportedOperationException:'
    says "$L/rust-refusals.txt" 'org.example.openlib.NativeAndReflect.nativeSecret(I)I'
    says "$L/rust-refusals.txt" 'reflectSafe -> Ok(110)'
    says "$L/rust-refusals.txt" 'reflectRun -> refused: java.lang.UnsupportedOperationException:'
    says "$L/rust-refusals.txt" 'java.lang.reflect.Proxy'
    says "$L/rust-refusals.txt" 'modelWins -> Ok(42)'
    says "$L/rust-refusals.txt" 'missingModel -> refused: java.lang.UnsupportedOperationException:'
    says "$L/rust-refusals.txt" 'org.joml.Vector2i.sum()I'
  else
    echo "  FAIL: --refuse-when-run translation doesn't compile:"
    head -30 "$L/rustc-refuse.txt"
    failures=$((failures + 1))
  fi

  # Strict mode binary: only calls lib_mod__all (refusal methods aren't translated in strict mode).
  cat > "$L/strict_check.rs" <<'EOF'
include!(concat!(env!("TRANSLATED_DIR"), "/translated.rs"));
fn main() {
    match lib_mod__all() {
        Ok(s) => print!("{}", jstring_text(&s)),
        Err(e) => { println!("throws {}", jdescribe(&e)); std::process::exit(1); }
    }
}
EOF
  if TRANSLATED_DIR="$PWD/$L/out-strict" rustc --edition 2021 -o "$L/check-strict" "$L/strict_check.rs" > "$L/rustc-strict.txt" 2>&1; then
    echo "  ok: strict-mode translation compiles"
    lacks "$L/rustc-strict.txt" "warning"
    if $WITHIN "$L/check-strict" > "$L/rust-strict.txt" && cmp -s "$L/java.txt" "$L/rust-strict.txt"; then
      echo "  ok: Java and strict-mode translation give the same $lines results"
    else
      echo "  FAIL: Java and strict-mode translation differ:"
      diff -u "$L/java.txt" "$L/rust-strict.txt" | head -30 || true
      failures=$((failures + 1))
    fi
  else
    echo "  FAIL: strict-mode translation doesn't compile:"
    head -30 "$L/rustc-strict.txt"
    failures=$((failures + 1))
  fi
else
  echo "  (skipped: running the translation: there is no rustc here)"
fi

# 8. port: licence files copied under licenses/<jar>/, sdk/libraries.json written, SdkPack README names them.
mkdir -p "$L/facts"
printf '{"blocks":{},"items":{},"recipes":{},"tags":{},"namespaces":["libmod"],"vanilla_items":[]}\n' > "$L/facts/libmod.json"
printf '{"blocks":{},"block_entity_types":{},"game_ids":{}}\n' > "$L/facts/libmod.machines.json"
exits 0 tool port "$L/jars/libmod.jar" --facts "$L/facts/libmod.json" --server "$L/server" --refuse-when-run --out "$L/bundle"
is_file "$L/bundle/licenses/openlib-1.0.jar/LICENSE"
is_file "$L/bundle/licenses/openlib-1.0.jar/META-INF/NOTICE.txt"
is_file "$L/bundle/licenses/fakejoml-1.0.jar/META-INF/LICENSE.md"
is_file "$L/bundle/licenses/carried-1.0.jar/LICENSE.txt"
is_file "$L/bundle/licenses/nested-2.0.jar/NOTICE"
no_file "$L/bundle/licenses/nested-1.0.jar"
is_file "$L/bundle/sdk/libraries.json"
says "$L/bundle/report/translation.md" '## Libraries translated with it'

# Pack the bundle (adding minimal content manifest + fake sdk.json) and check SdkPack's README.md.
mkdir -p "$L/bundle/content" "$L/fakesdk"
printf 'id = "libmod"\nname = "LibMod"\nversion = "1.0.0"\napi = "0.2"\nside = "both"\ncapabilities = ["registries"]\n' > "$L/bundle/content/horizon-mod.toml"
SDKC=0123456789abcdef0123456789abcdef01234567 SDKM=89abcdef0123456789abcdef0123456789abcdef
printf '{"schema": 1, "build": {"commit": "%s", "game": "26.3", "date": "2026-12-29"}, "mixins": {"rev": "%s", "patch": "x"}, "content_api": "0.2"}\n' "$SDKC" "$SDKM" > "$L/fakesdk/sdk.json"
exits 0 tool pack "$L/bundle" --sdk "$L/fakesdk"
says "$L/bundle/sdk/libmod/README.md" '## Libraries'
says "$L/bundle/sdk/libmod/README.md" '- `openlib-1.0.jar` (MIT)'
says "$L/bundle/sdk/libmod/README.md" '- `fakejoml-1.0.jar` (MIT)'
says "$L/bundle/sdk/libmod/README.md" '- `carried-1.0.jar`'
says "$L/bundle/sdk/libmod/README.md" '- `nested-2.0.jar`'

# 9. --help describes open libraries in translate and port.
exits 0 tool --help
says "$OUT" 'Libraries translated with it'
says "$OUT" 'licenses/<jar>/'

# 10. Scaling measure: 5 000 small classes in open library, mod uses 3 (time <= 1.10x, module no larger).
mkdir -p "$L/measure-classes"
javac --release 21 -Xlint:all -Werror -cp build/classes -d "$L/measure-classes" "$SRC/Measure.java"
if java -cp "build/classes:$L/measure-classes" horizonneo.Measure "$L/measure" > "$L/measure.txt" 2> "$L/measure.err"; then
  echo "  ok: $(cat "$L/measure.txt")"
else
  echo "  FAIL: 5 000-class measure failed:"
  cat "$L/measure.err" "$L/measure.txt"
  failures=$((failures + 1))
fi

if [ "$failures" = 0 ]; then
  echo "Library checks passed."
else
  echo "$failures library checks failed."
  exit 1
fi
