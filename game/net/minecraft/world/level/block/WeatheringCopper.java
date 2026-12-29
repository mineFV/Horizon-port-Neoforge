package net.minecraft.world.level.block;

/** The stand-in for the game's WeatheringCopper, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface WeatheringCopper extends net.minecraft.world.level.block.ChangeOverTimeBlock {
    static net.minecraft.world.level.block.state.BlockState getFirst(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getFirst");
    }

    static net.minecraft.world.level.block.Block getFirst(net.minecraft.world.level.block.Block p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getFirst");
    }

    default java.util.Optional<net.minecraft.world.level.block.state.BlockState> getNext(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getNext");
    }

    static java.util.Optional<net.minecraft.world.level.block.Block> getNext(net.minecraft.world.level.block.Block p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getNext");
    }

    static java.util.Optional<net.minecraft.world.level.block.Block> getPrevious(net.minecraft.world.level.block.Block p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getPrevious");
    }

    static java.util.Optional<net.minecraft.world.level.block.state.BlockState> getPrevious(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getPrevious");
    }

    default float getChanceModifier() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopper.getChanceModifier");
    }

    public enum WeatherState implements net.minecraft.util.StringRepresentable {
        UNAFFECTED("unaffected"),
        EXPOSED("exposed"),
        WEATHERED("weathered"),
        OXIDIZED("oxidized");

        private final String name;

        WeatherState(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
