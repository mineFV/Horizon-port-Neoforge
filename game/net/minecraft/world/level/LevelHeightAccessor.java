package net.minecraft.world.level;

/**
 * The stand-in for the game's LevelHeightAccessor: a level's lowest block and its height, and what follows from them,
 * the highest block above it, its sections, and whether a block is outside them (observed on the probe's own heights,
 * `standins`, ChunkProbe). A server's level asks Horizon's world for its two (Level).
 */
public interface LevelHeightAccessor {
    int getHeight();

    int getMinBuildHeight();

    default int getMaxBuildHeight() {
        return getMinBuildHeight() + getHeight();
    }

    default int getSectionsCount() {
        return getMaxSection() - getMinSection();
    }

    default int getMinSection() {
        return net.minecraft.core.SectionPos.blockToSectionCoord(getMinBuildHeight());
    }

    default int getMaxSection() {
        return net.minecraft.core.SectionPos.blockToSectionCoord(getMaxBuildHeight() - 1) + 1;
    }

    default boolean isOutsideBuildHeight(net.minecraft.core.BlockPos pos) {
        return isOutsideBuildHeight(pos.getY());
    }

    default boolean isOutsideBuildHeight(int y) {
        return y < getMinBuildHeight() || y >= getMaxBuildHeight();
    }

    default int getSectionIndex(int y) {
        return getSectionIndexFromSectionY(net.minecraft.core.SectionPos.blockToSectionCoord(y));
    }

    default int getSectionIndexFromSectionY(int sectionY) {
        return sectionY - getMinSection();
    }

    default int getSectionYFromSectionIndex(int index) {
        return index + getMinSection();
    }
}
