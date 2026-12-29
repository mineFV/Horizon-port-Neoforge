# The translator's model of Java's library

What `translate` puts in place of the classes of Java's library that a mod uses: written here, from the Java SE
API specification, never copied from a JDK. It is compiled by `build.sh` (`javac --patch-module java.base=lib`)
and translated to Rust with the mod, by the same translator; a method marked `native` is written in Rust by
`Library.java` instead. A member the model lacks is a member the translator refuses, with why.

Messages of the exceptions the model throws follow the JDK the tests run on (`test/translate/`), which compare
them with the real thing. Two are known to differ, and say so in the module: a NullPointerException has no
message (the JDK builds one from the bytecode), nor has a ClassCastException (the JDK's names class loaders).

Collections are written from how the JDK's behave, where a program can see it: a HashMap (backed by an
index-addressed Cell array, parallel next-slot indices, and power-of-two bucket heads, avoiding object cycles while
serving live Map.Entry instances directly; shared by HashSet and extended by LinkedHashMap with parallel prev/next
index arrays) iterates in the JDK's order, from the same table sizes, hash spreading, bins, growth and splits, pre-64
bin-length resizing, and computeIfAbsent, compute and merge putting a new key at the start of its bin as the JDK's
do. EnumMap uses ordinal-indexed value and presence arrays; EnumSet uses a single unified class (OrdinalSet) over a
long[] of words for any number of enum constants, both with weakly consistent iterators. What differs, and why:

- a bin of nine keys or more in a table of 64 or more is a red-black tree in the JDK, which iterates its root
  first; the model keeps it a list. The JDK's tree orders keys of no common Comparable class by their class names
  and identity hashes, which change from run to run anyway;
- Set.of, Set.copyOf, Map.of, Map.ofEntries and Map.copyOf iterate in the order their elements were given: the
  JDK's order is salted at random when the JVM starts, so no program can count on it;
- sorting (Arrays.sort, List.sort, Collections.sort) gives the JDK's result, as any stable sort does, but asks the
  comparator about other pairs: a comparator that counts its calls, or isn't consistent, can tell;
- a sublist of List.of is a copy (the JDK's is a view; neither can change), and the views Collections'
  unmodifiable maps give of their entries are new objects each time they are iterated.

Streams (Stream, IntStream, LongStream, DoubleStream, StreamSupport, Collectors and the summary statistics) chain
push-driven stage takers from the terminal operation back to the source, and run as the JDK runs a sequential
stream, where a program can see it: each element goes through every stage before the next comes in (including
mapMulti callbacks invoking downstream stages synchronously inside accept), sorted takes them all in first,
short-circuiting operations (anyMatch, findFirst, limit, takeWhile...) stop asking for more, flatMap closes each
inner stream it opens, close handlers run in registration order with later exceptions suppressed, count and toArray
of a stream whose size is known without running its stages don't run them (a peek isn't called) or ask the
generator for the array first, double sums and averages use Kahan compensation with plain-sum infinity fallback as
the JDK's do, a collection is read when the terminal operation starts, and ArrayList's and HashMap's spliterators
check modCount where the JDK's do (after each element for tryAdvance, after all for forEachRemaining). Derived
stream spliterators and iterators advance one source element at a time through the chain into a small queue,
preserving the JDK's call order, characteristics (including SUBSIZED where the source has it), and size estimates.
Primitive streams give PrimitiveIterator (OfInt, OfLong, OfDouble) and Spliterator (OfInt, OfLong, OfDouble);
Spliterators (empty, array, collection, iterator, unknown-size, primitive, iterator adapters, and
Abstract*Spliterator) split arrays, batches (unsized when the source size is unknown) and ranges, and ArrayDeque,
Random, BitSet, OptionalInt/Long/Double and Arrays provide their streams and spliterators. What differs, and why:

- a parallel stream runs one element after another: one of the runs a parallel stream allows;
- ArrayList's and HashMap's spliterators and derived stream spliterators don't split (trySplit gives null, which
  the API allows); ListIterator is modelled as an interface with the API's defaults for the game's libraries
  (fastutil's), while List.listIterator isn't modelled;
- a stream's stages have classes of the model's (getClass names them differently);
- Collectors.toUnmodifiableSet and toUnmodifiableMap keep Set.of's and Map.of's order (see above).

Elsewhere, where the model makes one of the runs the JDK allows rather than the JDK's own: a WeakReference (soft,
phantom) is never cleared by the collector (its object stays alive as long as it does), and nothing is ever put in
a ReferenceQueue; randomUUID's bits come from Rust's random keys (the JDK's from a SecureRandom); nanoTime counts
from the first time it is asked. The atomics hold the object's lock through each read-modify-write.

An ArrayDeque is laid out as the JDK's (17 slots at first, its growth, removal moving the shorter side), since its
iterators show it: they visit as many elements as there were when they started, and a null slot is a
ConcurrentModificationException.

String.getBytes encodes into UTF-8 (the default charset, as since Java 18), ISO-8859-1 and US-ASCII with the JDK's
replacements ('?' for a surrogate without its other half, and for a character the charset lacks); decoding isn't
modelled. UUID.nameUUIDFromBytes's MD5 is written from RFC 1321.

A seeded Random gives the JDK's numbers (its generator is the one its specification gives), and Collections.shuffle
the JDK's order with it. An IdentityHashMap iterates in an order of its own: the JDK's comes from identity hashes,
which change from run to run.

NumberFormat (2026-11-23, the maintainer's decision: the system's locale, as a NeoForge server on the same machine
formats): a locale's integer and number instances (DecimalFormat), their texts of a long and of a double, and their
getters, equals, hashCode and clone, observed against the JDK. Their data (affixes, grouping, fraction digits,
symbols) is the JDK's own for each locale (`tools/NumberFormats.java`, which build.sh runs: `numbers.rs`), checked
by formatting numbers both ways; a language with a country the JDK has no locale for has its language's, as it has.
Where Java 21 (NeoForge 1.21.1's) and Java 25 give other texts (20 languages whole, such as Arabic, and 12 keys,
en_FR among them: observed over every locale and every language with every ISO country), the model refuses.
A double's text is Double.toString's digits rounded half-even to the fraction digits, a 5 that is their last digit
rounded by the double's exact value (observed: 6 million values, Java 21 and 25 alike); -0 and what rounds to zero
below it keep their sign. From 1e16 up the JDK's digits aren't Double.toString's (it keeps an older algorithm's):
refused. toString is Object's, as Java 21's is (Java 25 names the locale).
The default locale is the JDK's FORMAT one, as it makes it from the environment on Linux (observed with locales
compiled by localedef under LOCPATH): every category glibc's setlocale(LC_ALL, "") sets (LC_ALL, else LC_*, else
LANG, else "C") must name an installed locale (in glibc's archive, by its name with the codeset normalized, or a
folder of /usr/lib/locale), or all are "C"; the format locale is LC_CTYPE's, each of its parts LC_MESSAGES's where
it has none (C.UTF-8 under LANG=de_DE gives en_DE). "C" and "POSIX" are en_US, C.UTF-8 English alone; @latin is the
Latin script, @euro and @valencia nothing; iw, ji and in are he, yi and id. Refused, saying why, when it can't be
told: another system than Linux, LOCPATH set, an alias, a path, another modifier, a locale whose less precise name
alone is installed (glibc would check its codeset), C.UTF-8 not installed (glibc may have it built in).
Not modelled: reading a number (NumberFormat.parse), the setters, the currency and percent instances, the symbols' object, format(Object).

Numbers read from a text (2026-12-22): Double's and Float's parseDouble, parseFloat and valueOf (the nearest value, as
Rust's own parsing gives it too; FloatingText reads the text first as Java's grammar does: white space around it, a
sign, a final d or f, NaN, Infinity), Short's and Byte's as Integer's within their range, Boolean's. Compared with the
JDK on 6 million texts made at random; the errors' messages are Java 25's (Java 21 trims the text it quotes). Refused:
hexadecimal texts of a float ("0x1p3").

A Path (2026-11-23) is the JDK's on Linux and macOS, sun.nio.fs.UnixPath, observed: its text with each run of
slashes one and no slash at the end but the root's, its names, parent, root and file name by the slashes (the empty
path one name, the root none), normalize, resolve, toAbsolutePath against the current directory, InvalidPathException
for a NUL, its order byte by byte and its hash over its bytes. Those bytes are its text in the system's charset
(LC_CTYPE's codeset, as glibc loads it): a text that isn't ASCII is followed where that charset is UTF-8, refused
where it isn't or can't be told, as another system than a Unix one is. Files: isDirectory, and createDirectories,
refused where the system refuses (the JDK's exceptions aren't made). Not modelled: the rest of Files, the file system,
subpath, startsWith, endsWith, relativize, URIs, File.

A TreeMap (and TreeSet, backed by a NavigableMap) is an index-addressed AVL tree (no reference cycles between nodes;
deleting a two-child node swaps slot links with its in-order successor). Its observable results, order, views
(subMap, headMap, tailMap, descendingMap, reversed, navigableKeySet, descendingKeySet — all views served by one
range-and-direction class), exceptions and spliterators match the JDK's; the comparator may be asked about other
pairs than the JDK's red-black tree asks. A TreeMap made from a sorted map is built one put at a time here.

A started Thread is a thread of the system's, which runs run() as its current thread; Object.wait and notify go
by the monitors' table (notify wakes every waiter: for all but one, a wake-up of their own, which Java allows). A
thread the translation didn't start gets its Thread object the first time it asks, named as the system names it.
Thread ids count from 1 for the first thread asked about (a JVM's own threads take ids of their own).

Executors' fixed pools (the single-thread one among them) start a thread for each task until they have their size,
then queue, as the JDK's; their threads are named "pool-N-thread-M". A task that throws by execute ends its thread,
and the next task gets a new one. The scheduled ones (2026-12-22, for Mekanism's HolidayManager;
ScheduledThreadPoolExecutor) run a task once it is due, by the time each is due at, then in the order they were given;
one run at a fixed rate is due a period after it was last due, one with a fixed delay that long after it ended, until it
fails or is cancelled; a thread starts for each task given until they have their size. Shut down, they still run what was
to run once and cancel what runs again and again; shut down at once, they hand back what waits, not cancelled (in the
order it was due: the JDK's order isn't checked past two). Not modelled: their policies, interrupts (cancelling a task
that runs, asking to interrupt it, refuses).

A SequencedMap's first and last entries, taken or removed, are copies that can't be set
(jdk.internal.util.NullableKeyValueHolder, "not supported"), as the JDK's defaults give them on Java 21 and 25 alike
(TreeMap's own navigable entry methods return AbstractMap.SimpleImmutableEntry, whose setValue throws with no
message, as the JDK's do). LinkedHashMap implements putFirst, putLast, reversed(), access order, removeEldestEntry,
and returns its own sequenced keySet(), values() and entrySet() views (`==` holds); LinkedHashSet implements
addFirst, addLast, getFirst, getLast, removeFirst, removeLast and reversed(). Other SequencedMap implementations use
SequencedMapView for their default sequenced views. List.reversed(), Deque.reversed(), LinkedList.reversed(), and
the default SortedMap.reversed()/SortedSet.reversed() (for non-navigable sorted collections) aren't modelled and
throw UnsupportedOperationException.

java.time (2026-11-26 and 2026-12-22, for Mekanism's holidays): Month's twelve constants and their numbers; LocalDate, a
date of the ISO calendar from its year, month and day or from the days since 1970, what it says of itself, its order,
hash, text and errors; LocalTime, a time of the day, the same, and how many of ChronoUnit's units there are until
another; ChronoUnit's constants. Now's date and time are the system's clock (to the millisecond, where the JDK's has
microseconds) in the system's time zone: the one the JDK takes on Linux (observed on Java 21 and 25), TZ's (`Area/City`,
`:Area/City`, `posix/Area/City`, `UTC`), else /etc/localtime's, its offset read in the system's zone files (TZif, RFC
8536; `src/horizonneo/localtime.rs`), whose IANA database may be of another version than the JDK's: on 591 zones,
400 instants each from 1980 to 2100 and 30 years of changes, every offset was the JDK's but Cuba's from November 2026
(2026f against the JDK's). The JDK makes a fixed offset of some other TZ and GMT of the rest: refused, as Windows is. Not
modelled: the rest of java.time (durations, zones, instants, formats, adding to a date or a time).

Unicode's tables (case, categories, digits, what is cased) are the JDK's that builds the tool: build.sh runs
`tools/UnicodeTables.java`, which writes them as Rust statics (data of its Unicode version, no code), and the
tests compare with that same JDK. String's case conversions are the root locale's, the only rules the model's
Locale has (it can't make a Turkish one): the same String back when nothing changes, ß raised to SS, İ lowered to
i and a dot, and a capital sigma lowered to its final form as the JDK decides it, by word boundaries. Those are the
JDK's BreakIterator's (its legacy rules) as its isBoundary answers them, quirks included: just after a pair of
surrogates there is always one. On 600 000 texts made at random of Greek, Latin, digits, marks, punctuation,
kana, Thai and a supplementary letter, every decision was the JDK's.

A ConcurrentHashMap is laid out as the JDK's (the tests', 25): its table's sizes (a map's size for new
ConcurrentHashMap(map), putAll one put after another), growing when the size reaches three quarters of the table,
a resize that keeps each bin's tail and puts the nodes before it in front, reversed, a bin of eight in a small
table growing it eight times, and iterators that never throw but follow a resize as the JDK's do (checked with two
resizes while one iterates). One monitor guards it all. Bins the JDK makes trees stay lists (see HashMap).

A CompletableFuture runs its dependents in the JDK's order (a stage's own, the last added first; those of a
dependent that completes in turn, before the stage's remaining ones, the first added first), wraps exceptions in
CompletionException where the JDK's does, and reports them as its join and get do. Async tasks run each on a thread
of their own: what the JDK does when its common pool has no parallelism.

java.util.regex (Pattern, Matcher, MatchResult, PatternSyntaxException) implements Java SE 21's public API with a
compiler to flat bytecode and an iterative heap-stacked backtracking VM (no recursion over the input length, so a
long text fits a Rust thread's stack): groups (numbered and named), flags and inline modifiers, regions, transparent
and anchoring bounds, hitEnd and requireEnd, lookahead and lookbehind (bounded and unbounded), atomic groups,
backreferences, character classes with nesting and intersection, POSIX and Unicode properties from `lib/`'s own
`Character`, replacements, splits (`split`, `splitWithDelimiters`, `splitAsStream`), `results()`, and the JDK's
`PatternSyntaxException` descriptions and indices. Compared with Java 21's on every pattern of one to four signs of
twenty, of five signs of eight, and on random ones (900 000 answers; what is left is below), and translated to Rust in
`test/translate/` (`Patterns`). Not modelled
(throws `UnsupportedOperationException`): `Pattern.CANON_EQ`, `\N{...}` character names, `\b{g}`, Unicode scripts
(`\p{IsLatin}`, `\p{sc=...}`) and blocks (`\p{InGreek}`, `\p{blk=...}`), binary properties absent from `lib/`'s
`Character` (`IsIdeographic`, `IsEmoji*`, `IsExtended_Pictographic`), and the `Character` predicates it lacks
(`javaMirrored`, `javaIdeographic`, `javaJavaIdentifier*`, `javaUnicodeIdentifier*`, `javaIdentifierIgnorable`).
`Matcher.appendReplacement(StringBuffer, String)` and `appendTail(StringBuffer)` are omitted (`StringBuffer` isn't
in `lib/`). What may differ: `\X` follows UAX #29's core rules from `Character.getType` and code-point ranges (CRLF,
controls, Hangul, combining marks, variation selectors, regional indicators, basic ZWJ emoji) without full
`Grapheme_Cluster_Break` or `Indic_Conjunct_Break` tables, so exotic Indic conjuncts or ZWJ sequences may differ;
`Pattern.namedGroups()` iterates in `HashMap` order rather than the JDK's salted immutable map order; when an
atomic group `(?>...)` holding a capturing group sits inside a failing repetition branch, the group's last captured
span can differ on inputs where an earlier search start also reached that branch and failed; and so can a group's that
an empty turn of a loop captures again by naming itself (`(?=(c|\1*+[^a])){1,2}`: five answers of 670 000).

String.split looks for a separator of one plain character by itself (a backslash and a sign that isn't a letter nor a
digit is one too), and has a Pattern split at any other; `matches`, `replaceFirst`, `replaceAll` and
`splitWithDelimiters` are Pattern's.

Not modelled: toArray's runtime types beyond copying an array's own class, Class.getComponentType, Stream.gather
and Gatherers, Collectors.groupingByConcurrent, Collectors.toConcurrentMap, list iterators, reversed views of lists
and deques, the other concurrent collections, interrupts, cached thread pools, CompletableFuture's Async stages,
timeouts and either stages.


A class's loader (Class.getClassLoader) is one object, the mod's, for the mod's own classes and the threads' context
(NeoForge loads the mod and runs the game's threads with one); Java's classes have none (null); another library's
or the game's class's loader isn't modelled and is refused. ServiceLoader serves the mod's own services from the
providers its jar lists (META-INF/services, as the JDK reads the files: what precedes a '#', trimmed, each once, in
order), from a table the translator writes: each made the first time an iterator reaches it, kept for the later
iterators, one whose constructor throws given as the JDK's ServiceConfigurationError and not tried again, all made
anew after reload (observed, and compared in `test/translate/`). The translator makes only the providers of the
services there may be a class object of; a service of another jar's, whose providers may be elsewhere (an addon's),
is refused. stream() and its Provider aren't modelled.

java.nio.ByteBuffer (2026-12-05) is a heap buffer (HeapByteBuffer, its class's name the JDK's): allocated or wrapping
an array, read and written at its position or at an index, duplicated and sliced, equal and compared by its remaining
bytes, with the JDK's exceptions (an index outside the limit an IndexOutOfBoundsException without a message, as JDK
25's); `test/translate/` (Buffers) compares it with the JDK. Not modelled: direct and read-only buffers, byte order,
and the getters and views of other types. NbtOps needs it: without it every class that makes one, ItemStack's saving
among them, was refused whole.

Also since 2026-12-23, compared in `test/translate/` (Odds): Object.clone (another object of the class, its fields the same; one whose
class isn't Cloneable throws), InternalError, Long.parseUnsignedLong of a part of a text, Collections.emptySortedSet and
emptyNavigableSet, DoubleConsumer.andThen, File's separators (a Linux system's), the constants of Double and Float; and a switch on an
enum or a text with a case for null, as javac 21 and 25 write it (SwitchBootstraps.enumSwitch and typeSwitch, their labels types, texts
and an enum's constants; a number's isn't translated).
