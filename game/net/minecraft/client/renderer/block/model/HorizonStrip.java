package net.minecraft.client.renderer.block.model;

import net.minecraft.core.Direction;

/** The edges of one row (above, below) or column (left, right): from the first of its pixels that has one to the last. */
final class HorizonStrip {
    final Direction side;
    final int of;
    int first, last;

    HorizonStrip(Direction side, int of, int at) {
        this.side = side;
        this.of = of;
        this.first = this.last = at;
    }
}
