package net.minecraft.world.level.levelgen.structure.templatesystem;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class RuleTest {
    public RuleTest() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest.<init>");
    }
    public abstract boolean test(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.util.RandomSource p1);
}
