package net.neoforged.fml;

/** Not FML's: a piece of work a mod left on a DeferredWorkQueue. */
record HorizonWork(ModContainer mod, Runnable task) {}
