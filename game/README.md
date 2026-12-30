# The translator's stand-ins for the game

What `translate` puts in place of the game's classes (Minecraft's, NeoForge's) that a mod uses, as decided by the
maintainer on 2026-11-16 (CLAUDE.md, "Step (d)"). `lib/` models Java's library; this folder does the same for the
game, compiled with it by `build.sh` and translated with the mod by the same translator.

Where a stand-in's behaviour comes from, and nothing else:

- **Horizon's own code** (MIT), which rewrites the game in Rust: each member says which file it follows;
- the game's **public API**, as `--server` reads it from a NeoForge server's jars: names, descriptors, supertypes
  and which members a class declares. Never its code: no stand-in is written from Mojang's or NeoForge's
  bytecode or decompiled source;
- **what the game answers**, observed (decided by the maintainer, 2026-11-16): `standins --server` compiles one
  program (probe/, `GameProbe`) against the server's jars and against the stand-ins, runs both and compares what
  they print, line by line. The game's classes run as a library, with no server, world or mod. A behaviour taken
  from observation says so, and the probe calls it on inputs that pin it down (extremes included).
  On NeoForge 21.1.266 (2026-11-16): 1135 answers, all the same.

A member whose behaviour neither gives for certain is left out (a mod's call to it isn't translated), or, when the
real class declares it over one it inherits (`equals`, `hashCode`, `toString`), it is declared `native` with no Rust
behind it: the translator then refuses a call to it, rather than running the inherited one.

A stand-in declares the real class's superclass and interfaces, so that a type test gives the game's answer. With
`--server`, `translate` checks each stand-in against the real class (`Library.checkStandIns`) and leaves out one
whose supertypes differ, or that would inherit a method the real class declares.

What differs from the game, where a program can see it: nothing the probe asks (20225 answers on NeoForge
21.1.266, 2026-11-16), which includes which object each method gives back (this one or a new one, of which
class), caches (which numbers' tags are the same object), the texts of a mod's own subclasses (named and
anonymous), NBT's texts (SNBT) and orders, error messages, and the extremes where arithmetic wraps. A
NullPointerException's message isn't compared: the JVM builds it from the bytecode (lib/README.md).

What is here: positions and directions (net/minecraft/core: Vec3i, BlockPos and its MutableBlockPos, Direction
with Axis and AxisDirection) and NBT (net/minecraft/nbt: the tags of numbers, texts, lists, arrays and compounds,
and NbtUtils' positions), ids (net/minecraft/resources/ResourceLocation, with its exception), ByIdMap's continuous
maps equipment slots (net/minecraft/world/entity/EquipmentSlot, but limit), points in doubles (net/minecraft/world/phys/Vec3, and Position) and Mth's arithmetic. They cover what Mekanism calls of them, but for the members below.

The game's sine (Mth.sin and Mth.cos, 2026-11-24) and the points turned about an axis with it (Vec3's xRot, yRot,
zRot): its table, each of the 65536 entries the sine of i / 10430.378350470453 rounded to a double then a float, as
Horizon builds it (horizon_core::geometry::trig, MIT), the sine Horizon's correctly rounded one
(horizon_core::jmath::exact, MIT) in Java's arithmetic (net/minecraft/util/HorizonSine), so that the JVM and the
translation make the same table; observed equal to the game's, entry by entry (HotSpot's Math.sin, which the game
builds it with, is off by a bit of a double for a few arguments in a thousand, which a float doesn't keep). Which
entry an angle reads isn't Horizon's: 1.21.1 multiplies the float angle by 10430.378F in floats and cuts it to an
int (Minecraft 26.3, which Horizon follows, does it in doubles cut to a long), observed on the angles on either side
of every entry's edge, past the ints' range, NaN, infinities and 700 000 angles at random. A rotation widens the float
cosine and sine as Horizon's Vec3 does, observed.

Items' data components (net/minecraft/core/component, 2026-11-17): their types (those every item has, and an item's
durability), maps, patches, a stack's and an item's (from its properties), set, taken out and compared as a server does,
and written to and read from NBT for the types whose codec is a number's; other codecs are kept as objects of no
behaviour. The game's own items' components are given (HorizonRegistries.known: `dump`'s machines file, `game_ids`):
where an item of the game's has a type that isn't modelled, what lists its types says it can't; what it changes of who
has it (a sword's damage) is asked of Horizon when it is first wanted (HorizonGivenComponents, ItemAttributeModifiers.horizonRead). A map of eight types or
more iterates, in the game, in its types' identity hashes' order, which changes from run to run: here, in the order
they were set.

A stack's hash and the game's strategies (2026-12-21, observed in a server by the numbers, then by the laws they keep:
CustomMapProbe.strategies). An item's default components (DataComponentMap.Builder's map) hash as each type's identity
hash xor its value's, summed; a stack's components (PatchedDataComponentMap) as their prototype's plus, for each change,
its value's hash (its Optional's: 0 for a type taken out) times 31 to the power of one more than the low byte of its
type's identity hash, so that taking a type out leaves the hash as it was; hashItemAndComponents and
hashFluidAndComponents as 31 times (31 plus the item's or fluid's hash) plus the components' (a fluid's over the empty
map, an empty item stack's the empty map), 0 for null. The game's items whose components aren't all modelled hash their
defaults by the map's identity, as before: their stacks' hashes keep the laws among themselves only. ItemStackLinkedSet's
TYPE_AND_TAG (public, as NeoForge's access transformer makes it: the probe reads it by reflection) and NeoForge's
FluidStackLinkedSet.TYPE_AND_COMPONENTS: two stacks the same when they are one, or neither is null and
isSameItemSameComponents (isSameFluidSameComponents) says so, their counts left out; a stack's hash the one above; their
anonymous classes the game's `$1`. Not here: their sets (createTypeAndComponentsSet, fastutil's linked custom set).

Capabilities (net/neoforged/neoforge/capabilities, 2026-11-17): one for each name and kind, NeoForge's own (energy,
fluids, items; their blocks' proxyable), and their providers for blocks, block entity types and items, asked in the
order they were registered. RegisterCapabilitiesEvent is fired on the mod's bus once the mod is loaded
(HorizonBridge.capabilities); the bus (HorizonEventBus.post) gives an event to each listener of its class, a listener
given without its class having its lambda's, as NeoForge reads it. Not here: entities, a block entity found at a
position (a block capability asked without one), a block's item, cancelling an event, the @SubscribeEvent methods of
objects registered on a bus. An entity type's providers are kept (registerEntity, 2026-12-08: what a provider or a type
not given does, observed), never asked. Mekanism registers its radiation for every entity type, iterating
BuiltInRegistries.ENTITY_TYPE: the registry gives the game's types whole and in the game's order, as `dump` read them in
NeoForge (`game_ids.entity_type`, each type's builder values: HorizonRegistries.allEntityTypes), the mod's own in their
place; each of the game's is made once from them (EntityType.horizonGame), the one stood in for where there is one
(ARMOR_STAND...). Observed: the probe's server iterates the same 132 types, the same objects where there are.

Registration events (2026-12-17): the bridge fires on the mod's bus, once it is loaded, what NeoForge fires then and in
its order (HorizonBridge.capabilities, from the trace of Mekanism's loading in NeoForge): NewRegistryEvent, a
RegisterEvent for each registry of the model (BuiltInRegistries' eight in the game's order, then the mod's own, which
NewRegistryEvent recorded), the configs' loading, RegisterCapabilitiesEvent, RegisterDataMapTypesEvent (since 2026-12-22),
then ModifyDefaultComponentsEvent. The
mod's DeferredRegisters still register without RegisterEvent (HorizonRegistries makes an entry when first asked): a
listener that asks for one makes it. What a listener registers itself is made at once, a key already there refused as
the game refuses it; its supplier is asked at its registry's event only (RegisterEvent.register). An item's default
components patched (ModifyDefaultComponentsEvent.modify, Item.horizonPatchComponents) give the item a new map over the
old one, so that a stack made before keeps its old prototype and isn't the same as one made after, though they read the
same (ItemStack.isSameItemSameComponents compares the maps whole); an empty patch changes nothing. Observed
(EventProbe): the same answers in the probe's server, where NeoForge fires them for the probe as a mod. Not NeoForge's:
a ModifyDefaultComponentsEvent listener that refuses (the translation lacking what it runs: one of Mekanism's heat
items', bundle-v26) is passed by, said once for each reason, and the others run (HorizonEventBus.postPassingRefusals),
where NeoForge stops the mod's loading on a listener that throws: the items it would have patched keep their defaults.
Not here: modifyMatching and getAllItems (every item of the game isn't modelled), NeoForge's order between the game's
registries and a mod's.

The game's events (observed 2026-12-17 with a trace mod in the maintainer's NeoForge server, its bus 8.0.5:
essais/mekanism/trace-v116; modelled since 2026-12-18, HorizonEventBus): FML registers a mod's @EventBusSubscriber
classes once its constructor has run, in the order of its scan data (for Mekanism's nine, the reverse of their order in
its jar); the bridge does it there too (HorizonSubscribers, HorizonBridge.capabilities), from tables the translator
writes (JarRust.subscriberTables): each class's sides (`value`; a client's alone isn't registered on a server), its mod
(`modid`; another mod's isn't registered, and one naming none is refused: which mod FML gives it isn't observed), FML
4.0.45's defaults where a member is absent (read with javap). Whatever `bus` names, FML gives each method to the bus its
event is of: the mod's for an IModBusEvent, the game's for any other, one class to both when it listens to both (observed
2026-12-22: essais' explore SubscriberBuses; Mekanism's client classes name none and listen to the mod's). Mekanism's common setup
(FMLCommonSetupEvent, which the bridge doesn't fire) registers four objects of its own. A class's static
@SubscribeEvent methods, private ones too, are called in the order getDeclaredMethods gives, not the class file's: two
of one class on one event at one priority have no order to know, and are refused (posting passes both by). register(Class)
with instance methods, register(object) with static ones or with @SubscribeEvent methods in a supertype, and either
without any, throw an IllegalArgumentException (its texts in the trace): refused here; a target registered again, or
one equal to it, counts once; unregister takes its listeners away (a listener given alone can't be taken away here:
refused). At each priority, an event's own class's listeners come before its superclasses', each in the order
registered, addListener's among them, and a cancelled event reaches only the listeners that receive cancelled ones.

The server's ticks (2026-12-18): the bridge posts ServerTickEvent.Pre at the start of Horizon's server tick and Post
at its end (Hooks::server_tick), on NeoForge.EVENT_BUS (HorizonBridge.serverTick), a listener that refuses passed by,
named, and said once for each reason. Their server (HorizonServer, made at the first tick, then
ServerLifecycleHooks.getCurrentServer's) holds a tick rate manager whose runsNormally is whether Horizon's world runs
that tick (its own TickRateManager's, `world_running`), and a player list with no players (Horizon's players aren't
modelled: what a mod sends to the players tracking a chunk goes to none) whose view distance is Horizon's server's
("viewdistance"); the rest of the server refuses. hasTime is Horizon's (`server_has_time`, "hastime"), asked at each
call as the game's supplier is (TickProbe). Mekanism's energy cables form their networks at ServerTickEvent.Post
(TransmitterNetworkRegistry.onTick, an @EventBusSubscriber class's). LevelTickEvent (2026-12-22) is posted around each of
Horizon's level ticks (Hooks::level_tick_pre and level_tick_post, HorizonBridge.levelTick), its level the one the Java has
for them all. EntityTickEvent and ChunkTicketLevelUpdatedEvent aren't fired.

The mod's set-up and its data read (2026-12-22). After the registration events, in NeoForge's order: FMLCommonSetupEvent
and the work its listeners left (ParallelDispatchEvent.enqueueWork, DeferredWorkQueue: run in order once the event is
over, a piece that throws said and the others run), then InterModEnqueueEvent and InterModProcessEvent, whose messages
(InterModComms) can only be the mod's to itself: it runs alone. Each time Horizon's data is read (its world opens, or
/reload: Hooks::tags_updated, asked at the next server tick, HorizonBridge.dataLoaded): AddReloadListenerEvent with a new
recipe manager still empty, the recipes read into it, the listeners the mod added (a ResourceManagerReloadListener's own
method; another kind reads the data packs' files itself, which isn't modelled: said, and not run), then that manager is
the server's, the tags change, TagsUpdatedEvent is posted, and each registry's data maps are filled and told of
(DataMapsUpdatedEvent: below). Observed in a server: the order, the threads' sides, what a
recipe manager, a tag and a data map hold at each step (essais' explore Setup, Reloads and CounterData), the events' own
members and the queue's and the messages' behaviour (SetupProbe). A listener that refuses is passed by, named, and said
once for each reason. Not sent yet: RegisterTicketControllersEvent, OnDatapackSyncEvent, LevelEvent, and the server's
starting and stopping.

Data maps (2026-12-22: net/neoforged/neoforge/registries/datamaps, HorizonDataMaps). Mekanism keeps in them what its
chemicals are (a fuel's burn time, a radioactivity, a coolant's other form, the tag a crystal shows), which its Java asks
as it makes its machines: without them its electrolytic separator wasn't made. The types a mod registers
(RegisterDataMapTypesEvent) are read from its own jar's files, which the bridge gives ("data_maps": JarData): Horizon has
data maps of its own for the registries its game names, not for a mod's. A file is NeoForge's form: `values` by ids and
tags in the file's order (the last one to name a key stays), each the value itself or {"value": ..., "replace": ...} (that
one first, for a codec that takes both), then what `remove` lists taken away. Anything wrong in it (one value its codec
refuses, a name that isn't one, an id under two names, JSON not to the letter) leaves the whole file out, said as NeoForge
says it; a name the registry hasn't is left out alone, said; an unknown tag names nothing. Filled once the new tags are
bound, after TagsUpdatedEvent, each registry's then its DataMapsUpdatedEvent: for those NeoForge has files for, and those
of the mod's types with a file, right or wrong (NeoForge's order changes from run to run: here its own first). A holder's
getData, a registry's getData and getDataMap (the same map until the data is read again; nothing for a type without a
file). NeoForge's furnace fuels are given whole (`dump`'s game_ids), none before the data is first read. Observed in a
server (DataMapProbe: 43 files, right and wrong; essais' explore DataMaps, DataMapFiles, DataMapForms, DataMapEvents).
Refused: an entry with conditions, a type for a registry that isn't modelled (Mekanism's MekaSuit absorption, on damage
types: said when the data is read), NeoForge's other maps. Not here: another data pack's file over the jar's, sending
them to clients (a type's network codec is kept, not used), AdvancedDataMapType.

A registry of the mod's own is there whole once its RegisterEvent is over (2026-12-22, HorizonRegistry): its values, holders
and numbers in the order it holds them, which is that of the registers as they were attached to the bus, each one's entries as they were given; its
ids as a HashMap filled in that order gives them, its entries unchangeable; a number or a value it hasn't gives its
default's, or none (-1). Observed (DataMapProbe's `kinds` and `sorts`). Not as in the game: a value a RegisterEvent's
listener registers comes after the registers' own, wherever that listener stands. The game's own registries stay without
their whole, but for the entity types.

NeoForge's sides (2026-12-18, observed in its server: essais/mekanism/trace-v118): LogicalSide's isClient is true of
CLIENT alone, isServer of SERVER alone (TickProbe). EffectiveSide.get is the side of the thread that asks: SERVER on the
server's thread (its lifecycle and tick events, a server config's loading, its levels' ticks) and on threads made there
(a Thread, a single thread executor, which take its thread group), CLIENT anywhere else: the mod's construction and its
loading events (NewRegistryEvent, RegisterEvent, a common config's loading, FMLCommonSetupEvent,
RegisterCapabilitiesEvent, ModifyDefaultComponentsEvent, on NeoForge's loading threads), the common pool. The bridge
runs the mod's Java on one thread and says which side each of its calls stands for (HorizonBridge.side, HorizonSide):
the client's while it loads the mod, the server's while it ticks the server and the block entities. Anywhere else (the
client's own calls, such as an item's bar or tooltip; a config read; a thread the mod made, which NeoForge would put on
the server's side when made on its thread) EffectiveSide.get refuses. Mekanism asks it where a cable network has no
level yet (DynamicNetwork.isRemote, when a network is made: the server's, so it registers it), and for owners' names.

Texts (net/minecraft/network/chat, 2026-11-17): literal and translated texts, their styles (colour and formats), their
texts, equality and plain text (getString), observed; items' and blocks' names (description ids: a block's item's is
its block's, given with the game's items' components). A translation's text is the language's (Language), which holds
what was given (HorizonLanguage) and asks Horizon for any other key (2026-12-14; HorizonWorld: "text key"): its client
answers in the player's language (ClientHost::translate), for a screen's tooltip; a server's tick has no language to
ask, so there a key not given says so. Not here: hover events, the other kinds of contents (keybinds, scores,
selectors, NBT), visiting a text.
A text in the game's JSON form is written for Horizon to draw (2026-12-16; HorizonText.json, not the game's API: the
public format /tellraw takes): "text" or "translate" with "fallback" and "with", the style's colour and formats where
set, the siblings in "extra"; click and hover events aren't written.

The anvil (HorizonAnvil, AnvilMenu; StationProbe): what it makes of two things and a name is computed apart from its menu, for Horizon's own anvil asks the package of the mod's things
(HorizonBridge.anvil): they say themselves what mends them and which enchantments they take, from a book or not (observed on Mekanism's: essais' explore Enchants, BookOf).

Texts as data (2026-12-22, a machine's name: Mekanism saves one as JSON, so a machine named on an anvil threw at each
tick). ComponentSerialization's codecs (HorizonTextCodecs), by a text's structure and as its JSON in a string, and
Component.Serializer: written from what the game's give, through JsonOps and NbtOps, on texts of every kind modelled and on
65 more read, right and wrong: fields, their order, errors, partial texts, a translation's arguments (a plain text there is
its word, a number read from JSON of the least type that holds it), a colour's forms, a click event. Observed in a server
(TextCodecProbe: about 420 answers). Refused: a hover event, the contents not modelled, JSON that isn't plain (which the
game, lenient, takes).

Items' looks (2026-12-16, the maintainer's request: an energy cube's charge seen in the inventory): Item's
isBarVisible, getBarWidth, getBarColor and appendHoverText, and BlockItem's appendHoverText, refuse (the game's own bar
and lines are Horizon's, which draws them); an item of the mod's that overrides them gives its own, asked by the bridge
on the client's call (HorizonBridge.itemBar, its width kept within 0 to 13 as the game draws it, and itemTooltip, its
lines as JSON texts, with no context and the normal flag; lines added before the item's code threw are kept, and what
it threw is said). TooltipFlag (NORMAL, ADVANCED, Default's record members and asCreative) observed (TooltipProbe);
NeoForge's TooltipFlagExtension asks the client's keys, refused; Item.TooltipContext.EMPTY's answers refused.

Tags (net/minecraft/tags, 2026-11-17): TagKey (one for each), what holds a value as `dump`'s facts list it, given by the
bridge (HorizonTags): every tag holding one of the mod's values, the "c" ones and the mod's own whole, the fluids' all
(the machines file's game_ids). A value of the game's in another of the game's tags can't be answered, and says so.
Holder's members (keys, isBound, the is() of each kind, getRegisteredName, getKey), observed. A holder's tags come in
their ids' order, where the game's change from run to run.

What a tag holds in a game of Horizon's (2026-12-22) is asked of its world, whose data packs make it ("tag item c:ingots":
HorizonWorld.tag, Horizon's own order), each tag once until the data is read again; a value of the mod's that Horizon's
registry hasn't (its fluids: the package doesn't declare them yet) stays in the tags its files put it in, after the rest.
When tags change is the game's (observed in a server, essais' explore Unbound and CounterData): until the first data is
read, while the mod loads and in the first reload's listeners too, no tag holds anything; while data is read again, each
holds what it held; then what the new data puts in it, just before TagsUpdatedEvent. An ingredient of a tag asked for its
stacks too early keeps the barrier, as in the game.

Codecs (com/mojang/serialization, com/mojang/datafixers, 2026-11-18): DataFixerUpper's, built as the game builds them
(fields, lists, maps, dispatches, records of getters and their constructor, which RecordCodecBuilder runs at once as the
game does), their texts observed (a lambda's and an identity hash's parts change from run to run); DataResult,
Lifecycle and Codec.checkRange whole. Since 2026-12-05 they encode and decode, as DataFixerUpper (MIT) does: primitives,
lists, fields and optional fields, records of one to sixteen fields, xmaps and validations, alternatives and eithers,
orElse and promotePartial, units, lazy codecs, dispatches, unbounded and dispatched maps (the last since 2026-12-18:
a key that can't be read fails its value with it, so its message comes twice), a record's field whose codec another field
gives (RecordCodecBuilder.dependent, since 2026-12-22: Mekanism's sawing recipes, whose second output has a chance only
when it is there); DynamicOps' defaults, MapLike, and the list and record builders; the game's NbtOps (EndTag its empty value; lists of bytes, ints and longs as arrays, mixed kinds
as compounds wrapping each tag under ""), RegistryOps (its delegate's, but DataFixerUpper's own builders on it) and a
StringRepresentable's codec (by name). Each observed through NbtOps (CodecRunProbe, OpsProbe in a server): results,
errors' messages (joined the last first, a record's fields the last first, its writing level by level as
DataFixerUpper applies them), partial values, lifecycles, keys and texts; ListBuilder.addAll adds nothing, as
DataFixerUpper's. Not modelled: Dynamic, compressed maps (KeyCompressor), converting between ops, pairs, xor,
compound lists, simple maps, sized strings, and a field's own lifecycles. The compositions of encoders,
decoders and codecs are in HorizonCodecs (and a record's map codec in HorizonRecords, NbtOps' lists in
HorizonListCollectors): a stand-in's anonymous class would be named as one of the game's (Codec$3) whose supertypes
differ. The network's codecs (StreamCodec, ByteBufCodecs) run over buffers of values (below); the
game's codec fields (ItemStack.CODEC...) are codecs of no structure, by name, which refuse to run. Those a mod builds a
stack's own codec from run since 2026-12-18 (Mekanism's SerializerHelper writes and reads the items in a machine's slots
with one: an item's id that isn't air, a count of any size, the changed components): ResourceLocation.CODEC (read(String)'s
messages, its results stable), ItemStack.ITEM_NON_AIR_CODEC (an id's item, the registry's "Unknown registry key" when none,
air refused both ways), DataComponentPatch.CODEC (below) and ExtraCodecs' positive and non-negative ints, whose messages
are their own ("Value must be positive: 0"; Codec.intRange's had been guessed). Observed in a server through RegistryOps
and NbtOps (StackCodecProbe: 217 answers, Mekanism's record of the three among them).

The stacks' own codecs run since 2026-12-22 (Mekanism's machines and components save items and fluids with them; without
them 47 of its machines refused when made or when saved): ItemStack's CODEC, SINGLE_ITEM_CODEC, STRICT_CODEC,
STRICT_SINGLE_ITEM_CODEC, OPTIONAL_CODEC and SIMPLE_ITEM_CODEC, FluidStack's CODEC, OPTIONAL_CODEC, FLUID_NON_EMPTY_CODEC
and fixedAmountCodec, ExtraCodecs' intRange and optionalEmptyMap (nothing is an empty map, a map with entries the codec's
own). An item's count that can't be read or is out of 1 to 99 is read as 1, a fluid's amount is an error, components that
can't be read leave the stack without them beside the error; a strict codec refuses a count over the stack's most, then a
stack that both breaks and stacks. parse, parseOptional and save go through them, whatever was given to save after kept
beside the stack, and what can't be read is logged as the game logs it. Observed in a server through RegistryOps and
NbtOps (StackCodecProbe: 1,452 more answers).

JSON (com/google/gson, com/mojang/serialization/JsonOps; 2026-12-22, for the mod's recipes, which Horizon keeps as
JSON): Gson's elements as Gson 2.10.1 (Apache 2.0) has them: their texts (its escapes, NaN and Infinity as they come),
values as each type, equality and hashes (whole numbers alike whatever their type, others by their double), an
object's members in order and by name, an array's; numbers read are LazilyParsedNumber, their texts kept.
JsonParser.parseString reads plain JSON alone (HorizonJson): what Gson, lenient there, also takes (comments, bare
words, an empty text...) is refused. DataFixerUpper's JsonOps (MIT): its answers for each kind of element, null members
as none, merges, builders and errors; not its compressed maps (COMPRESSED), nor converting to other ops. Observed
against both (JsonProbe: about 1,650 answers, a record's codec run through it), and on every JSON file of Mekanism,
NeoForge and the game (4,753: the same texts and hashes). Not here: the views asMap and asList, BigDecimal's and
BigInteger's getters, and a number's value where Java reads it through a BigDecimal whose text it wouldn't take.

A registry's codecs, sets and lookups (2026-12-22, for the mod's recipes): Registry.byNameCodec and holderByNameCodec,
RegistryFixedCodec, HolderSetCodec ("#tag", a list, one element alone; NeoForge's own kinds of sets refused),
RegistryCodecs.homogeneousList, HolderSet's two kinds (a tag's, whose holders are what the tag holds when asked, and a
listed one's), a registry's lookup (what lists the whole of it refuses), DataComponentPredicate (written in the listed
order, where the game's changes from run to run), and NeoForgeExtraCodecs' (aliased fields, a default always written,
withAlternative, dispatchMapOrElse, xor): their results, errors, partial values and texts observed (RegistryCodecProbe,
ExtraCodecProbe). The registries a level, a server and what is saved are given are one object (HorizonAccess), as the
game's are the same: the ones modelled and the mod's own; a data pack's (biomes, enchantments, damage types) refuse.

Ingredients (2026-12-22): the game's Ingredient as NeoForge has it (items, tags, a list of them; its stacks, one of each
alike but for their count, the same array each time; the barrier named "Empty Tag: ..." for a tag with nothing in it),
NeoForge's compound, difference, intersection and component ones, SizedIngredient, a mod's own kinds
(ICustomIngredient, IngredientType), and the same for fluids (FluidIngredient and its kinds, SizedFluidIngredient): what
each takes, how it is read and written, its errors, equality and texts, observed in a server (IngredientProbe). Not here:
an ingredient's stacking ids (the recipe book's), sending one over the network.

Recipes (2026-12-22): the mod's own types' and the game's smelting (which Mekanism's smelter takes over), from Horizon's
data: the package registers the mod's serializers raw, so that Horizon keeps their files as JSON, and the bridge asks for
a type's ("recipes mekanism:crushing": HorizonWorld.recipes) each time the data is read; the mod's own serializers read
them (HorizonRecipes, through RegistryOps over JsonOps, as the game does). One that can't be read is left out and logged
as the game logs it; the files a load condition refuses aren't among them. Their order is the game's: that of a HashMap of
every recipe file's id put in it sorted, whose size depends on how many files there are, those the conditions leave out
too (JarData counts the mod's in its jar, the game's are 1.21.1's 1,290): observed on Mekanism's 3,505 files. RecipeManager's
getRecipeFor (the first that matches; nothing for an empty input), getAllRecipesFor (a new list of the same holders) and
byKey, Recipe's defaults, SmeltingRecipe and its serializer, a mod's own RecipeType: observed in a server with recipes of
the probe's (RecipeProbe). Horizon has Minecraft 26.3's data, so its smelting files are read as 1.21.1 writes them (an
ingredient there is "id", "#tag" or a list of them, a result may be an id alone): all 70 of 1.21.1's compare the same,
but for what 26.3 added. The items 26.3 has and 1.21.1 hasn't are asked of Horizon's world when its data is read (their
block, burn time and components: HorizonRegistries.newItem), so that a recipe naming one can be read. The game's other
types (crafting, blasting, stonecutting...) refuse, and so does a mod's recipe of the game's crafting type.

Items' components and a block entity's (2026-12-05): a stack's changed components are written and read by their types'
codecs (HorizonComponentCodecs; DataComponentPatch.CODEC since 2026-12-18, a dispatched map of "id" or "!id" keys whose
errors say "No component with type: '...'" or "'...' is not a persistent component"), through RegistryOps over NbtOps as
the game saves a stack: the game's four number
types by their ranges, a mod's own types by the codecs it gave them (Mekanism's energy, side configuration...); several
errors' messages in the patch's order (DataFixerUpper's record builder on RegistryOps), what can't be read left out, a
value's partial one taken. Since 2026-12-22 the game's others too, so that an item goes through a machine as it came:
its names and its lore's lines (texts: above), its rarity, whether it resists fire; its enchantments, attribute modifiers
and tool, whose classes hold the data they were read from and refuse what they say of them; and any other component of the
game's, kept as data and written back as they were (HorizonCarried), equal when the data are. Observed in a server
(TextCodecProbe: thirteen components saved, read back, compared). Horizon's stacks are Minecraft 26.3's, which the bridge
says (HorizonComponentCodecs.later): a text there is NBT by its structure, where 1.21.1 saves its JSON in a string, and a
component 1.21.1 hasn't is kept too; a text that says more than this model reads (a click, as 26.3 writes it) keeps its
data beside what is read of it (HorizonCarriedText). So a stack the mod's Java saves in its own data has 26.3's form.
A block entity is given a stack's components as BlockItem.place gives them
(applyComponentsFromItemStack: applyImplicitComponents asks through DataComponentInput, NeoForge's getters by a type's
holder included, and the block entity holds the patch's values it didn't ask for), and saves and reads those it holds
by their codecs ("components"; none written when one can't be). All observed in a server with component types and a
block entity of the probe's (ComponentProbe.own, BlockItemProbe.applied). HorizonBridge.applyStack gives a block placed
in Horizon its stack, before its first tick. Guava's ImmutableMap (copyOf, of; Mekanism's side configuration reads
its maps into one): in its entries' order, refusing null and changes, equal to any map of the same entries, observed
against Guava 32 (GuavaProbe); one class of the model's for every size, its views unmodifiable ones. ImmutableSet (2026-12-22: of,
copyOf, its builder; in the order its elements first came, one class of the model's here too) and Iterables.concat of two,
observed the same way.

A mod's config (net/neoforged/neoforge/common/ModConfigSpec, 2026-11-18, decision 3): its values by path, read as
NeoForge reads them (before loading, an error; once read, the same value until the cache is cleared, set or not), each
its default once the bridge loads the configs the mod registered (ModConfigEvent.Loading fired for each, in their
order). Its file, `config/<modid>-<kind>.toml`, is NeoForge's (HorizonConfigToml: a new one's text as NeoForge
writes it, read and corrected as it reads it, a number out of range its nearest end, a list its valid elements):
Horizon writes the new file, reads it and hands its text over, again when it changes (API 397). A config the mod's own code
saves (ModConfigSpec.save) is written there again with its values as they are now, as NeoForge writes it (observed).

fastutil (it/unimi/dsi/fastutil, 2026-11-18, decision 5): ObjectOpenHashSet and Object2ObjectOpenHashMap, their open
hash tables as fastutil's (each key at its mixed hash or the next free slot, removals shifting back, growing and
shrinking at its load factor), gone through from the last slot to the first, the null key first, and a removal while
iterating as fastutil's; their texts, hashes, views and Object2ObjectMap's defaults. Observed against fastutil itself.
The same for chars (CharOpenHashSet, and Char2ObjectArrayMap's array) and longs (LongOpenHashSet,
Long2ObjectOpenHashMap, the key 0 kept apart as fastutil keeps it), and for keys by identity (Reference2ObjectOpenHashMap,
2026-11-24: ==, and System.identityHashCode where the object map takes hashCode). Identity hashes change from run to
run, and a translated program's are its own: the probe observes the map by identity against the object map on keys
whose hash is their identity's (same texts, orders, hashes, removals while iterating), and by what no hash decides.

IntArrayList (2026-11-24): fastutil's list of ints and what it is made of (AbstractIntList, AbstractIntCollection,
IntList, IntCollection, IntIterable, IntStack, their iterators and spliterator, Stack, BidirectionalIterator), as a
List of Integers too: its array growing by half (a list made without a capacity starts at 10, fastutil's two empty
arrays told apart), errors and their texts, boxed methods (an Object that isn't an Integer is a ClassCastException,
null is in no list), its list iterator (fastutil 8.5.12's back(n), which measures how far it may go from the end:
at the end it goes back to the start and says 0, near the start it goes before it), its late-binding spliterator
splitting in halves, texts, hashes, equality and order with any list, stable sorts. Observed against fastutil, with
the JDK's own ListIterator, PrimitiveIterator and Spliterator.OfInt, which the model now has too (lib/README.md).
What differs: a part of a list as a view (subList) refuses but for the whole list (which fastutil gives as the list
itself); sorting with a comparator gives fastutil's result (any stable sort does, for a consistent comparator), but
not its pairs compared, and a comparator that throws leaves the list as it was; a subclass's clone refuses; fastutil's
own AbstractIntList's iterator, for a list of a mod's that extends it, isn't fastutil's class. Not here: the elements
in bulk (getElements, setElements...), IntComparator, IntConsumer and IntPredicate of fastutil's, replaceAll and
unstableSort of its own, other kinds of lists.

DoubleArrayList (2026-12-17): fastutil's list of doubles and what it is made of (AbstractDoubleList,
AbstractDoubleCollection, DoubleList, DoubleCollection, DoubleIterable, DoubleStack, DoubleArrays, their iterators),
made as IntArrayList's (above), for Mekanism's heat items (HeatCapacitorsBuilder: their default components' listener
refused without it, bundle-v26). A double is found (contains, indexOf, rem) by its bits (Double.doubleToLongBits: -0.0
isn't 0.0, a NaN is any NaN), two lists of doubles are equal when their doubles are == (0.0 is -0.0, a NaN equals
nothing), a list's hash adds each double's raw bits' halves xored (HashCommon.double2int: a NaN's own bits), the order
is Double.compare's. Observed against fastutil (DoubleListProbe): growing and capacities, index errors and their texts,
boxed methods, the odd doubles (zeros, NaNs, a subnormal, infinity), the list iterator, bulk methods, texts. What
differs: as IntArrayList's, and a spliterator (so a stream) and sorting refuse. Not here: DoubleArrayList's clone and
wrap, the elements in bulk, other kinds of collections of doubles.

Object2ObjectArrayMap (2026-11-24): keys and values in two arrays (protected, as fastutil's: a mod's subclass reads
them, Mekanism's CustomObjectToObjectArrayMap), in the order they were put, a key looked for from the last one back,
the arrays doubling when full, a removal (from the map, a view or an iterator) moving the following ones down; its
views made once, the fast iterator's entry reused; fastutil's empty set (ObjectSets.emptySet: equal to any empty set,
changes refused) and empty iterator. Observed against fastutil, the arrays' growth through a subclass. A subclass's
clone refuses (Object.clone of an object isn't translated); the views' spliterators are Java's defaults (their
characteristics aren't fastutil's).

Object2BooleanOpenHashMap (2026-12-18, Mekanism's chunks whose tickets changed): Object2ObjectOpenHashMap's open table
with a boolean beside each key, the same orders, growth, shrinking and removals while iterating, its default return
value, getOrDefault, putIfAbsent, remove and replace of a pair, computeIfAbsent with a Predicate (none put when it
throws), its entries (fastutil's MapEntry, a pair too; the fast iterator's one reused), keys, text and hash; and
Object2BooleanMaps.fastIterator (a map's fast iterator where its entry set has one, its plain one otherwise). Observed
against fastutil (FastutilProbe). Refusing: the boxed methods (get, put, remove, getOrDefault, containsValue of a
Boolean, the entries' getValue), the values as a collection, putAll, the other computes and merge; clone isn't here.

IntOpenHashSet and Int2ObjectArrayMap (2026-11-25), with IntSet, AbstractIntSet and Int2ObjectMap's family: the long set's
open table and the object array map's arrays for ints (0 kept apart in the set), their orders, removals while
iterating, views, texts, hashes and errors, observed against fastutil.

Reference2ObjectArrayMap (2026-11-25): Object2ObjectArrayMap's arrays with its keys found by identity (an equal text is
another key), its key set one by identity, its entries AbstractReference2ObjectMap's (their text `key->value`), observed
against fastutil. The game's DataComponentPatch holds one.

Long2ObjectArrayMap (2026-12-22, the chunks Mekanism's teleporter looks at while it searches its frame): the int array
map's arrays for longs, observed against fastutil on the same questions and on keys past the ints.

Int2ObjectOpenHashMap (2026-12-19, the items a logistical transporter carries and those it must tell its clients of):
the long map's open table for ints (0 kept apart), its orders, growth, shrinking, removals while iterating, views,
texts and hashes; a map made from another map; Int2ObjectMaps.fastIterator (an entry set's fast iterator where it has
one) and IntObjectPair. Observed against fastutil (FastutilProbe.intMaps).

Long2ReferenceRBTreeMap (2026-12-19, LogisticalTransporterBase's cache of fallback handlers, which it uses through
computeIfAbsent and clear alone), with Long2ReferenceSortedMap, Long2ReferenceMap, Long2ReferenceFunction and their
abstract classes: put, get (boxed too), remove, containsKey, getOrDefault, the default return value, computeIfAbsent with
a Long2ReferenceFunction (a value the function gives as null is put, and asked again it isn't called) or a LongFunction,
size, isEmpty and clear, observed against fastutil (FastutilProbe.longReferenceTree). What the tree's order decides (its
first and last keys, entries, keys, values, comparator) and its equality, hash and text refuse.

LongArrayList (2026-12-20, Mekanism's logistical transporters keep their paths in one: TransporterPathfinder,
TransporterStack): fastutil's list of longs and what it is made of (AbstractLongList, LongList, LongStack, LongArrays,
LongBidirectionalIterator, LongListIterator), made as DoubleArrayList's (above), a long found and compared by ==, the
hash HashCommon.long2int's (Long.hashCode's), the order Long.compare's; and LongLists.unmodifiable (with LongCollections'
unmodifiable collection, LongLists' list and its random access kind, LongIterators' unmodifiable iterators): what it is
given answers, a change refuses (an UnsupportedOperationException without a message), its text, hash and equality the
list's, its sub lists unmodifiable. LongCollection gains toArray(long[]) and removeIf (by a LongPredicate, or by a
Predicate of boxes), and AbstractLongCollection's toLongArray of nothing is LongArrays.EMPTY_ARRAY, as fastutil's.
Observed against fastutil (LongListProbe): growing and capacities, index errors and their texts, boxed methods, the
longs' extremes, the list iterator, bulk methods, texts, the unmodifiable list. What differs: as DoubleArrayList's. Not
here: clone and wrap, the elements in bulk, other kinds of collections of longs.

Long2DoubleOpenHashMap and Long2LongOpenHashMap (2026-12-20, the transporters' path finder's scores and steps), with their
maps, functions and abstract classes: put, get (boxed too), remove, containsKey, getOrDefault, putIfAbsent, the default
return value, size, isEmpty and clear, and a map made with an expected size (a negative one refused with fastutil's
text), none of which depends on fastutil's open table: the values are kept in a HashMap, and what goes through the
entries in the table's order (entries, keys, values, a value looked for, the hash, equality and text, a copy) refuses.
Observed against fastutil (PrimitiveMapsProbe).

Int2IntLinkedOpenHashMap (2026-12-20, the slots of a stack a transporter takes from an inventory: HandlerTransitRequest),
with Int2IntSortedMap, Int2IntMap (its Entry and FastEntrySet), Int2IntFunction, their abstract classes and
Int2IntMaps.fastIterator: its keys in the order they were first put (put again, a key keeps its place; removed and put
again, it goes last), as the linked map keeps them, held in a LinkedHashMap; put, get (boxed too), remove, containsKey,
containsValue, getOrDefault, putIfAbsent, the default return value, size, isEmpty and clear; its entries (the fast
iterator's one reused, a value set through an entry, a removal through an iterator, their texts `k=>v` and hashes), its
hash and text; its comparator null. Observed against fastutil (PrimitiveMapsProbe). Refusing: its keys and values as
collections, its first and last keys and its parts, putAll, its entries' contains and remove, a copy, its equality.

IntArraySet (2026-12-20, Mekanism's factories keep their recipes' error types in one: TileEntityFactory's ErrorTracker,
and the Formulaic Assemblicator its slots), as fastutil 8.5.12 writes it: its ints in an array in the order they came,
found from the last one back, a removal moving the ones after it down, the array doubling when full (two when empty);
its iterator, which removes through the set and skips; its arrays, made from arrays, collections and sets (a size past
the array refused with fastutil's text); of's duplicates refused, two elements with its own text ("Duplicate element:
1"), more with IntOpenHashSet.of's ("Duplicate element 1"), the first one equal to an element before it named; a copy
whose array is as long as the original's. Observed against fastutil (IntArraySetProbe). Refusing: its spliterator, a
subclass's copy (fastutil copies the object as Object.clone does). Not here: its serialization.

ObjectArraySet (2026-12-22, a cached recipe's tracker keeps its errors in one: Mekanism's CachedRecipe.OperationTracker,
so every machine working on a recipe), as fastutil 8.5.12 writes it: IntArraySet's array with objects compared with equals,
nulls among them; made from arrays, collections and sets, `of` refusing duplicates and `ofUnchecked` keeping them; its
iterator, which removes and skips, and its spliterator, which goes as far as the set does until it is split; a copy. And
ReferenceOpenHashSet, made empty until then: the object set's open hash table with its elements by identity (==,
System.identityHashCode), its growth, removals (while iterating too), trims and copies, its order the object set's for the
same hashes. Both observed against fastutil (ObjectSetsProbe), the second beside an object set of keys whose hash is their
identity's, since identity hashes change from run to run: no order of one is the same twice, in the game either. Refusing:
a copy of a subclass of the first. Not here: their serialization, the second's collectors.

ByteConsumer (2026-12-20, how Mekanism reads a transmitter's saved bytes, its connections and acceptors:
NBTUtils.setByteIfPresent; without it, no transmitter could be remade from its save, so none survived a world's
reload): a Consumer of bytes and an IntConsumer, a Byte unboxed, an int outside a byte's range refused with fastutil's
text ("128 can't be represented as byte (out of range)", SafeMath.safeIntToByte's), andThen by a ByteConsumer, an
IntConsumer (a ByteConsumer as itself, another seeing the byte widened) or a Consumer of Bytes, null refused. Observed
against fastutil (ValueProbe). The model's IntConsumer gains andThen for it, as Java's.

Object2ObjectOpenCustomHashMap and Hash.Strategy (2026-12-21, Mekanism's recipe caches key their inputs by the game's
strategies, ComponentSensitiveInputCache, and a slot gathers the fluids its item holds in one, IFluidHandlerSlot): the
open hash table of Object2ObjectOpenHashMap, its keys hashed and compared by a strategy as fastutil 8.5.12 writes it,
every call in the same order (the null key's slot holds any key the strategy finds equal to null; a key looked for is
the strategy's first argument, a key in the table its second, but for an entry set's remove; remove(key, value) goes on
past a key whose value differs, an entry set's remove only further on than the key's own slot; an entry's hash asks
the strategy even for the null key); its views, entries and iterators, removals while iterating (wrapping past the
table's end) included; growing, shrinking, trim, copies, its constructors' errors. Observed against fastutil with a
strategy that writes down each call it is asked (CustomMapProbe, the calls compared whole). Refusing: a subclass's copy.
Not here: its serialization.

Int2ObjectRBTreeMap (2026-12-21, Mekanism's multiblocks keep the planes of their structure in one: Structure,
StructureHelper), with Int2ObjectSortedMap, AbstractInt2ObjectSortedMap, IntSortedSet, IntComparator: fastutil's sorted
map of ints in their natural order. fastutil threads a red-black tree, each node linked to the next and the one before;
here the nodes are in a list sorted by key, linked the same way, which shows nowhere: what each method gives back, its
entries (its nodes: set in place, kept while others go), its first and last keys, its entry set and its iterators from a
key, both ways, removing through them. Observed against fastutil (SortedMapProbe). Refusing: a comparator, its keys and
values as views, its parts (headMap, tailMap, subMap, the entries' own). Not here: its constructors from another map or
arrays, its clone.

ObjectLinkedOpenHashSet (2026-12-21, the fluidic plenisher keeps the places it goes through in one) and
Object2IntLinkedOpenHashMap (the digital miner's ores): the open hash table of ObjectOpenHashSet, each slot linked to
the one filled before and after it in a long, as fastutil 8.5.12 writes them: the order of the additions kept through
removals (the slots shifted back, their links with them), through growing and shrinking tables, both ways, from an
element (one not there refused with fastutil's text), removals through the iterators; the null key in its slot past the
table. The map has a second array of ints, its entries (fastutil's MapEntry, an ObjectIntPair too: the table's own slot,
the fast iterator's one reused), addTo, the computes and merges, putIfAbsent, remove and replace of a pair, its hash (a
map that holds itself keeps the hash of the entry before it), text and equality; its entry set's contains and remove
don't look a key up the same way, and neither do they here. Observed against fastutil on chosen cases (equal hashes, a
table's end) and thousands of random operations (LinkedSetProbe, Object2IntProbe). With them the Object2Int family:
Object2IntMap's defaults, its sorted map, its abstract classes, Object2IntMaps, Object2IntSortedMaps and
Object2IntFunctions' empty and unmodifiable ones (the miner copies an unmodifiable view of the empty map), and the views
they are made of (ObjectSets', ObjectSortedSets', ObjectCollections' and ObjectIterators' unmodifiable ones: a change
refused without a message). Refusing: the map's keys and values as views, a subclass's clone, spliterators, the values of
the empty map and of a view (fastutil's IntSets and IntCollections). Not here: their constructors from arrays, `of`, the
collectors, their moves to the first or last place, trim, singletons, synchronized views.

The open hash maps' and sets' clones keep their smallest table (2026-12-21: the size below which a removal no longer
shrinks it is the original's, as Object.clone keeps it, not the clone's own), observed (LinkedSetProbe, "open set
clone"). Long2ObjectMaps.emptyMap: what it gives, what it refuses, its equality, observed (SortedMapProbe); its keys
(LongSets' empty set) refuse.

Its other collections (other primitive keys, other linked and sorted ones) aren't here yet.

Random numbers (net/minecraft/util/RandomSource, net/minecraft/world/level/levelgen, 2026-11-22): the Java generator
(LegacyRandomSource, BitRandomSource's draws), after Horizon's `horizon_core::random`, and RandomSource.create's
seed from a shared counter and the clock (RandomSupport.generateUniqueSeed), after Horizon's
`horizon-client-render/src/random_source.rs`. Observed: which class each gives, the numbers drawn on seeds and bounds
chosen to pin them down, the errors and that an error draws nothing, forks and reseeding. nextGaussian refuses (it
needs Java's Math.log to the last bit). Not here: forkPositional, the thread-safe and thread-local generators,
Xoroshiro, WorldgenRandom.

Chunks (net/minecraft/world/level/chunk, 2026-11-22): whether a level has a chunk loaded (hasChunk), asked of Horizon's
world, which answers the game's hasChunk with the chunks it holds (`game/raids.rs`); ChunkStatus.FULL, its name, text
and index observed in a server; a level's getChunk null for a whole chunk not loaded and not made, as the game gives
it (observed in a server). Since 2026-12-10 a loaded one is an object (LevelChunk: its level and position, the same
object asked again, observed in a server), which Mekanism marks to be saved each time a machine changes
(WorldUtils.markChunkDirty): saving it is Horizon's world's, so marking it does nothing more here, and whether it is
to be saved (which the game's answers from the chunk's past) refuses; what it holds is Horizon's (its blocks and
heights refuse). Since 2026-12-18 a loaded chunk gives the block entity at one of its positions (getBlockEntity, which
Mekanism's cables ask through BlockGetter with a MutableBlockPos when they find their network): the level's own object
there, and none for a position in another chunk though one is there, outside the build height, where there is none, and
for null (observed in a server, `essais/mekanism/trace-v118`); one marked removed while its block stays (the game's
chunk gives none, and its level makes another) refuses. One unloaded and loaded again is the same object here. Making a chunk, or asking another
status, refuses. A block's stack for a player's pick (getCloneItemStack: a new
stack of its item; NeoForge's, with a hit and a player, running the block's own) and a state's handleNeighborChanged
(its block's neighborChanged, which does nothing unless the block says otherwise), observed in a server with blocks
of the probe's that record what they are given: code that asks whether a chunk is loaded reaches them, and while one
was missing every maker of a block or a state dropped.

The game's folders (net/neoforged/fml/loading/FMLPaths, 2026-11-23): under the one the server runs in, as Horizon's
game folder is by default: GAMEDIR the current directory, MODSDIR, CONFIGDIR and FMLCONFIG under it, and
getOrCreateGameRelativePath making a folder there, observed in a server. DimensionType's height limits (MAX_Y, MIN_Y
and the others), observed in a server.

A level's dimension type, day time, weather and sky (2026-12-22, Mekanism's solar neutron activator, its teleporter) are
Horizon's answers for the level the block entity ticks in (HorizonWorld: "dimensiontype", "daytime", "weather",
"skydarken", "cansee x y z"; LevelRef::dimension_type, day_time, weather with is_raining and is_thundering,
get_sky_darken and can_see_sky). The dimension type is one object for each (Level.dimensionType gives the same one each
time, observed), holding what Horizon says of it; the rest refuses (ultra warm, natural, beds, its effects, a fixed time
that isn't the game's own Nether's or End's, comparing two, its text and hash). Its time of day is 1.21.1's: found from
the game's answers alone, (2 d + 1/2 - cos(pi d) / 2) / 3 with d the part of the day gone since noon, the sum made a
float before it is divided, gives each tick of a day and thousands of other longs bit for bit (SkyProbe, on the game's
three dimension types from the server's registry); LevelTimeAccess.getTimeOfDay is that of the level's day time whatever
the partial tick (observed). The rain's and thunder's levels are asked for a tick's end alone (partial tick 1, as
Mekanism does): Horizon says no other. BlockAndTintGetter.canSeeSky is Horizon's where it has a sky light to read, else
what the game was seen to give in a server: never in a dimension without a sky light, always in a chunk that isn't
loaded and above the world; below a loaded world's bottom refuses. Not the same: how much the sky is darkened is
Horizon's own, which follows 26.3's day (1.21.1's was seen to go 0 until tick 12000, then 3, 6, 9 and 11 by 14000, back
from 22000), so the ticks at which a machine finds the sky dark enough or not may be a few from NeoForge's.
A position above or below the world is void air for a level and air for its chunk (LevelChunk.getBlockState, which takes a
position of another chunk by its place in its own), and a state is a holder's block when the holder's value is, the
holder being asked nothing else (LightProbe): observed.

NeoForge's common tags (net/neoforged/neoforge/common/Tags, 2026-11-23): the keys of those a mod names (Mekanism's:
ores and three of them, two fluids' and one entity types'), their ids and registries observed in a server, each the one
key for its id. Not DamageTypes, whose type isn't modelled.

Guava (com/google/common/collect, Guava 32.1.2, the one the server runs; its installer's Guava 20 beside it under
libraries/ isn't loaded, though the probe ran on it until 2026-11-23): ImmutableList and its builder (2026-11-20, its
builder Guava 32's since: several elements checked before any is added); Table
(2026-11-23): HashBasedTable, rows and columns in the order they came, a row gone with its last cell, null keys and
values refused and asked of with null answering nothing, its views (cellSet, values) made once and removing through
their iterators, its cells (Tables.immutableCell), texts, equality and hash. Observed against Guava itself; each
class has Guava's name, supertypes and declared methods (AbstractTable, StandardTable, their views, TransformedIterator),
as the check against the server's classes asks. A row's view refuses; Tables' other tables aren't here.
HashMultimap (2026-12-18, Mekanism's transmitters by chunk): its keys in a HashMap of 16 bins at first, each key's values
in a HashSet of 4, so that keys and values are gone through in Guava's orders, as they grow too (observed: the tables'
sizes show in the orders of chosen hashes); null keys and values taken, a pair put twice kept once, a key gone with its
last value, its size the pairs', clear emptying each key's values; a key's values (get) read through as Guava's view
reads them (HorizonMultimapValues: the key's values while it has any, so values put afterwards show), their text,
equality and hash the values'; its text the map's. Since 2026-12-24 (Mekanism's QIO files its items by tag in two of them)
its views too, which change it: its keys, all its values, its pairs, a key's values added to and taken from, removeAll, its
equality and hash. Observed against Guava 32 (GuavaProbe: hundreds of random changes through each view). Refusing: its keys as a
multiset, replaceValues, and a LinkedHashMultimap's values and pairs all together, whose order is that of the pairs.

Particles (net/minecraft/core/particles, 2026-11-23): the kinds a mod names (Mekanism's: smoke, portal and redstone's
dust), one object each, whether they ignore the particle limit, dust's color and its scale clamped between its bounds,
observed in a server. Not their codecs, nor the particle registry.

Blocks' sounds and stats (2026-11-23): the sound types a mod names (Mekanism's: sand, grass, deepslate), their volume,
pitch and sounds (SoundEvents': ids, ranges, one object each), Properties.sound kept, and the custom stats' ids
(opening a chest, a barrel), observed in a server. Properties.ofLegacyCopy: a copy of a block's properties, whose
states answer as the block's do (observed with the probe's blocks); a copy of a block of the game's (but air) isn't
known either, and its states refuse.

Voxel shapes (net/minecraft/world/phys/shapes, 2026-11-23): VoxelShape, ArrayVoxelShape and CubeVoxelShape (the class
a shape is of, the game's), Shapes' empty shape and block, boxes made shapes (thin ones nothing, those on a grid of
up to 1/8 a cube's, the others an array shape), joins by any BooleanOp with the game's merged boundaries, optimize,
or, joinIsNotEmpty, moving, min, max, bounds, the greedy boxes forAllBoxes and toAabbs give, and Block.box; Rotation
(composed, turning a direction or an index). After Horizon's horizon_core::geometry::shape (MIT, tested against
vanilla there), observed against the game on 1351 shapes and joins (980 joins of 14 shapes by five operations, 300
unions drawn at random and turned as Mekanism turns its blocks' shapes). getFaceShape and clip refuse; the edges,
collide and the faces' occlusion aren't here; a state's shapes asked with a CollisionContext (a type) refuse, as
its others do. WorldGenerationContext refuses: Horizon generates the world.

Registering by a function of the value's id (2026-11-23): DeferredRegister.register(String, Function), which its
register by a supplier hands on to (a subclass overriding it sees that, as Mekanism's registers do), the function
given the value's id when the value is made, a name given twice refused; observed in a server.

Lists and model keys (2026-11-23): NonNullList, a list that refuses null where it is given a value, made empty, with
a capacity, of a size filled with a default, on the elements given (their own array) or as a copy that can't be
changed, clear putting the default back; NeoForge's ModelProperty, a predicate (true of everything when made without
one). Observed, as a library and in a server.

Bows (2026-11-23): BowItem and ProjectileWeaponItem as items made from their properties, their constructors adding
nothing to them (observed in a server: a bow's components are a plain item's with the same properties). Using them
(drawing, shooting) isn't here.

The game's enchantments' keys and recipe types (2026-11-24): Enchantments' 42 keys (each its field's name in lower case,
observed); RecipeType's seven, each an object of the game's anonymous class whose text is its name, held by
BuiltInRegistries.RECIPE_TYPE under the game's namespace (observed in a server: their ids, keys, and none for a kind
not registered). Enchantments themselves (the game's data) aren't here, nor recipes.

A block's destroy progress (2026-11-24): a state's getDestroyProgress is its block's, given this state (observed with a
block of the probe's); the game's own refuses, a player's mining being Horizon's. JOML's quaternions aren't modelled:
turning a Vector3f by one refuses (only a client's renderers do it in Mekanism), and Quaternionfc is a type alone.

Chunk positions (net/minecraft/world/level/ChunkPos, 2026-11-24): packed in a long (x in the low 32 bits) and a block
position's chunk (its coordinates shifted by 4), as Horizon's horizon_core::position::ChunkPos (MIT); their hash, text,
bounds, regions, distances and INVALID_CHUNK_POS observed on coordinates at the ints' bounds and 20 000 pairs at random.
What an interaction came to (InteractionResult), a two-block block's halves (DoubleBlockHalf) and a bed's parts
(BedPart), with BlockStateProperties' OPEN, DOUBLE_BLOCK_HALF and BED_PART (in a server: it needs the game's
registries), fastutil's BooleanConsumer: observed. The game's items a mod names, given from `dump`'s facts as the others
(the totem, bucket, furnace, fire charge, crafting table, cobblestone): their ids and the registry's objects observed in a
server, their classes not the game's (a plain item, or a block's).
Its sound categories (SoundSource: each one's name, ordinal and lookup), what using an item on a block came to
(ItemInteractionResult: its InteractionResult, whether it consumes the action, sidedSuccess) and what an interaction gives
back (InteractionResultHolder's factories): observed (InteractionProbe, 2026-12-04). A level's random generator
(`Level.random`, `getRandom`): "made by RandomSource.create()", as Horizon's own code says of vanilla's
(horizon-core/src/random/owner.rs, MIT), one per level object; its seed is a unique one, as the game's, so no run gives
the game's draws.
DataFixerUpper's Either (a Left or a Right, every method, texts, equality and hashes, what orThrow throws): observed
(EitherProbe, 2026-12-04); a side's hash is its value's own, so a null value's throws, as the game's.
An attribute's modifier (AttributeModifier, a record as the game's: id, amount, operation, `is`) and its operations
(names, ids, BY_ID, which gives the first out of range): observed (AttributeProbe.modifiers, 2026-12-04); its codecs,
saving and loading aren't stood in for.

A bucket (BucketItem, 2026-11-24): an item of a fluid (`content`, public in NeoForge's patched class), its constructor
adding nothing to its properties (observed in a server); using, emptying or filling it in the world isn't here.
DeferredRegister.addAlias changes nothing: observed in a server, the registry's lookups don't follow an alias (the old id
gives the default, and nothing else); what NeoForge does with one (the ids of saved data) is Horizon's.

A bucket as a fluid container (2026-12-22, how a fluid tank is filled by hand and Mekanism's machines fill and empty the
buckets in their slots): NeoForge gives one by itself to the game's empty, water and lava buckets, to milk's once a mod asked
for milk as a fluid (NeoForgeMod.enableMilkFluid, which Mekanism calls: the fluid, its flowing one, its type and two sounds
are registered then), and to a mod's buckets of the game's own class: FluidBucketWrapper, asked after the mod's own
providers. A bucket's volume, whole or nothing, of one bucket at a time; filled or emptied it is a new stack of another
item, without what the first had of its own. A fluid's bucket: Fluid.getBucket (air for one that has none), FluidType's and
FluidUtil's for a stack. Observed in a server on every item there is (essais' explore Buckets, with Mekanism) and on nine
items, nine fluids and each amount (BucketProbe). Not here: shulker boxes' items as item handlers, which no code of
Mekanism's asks for; milk in Horizon's world, which has no such fluid.

A biome at a position (LevelReader.getBiome, 2026-12-19) is Horizon's answer: its id (LevelRef::biome_at, the biome
LevelReader.getBiome selects with the level's biome zoom) and its climate (LevelRef::biome_properties: base temperature,
downfall, precipitation, and whether its temperature modifier is the frozen one), asked of Horizon's world ("biome x y
z", "climate id"; HorizonBiomes), as a Holder.Reference of the biome registry's key (Registries.BIOME, observed),
one for each id while its climate stays. A position Horizon has no biome for (its column not loaded) is an
UnsupportedOperationException. Biome.getTemperature(pos), public as Mekanism's access transformer makes it (Mekanism's
heat, its multiblocks' and its conductors' ambient temperature), is 1.21.1's, after Horizon's biome_temperature.rs and
its simplex noise (horizon-world, horizon-core, MIT): the frozen modifier (the frozen noise, three simplex octaves drawn
from seed 3456 at 0.05 times x and z, times 7, plus the biome info noise from seed 2345 at 0.2: below 0.3, with the info
noise at 0.09 below 0.8, the temperature is 0.2), then above y = 80 the height's (the temperature noise from seed 1234
at x/8 and z/8, times 8, plus y minus 80, times 0.05 over 40, taken off). Horizon follows 26.3, which computes these
noises in floats; 1.21.1's SimplexNoise.getValue and PerlinSimplexNoise.getValue return doubles, so they are
Horizon's in doubles here. Observed (BiomeProbe, the probe as a mod in a server: its biome registry's six biomes with
their climates, the game's own noises read from Biome's static fields): the three noises over 2000 places each, the
temperatures over about 50,000 positions (the frozen oceans' 0.2 or not, heights from -64 to 2047, the threshold y > 80,
far coordinates), all bit for bit. The game keeps the last 1024 temperatures it computed (a ThreadLocal cache), which
give the same values. Its precipitation where it is asked (2026-12-21, the solar neutron activator's) is none where the
biome has none, snow where its temperature there is below 0.15, rain elsewhere, and its climate as NeoForge gives it
(getModifiedClimateSettings) is Horizon's own, which no biome modifier changes; a level's BiomeManager gives the holder
LevelReader.getBiome gives: observed in a server (BiomeProbe, the managers' at 7,000 positions). What else a biome holds
(its effects, colours, spawns, features) and the manager's noise biomes aren't here.

A block's light (2026-12-21, Mekanism's fluid tanks, whose block says how bright its fluid is). BlockStateBase's
getLightEmission is its block's properties' (Properties.lightLevel): where none was given, a function that gives 0 whatever
the state, which Mekanism adds its own light to (NeoForge lets a mod read it; without it, 2026-12-22, its fluid tanks threw a
NullPointerException each tick); in the world, NeoForge's
getLightEmission(level, pos) asks the block's own (IBlockExtension.getLightEmission, given the state, the getter and the
position as they come), whose default is the state's own light, and hasDynamicLightEmission false; an
IBlockGetterExtension's auxiliary light manager is none for a getter that isn't a level or a chunk. Observed with
getters that write down what they are asked (LightProbe). A level's own auxiliary light (its chunks') refuses.
LevelLightEngine.checkBlock, which Mekanism calls when a tank's light may have changed, is Horizon's
LevelRef::check_light, whose documentation names it ("checklight x y z": the light there is computed again at the level's
next light update; nothing where it isn't loaded); a level's light engine does nothing else here.

NeoForge's chunk tickets (2026-12-21): a TicketController is a record of an id (null refused) and the callback that
validates its tickets, as Mekanism's chunk loaders make it in their class initializers, observed (TicketProbe). Forcing a
chunk refuses: a mod's tickets aren't wired to Horizon's yet (its documentation has ChunkRef::set_mod_forced for
TicketController.forceChunk). Mekanism forces one only for a machine that holds an anchor upgrade, and for its
dimensional stabilizer while it runs on energy (TileComponentChunkLoader.canOperate).

A crafting input (CraftingInput, 2026-12-21 and 22; Mekanism's RecipeFormula and its QIO dashboard make them): a grid's
items cut to the smallest rectangle that holds every stack, with where it was (Positioned), the list itself kept when
that is the whole grid; the empty one when no cell holds anything, but for a grid of one empty cell, which stays as it
is; how many stacks it holds counted when it is made; its equality and hash. SingleRecipeInput, and RecipeInput's own
isEmpty. Observed (CraftingProbe: all 1,022 grids of up to three by three with each cell full or empty, lists shorter
and longer than their grid, stacks changed afterwards, what a mod's own RecipeInput is asked). A negative size refuses;
its contents as recipes count them (stackedContents) aren't here.

A level's server and its recipe manager (2026-12-22): ServerLevel.getServer is the one there is (HorizonServer, made
when it is first asked for), and Level.getRecipeManager that server's, the same object from every level, another once the
data is read again (observed), and empty before it is read (above, "Recipes"). A level's players are none, as its server's
list (Horizon's players aren't modelled), and its registries the server's.

Data attached to a level, a chunk, an entity or a block entity (NeoForge's attachments, 2026-12-22): AttachmentType and
its builder (what saves and copies its data kept, not run), and AttachmentHolder (made when first asked, put, taken away)
observed on a holder of the probe's in a server (AttachmentProbe). Nothing would save what is attached to one of the
game's own yet, so none has any (hasData, getExistingData: observed on a new level), and attaching some refuses. Mekanism
keeps its radiation sources and its reactors' meltdowns on the level, and asks for them at each of its ticks.

Refused, as world questions are until Horizon answers them: whether a block passes weak redstone power on
(IBlockExtension.shouldCheckWeakPower; a block's own override runs).

A container's openers (ContainerOpenersCounter, 2026-12-19; Mekanism's personal chest and barrel make one in their
constructor): made as the game makes one, with no openers (getOpenerCount 0, observed: OpenersProbe), its four abstract
methods the mod's. A player who opens or closes the container counts since the mod's own menus are opened (2026-12-22):
onOpen then the game event container_open at the first, onClose then container_close at the last, openerCountChanged each
time, in that order (essais' explore Openers). Not modelled: looking around again for players gone without closing it, which
the game does every five ticks and Horizon needs not: it closes the menu of one who goes.

A chest's lid (ChestLidController, 2026-12-20; Mekanism's personal chest makes one in its constructor, and its client
ticks and draws it): after Horizon's ChestLid (horizon-client-render's block_entity_anim.rs, MIT), each tick it opens or
closes by a tenth toward whether it should be open (Math.max and min with shut and open, in floats), and its openness
between two ticks is Mth.lerp from the one before to the last. Observed (OpenersProbe, "chest lid": opened, closed and
turned back midway, each step's openness at four partial ticks, bit for bit, and past either end). The game sets
whether it should be open from block events and the openers counted: a block event of the mod's (Level.blockEvent) is run at the
start of the level's next tick, once for those alike, by the block's triggerEvent, which asks its block entity's, and only
where that block still is (2026-12-22, essais' explore Openers); the lid opens so in the Java, and isn't drawn open yet.

NeoForge's TriPredicate (2026-12-22, how Mekanism's pressurized reaction chamber finds its recipe): joined and negated as
Java's Predicate, observed (ValueProbe).

NeoForge's Lazy (2026-11-25): a value its supplier makes when first asked, kept until invalidated; a supplier giving null
is an IllegalStateException, each time (observed). NbtOps.INSTANCE, the object a codec writes NBT with, its text "NBT"
(what it does for a codec: see Codecs above), and NeoForgeRegistries.Keys.ATTACHMENT_TYPES
(the data attachments' registry's key): observed. A dispenser's behaviours: NOOP
(gives the stack back) and DefaultDispenseItemBehavior made as a mod makes one, dispensing refusing (a dispenser at work
is Horizon's world's); BlockSource a type. A block entity's saveWithId and saveWithFullMetadata: what it saves, with its
type's id, and with its position (x, y, z), observed in a server with a block entity of the probe's.

What the energy cube's chain stopped at next (2026-11-25), observed in a server: HolderLookup.Provider's
createSerializationContext, a new RegistryOps over the ops and the registries each time, equal to the others of the same
ops and registries (its hash the ops' times 31 plus the registries', through RegistryOps.HolderLookupAdapter, which is
equal when its registries are the same), its text Object's (what it does for a codec: see Codecs above); a holder's kind (Holder.Kind: a registry's, an intrusive one's and a DeferredHolder are REFERENCE).
DataComponentPatch.Builder: values set and types taken out in the order they were first given, in fastutil's
Reference2ObjectArrayMap; the patch it builds is new each time and holds the builder's own map, so what the builder is
given afterwards changes the patches it built. A patch's entries are its map's (fastutil's, their text `{type->Optional[...]}`,
EMPTY's fastutil's empty set), and changing them changes what gave the patch: a stack's patch shares the stack's map, and
so do the stack's copies (copy, copyWithCount), each copying it before it next changes. A block entity's components:
those it holds (components, setComponents), collectComponents those and its own (collectImplicitComponents, after them),
loading without a "components" entry leaving none; saving those it holds, or loading saved ones, refuses (the game writes
them with their codec). NeoForge's item abilities (ItemAbility, one for each name, its text `ItemAbility[name]`; the 24 of
ItemAbilities and each kind of tool's default ones, sets by identity whose order is their identity hashes'), and the 21
more of the game's sounds Mekanism names (their ids and ranges).

Refusing stand-ins (2026-11-25): about 160 classes of the game and its libraries that a mod names in code the machines
observed never run (Mekanism's energy cube run in a NeoForge server under the JDK's debugger, every method of the mod's
that ran recorded with the event it ran under: `essais/mekanism/trace-v98`), made from the real classes' signatures alone
(their API, never their code) by a helper kept with the trace: their real supertypes, the members the mod names of them
(resolved as the JVM resolves a member; one the mod's access transformer opened is public), the methods the stand-in
checker asks for, the abstract methods Java needs implemented, and every type their signatures name, made the same way.
Each method and constructor throws an UnsupportedOperationException naming it (`net.minecraft.HorizonRefused`), and so
does a static field's initializer, so the class's initializer; an enum's constants are the game's, in their order
(observed); a record's canonical constructor refuses; a class none of whose real constructors names only types made
here has a protected one, refusing, for its subclasses made here. None stands for a class what the bridge runs names
(AttributeModifier, MenuType and CreativeModeTab run at registration: they need stand-ins that work): what names one is
left out; but for a value only a registry's supplier makes (LiquidBlock), which Horizon makes when it is first asked
for, and the machines don't ask. Left to stand-ins that work as well: fastutil's primitive families (doubles), whose
interfaces mix with the JDK's generic ones. Object2Long's works since 2026-12-23 (an open map, a linked one, their views,
unmodifiable or empty: Object2LongProbe), as Object2Int's does: fastutil writes both from one template.

What the energy cube's chain ran next (2026-11-25), observed in a server: Netty's codec exceptions (their messages and
causes as given); the registries' keys a mod names and the game's three levels' keys; an item's default stack (a new
stack of one); a block entity's block events (taken by none), what loading it and a model's refresh do on a server's
level (nothing), and its capabilities invalidated at its position; a level's capability listeners (each told of an
invalidation at its position until it says it no longer listens; a capability's cache tells its own listener nothing,
holding no capability, as the game's doesn't before it was asked); Nameable's defaults (no custom name, the display
name its name); lists of stacks (listMatches, and hashStackList as a relation to hashItemAndComponents); components set
on a stack from a map; GlobalPos (a record, its text the key's and the position's); the fluids' pickup sounds (none for
the empty fluid, the buckets' for water and lava); NeoForge's BaseFlowingFluid.Properties, kept as given (each setter
giving them back), its fluids, made by a registry's supplier, refusing. A level's key and its game time are asked of
Horizon's world ("dimension", "time", the bridge's tick answering from the level it runs in), setBlockAndUpdate is
setBlock with flags 3.

And next (2026-11-26), observed in a server: Util.getRegisteredName (a value's id in its registry, else
"[unregistered]"); a stack's canEquip, its item's say (NeoForge's default: whether the entity would put the stack in
that slot, which LivingEntity.getEquipmentSlotForItem decides, refusing: entities aren't modelled); emptying a bucket
(DispensibleContainerItem's extra content is nothing, a bucket emptied without the stack is emptied with none, and
NeoForge's emptying with the stack is emptying without it; a bucket's emptying in the world refuses); the
advancements' PlayerTrigger and SimpleCriterionTrigger, made as the game makes them (Mekanism's triggers are such),
triggering them refusing, players' advancements not being modelled. Refusing stand-ins for CriteriaTriggers, the
triggers Mekanism names and what their signatures name (Criterion, PlayerAdvancements...). Refusing as well:
Registry.getTag (the server's tags aren't modelled) and Component.Serializer's JSON, with which a block entity's custom
name is saved and loaded (a renamed machine can't be saved yet).

What the energy cube's run still named (2026-12-02), observed: Guava's Preconditions.checkState and checkArgument (an
exception whose message is String.valueOf the one given); NeoForge's DatagenModLoader (a server doesn't generate
data); LootContextParams.BLOCK_ENTITY ("<parameter minecraft:block_entity>"); RegistryFileCodec.create and
RegistryCodecs.homogeneousList, made, as the game's codecs are here (running them refuses); Guava's HashMultimap and
fastutil's Object2BooleanOpenHashMap, made (Mekanism's TransmitterNetworkRegistry makes one of each in its initializer,
which its construction runs), used since 2026-12-18 (above); a server level's chunk cache and chunk map, whose players' map knows
none: players aren't modelled, so no player tracks a chunk (a server without players gives none, observed), and
Mekanism's machines build no update payload, which would be dropped anyway (payloads to clients, 2026-11-19). Its
networks make the packets of theirs before they look for the players tracking them (PacketUtils.sendToAllTracking, at
each energy transfer, 2026-12-18): ClientboundCustomPayloadPacket, a record of its payload (null too), and
ClientboundBundlePacket, its packets copied into an ArrayList of its own (null among them kept, a null Iterable
throwing NullPointerException), observed in a server (IdProbe); none is sent, there being no player. Each made
from the real classes' signatures by the helper (their supertypes the game's), the rest refusing. When the mod's items are all
made (a block's item looked up: the game has made them all by then), one whose making throws (refusing what the
translation lacks, with `--refuse-when-run`) is left unmade, the others made; asked for, it throws again.

Making every item of a mod's (2026-12-08): Mekanism's capability registration asks for each of its items, so in
Horizon, which makes a registered object when it is first asked, every item is made while the mod loads, with the
blocks, fluids, component types and armour materials they name (CLAUDE.md, "making a mod's items"). What that needed:
- an armour piece (ArmorItem with its material and piece) and an elytra (ElytraItem), each registered to be dispensed
  with ArmorItem's behaviour when it is made, as the game does (observed: GearProbe, the game's dispenser registry read
  by its name). DispenserBlock keeps what is registered here; the game's own items' behaviours (its bootstrap's) aren't
  here, so its registry isn't declared and reading it refuses. Dispensing, wearing and flying refuse;
- a tool's component (Tool and its Rule, records; DataComponents.TOOL), a rule denying a tag's drops being the tag's
  named set of the blocks' registry (Registry.getOrCreateTag, one for each tag), the registry's lookup (asLookup, one,
  which owns its holders) and NeoForge's AnyHolderSet over it (observed: ToolProbe). A named set's tag is known, its
  contents aren't (the server's tags aren't modelled): what asks them refuses, and so does a tool's speed or drop;
- a mod's own fluids (NeoForge's BaseFlowingFluid, Source and Flowing), made with their properties: a flowing one's
  states have a level (IntegerProperty, FlowingFluid.LEVEL, 7 first) which is its amount, a source's is 8; their type,
  source and flowing fluid, and whether another fluid is the same (observed: ModFluidProbe, a fluid of the probe's
  registered in the server). What they do in a world refuses, as their liquid block does;
- the glass sound type and the armour equip sound (a holder, as the game registers it), observed;
- the codecs a component type is built with (ResourceKey's, a text's (ComponentSerialization), enchantments', a block
  state's, and the network's: ByteBufCodecs.idMapper over the states' numbers, Block.BLOCK_STATE_REGISTRY), made, not
  run, as the game's other codecs are here: encoding or decoding with one refuses, and so does asking the states'
  numbers (IdMapper);
- fastutil's sorted map of objects to longs (an empty one, an unmodifiable view) and its short map (made
  empty, a synchronized view): made from their signatures by the helper of the refusing
  stand-ins, what a mod makes of them working (HorizonFastutil's objects for those it hands out), using them refusing.

Menus' slots (net/minecraft/world/inventory, net/minecraft/world, 2026-12-04): a Slot made with its container, its
index there and its place on the screen keeps them (getContainerSlot and NeoForge's getSlotIndex give the index), its
index in a menu 0 until a menu adds it; a SimpleContainer made with its size gives it, and its text empty ("[]");
observed in a server (MenuSlotProbe), with a container of none, a null one and indexes and places out of any range.
What a container holds isn't modelled: putting or reading something in a SimpleContainer refuses, so one stays empty,
as Mekanism's menu slots' is (they keep their items in the mod's own inventory slots). StackedContentsCompatible and
StackedContents (a recipe book's) are refusing stand-ins, there for SimpleContainer's supertypes to be the game's.
NeoForge's IItemHandlerModifiable, an item handler whose slots are set (Mekanism's machines are such handlers
themselves, with no side): an interface, its one method a mod's. The bridge reads and sets a machine's slots through
it (HorizonBridge.slots, slotItem, setSlotItem), and asks Mekanism's menu slot what it takes through
HorizonMekanism, which isn't the game's: this tool's glue for Mekanism's own API (mekanism.api, MIT), compiled against
its signatures alone (apis/) and in Mekanism's translation alone (Library.glue).

A capability's cache at a position (2026-11-23): BlockCapabilityCache made as NeoForge makes it, what it is given kept
(the position as an immutable copy), null refused; observed in a server's overworld.

A level's neighbours (2026-12-05). Level.getBlockEntity gives the mod's block entity the bridge keeps at a position
(HorizonBridge.at: made at its first tick in Horizon's world, kept while the block there is its block), null
elsewhere; a block entity of a block that isn't the mod's isn't reached. When one comes or goes, the
capabilities at its position are invalidated, as NeoForge does when a block entity is created or removed (its
documentation, "Block capability invalidation"; below, by its clearRemoved and setRemoved). BlockCapability.getCapability finds what it
isn't given as NeoForge's API has it (the state at the position, then the block entity there when the state has one),
and ILevelExtension's getCapability asks it. BlockCapabilityCache asks its level each time it is asked (none where the
level isn't loaded): one kept could go stale where nothing tells of a change. It tells its own
listener of the first invalidation after it was asked, as the game's (observed: never before). A level hears of the bridge's block entities kept or let go, of the game's own blocks that give
something as they come, go or change beside one of the mod's (ServerLevel.horizonChanged, observed: essais' explore Invalid), and of chunks that come and go (HorizonEvents). Level.isLoaded and isInWorldBounds, and LevelReader's lowest block and height, are
Horizon's own answers for the level the block entity ticks in (HorizonWorld: "isloaded", "bounds", "height");
LevelHeightAccessor's defaults (the highest block, sections, isOutsideBuildHeight) observed on the probe's own heights,
edges and overflows among them; a chunk's heights refuse. Level.updateNeighbourForOutputSignal, which a machine calls
each time its comparators' reading may change (Mekanism's notifyComparatorChange, at each change of energy), is
Horizon's own update_neighbors with OutputSignal, done by Horizon's world for vanilla's ("outputsignal x y z"), the
state there taken as the one that changed. Whether a block of the game's or of another mod's (but air) has a block
entity, which BlockCapability.getCapability asks of a machine's every neighbour, is Horizon's own answer (2026-12-11;
HorizonWorld: "blockentity id", BlockStates::has_block_entity for the block's first state, the type being the one "a
block of this state carries" in Horizon's documentation), asked once for each block: Mekanism's creative cube, placed
on grass in the maintainer's game, refused it at its first tick and lost its stack's energy.

The game's blocks in the world (2026-12-22, HorizonGameBlocks): each block of the game's (or of another mod's) met there is
made for its id, with the properties Horizon's game gives it ("states id": BlockStates::definition, its default state) and
one object for each state it is met in; a property this model has (a direction, a number, whether something is so, the halves
of a bed or a door) is that one, any other keeps its values' words (HorizonNamedProperty). What a state is, is Horizon's
answer ("stateinfo state": whether it can be replaced, how hard it is, its light), asked once for each; what it holds and
whether it is a liquid or air follow the rules observed on every state of 1.21.1's 1060 blocks (essais' explore
BlockFluids): water's and lava's own by their level, a source of water where one is waterlogged or grows in it, nothing
else. A bucket takes a source out (BucketPickup: water, lava, a bubble column whole, a waterlogged block's water), the block
left set as the game sets it, with no sound and no event, as the game's has none there; a barrier gives a creative player
alone; powder snow refuses. Whether a fluid goes into a block (LiquidBlockContainer) is answered, putting one in refuses:
the game asks for the water's next step there, which no hook of Horizon's schedules from a block entity's tick (TODO).
Flowing fluids have their states (FlowingFluid.getFlowing) and each fluid's state its block (createLegacyBlock). A level
writes whole blocks: setBlock of another block than the one there ("setblock": LevelRef::set_block, the flags by their
names), removeBlock and destroyBlock ("removeblock", "destroyblock": Horizon's own, with its drops, sounds and particles;
one of the mod's with a block entity isn't broken with its drops, which its Java, waiting, would be asked for), the blocks
around told of a change ("neighbours"), a game event of no entity's (GameEvent, "gameevent": sculk hears it; one the game
hasn't, a mod's, isn't heard), and the world's rules (GameRules, "gamerule", by the names Minecraft 26.3 gives them). All of
it observed on 25 blocks, each of their states and their writes, in a server (GameBlocksProbe: the stand-ins answer there
from a small world of the probe's, probe/natives/HorizonAsk.java, which says what Horizon says of these blocks), and by the
made-up mod's pump, whose words in the tests are those it says in a NeoForge server (essais' explore CounterPump).

A block placed, and the blocks beside it (2026-12-22): a machine of the mod's is told what a server tells it (essais' explore
CounterGoings, whose words the made-up mod's counter gives in the tests): placed by a player, once its block entity has the
stack's components, its block's setPlacedBy, with the stack and who placed it (HorizonPlayer: their UUID and name; where they
are, what they hold isn't modelled): Mekanism's keep their owner there, look at their redstone and set the blocks bounding
them (which make no block entity yet). Then each block beside it that changes and says so to its neighbours
(Block.neighborChanged, BlockPart::neighbor_changed): which block it was, where it is (Horizon names the block that
changed, not its place: the last one beside this one that told its neighbours, Hooks::neighbor_notify), whether a piston
moved it; the Java hears it at its next turn, in the order it happened among the blocks removed and the chunks unloaded, with
the world as it is then. The redstone that reaches a block (SignalGetter.hasNeighborSignal, getBestNeighborSignal) is
Horizon's own answer ("powered", "signal"). So a machine set to run with a redstone signal does, and a multiblock looks at its
shape again when a block inside it changes. A block of Horizon's game that 1.21.1 hasn't is in the blocks' registry once met.

What an item is as food (ItemStack.getFoodProperties, HorizonFoods, 2026-12-22) is Horizon's answer too ("food id"): of
1.21.1's 41 foods, Minecraft 26.3, which keeps it in three components, says the same of all but the honey bottle (it can
always be drunk, and leaves its bottle) and the ominous bottle (no food any more), as the player's own game does. Its
effects are counted, not modelled; a stack whose own components say it otherwise refuses.

A block entity comes and goes (2026-12-22), told in the order a server tells it, observed there (essais' explore Removals,
Unloads and CounterGoings, the last on the made-up Counter mod, whose bridge gives the same words in the tests):
- one read with its chunk loads its saved compound before it has a level; then, and for a placed one at once, its level
  is given, clearRemoved (its capabilities invalidated), the components of the stack its block was placed from, and at its
  first tick onLoad (HorizonBridge.make, keep, applyStack, onLoad);
- its block broken, replaced or pushed, Horizon says so once it is done (BlockPart::affect_neighbors_after_removal), and
  the Java is told at its next turn (HorizonBridge.removed): the state that was there runs its block's onRemove, the new
  state in the level and the block entity still found there (Mekanism empties its transporters and takes a machine's
  bounding blocks there); the game's own part of onRemove lets it go when the new block is another one
  (Level.removeBlockEntity): no longer found, then setRemoved (its capabilities invalidated; a cable leaves its network);
- its chunk unloaded (BlockEntityPart::on_chunk_unloaded): onChunkUnloaded, then setRemoved (HorizonBridge.unloaded).
BlockBehaviour.onRemove's own part, a state's onRemove, setRemoved, clearRemoved and onChunkUnloaded: RemovalProbe. Not as
in the game: a block replaced by another state of its own block isn't told (Horizon says nothing then, and the game's part
does nothing); a block broken and placed again before the Java's next turn is told air took its place.

A mod's own menu (2026-12-22), as Mekanism makes its machines': its type (MenuType, made by a function of the menu's number
and the player's inventory, or of the bytes its opener sent too: NeoForge's IContainerFactory), its slots, numbered as they
are added, over a container of stacks (Slot, SimpleContainer), the stack carried, a player's inventory (Inventory: its four
containers and their numbers) and what a menu's features are (FeatureFlags), observed in a server (MenuProbe). What a click
does to a slot of Horizon's own menu is Horizon's; a slot it has none of (a window's of Mekanism's: a machine's upgrades) is
clicked in the mod's menu, by AbstractContainerMenu.clicked: taking and putting down with either button, a stack moved whole
with the shift key, a copy in creative mode (ClickProbe, about 7500 clicks; after Horizon's own menu.rs); spreading a stack
over several slots, the number keys, throwing and gathering refuse. What a server sends its client of its slots refuses. An
inventory holds what the mod puts in it: what the player has in Horizon isn't read, and what a click puts there is given to
them (HorizonBridge.menuClicked).

A mod's own screens (2026-12-23): Mekanism draws its machines' screens with classes of its own on the client's (Screen,
AbstractContainerScreen, AbstractWidget, EditBox, GuiGraphics...). Those are stood in for as the server's are, and the mod's
Java draws its screen, once a frame, on a GuiGraphics that draws nothing: it writes down each piece (HorizonDrawing: a
rectangle, a part of a texture or of an atlas's sprite, a text, a stack, a tooltip, under which matrix and clip), and
bridge.rs hands them to Horizon's client, which paints them (the package's screens.rs). What isn't the mod's stays
Horizon's: the slots and their stacks (AbstractContainerScreen.renderSlot, of the menu the server opened), so the pieces are
in two parts, what comes before the slots and what comes after them, each sorted by its depth as the graphics card would
show it; the letters (Font asks how wide a text is and where its lines are cut: "textwidth", "textsplit"), the sounds
("playsound"), the clipboard, the keys held. The mod's client and its server being one program here, its screen is made over
the very menu its server's side made (HorizonScreens), a message it sends its server (PacketDistributor.sendToServer) is
handled at the server's next tick by the handler the mod registered (HorizonPayloads), without being encoded, and what a
server's side syncs to its client needs no sending, but to who plays from another game (HorizonAfar). Presses and keys go to the screen first; what it doesn't take, or what
the game's own code would do with it (a slot pressed, the inventory key), is handed back to Horizon.
All of it is observed on NeoForge's own client classes, run as a library, without a window nor a game started (`standins
--client`, ClientProbe: rectangles and directions of the focus, the pose's matrices, what each drawing call puts where in
which colour, widgets, their focus and their presses, holders, tooltips and where they go, screens, containers' screens,
a text field's keys, cursor and looks; where Tab and the arrows take the focus: HorizonFocus, by essais' explore Focus); a canvas on each side (probe/client/real, probe/client/ours) says in the same words
what is drawn. Not as in the game: a dead player's screen is closed by Horizon; the player a screen asks is the one who
opened its menu, whose inventory isn't read; an item drawn by the mod is Horizon's drawing of it; a shader of the mod's own,
a blending of its own, an entity drawn in a screen refuse, and that screen is then Horizon's plain one, which is said.
A buffer of the mod's own is drawn as what it is made of: rectangles of colours or of a texture, and for an effect of the
world's (Mekanism's bolts, in its SPS's screen) quads of any slant, which bridge.rs cuts into bands half a pixel high. The
client's set-up is posted once the mod is loaded, a listener stopping where it needs what isn't modelled, which is said
(HorizonBridge.screens): its menus' screens (RegisterMenuScreensEvent), how its fluids look (RegisterClientExtensionsEvent,
IClientFluidTypeExtensions; water's, lava's and milk's as NeoForge registers them, observed; Mekanism's own asked for alone,
HorizonMekanism.fluidLooks, its listener stopping at its armour first), the atlas's sprites it keeps
(TextureAtlasStitchedEvent). A sound the mod plays in the world is Horizon's (Level.playSound), a player's statistic too
(Player.awardStat, Stats: "stat"), and whether a block conducts redstone (BlockState.isRedstoneConductor: "conductor").

A machine's owner (2026-12-22): a UUID is saved as its four ints, or read as its text where a codec allows both (UUIDUtil,
observed: ExtraCodecProbe); without it, a machine placed by a player lost all that its broken item keeps, as soon as machines
were told who placed them. The name of a player whom Horizon has told of is known (UsernameCache, the server's GameProfileCache),
and kept with the world (HorizonBridge.savedData, "horizon:names"): a world's machines are made again before their owner
joins, and Mekanism asks their name (2026-12-23: every machine with an owner stopped for good once the game was started
again). A name asked of no one known is none; the game asks the authentication service, which isn't asked here.

A broken block's item (2026-12-22): Horizon rolls the block's loot table, where `copy_components` finds nothing on a mod's
block entity; HorizonBridge.packed gives what the table copies of it, as the game's function takes it (the block entity's
collectComponents, those the table includes, over the item's own; the name with copy_name), and the package puts it on
the drop (SdkRust's `broken` and `block_drops`, for the blocks Drops found in the tables). Observed on each of Mekanism's
blocks broken by a level, a player and an explosion alike (essais' explore Broken).

A block entity is there as soon as it is asked for (2026-12-23): where a level keeps none and the block is one of the
mod's with a block entity, Level.getBlockEntity has Horizon's side make the one its world has there ("find": bridge.rs, from
what the world saves of it, or empty for a block just set), and keeps it; so one that never ticks (a bounding block, a
multiblock's casing) is found, a neighbour before its first tick, and a machine a tier is installed on at once after
Level.setBlock. Each is told it is loaded at the server's next tick. What the mod's own call takes from the world (setBlock,
removeBlock, destroyBlock) is told its block and block entity then and there ("gone"), as a level does. Counter's pile notes
the same in a NeoForge server (essais' explore Piles). One that doesn't tick is saved at its chunk's turn, every hundred ticks.

What a player uses (2026-12-23): HorizonBridge.usedItem runs a block's answer to what is used on it (BlockState.useItemOn), an
item's before the block (onItemUseFirst), on it (useOn) and in the air (use), for the items whose class says something of its
own (sdk/item_looks.json, `uses`). The player is given as Horizon has them: where they are, how they look, their eyes, the
41 slots of their inventory; what the Java changed of those is written back. Their attributes are asked ("attribute", by the
name 26.3 gives each), a stack they throw, a line they are told, a statistic and the trigger of an item used on a block are
Horizon's; the menu of their inventory is there for what asks which is open, its slots left out; the game's other triggers
refuse but one of a mod's item in use, which no advancement of the game's hears. Observed: InventoryProbe. 26 items used on each
of Mekanism's 143 ticking blocks (essais/harness/uses.py): as in NeoForge, in what each comes to, in what it changes of the
player's and in what the machine saves after all of them, but for the lasers, the charge pad and the chunk loader, whose ticks refuse.

A slot of Horizon's holds one stack at most (2026-12-23): a bin's shows one, less an item while the bin takes one more, so that
a hopper finds room there (HorizonBridge.slotItem); what changes in Horizon's slot is then done to the bin's (slotChanged).
Before, a bin of more than 99 items threw at each tick.

The mod's own crafting recipes (2026-12-23; net/minecraft/world/item/crafting): a shaped recipe and its pattern (what its file
may hold, its errors, blank rows and columns cut off, matched as it is or mirrored), a recipe worked out in code
(SimpleCraftingRecipeSerializer), ExtraCodecs.strictUnboundedMap, observed in a server (ShapedProbe, ExtraCodecProbe). Horizon
keeps each recipe of a crafting kind of the mod's as its file is, and asks HorizonCrafting what a grid gives by it: Mekanism's
mek_data (85 recipes: energy cubes, tanks, bins, tools, whose result keeps the energy, the items, the chemicals of what it is made
of), its bins' and its configuration card's. 599 grids, plain, charged, mirrored, at the grid's end, one short: all as in
NeoForge (essais/harness/crafts.py).

A line through a shape (VoxelShape.clip, AABB.clip), after Horizon's horizon_core::geometry (MIT): 46 500 lines through 31 shapes
as in a server (ShapeProbe). The redstone a block gives another is Horizon's ("signalto", "directsignal"); a block passes the power
around it on when it conducts redstone (IBlockExtension.shouldCheckWeakPower: all 26 684 states of the game's, observed).
CompoundTag.CODEC and NbtOps.convertTo: CompoundCodecProbe. What the game's items can do (ItemAbility: an axe strips) is a table,
observed (HorizonAbilities).

The server's life and what a world keeps (2026-12-23): NeoForge's events of a server that starts and stops, its level's load and
unload, in their order (essais' explore Lifecycles); a level's saved data (DimensionDataStorage, SavedData) and what is
attached to it (AttachmentHolder), read when the world opens and given back changed (HorizonBridge.serverStarted, savedData):
the package keeps them as an attachment of the Overworld's. Another world opened in the same game starts from nothing of the one
before (serverStopped). What is attached to a player is kept there too, and follows them as NeoForge has it when they die or
leave the End (HorizonPlayer.cloned; essais' explore PlayerData); to a chunk or a block entity, not yet: it refuses.

Entities (2026-12-23; net/minecraft/world/entity). One Java object for each of Horizon's that the mod meets, of the class the
game's own of its type is of, as far as the stand-ins have it (HorizonKinds, each of 1.21.1's types observed: EntityKindProbe), so
that a mod's `instanceof` answers as in the game. What it is (HorizonFacts: where, how it moves, whether it burns, its health...) is
asked of Horizon and lasts until the Java's turn ends or it changes something there. The stacks it is given (what one wears, an item
on the ground, a player's inventory) are objects of the game's own to it, changed in place: what changed goes to Horizon before
anything there may look, and as the turn ends (HorizonStack, HorizonEntities.flush). Players are the same (server/level/HorizonPlayer):
their abilities, food, cooldowns, statistics. An entity the mod makes itself has all of it of its own until the level has it
(addFreshEntity: items, lightning). What harms (damagesource) is read in the data's files the first time it is asked for
(HorizonDamageTypes), the tags of it and of the entities' types asked one by one ("intag"). Shields, falls, deaths, blows: NeoForge's
events carry what they say (observed: LivingShieldBlockEvent's shield damage follows what it blocks until it is set). Not here: what a
horse, a boat or a minecart holds; what a mod attaches to an entity isn't saved.

What enchants (2026-12-23; item/enchantment, EnchantProbe): the enchantments of the data, each read from its file
(HorizonEnchantments): its name, what it goes on, how high, what it doesn't go with, which effects it has; what they do is
Horizon's. A stack's are kept as they were saved until something asks what they are. Effects and potions (effect, item/alchemy,
EffectProbe): the game's 39 effects and 46 potions, tables observed; an entity's effects are the mod's to change in place, as its
stacks are (HorizonEffects). Horizon tells a mod of no effect hidden under a stronger one: there is none.

Blocks placed and broken (2026-12-23; PlacingProbe): where a clicked block's face puts another (BlockPlaceContext, each face, the
six directions one looks at from the first to the last), which blocks give way (each of the 26 684 states of the game's, clicked on
each face with its own item, another's and none: essais' explore Replace; a slab on a slab refuses), what a block does when it says
nothing of its own, its shapes, those of the game's asked of Horizon ("shape", "sturdy"). A player's breaking of a block by the mod's
code is Horizon's own (PlayerRef::destroy_block: the drops, the wear, the statistics), and so are its explosions (Explosion: set off
whole as it ends) and the blocks a blast of the mod's hit one by one. Which blocks burn is a table (HorizonFire, observed).
BlockSnapshot puts a block back; no listener refuses what the mod places (EventHooks).

What another of the mod's threads asks (2026-12-23): Mekanism's digital miner looks for its ores on a thread of its own, straight in
the chunks. Here such a thread's question waits for the server's tick to end, which answers it (bridge.rs, `aside`); a chunk's blocks
come sixteen high at a time (chunk/HorizonSections), or it would wait a tick for each. It sees the blocks as they were when it first
looked at that part of the chunk.

Who may do what (NeoForge's PermissionAPI, with its own handler): what each node says by default, once the server starting asked for
them (PermissionGatherEvent.Nodes). Small tools, observed by the numbers (MatcherProbe): which input goes with which test of a
shapeless recipe (40 000 at random: each test in its turn takes the first input it can), the angle to a point (the game's table is made
with HotSpot's cosine, ten entries of which aren't StrictMath's), numbers at random, ranges of blocks (betweenClosed).

The levels (2026-12-24): each of Horizon's is one ServerLevel, made the first time the mod's Java meets it (HorizonBridge.of), with
its saved data, its tickets, its block entities; a turn of the Java's runs in one of them. A question to the world about another
begins with its name ("in minecraft:the_nether block 1 2 3", HorizonWorld.in), and one from a thread the mod made always says it.
MinecraftServer.getLevel and getAllLevels are those of Horizon's server ("levels", "haslevel"), an entity's level the one Horizon
says it is in.

What the game asks of a mod's classes (2026-12-24; level/block/entity/HorizonSays, SaysProbe): how fast an item digs and what it
harvests, whether a new stack of it moves the hand, what it becomes when it is worn out, what piglins and endermen make of it; what a
block gives a comparator, whether redstone turns to it, the light and the blast resistance of one whose block entity says them, its
turned and mirrored states, its path, its experience, the state it is put down in. Horizon asks each of its own hook of the same
name (src/horizonneo/SaysRust), for the items and blocks whose class overrides the method (SdkPack.USES and BLOCK_USES); what the
game's own answer is comes from the stand-ins' defaults, observed on all of the game's items and blocks (essais' explore Says). A
bin's stack, a cable's water, a Robit's health and a sorter's wall are asked the same way.

One program, two menus where it takes two (2026-12-24): a mod's client and server share the menu its server made, but where the
client's keeps something of its own (Mekanism's QIO viewers: what the frequency holds, sorted and searched), the client makes its
own as the game's does, by the menu's type and what the opener wrote (HorizonScreens.own, ServerPlayer.openMenu's writer), over the
same slots of the player's (Inventory.horizonOver). What a menu tells its client by a payload of the mod's is done as it is sent, for
what only that client keeps (HorizonPayloads.atOnce, HorizonMekanism.menuTold). Each open menu looks for what changed once a tick
(broadcastChanges), as a player's tick has it do. A stack a message of the screen's puts on the cursor goes to Horizon's as the tick
ends ("cursors").

The network (net/minecraft/network, io/netty; StreamCodecProbe): a buffer holds the values written, not bytes (HorizonValues),
read back in their order; a codec made of others (composite, optional, list, map, dispatch, unit, an enum's) writes and reads with
each of them in the game's order, observed; one of a value the game writes in many parts (a stack, its components) hands it over
whole, a copy where it can change. FriendlyByteBufUtil.writeCustomData gives an array that stands for what was written, known by
itself. A text's or an array's longest length isn't kept.

Another game's client (2026-12-28; HorizonAfar): in the game of one who plays on another's server, the mod's Java has a client's
side alone, as in NeoForge's own client: its block entities are made there, by the update tags the server sends with a chunk and
after a change (handleUpdateTag, whose default is loadWithComponents, observed), its menus by their type and what the opener wrote,
the slots Horizon's menu has shown in them, its own entities by their synched data. A payload to a player who plays elsewhere is
encoded by the codec the mod registered, its values written as a text (io.netty.buffer.HorizonWire), and handled there as it comes;
one to the server's own player is handled as before, unencoded. A level of that client changes no block by itself: the server says.
The data a server sends its clients is read once it has all come (HorizonBridge.dataReceived), and the mod told on the game's bus:
DataMapsUpdatedEvent, RecipesUpdatedEvent, TagsUpdatedEvent. What the codecs give back in another game is compared with the game's
own (WireProbe).

Tags (HorizonTags): the tags one of the game's values is in are all the data's (2026-12-24): Horizon says what a tag holds, and a
reload listener of the package's which there are ("tagnames"); without a world, those the facts list. Those of the kinds of harm are all asked as a
server's tick begins: Horizon says nothing of them while somebody is hurt.

Whether a block of the game's occludes (canOcclude; essais' explore Occlude, all of 1.21.1's): each that some state of draws as a whole opaque cube, and
twelve families and twenty-one blocks more by their names. A client's level where no chunk is there holds void air (observed).

Commands (net/minecraft/commands, CommandProbe): a mod's tree of literals and arguments (Brigadier's, its signatures) is given to
Horizon's own dispatcher as usages (HorizonCommands), which reads what a player types and completes it; the mod's code for the words and
arguments it found is run. Advancements (HorizonCriteria): the mod's triggers, fired by its Java, their conditions tested here on what its codec
reads, granted by Horizon. A bow of the mod's (HorizonBow, after Horizon's own code for its bow, MIT).

What a mod's renderers draw (net/minecraft/client; DrawProbe, ModelProbe): poses and corners as the game's, to the bit; models read from their
files and made faces of, after Horizon's own reader and baker (MIT), NeoForge's OBJ and the mod's own loaders among them. Once a frame a renderer of the mod's
writes down its corners, one way of drawing after another (HorizonPainter, HorizonVertices), and Horizon draws them: a block entity's, an entity's, its
particles' (its own by its own engine, the game's by Horizon), what it draws over a player's body (HorizonWorn: each part put by itself, unturned, since Horizon turns it after), an
item's by its own renderer (HorizonItemLooks), an outline, the fog, the layers over the hotbar.

An advancement on what a player holds may name a predicate of the mod's own (ItemSubPredicate, 2026-12-24): the package writes its criterion under
horizon_port:inventory_changed, and as a player's tick ends with their inventory otherwise than after the last one, each thing it asks for is looked for in it by
the mod's code (HorizonCriteria.inventory).

What NeoForge itself gives for a block that isn't the mod's (HorizonCapabilities.neoForges, 2026-12-25): a container's items, through Horizon's own handler of them there
(HorizonBlockItems: "store"), and a cauldron's fluid (HorizonCauldronFluids), each as observed on every block of 1.21.1's (essais' explore Handlers and Cauldron2): how many slots a
side of a furnace has, 99 for a slot's limit, a cauldron filled and emptied by the bucket alone. None on a client's level.

What a mod adds to the game's creative tabs (BuildCreativeModeTabContentsEvent, 2026-12-24, TabsProbe): its listeners are sent the event of each tab
Horizon fills, in Horizon's place for it, and the stacks they accept go after the tab's own; one for the search's tab alone is left out. What the
tab held isn't known to them. The whole of the game's items and blocks is Horizon's ("items", "blocks"); of its fluids, 1.21.1's five then the mod's.

What shears cut of the game's own (IShearable: "shearable", "shear"): a sheep, a bogged, a snow golem, a mooshroom, after Horizon's own dispenser (MIT):
its sound and its loot are Horizon's, what falls is handed to the mod's code, which drops it.

A block's colours (RegisterColorHandlersEvent.Block, 2026-12-24): what the mod's handler gives for a block entity's place, the first four tint indexes, is saved with it
(`horizon:tint`, HorizonClient.tints), where a player's game runs. A block's model of the mod's own that its data chooses (a ModelProperty with no value) is "1" (HorizonModelData).

The process (HorizonDist, 2026-12-24): FMLEnvironment.dist is what Horizon says at registration, a client's in a world played alone.

The game's constants, all of them (2026-12-29): its blocks, items, sounds, particles and tags, 5722 names read of a server (essais' explore Constants, tools/constants.py). Each is made from its id by a method named
`named...`, and `Library.named` leaves out of a translation those nothing in it reads.

What a mod keeps its things in, beside Mekanism's own (2026-12-29, StorageProbe, Iron Furnaces being the first to ask): NeoForge's EnergyStorage, SlotItemHandler and SidedInvWrapper (with no side, the whole container by its
own slots; it says the container changed before it puts, not after), the game's WorldlyContainer, ContainerData and SimpleContainerData (a menu's numbers, 16 bits of each reaching a client), ContainerHelper and Containers,
CustomData, a recipe's CachedCheck, DeferredRegister's Items, Blocks and DataComponents with their shorter ways of registering. An experience orb's award is asked of Horizon ("award"), which cuts it as the game does.

NeoForge's ready-made stores (2026-12-29, HandlerProbe: about 500 random runs of each kind compared): ItemStackHandler, ForwardingItemHandler, RecipeWrapper and the empty one, FluidTank, FluidHandlerItemStack and its whole-or-nothing
kin with what is left of them once emptied, SimpleFluidContent, ComponentEnergyStorage.

The game's containers, as mods build theirs on them (2026-12-29, ContainerProbe: some 300 random runs): BaseContainerBlockEntity and RandomizableContainerBlockEntity (a name, a lock, what they save and take of an item's
components), the chests, barrel, dispensers and hopper, SimpleContainer's ways of adding and taking out, ItemContainerContents, ChestMenu, a stack put in by a side as a hopper does. Where such a block is one of the game's own in the
world, the object the mod gets of it reads and writes what Horizon holds there (HorizonGameBlockEntity), a furnace being a FurnaceBlockEntity. Not modelled: filling one from a loot table, a mod's own furnace on the game's class
cooking (AbstractFurnaceBlockEntity.serverTick), the menus of the game's furnaces, dispensers and hoppers. The game's kinds of block entities, with their blocks: BlockEntityType's constants (essais' explore BlockEntityTypes).

Which slots Horizon keeps of a machine (HorizonBridge.own, 2026-12-29): its own where it is an item handler itself (Mekanism's), else those of the game's container it is (Iron Furnaces'), else those of the handler it gives with no
side. A hopper that finds no handler reaches the container by its sides, as the game's does.

Properties copied from a block of the game's (`ofFullCopy(Blocks.GOLD_BLOCK)`): how hard the mod's block is, its light and whether it is replaced are what Horizon says of that very block, which the package declares as NeoForge had
it. What a piston does to each of the game's blocks: observed on all 1060 (essais' explore BlockNumbers).

The game's kinds of blocks and items (2026-12-29): the 387 classes a mod's own extend, name or test for that weren't here yet, written by a tool (essais' tools/kinds.py) from what a server answered of each (explore Kinds, KindsDo,
KindsOf, Properties, Extras): their signatures, the properties of their states and the one they begin in, how they turn and are seen in a mirror, each answer about a state that a simple rule tells on all of a kind's blocks and
states (whether one finds a way through, whether a comparator reads it, its fluid), and what each says of itself. What no rule told refuses. A shape is what Horizon has of the mod's block, which is on that kind's own template
(HorizonTurns). KindProbe makes one of 225 kinds of blocks as a mod does and compares all of that. Written by hand: Tiers, BlockSetType, WoodType, TreeGrower, the skulls' kinds, boats' and minecarts' types (their entities refuse).

Each of the game's own items and blocks is of its own class too (HorizonItemKinds, HorizonBlockKinds; tools/kinds_of.py), so that `stack.getItem() instanceof PickaxeItem` is true of a pickaxe: all that each of the 1333 items and
1060 blocks is, to the last interface, is compared (OwnKindProbe). What one of them does stays Horizon's: a method its class would refuse to a mod's own answers for the game's as a plain block's or item's does. A translation has
those classes alone that the mod, or a stand-in, tells from another (Library.kinds): elsewhere the thing is a plain one.

The game's constants that aren't a plain id (2026-12-29, ConstantProbe; tools/constants2.py): its kinds of beings, game events, rules, registries and their keys, biomes, loot's parameters, data components, menus, statistics,
armour materials, common texts, chunk statuses and tickets. A rule is asked of Horizon by Minecraft 26.3's name for it, from Horizon's own reading of an old world (its datafix). Every registry here is a DefaultedRegistry, which
one without a default isn't in the game. A mod's own rules aren't modelled.

What a stack may carry besides (2026-12-29, ValueKindsProbe): Unbreakable, CustomModelData, DyedItemColor (dyes mixed as Horizon does), ChargedProjectiles, MapItemColor, MapId, and the plain ones (a glint, a bottle's strength, a
colour, a sound). Any other component of the game's is kept as its data are, and is the very one its constant names: a stack says whether it has one, and code that takes its value for the game's class fails there. Minecraft 26.3
keeps a colour as a number alone and a model's number among others: read and written so (HorizonComponentCodecs).

What most mods make as they load (2026-12-29, LoadingProbe, WiringProbe): a food and its effects, bounds of numbers, places of interest, the particles' kinds with a block's, an item's or a colour, every way to make a key; a block
entity's ticker by its kind (BaseEntityBlock.createTickerHelper), a dispenser that throws what an item is thrown as, a stack's components from a patch, the block entities of a chunk ("blockentities": Horizon has the one whose turn
it is out of its chunk meanwhile, and it is put back in). A block's codec is made and never read: the game's own data generators alone do.

The colour of a biome's grass, leaves or water, or the one the game gives a block (BiomeColors, BlockColors), is the client's to say: a block of the mod's that has a block entity and is tinted so has its colours asked as the client
draws it (HorizonBridge.tints and clientBlock, "blocktint"), any other as its server saves it. One without a block entity isn't tinted yet.

Living beings (2026-12-29; BeingProbe, BeingMoreProbe, RemovalProbe, SkyProbe): Entity, LivingEntity, Mob, PathfinderMob, Animal, TamableAnimal, AbstractGolem and their kin, with their attributes, their goals, their three controls, their
paths (PathFinder and the evaluators of nodes that walk, swim or fly), what they target, how they breed, jump, fall, swim, are pushed, hurt and die; each answer compared with a server's, tick by tick, on some hundred runs. What such a
being does to the world and hears of it goes through Horizon (HorizonEntities). Its drawing (BeingDrawnProbe, HumanoidProbe): the model's parts, HierarchicalModel and AnimationDefinition, HumanoidModel, the layers over it.

Arrows and bows (2026-12-29; ShotProbe, ArrowProbe, ArrowDrawnProbe): Projectile, AbstractArrow, ProjectileWeaponItem, BowItem, CrossbowItem: how each is shot, flies, hits, sticks, is picked up and is drawn; ProjectileImpactEvent for the
game's own too ("impact").

Plants, faces, rays, scheduled ticks (2026-12-29; PlantProbe, StationProbe, LightProbe): BushBlock, CropBlock and what grows by chance or by bonemeal, whether a face holds what is on it, a ray through blocks and fluids, a block's tick at a
time, points of interest of the mod's own.

What a screen is made of (2026-12-29; probe/client/WidgetProbe): Button, CycleButton, Checkbox, AbstractSliderButton, ImageButton, PlainTextButton, StringWidget, ImageWidget: each as the game's own, over it or not, focused, off, seen
through, by the mouse, the keys and the wheel, after Horizon's own drawing of them (MIT). What a narrator reads of them refuses.

A text read part by part and letter by letter (2026-12-29; LettersProbe): Component.visit, toFlatList, FormattedText, FormattedCharSequence, StringDecomposer. A line of a mod's own kind is drawn by the letters it gives. A client's lines
come as they are written: those of a language written from right to left aren't turned here (Horizon turns them as it draws).

Commands, further (2026-12-29; CommandProbe): Brigadier's reader, its kinds of arguments, what it suggests and commands that go on as others, written after it (MIT). An argument Horizon has no kind for has one of the package's own
(lib.rs, JavaArgument), read by the mod's code, which says what it may be as it is typed.

What goes between a tank and a hand (2026-12-29; TankProbe): NeoForge's FluidUtil and ItemHandlerHelper. What they do of the world's own fluids isn't here.

Small things (2026-12-29; SmallProbe, FlatProbe): buffers whole, potions' contents, durations, changes of attributes told, bosses' bars, titles, teams, what a loot table is told and gives (Horizon rolls it), Guava's cache, flat pictures given
their depth as items have.

What mods ask as they load (2026-12-29; LoadProbe): a config made in every way its builder has, by its class (configure), lists that may be empty or not, ends the wrong way round refused; a creative tab made and filled by the mod's own code
(CreativeModeTab: in the game Horizon draws the tabs, from what `dump` read of them); the features a thing needs (none of the game's any but every world's); a value put in a registry by Registry.register, its holders by number and by chance; the loader's
own context, process and list of files (FMLLoader, LoadingModList, ModLoadingContext); Apache commons' pairs; Util's small tools; I18n; NeoForge's common tags, all of them, by their ids; log4j's loggers, which write as slf4j's do here, its levels and
its markers (2026-12-30).

What a text does when it is clicked and what it shows under the mouse (2026-12-30): written to Horizon as Minecraft writes them since 1.21.5 (HorizonText), an item by its id and count alone.

Five events more (2026-12-30; events.rs, HorizonTold): a stack's whole tooltip, what one who dies leaves, a block hit, an item used in the air, a being used. What the first two hold is a list the mod changes: what of it the mod leaves is told by its
place, so that nothing of Horizon's own is lost on the way. Of a block hit, Horizon takes one answer for the block and the digging: a click whose digging the mod refuses is refused whole.

Another mod's block (2026-12-30): its energy and its tanks, asked of Horizon's own handlers (HorizonBlockEnergy, HorizonBlockFluids: "power", "tank"), whatever made that mod. Horizon's handlers don't say whether they take or give at all: one that is full, or empty, might.
A fluid with components goes neither in nor out. What a block entity tells the clients as it changes goes by its own packet (getUpdatePacket, onDataPacket), as its chunk's by getUpdateTag. What a fence never joins (Block.isExceptionForConnection); one neighbour told (Level.neighborChanged).

What isn't here, and what it costs: BlockPos's getCenter and codecs, Direction's getRotation and
codecs, MutableBlockPos's other setters, NBT's codecs (NbtOps), its readers and writers (DataOutput, visitors),
TagType, ResourceLocation's codecs and its readers (StringReader), ByIdMap.sparse. A call to one isn't translated; and when a virtual call through a wider type (Object, List...) may reach
an object whose class lacks it, the methods that make such objects drop instead. A stand-in is worth as much as
the API it covers.
