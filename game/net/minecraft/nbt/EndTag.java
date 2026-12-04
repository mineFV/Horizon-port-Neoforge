package net.minecraft.nbt;

/** The stand-in for the game's EndTag: one object, of no value, its text "END", its copy itself (observed, `standins`). */
public class EndTag implements Tag {
    public static final EndTag INSTANCE = new EndTag();

    private EndTag() {}

    @Override
    public byte getId() {
        return 0;
    }

    @Override
    public String toString() {
        return "END";
    }

    @Override
    public EndTag copy() {
        return this;
    }
}
