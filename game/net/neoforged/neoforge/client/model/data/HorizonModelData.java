package net.neoforged.neoforge.client.model.data;

/** Not NeoForge's: what a block entity tells its model, as a line for Horizon's side to draw it by: the places of what it chooses from (an enum's, a list of them: "012010"). Of anything else, nothing. */
public final class HorizonModelData {
    private HorizonModelData() {}

    public static String text(ModelData data) {
        if (data == null || data.getProperties().size() != 1) return "";
        Object value = data.get((ModelProperty<?>) data.getProperties().iterator().next());
        // One that is there, with nothing to say (a ModelProperty<Void>).
        if (value == null) return "1";
        if (value instanceof Enum<?> one) return Integer.toString(one.ordinal());
        if (value instanceof Boolean yes) return yes ? "1" : "0";
        if (!(value instanceof Enum<?>[] all)) return "";
        StringBuilder out = new StringBuilder();
        for (Enum<?> one : all) {
            if (one == null || one.ordinal() > 9) return "";
            out.append(one.ordinal());
        }
        return out.toString();
    }
}
