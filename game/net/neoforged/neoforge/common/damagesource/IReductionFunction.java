package net.neoforged.neoforge.common.damagesource;

/** The stand-in for NeoForge's IReductionFunction: what a reduction of harm becomes. */
@FunctionalInterface
public interface IReductionFunction {
    float modify(DamageContainer container, float reductionIn);
}
