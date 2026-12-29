package horizonneo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** What of the model goes with a mod's translation: of the game's constants, those alone that something reads; of the classes its things are of, those that something tells. */
final class LibraryTest {
    private LibraryTest() {}

    private static final String BLOCKS = "net/minecraft/world/level/block/Blocks", READER = "net/minecraft/world/inventory/CraftingMenu";

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("the model's constants");
        Map<String, ClassData> model = Library.classes();
        ClassData whole = model.get(BLOCKS);
        List<String> all = made(whole);
        c.yes("the game's blocks are all there", all.size() > 1000 && all.contains("STONE") && all.contains("DIAMOND_BLOCK"));

        // The crafting table's menu, which alone reads its block: in the model, then out of it, then the mod's.
        Map<String, ClassData> without = new TreeMap<>(model);
        ClassData reader = without.remove(READER);
        List<String> with = made(Library.named(model, Map.of()).get(BLOCKS)), less = made(Library.named(without, Map.of()).get(BLOCKS));
        c.yes("a few are left, of the thousand", !with.isEmpty() && with.size() < 200);
        c.yes("those a stand-in reads", with.contains("CRAFTING_TABLE"));
        c.yes("none that nothing reads", !with.contains("CHISELED_TUFF_BRICKS") && !less.contains("CRAFTING_TABLE"));
        c.same("those a class of the mod's reads", with, made(Library.named(without, Map.of(READER, reader)).get(BLOCKS)));
        c.yes("in the order they were", all.stream().filter(with::contains).toList().equals(with));

        // The class is the same otherwise, and the one it was made from isn't touched.
        ClassData fewer = Library.named(model, Map.of()).get(BLOCKS);
        c.same("its fields are all declared still", whole.fields.size(), fewer.fields.size());
        c.same("its other methods as they were", methods(whole), methods(fewer));
        c.same("the model itself isn't changed", all, made(model.get(BLOCKS)));
        c.yes("the initializer ends as it did", last(whole).equals("return") && last(fewer).equals("return"));
        c.yes("a class that holds no such constants is the same one", Library.named(model, Map.of()).get("java/lang/Integer") == model.get("java/lang/Integer"));

        // Of the classes the game's own things are of, those alone that something tells from a plain one.
        String items = "net/minecraft/world/item/HorizonItemKinds", blocks = "net/minecraft/world/level/block/HorizonBlockKinds", anvil = "net/minecraft/world/level/block/AnvilBlock";
        Map<String, ClassData> bare = Library.kinds(model, Map.of());
        c.yes("each of the game's pickaxes is a PickaxeItem", makes(model.get(items), "kindPickaxeItem"));
        c.yes("but a plain item where nothing tells it from another", !makes(bare.get(items), "kindPickaxeItem") && !makes(bare.get(blocks), "kindAnvilBlock"));
        // Equipable, which the stand-ins ask of what is worn.
        c.yes("what a stand-in tells is there", makes(bare.get(items), "kindElytraItem") && makes(bare.get(blocks), "kindEquipableCarvedPumpkinBlock"));
        c.yes("the model itself isn't changed", makes(model.get(items), "kindPickaxeItem"));
        // A stand-in that casts to one, given as the mod's: what falls (FallingBlock) is told from the rest, and with it all that is one.
        ClassData falling = model.get("net/minecraft/world/level/block/AnvilBlock");
        c.yes("a class made on one doesn't tell it", !makes(Library.kinds(model, Map.of(anvil, falling)).get(blocks), "kindAnvilBlock"));
        // What walks asks each block whether one walks through it: an anvil says no by itself, a glazed block nothing of its own.
        String walks = "net/minecraft/world/level/pathfinder/WalkNodeEvaluator", cow = "net/minecraft/world/entity/animal/Cow";
        c.yes("nothing asks an anvil anything", !makes(bare.get(blocks), "kindAnvilBlock"));
        c.yes("one that answers for itself what the mod asks", makes(Library.kinds(model, Map.of(walks, model.get(walks))).get(blocks), "kindAnvilBlock"));
        ClassData walked = Library.kinds(model, Map.of("made/Up", model.get(cow))).get(blocks);
        c.yes("and what a living being of the mod's has asked for it", makes(walked, "kindAnvilBlock") && !makes(walked, "kindGlazedTerracottaBlock"));
        c.yes("of blocks alone", !makes(Library.kinds(model, Map.of("made/Up", model.get(cow))).get(items), "kindPickaxeItem"));
        System.exit(c.done());
    }

    /** The constants a class's initializer makes from their names, in order. */
    private static List<String> made(ClassData c) {
        List<String> out = new ArrayList<>();
        List<Bytecode.Insn> code = Bytecode.decode(initializer(c).body().code());
        for (int k = 1; k < code.size(); k++) {
            if (code.get(k).name().equals("putstatic") && code.get(k - 1).name().equals("invokestatic") && c.pool.member(code.get(k - 1).index())[1].startsWith("named")) out.add(c.pool.member(code.get(k).index())[1]);
        }
        return out;
    }

    private static ClassData.Method initializer(ClassData c) {
        return c.methods.stream().filter(m -> m.name().equals("<clinit>")).findFirst().orElseThrow();
    }

    private static String last(ClassData c) {
        List<Bytecode.Insn> code = Bytecode.decode(initializer(c).body().code());
        return code.get(code.size() - 1).name();
    }

    private static List<String> methods(ClassData c) {
        return c.methods.stream().filter(m -> !m.name().equals("<clinit>")).map(m -> m.name() + m.descriptor() + (m.body() == null ? "" : java.util.Arrays.hashCode(m.body().code()))).toList();
    }

    /** Whether a kind's method makes one: it gives none once it is emptied. */
    private static boolean makes(ClassData c, String method) {
        return Bytecode.decode(c.methods.stream().filter(m -> m.name().equals(method)).findFirst().orElseThrow().body().code()).stream().anyMatch(i -> i.name().equals("new"));
    }
}
