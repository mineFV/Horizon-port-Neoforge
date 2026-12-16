package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.world.item.TooltipFlag;

/** TooltipFlag: NORMAL's and ADVANCED's members, Default's as a record's, and asCreative. */
final class TooltipProbe {
    private TooltipProbe() {}

    static void run() {
        p("tooltip flags", () -> TooltipFlag.NORMAL.isAdvanced() + " " + TooltipFlag.NORMAL.isCreative() + " " + TooltipFlag.ADVANCED.isAdvanced() + " "
                + TooltipFlag.ADVANCED.isCreative() + " " + TooltipFlag.NORMAL.advanced() + " " + TooltipFlag.ADVANCED.creative());
        p("tooltip flag records", () -> {
            TooltipFlag.Default creative = TooltipFlag.NORMAL.asCreative();
            TooltipFlag.Default same = new TooltipFlag.Default(false, true);
            return creative.advanced() + " " + creative.creative() + " " + creative.isCreative() + " " + creative + " " + creative.equals(same) + " "
                    + (creative.hashCode() == same.hashCode()) + " " + TooltipFlag.ADVANCED.asCreative() + " " + TooltipFlag.NORMAL.equals(new TooltipFlag.Default(false, false));
        });
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
