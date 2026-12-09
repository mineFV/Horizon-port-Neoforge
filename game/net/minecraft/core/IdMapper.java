package net.minecraft.core;

/**
 * The stand-in for the game's IdMapper: values by number, as Block.BLOCK_STATE_REGISTRY numbers the states. Made, not
 * modelled: each question refuses (the game's numbers of its states aren't known here).
 */
public class IdMapper<T> implements IdMap<T> {
    public IdMapper() {}

    public IdMapper(int expectedSize) {}

    private static UnsupportedOperationException refused(String member) {
        return new UnsupportedOperationException("net.minecraft.core.IdMapper." + member + ": numbering values isn't modelled (horizon-port-neoforge)");
    }

    public void addMapping(T value, int id) {
        throw refused("addMapping");
    }

    public void add(T value) {
        throw refused("add");
    }

    @Override
    public int getId(T value) {
        throw refused("getId");
    }

    @Override
    public T byId(int id) {
        throw refused("byId");
    }

    @Override
    public java.util.Iterator<T> iterator() {
        throw refused("iterator");
    }

    public boolean contains(int id) {
        throw refused("contains");
    }

    @Override
    public int size() {
        throw refused("size");
    }
}
