package net.minecraft.world.entity;

import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Not the game's: what Horizon's world says of one of its entities at one moment (HorizonEntities asks). A line of words: its
 * number, its type's id, its UUID's halves, letters (what it is and how it does: `is`), where it is and its box, numbers as their
 * bits; the rest is asked the first time it is needed.
 */
public final class HorizonFacts {
    public final int id;
    public final String kind;
    public final java.util.UUID uuid;
    private final String flags;
    public final Vec3 position;
    public final AABB box;
    /** The dimension it is in; null when Horizon doesn't say. */
    public final String dimension;
    /** Its velocity, angles, eyes, fire, air, age and health ("entitymore"), once asked. */
    private String[] more;
    /** The turn of the mod's Java it is of (HorizonEntities.turn). */
    final int turn;

    private HorizonFacts(String line) {
        String[] w = line.split(" ");
        this.id = Integer.parseInt(w[0]);
        this.kind = w[1];
        this.uuid = new java.util.UUID(Long.parseLong(w[2]), Long.parseLong(w[3]));
        this.flags = w[4];
        this.position = new Vec3(real(w[5]), real(w[6]), real(w[7]));
        this.box = new AABB(real(w[8]), real(w[9]), real(w[10]), real(w[11]), real(w[12]), real(w[13]));
        this.dimension = w.length > 14 ? w[14] : null;
        this.turn = HorizonEntities.turn();
    }

    /** What was last said of the rest of it (entitymore), for when there is no answer: it has just gone, or no world answers then. */
    private String[] before;

    void after(HorizonFacts last) {
        if (last != null && last.id == id) before = last.more != null ? last.more : last.before;
    }

    /** Of a line of Horizon's; null for "-" (no such entity) and for none (no world). */
    static HorizonFacts of(String line) {
        return line == null || line.equals("-") ? null : new HorizonFacts(line);
    }

    private static double real(String bits) {
        return Double.longBitsToDouble(Long.parseLong(bits));
    }

    /**
     * P a player, L living, M a mob, I an item, J a projectile, X an experience orb, D a dragon's part; A alive, S a spectator,
     * F it doesn't burn, C crouching, K holding shift, R sprinting, W in water, V in lava, G on the ground, N without gravity,
     * U invulnerable, Q silent, B a baby, Z asleep, H gliding, T riding, O ridden, Y invisible, E it holds up a shield, w swimming, f a fake player,
     * g marked as glowing.
     */
    public boolean is(char what) {
        return flags.indexOf(what) >= 0;
    }

    /** The rest of it, once asked; what was last said where nothing is now, null where nothing ever was. */
    private String[] rest() {
        if (more == null) {
            String line = HorizonAsk.ask("entitymore " + id);
            if (line == null || line.equals("-")) return before;
            more = line.split(" ");
        }
        return more;
    }

    private String more(int i) {
        String[] all = rest();
        if (all == null) throw new IllegalStateException("Horizon's world no longer has the entity " + id + " (" + kind + ")");
        return all[i];
    }

    public Vec3 motion() {
        return new Vec3(real(more(0)), real(more(1)), real(more(2)));
    }

    private float small(int i) {
        return Float.intBitsToFloat(Integer.parseInt(more(i)));
    }

    public float yaw() {
        return small(3);
    }

    public float pitch() {
        return small(4);
    }

    public float headYaw() {
        return small(5);
    }

    public float bodyYaw() {
        return small(6);
    }

    public float eyes() {
        return small(7);
    }

    public int fire() {
        return Integer.parseInt(more(8));
    }

    public int air() {
        return Integer.parseInt(more(9));
    }

    public int mostAir() {
        return Integer.parseInt(more(10));
    }

    /** How many ticks it has lived; `known` where nobody says (what an event asks is what the last tick was asked: one who strikes for the first time wasn't). */
    public int ticks(int known) {
        String[] all = rest();
        return all == null ? known : Integer.parseInt(all[11]);
    }

    public float health() {
        return small(12);
    }

    public float mostHealth() {
        return small(13);
    }

    public float absorption() {
        return small(14);
    }

    /** Its sound's kind, by its name (SoundSource). */
    public String sounds() {
        return more(15);
    }

    /** Its name ("entityname": "1" when it was given one, then the text), once asked. */
    private String called;

    private String called() {
        if (called == null) {
            String line = HorizonAsk.ask("entityname " + id);
            if (line == null || line.equals("-")) throw new IllegalStateException("Horizon's world no longer has the entity " + id + " (" + kind + ")");
            called = line;
        }
        return called;
    }

    /** Whether it was named, or is a player: its name is that one. */
    public boolean named() {
        return called().startsWith("1");
    }

    /** Its name's plain text: the one it was given, a player's, else its type's. */
    public String name() {
        return called().substring(2);
    }
}
