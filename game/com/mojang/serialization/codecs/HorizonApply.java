package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function12;
import com.mojang.datafixers.util.Function13;
import com.mojang.datafixers.util.Function14;
import com.mojang.datafixers.util.Function15;
import com.mojang.datafixers.util.Function16;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.util.Function9;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Not the game's: a record's function (Products' apply was given) applied to its fields' values. */
final class HorizonApply {
    private HorizonApply() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object apply(Object f, Object[] v) {
        return switch (v.length) {
            case 1 -> ((Function) f).apply(v[0]);
            case 2 -> ((BiFunction) f).apply(v[0], v[1]);
            case 3 -> ((Function3) f).apply(v[0], v[1], v[2]);
            case 4 -> ((Function4) f).apply(v[0], v[1], v[2], v[3]);
            case 5 -> ((Function5) f).apply(v[0], v[1], v[2], v[3], v[4]);
            case 6 -> ((Function6) f).apply(v[0], v[1], v[2], v[3], v[4], v[5]);
            case 7 -> ((Function7) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
            case 8 -> ((Function8) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7]);
            case 9 -> ((Function9) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8]);
            case 10 -> ((Function10) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9]);
            case 11 -> ((Function11) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10]);
            case 12 -> ((Function12) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11]);
            case 13 -> ((Function13) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11], v[12]);
            case 14 -> ((Function14) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11], v[12], v[13]);
            case 15 -> ((Function15) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11], v[12], v[13], v[14]);
            case 16 -> ((Function16) f).apply(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11], v[12], v[13], v[14], v[15]);
            default -> throw new IllegalArgumentException("a record of " + v.length + " fields (horizon-port-neoforge)");
        };
    }
}
