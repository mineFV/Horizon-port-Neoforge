package net.minecraft.world.level.block.entity.vault;

/** The stand-in for the game's VaultState: its values and their names (observed). */
public enum VaultState implements net.minecraft.util.StringRepresentable {
    INACTIVE("inactive"),
    ACTIVE("active"),
    UNLOCKING("unlocking"),
    EJECTING("ejecting");

    private final String name;

    VaultState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int lightLevel() {
        return switch (this) {
            case INACTIVE -> 6;
            default -> 12;
        };
    }
}
