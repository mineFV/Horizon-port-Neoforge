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
- Set.of, Set.copyOf, Map.of, Map.ofEntries and Map.copyOf iterate in the order their elements were given (using
  open-addressing index tables for O(1) lookups): the JDK's order is salted at random when the JVM starts, so no
  program can count on it;
- sorting (Arrays.sort, List.sort, Collections.sort) uses a stable bottom-up natural merge sort for objects and
  introsort/heapsort for primitives: it gives the JDK's result, as any stable sort does, but asks the comparator
  about other pairs, so a comparator that counts its calls or isn't consistent can tell;
- a sublist of List.of is an unmodifiable slice view (List.copyOf on a slice creates a compact copy, as the JDK
  does), and the views Collections' unmodifiable maps give of their entries wrap each entry on access.

Lists, queues, sets of bits, identifiers and the older classes, written anew from the specification (2026-12-29; judged against Java 21 on some 40 000 random runs): AbstractCollection, AbstractList (iterators that fail
fast, sublists that write through), AbstractSequentialList, AbstractSet, AbstractMap and its entries, AbstractQueue; LinkedList, whose elements are round a ring in an array, not in a chain of nodes that name each other
(counted references never let go of one); PriorityQueue, with the elements an iterator's removal moves behind it given at its end; Vector, Stack, StringTokenizer; BitSet, which grows as the JDK's does; UUID (fromString's oddities
included); Arrays and Collections whole, but for what needs an array of a class known only when it runs.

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
  the API allows); ListIterator is modelled across List, AbstractList, ArrayList, LinkedList, Vector,
  ImmutableCollections, CopyOnWriteArrayList, and Collections' views;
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
replacements ('?' for a surrogate without its other half, and for a character the charset lacks), and String's
byte-array constructors decode those three charsets with maximal-subpart U+FFFD replacement. UUID.nameUUIDFromBytes's
MD5 is written from RFC 1321.

A seeded Random gives the JDK's numbers (including nextGaussian via the documented Marsaglia polar method over
StrictMath.log/sqrt), and Collections.shuffle the JDK's order with it. An IdentityHashMap iterates in an order of its
own: the JDK's comes from identity hashes, which change from run to run.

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
SequencedMapView for their default sequenced views. The default SortedMap.reversed()/SortedSet.reversed() (for
non-navigable sorted collections) aren't modelled and throw UnsupportedOperationException.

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

java.util.Calendar and GregorianCalendar (2026-12-29, for who asks what day it is): one of now, in the system's zone, whose
fields are read. Not modelled: setting or adding to them, the weeks, other calendars and zones, java.util.Date.

System's properties (2026-12-29): its separators, its folders (`user.dir`, `user.home`, `java.io.tmpdir`), its user's name and
its own (`os.name`, `os.arch`), then what the program sets; those of the JVM itself (`java.*`, `sun.*`, `jdk.*`) refuse,
no JVM being there to say them; any other is unset. Not modelled: the whole of them at once, the environment.

Unicode's tables (case, categories, digits, what is cased) are the JDK's that builds the tool: build.sh runs
`tools/UnicodeTables.java`, which writes them as Rust statics (data of its Unicode version, no code), and the
tests compare with that same JDK. String's case conversions are the root locale's, the only rules the model's
Locale has (it can't make a Turkish one): the same String back when nothing changes, ß raised to SS, İ lowered to
i and a dot, and a capital sigma lowered to its final form as the JDK decides it, by word boundaries. Those are the
JDK's BreakIterator's (its legacy rules) as its isBoundary answers them, quirks included: just after a pair of
surrogates there is always one. On 600 000 texts made at random of Greek, Latin, digits, marks, punctuation,
kana, Thai and a supplementary letter, every decision was the JDK's.

A ConcurrentHashMap uses 32 striped locks for mutations and lock-free reads over volatile bucket chains (so reading
never waits on a computation of another key). Table resizes acquire all stripes in fixed ascending order after
releasing any single stripe lock. Its table sizes (matching Java 21's constructors and putAll presizing), 3/4 load
threshold, pre-64 eight-node bin expansion, resize bin-splitting, and recursive-update detection in compute/computeIfAbsent
match the JDK's observable behavior; bins remain linked lists (see HashMap). Iterators and enumerations are weakly
consistent, follow dynamic power-of-two resizes via a 30-bit fixed-point descendant cursor without revisiting scanned
buckets, and never throw ConcurrentModificationException. Bulk forEach/search/reduce operations run sequentially.

CopyOnWriteArrayList and CopyOnWriteArraySet use a volatile snapshot array with monitor-guarded copy-on-write
mutations and snapshot iterators. ConcurrentLinkedQueue and ConcurrentLinkedDeque provide monitor-guarded updates
with weakly consistent iterators. ConcurrentNavigableMap, ConcurrentSkipListMap, and ConcurrentSkipListSet use a
randomized skip list with weakly consistent key-advancing iterators, immutable entry snapshots, and write-through
bounded/descending views.

A CompletableFuture guards its outcome and LIFO listener stack with a per-future monitor and dispatches cascades
iteratively via a thread-local deque (running a stage's own dependents LIFO and splicing each completed dependent's
listeners onto the front in FIFO order, matching the JDK's exact single-thread order). Exception wrapping,
CancellationException handling, get/join/getNow, Future.State/resultNow/exceptionNow, allOf/anyOf, sync and async
stages (running on dedicated threads by default or a caller Executor), and timeouts (via a daemon
ScheduledThreadPoolExecutor) are modelled.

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

Not modelled: toArray's and Arrays.copyOf's runtime array allocation to a different array class beyond copying an
array's own class or Object[], Stream.gather and Gatherers, Collectors.groupingByConcurrent,
Collectors.toConcurrentMap, `Character.getName`/`codePointOf`/`UnicodeBlock`/`UnicodeScript`/`isEmoji*` tables,
and `System.lineSeparator()` / `System.getProperty` (system properties are not modelled; `Integer.getInteger` and
`Long.getLong` return their fallback values).

### Concurrency, locks, queues, pools, and atomics (2026-12-30)

- Runtime support (`JarRust.java`, `Library.java`): `JMonitors` tracks per-thread interrupt flags and `LockSupport`
  parking permits alongside object wait condvars (`Object.wait(long, int)` is interruptible and wakes on `notify`,
  `notifyAll`, timeout, or `Thread.interrupt()`; `Thread.sleep(long, int)` and `LockSupport.park*`/`unpark` block
  under `JRunning::away()` so cycle collection never stalls).
- `java.util.concurrent.locks`: `Lock`, `Condition`, `ReadWriteLock`, `LockSupport`, `ReentrantLock` (fair/nonfair),
  `ReentrantReadWriteLock`, and `StampedLock` (write, read, optimistic read, conversions, views).
- `java.util.concurrent`: `BlockingQueue`, `BlockingDeque`, `ArrayBlockingQueue`, `LinkedBlockingQueue`,
  `LinkedBlockingDeque`, `PriorityBlockingQueue`, `DelayQueue`, `SynchronousQueue` (fair/nonfair handoff),
  `CountDownLatch`, `CyclicBarrier`, `BrokenBarrierException`, `Semaphore`, `Exchanger`, `Phaser`,
  `ThreadPoolExecutor` (core/max pool, keep-alive, rejection handlers, shutdown/shutdownNow/awaitTermination),
  `Executors` factories (`newFixedThreadPool`, `newCachedThreadPool`, `newSingleThreadExecutor`,
  `newScheduledThreadPool`, `newSingleThreadScheduledExecutor`, `newWorkStealingPool`, `unconfigurable*`),
  `AbstractExecutorService`, `CompletionService`, `ExecutorCompletionService`, `ForkJoinPool`, `ForkJoinTask`,
  `RecursiveTask`, `RecursiveAction`, `ForkJoinWorkerThread`, and `Flow` (`SubmissionPublisher` etc.).
- `java.util.concurrent.atomic`: `AtomicIntegerArray`, `AtomicLongArray`, `AtomicReferenceArray`, `LongAdder`,
  `DoubleAdder`, `LongAccumulator`, `DoubleAccumulator`, `AtomicMarkableReference`, `AtomicStampedReference`.
  `CompletableFuture.minimalCompletionStage()` now returns a non-mutating stage rejecting completion/blocking calls
  with `UnsupportedOperationException`.

### I/O, charsets, and NIO buffers (2026-12-30)

- `java.nio.charset`: `Charset`, `StandardCharsets`, `CharsetEncoder`, `CharsetDecoder`, `CoderResult`,
  `CodingErrorAction`, and charset exceptions for `US-ASCII`, `ISO-8859-1`, `UTF-8`, `UTF-16BE`, `UTF-16LE`, and
  `UTF-16` (with BOM handling and standard aliases).
- `java.io` & `java.nio.channels`: `Reader`, `Writer`, `FilterReader`, `FilterWriter`, `BufferedReader`,
  `BufferedWriter`, `InputStreamReader`, `OutputStreamWriter`, `StringReader`, `StringWriter` (backed by
  `StringBuffer`), `CharArrayReader`, `CharArrayWriter`, `PrintWriter`, `PrintStream` (extended to arbitrary
  `OutputStream`s with `Charset` and `autoFlush`), `ByteArrayOutputStream`, `FilterInputStream`,
  `BufferedInputStream`, `BufferedOutputStream`, `DataInput`, `DataOutput`, `DataInputStream`, `DataOutputStream`,
  `SequenceInputStream`, `PushbackInputStream`, `PushbackReader`, `LineNumberReader`, `File`, `FileInputStream`,
  `FileOutputStream`, `FileReader`, `FileWriter` (backed by a streaming `std::fs::File` table in `Library.java`),
  `EOFException`, `UTFDataFormatException`, `UnsupportedEncodingException`, `InterruptedIOException`, and
  `Channels.newChannel`/`newInputStream`/`newReader`.
- `java.nio`: `ByteOrder`, full `ByteBuffer` (heap, direct-reporting heap, read-only, byte order, primitive
  accessors, `as*Buffer` views, `slice`, `duplicate`, `compact`, `mismatch`, `alignmentOffset`, `alignedSlice`),
  and `CharBuffer`, `ShortBuffer`, `IntBuffer`, `LongBuffer`, `FloatBuffer`, `DoubleBuffer` (heap and byte-buffer
  views, slices, duplicates, read-only).

### Compression (`java.util.zip`, 2026-12-30)

- `Checksum`, `CRC32`, `CRC32C` (Castagnoli), `Adler32`, `DataFormatException`, `ZipException`, `Inflater`
  (table-driven two-level Huffman decoder over a 32 KiB ring window, supporting RFC 1950/1951 stored, fixed, and
  dynamic Huffman blocks plus preset dictionaries), `Deflater` (hash-chain LZ77 with stored and fixed Huffman
  blocks), `InflaterInputStream`, `DeflaterOutputStream`, `InflaterOutputStream`, `GZIPInputStream`,
  `GZIPOutputStream`, `ZipEntry`, `ZipInputStream`, and `ZipOutputStream`.
- `Deflater`'s compression levels may emit different valid RFC 1950/1951 compressed byte streams than the JDK's
  zlib (never invalid ones; any compliant inflater including the JDK's and ours inflates them to identical bytes).

### Arbitrary-precision numbers (`java.math`, 2026-12-30)

- `RoundingMode`, `MathContext`, `BigInteger` (little-endian unsigned 32-bit limbs with 64-bit word arithmetic,
  Karatsuba multiplication above 48 limbs, Knuth Algorithm D division, Newton `sqrt`, Miller-Rabin primality,
  exact IEEE-754 `floatValue`/`doubleValue` rounding), and `BigDecimal` (full arithmetic, `divide`,
  `divideAndRemainder`, `sqrt`, `pow`, `toEngineeringString`, exact `BigDecimal(double)`).
- `BigInteger.probablePrime` and `new BigInteger(int, int, Random)` draw valid primes of the requested bit length,
  which may be a different prime than the JDK's for the same `Random` seed.

### Date and time (`java.time`, 2026-12-30)

- Full `java.time` (`Instant`, `Duration`, `Period`, `DayOfWeek`, `Month`, `Year`, `YearMonth`, `MonthDay`,
  `LocalDate`, `LocalTime`, `LocalDateTime`, `ZoneId`, `ZoneOffset`, `ZonedDateTime`, `OffsetDateTime`,
  `OffsetTime`, `Clock`), `java.time.temporal` (`ChronoField`, `ChronoUnit`, `IsoFields`, `WeekFields`,
  `JulianFields`, `ValueRange`, `TemporalQueries`, `TemporalAdjusters`), `java.time.chrono` (`IsoChronology`
  alone), `java.time.zone` (`ZoneRules`, `ZoneOffsetTransition`, `ZoneRulesException`), and `java.time.format`
  (`DateTimeFormatter`, `DateTimeFormatterBuilder`, `FormatStyle`, `TextStyle`, `ResolverStyle`, `SignStyle`,
  `DecimalStyle`, `DateTimeParseException`) for `Locale.ROOT` and English locales.
- Named zones resolve via `/usr/share/zoneinfo` TZif files (`src/horizonneo/localtime.rs`); non-ISO chronologies
  and non-ROOT/non-English localized text/styles throw `UnsupportedOperationException`.

### Text formats, utilities, security, networking, and `java.lang` (2026-12-30)

- `java.text`: `ParsePosition`, `FieldPosition`, `ParseException`, `CharacterIterator`,
  `AttributedCharacterIterator`, `Format`, `NumberFormat` (extended with `format(Object, StringBuffer, FieldPosition)`,
  `parse`, and `getPercentInstance`), `DecimalFormat` (extended for `0` integer/fraction padding patterns),
  `DateFormat`, `DateFormatSymbols`, `SimpleDateFormat`, `MessageFormat`, `ChoiceFormat` (for `Locale.ROOT` and
  English; currency subformat in `MessageFormat` throws `UnsupportedOperationException`).
- `java.util`: `Formatter` (full class supporting `%b/%h/%s/%c/%d/%o/%x/%e/%f/%g/%a/%t/%%/%n`, `BigInteger`,
  `BigDecimal`, `Formattable`, and all `IllegalFormatException` subclasses, also backing `String.format`),
  `Dictionary`, `Hashtable`, `Properties` (including `.properties` and XML `loadFromXML`/`storeToXML` +
  `InvalidPropertiesFormatException`), `Base64` (Basic, URL, MIME, wrapping streams), `HexFormat`, `Timer`,
  `TimerTask`, `SplittableRandom` (SplitMix64), `java.util.random.RandomGenerator` (implemented by `Random` and
  `SplittableRandom`; `nextGaussian()`/`nextExponential()` use Marsaglia polar / inverse-log rather than the JDK's
  Ziggurat table), `EventObject`, `EventListener`, `InputMismatchException`, `Scanner`, `Date`, `TimeZone`,
  `SimpleTimeZone`, `BitSet.valueOf(LongBuffer)`, and missing default/static methods on `Predicate`, `LongPredicate`,
  and `LongUnaryOperator`.
- `java.security`: `MessageDigest` (`MD5`, `SHA-1`, `SHA-224`, `SHA-256`, `SHA-384`, `SHA-512`),
  `MessageDigestSpi`, `GeneralSecurityException`, `NoSuchAlgorithmException`, `DigestException`, and `SecureRandom`
  (backed by `/dev/urandom` native entropy in `Library.java`).
- `java.net`: `URI` (RFC 3986 parsing, normalization, resolution, relativization, ASCII encoding),
  `URISyntaxException`, `URLEncoder`, `URLDecoder`, `MalformedURLException`, and `URL` (minimal name/spec holder).
- `java.lang`: `StringBuffer`, `Math` and `StrictMath` (complete Java 21 API including exact/floor/ceil division,
  `multiplyHigh`/`unsignedMultiplyHigh`, `fma`, `IEEEremainder`, `scalb`, `ulp`, `nextAfter`/`nextUp`/`nextDown`,
  `rint`, `copySign`, `getExponent`, `clamp`), hex float parsing in `FloatingText`, `String` (`StringBuffer` /
  `int[]` constructors, `toLowerCase()`, `toUpperCase()`, `chars()`, `codePoints()`, `contentEquals(StringBuffer)`,
  `getBytes(int, int, byte[], int)`), `StringBuilder` (`append(StringBuffer)`, `chars()`, `codePoints()`),
  `Character` (identifier/ignorable/numeric/titlecase/mirrored/ideographic/directionality methods), and
  `describeConstable()` on boxed primitives (`java.lang.constant.Constable`, `ConstantDesc`, `DynamicConstantDesc`).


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
