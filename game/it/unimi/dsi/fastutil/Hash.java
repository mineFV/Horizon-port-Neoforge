package it.unimi.dsi.fastutil;

/**
 * The stand-in for fastutil's Hash: its load factors and initial size, and the strategy a custom hash table hashes and
 * compares its keys with (Object2ObjectOpenCustomHashMap).
 */
public interface Hash {
    int DEFAULT_INITIAL_SIZE = 16;
    float DEFAULT_LOAD_FACTOR = .75f;
    float FAST_LOAD_FACTOR = .5f;
    float VERY_FAST_LOAD_FACTOR = .25f;

    /** How a custom hash table hashes and compares its keys, in place of their own hashCode and equals. */
    interface Strategy<K> {
        int hashCode(K o);

        boolean equals(K a, K b);
    }
}
