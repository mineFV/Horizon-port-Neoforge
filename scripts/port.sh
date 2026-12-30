#!/usr/bin/env bash
# Turns a NeoForge mod's jar into a package for Horizon: scripts/port.sh path/to/Mod.jar [Library.jar ...]
# Several make one package, named by the first: a mod with those it needs, or small mods together.
# It fetches what it needs into work/ (Horizon's source, a NeoForge server), reads the mod in that server, translates it
# and makes its package. What was fetched, built or read once isn't again. It asks before two things: accepting
# Minecraft's EULA, which that server needs, and building the mod into the game, which is native code, not sandboxed.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK="${PORT_WORK:-$ROOT/work}"
TOOL_JAR="$ROOT/build/horizon-port-neoforge.jar"
HORIZON_URL="${HORIZON_URL:-https://github.com/horizon-rust/horizon}"
HORIZON_COMMIT=a21f8a3947e9fa6fdf47cbc0f656d6444a622e2a
NEOFORGE=21.1.266
NEOFORGE_MAVEN="${NEOFORGE_MAVEN:-https://maven.neoforged.net/releases}"
LAUNCHER="${XDG_DATA_HOME:-$HOME/.local/share}/horizon-launcher"
# The build of Horizon a package is made for (2026-12-28, Minecraft 26.4.1): the launcher builds it for a later one too, as long as that one takes it.
SDK_COMMIT=a397caeaceaf33013856fcc42e439022effa5edb
SDK_GAME=26.4.1
SDK_MIXINS=4b21053b491513f3991272cca1898e39889de06c

step() { printf '\n==> %s\n' "$*"; }
fail() { printf 'port.sh: %s\n' "$*" >&2; exit 1; }

# A question to whoever is at the keyboard: anything but a yes is a no, and so is having no one there.
ask() {
  local answer=""
  [ -t 0 ] || return 1
  read -r -p "$1 [y/N] " answer || return 1
  [[ "$answer" =~ ^([yY]|[yY][eE][sS])$ ]]
}

check_needs() {
  step "1/6 What is needed"
  local missing="" version
  need() { command -v "$1" > /dev/null || missing+=$'\n'"  $1: $2"; }
  need git "install git"
  need curl "install curl"
  need java "install a JDK, 21 or newer"
  need javac "install a JDK, 21 or newer (a runtime alone hasn't it)"
  need python3 "install Python, 3.11 or newer"
  need cargo "install Rust, https://rustup.rs"
  [ -z "$missing" ] || fail "these are missing:$missing"
  version="$(javac -version 2>&1 | sed -n 's/^javac \([0-9][0-9]*\).*/\1/p')"
  [ "${version:-0}" -ge 21 ] || fail "the JDK must be 21 or newer; javac says: $(javac -version 2>&1)"
  python3 -c 'import sys; sys.exit(sys.version_info < (3, 11))' || fail "Python must be 3.11 or newer; this is $(python3 --version)"
}

get_tools() {
  step "2/6 The tools"
  if [ ! -f "$TOOL_JAR" ] || [ -n "$(find "$ROOT/src" "$ROOT/lib" "$ROOT/game" "$ROOT/exporter" "$ROOT/probe" -type f -newer "$TOOL_JAR" | head -n 1)" ]; then
    bash "$ROOT/build.sh"
  fi
  local beside="$ROOT/../horizon"
  if [ -n "${HORIZON:-}" ]; then
    [ -d "$HORIZON" ] || fail "HORIZON is $HORIZON, which isn't a folder"
  elif [ -f "$beside/target/release/horizon-port-pack" ] && [ "$(git -C "$beside" rev-parse HEAD)" = "$HORIZON_COMMIT" ]; then
    HORIZON="$beside"
  else
    HORIZON="$WORK/horizon"
    if [ ! -d "$HORIZON" ]; then
      # That commit alone, without its history; renamed once whole, so that a download cut short isn't taken for one.
      rm -rf "$HORIZON.part"
      mkdir -p "$HORIZON.part"
      git -C "$HORIZON.part" init --quiet
      git -C "$HORIZON.part" fetch --depth 1 "$HORIZON_URL" "$HORIZON_COMMIT"
      git -C "$HORIZON.part" checkout --quiet FETCH_HEAD
      mv "$HORIZON.part" "$HORIZON"
    fi
  fi
  HORIZON="$(cd "$HORIZON" && pwd)"
  if [ ! -f "$HORIZON/target/release/horizon-port-pack" ] || [ ! -f "$HORIZON/target/release/cargo-horizon-mod" ]; then
    (cd "$HORIZON" && cargo build --release -p horizon-port-pack -p cargo-horizon-mod)
  fi
}

# Which mod it is, and whether it is one for Minecraft 1.21.1, the only game this tool stands in for.
read_mod() {
  local metadata said
  metadata="$(java -jar "$TOOL_JAR" metadata "$JAR" --json)" || exit 1
  said="$(python3 -c '
import json, re, sys
mod = json.loads(sys.argv[1])

def number(version):
    return [int(n) for n in re.findall("[0-9]+", version)]

def holds(versions, game):  # a range as Maven writes them: [1.21.1], [1.21,1.22), [1.21.1,)
    for start, inside, end in re.findall(r"([\[(])([^\])]*)([\])])", versions):
        low, comma, high = inside.partition(",")
        if not comma:
            low = high = inside
        if (not low or number(low) < game or start == "[" and number(low) == game) and (
                not high or game < number(high) or end == "]" and number(high) == game):
            return True
    return not re.search(r"[\[(]", versions)

other = [d["versionRange"] for d in mod["dependencies"] if d["modId"] == "minecraft" and not holds(d["versionRange"], [1, 21, 1])]
print(mod["id"], *other)
' "$metadata")"
  ID="${said%% *}"
  [[ "$ID" =~ ^[a-z][a-z0-9_]*$ ]] || fail "$ID isn't a mod's id"
  [ "$said" = "$ID" ] || fail "$ID is for Minecraft ${said#* }, and this tool only knows the mods of Minecraft 1.21.1"
  OUT="$WORK/mods/$ID"
  mkdir -p "$OUT"
}

# Several in one jar, as NeoForge lets a jar hold several mods.
join_mods() {
  [ ${#GIVEN[@]} -gt 1 ] || return 0
  JAR="$WORK/joined.jar"
  rm -f "$JAR"
  java -jar "$TOOL_JAR" join "${GIVEN[@]}" --out "$JAR"
}

get_server() {
  step "3/6 A NeoForge server"
  if [ -n "${SERVER:-}" ]; then
    [ -d "$SERVER/libraries" ] || fail "SERVER is $SERVER, which holds no NeoForge server"
  else
    SERVER="$WORK/neoforge-$NEOFORGE"
    local installer="$WORK/neoforge-$NEOFORGE-installer.jar"
    if [ ! -d "$SERVER" ]; then
      if [ ! -f "$installer" ]; then
        curl -fL -o "$installer.part" "$NEOFORGE_MAVEN/net/neoforged/neoforge/$NEOFORGE/neoforge-$NEOFORGE-installer.jar"
        mv "$installer.part" "$installer"
      fi
      rm -rf "$SERVER.part"
      (cd "$WORK" && java -jar "$installer" --install-server "$SERVER.part")
      mv "$SERVER.part" "$SERVER"
    fi
  fi
  if ! grep -qs '^eula=true' "$SERVER/eula.txt"; then
    echo "The mod is read in that server, which only starts for who accepts Minecraft's EULA: https://aka.ms/MinecraftEULA"
    ask "Do you accept it?" || fail "nothing was read. If you accept Minecraft's EULA, write eula=true in $SERVER/eula.txt, then start again"
    echo 'eula=true' > "$SERVER/eula.txt"
  fi
}

read_in_neoforge() {
  step "4/6 Reading $ID in NeoForge"
  # What was read holds for this very jar, and for the tool that read it.
  local of
  of="$(cksum < "$JAR") $(cksum < "$TOOL_JAR")"
  if [ -f "$OUT/facts.json" ] && [ -f "$OUT/facts.machines.json" ] && [ "$(cat "$OUT/facts.of" 2> /dev/null)" = "$of" ]; then
    echo "Read already."
  else
    rm -f "$OUT/facts.of"
    java -jar "$TOOL_JAR" dump "$JAR" --server "$SERVER" --horizon-src "$HORIZON" --out "$OUT/facts.json"
    printf '%s\n' "$of" > "$OUT/facts.of"
  fi
}

translate() {
  step "5/6 Translating $ID (some minutes for a large mod)"
  rm -rf "$OUT/bundle"
  java -Xmx5g -jar "$TOOL_JAR" port "$JAR" --server "$SERVER" --horizon-src "$HORIZON" --facts "$OUT/facts.json" --refuse-when-run --out "$OUT/bundle"
}

make_package() {
  step "6/6 The package"
  local sdk="$LAUNCHER/native/sdk/$SDK_COMMIT"
  if [ ! -f "$sdk/sdk.json" ]; then
    # The launcher fetches an SDK when it first builds for it. All `pack` reads of one is which it is.
    sdk="$WORK/launcher/native/sdk/$SDK_COMMIT"
    mkdir -p "$sdk"
    printf '{"schema": 1, "build": {"commit": "%s", "game": "%s"}, "mixins": {"rev": "%s"}, "content_api": "0.2"}\n' "$SDK_COMMIT" "$SDK_GAME" "$SDK_MIXINS" > "$sdk/sdk.json"
    if [ -d "$LAUNCHER/minecraft" ]; then ln -sfn "$LAUNCHER/minecraft" "$WORK/launcher/minecraft"; fi
  fi
  java -jar "$TOOL_JAR" pack "$OUT/bundle" --sdk "$sdk"
}

build_into_game() {
  local package="$OUT/bundle/sdk/$ID"
  printf '\n%s is ready: %s.hmod\n' "$ID" "$package"
  if command -v horizon-launcher > /dev/null && ask "Build it into Horizon now? It is native code, not sandboxed: it runs with your rights."; then
    horizon-launcher native-build "$package" --trust-native-code
  else
    echo "To build it into Horizon, with its launcher (native code, not sandboxed: it runs with your rights):"
    echo "  horizon-launcher native-build \"$package\" --trust-native-code"
  fi
}

main() {
  if [ $# -lt 1 ]; then
    echo "usage: scripts/port.sh path/to/Mod.jar [Library.jar ...]" >&2
    exit 2
  fi
  local one
  GIVEN=()
  for one in "$@"; do
    [ -f "$one" ] || fail "there is no file $one"
    [[ "$one" == *.jar ]] || fail "$one isn't a .jar"
    GIVEN+=("$(cd "$(dirname "$one")" && pwd)/$(basename "$one")")
  done
  JAR="${GIVEN[0]}"
  check_needs
  mkdir -p "$WORK"
  get_tools
  join_mods
  read_mod
  get_server
  read_in_neoforge
  translate
  make_package
  build_into_game
}

main "$@"
