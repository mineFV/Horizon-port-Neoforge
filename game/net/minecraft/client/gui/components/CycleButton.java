package net.minecraft.client.gui.components;

import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

/** The stand-in for the game's CycleButton: a choice that goes round at each press, the other way with Shift or the wheel (observed: probe/client/WidgetProbe). */
public class CycleButton<T> extends AbstractButton {
    public static final BooleanSupplier DEFAULT_ALT_LIST_SELECTOR = Screen::hasAltDown;
    private static final List<Boolean> BOTH = List.of(Boolean.TRUE, Boolean.FALSE);

    private final Component name;
    private final Builder<T> as;
    private final OnValueChange<T> told;
    private int at;
    private T value;

    CycleButton(int x, int y, int width, int height, Component name, Builder<T> as, T value, OnValueChange<T> told) {
        super(x, y, width, height, as.message(name, value));
        this.name = name;
        this.as = as;
        this.told = told;
        this.at = as.values.getDefaultList().indexOf(value);
        this.value = value;
        explain();
    }

    private void explain() {
        setTooltip(as.tooltip.apply(value));
    }

    @Override
    public void onPress() {
        goes(Screen.hasShiftDown() ? -1 : 1);
    }

    private void goes(int by) {
        List<T> all = as.values.getSelectedList();
        at = Mth.positiveModulo(at + by, all.size());
        T now = all.get(at);
        becomes(now);
        told.onValueChange(this, now);
    }

    /** What comes after it, which a narrator says. */
    private T after(int by) {
        List<T> all = as.values.getSelectedList();
        return all.get(Mth.positiveModulo(at + by, all.size()));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0.0) goes(-1);
        else if (scrollY < 0.0) goes(1);
        return true;
    }

    /** One that isn't among them is shown all the same, and those go on from where they were. */
    public void setValue(T value) {
        int found = as.values.getSelectedList().indexOf(value);
        if (found >= 0) at = found;
        becomes(value);
    }

    private void becomes(T now) {
        setMessage(as.message(name, now));
        value = now;
        explain();
    }

    public T getValue() {
        return value;
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return as.narration.apply(this);
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.CycleButton.updateWidgetNarration");
    }

    public MutableComponent createDefaultNarrationMessage() {
        return wrapDefaultNarrationMessage(as.alone ? as.named(name, value) : getMessage());
    }

    public static <T> Builder<T> builder(Function<T, Component> valueStringifier) {
        return new Builder<>(valueStringifier);
    }

    public static Builder<Boolean> booleanBuilder(Component componentOn, Component componentOff) {
        return new Builder<Boolean>(on -> on ? componentOn : componentOff).withValues(BOTH);
    }

    public static Builder<Boolean> onOffBuilder() {
        return booleanBuilder(CommonComponents.OPTION_ON, CommonComponents.OPTION_OFF);
    }

    public static Builder<Boolean> onOffBuilder(boolean initialValue) {
        return onOffBuilder().withInitialValue(initialValue);
    }

    public static class Builder<T> {
        private final Function<T, Component> shown;
        private T first;
        private OptionInstance.TooltipSupplier<T> tooltip = value -> null;
        private Function<CycleButton<T>, MutableComponent> narration = CycleButton::createDefaultNarrationMessage;
        private ValueListSupplier<T> values = ValueListSupplier.create(List.<T>of());
        private boolean alone;

        public Builder(Function<T, Component> valueStringifier) {
            this.shown = valueStringifier;
        }

        private Component message(Component name, T value) {
            return alone ? shown.apply(value) : named(name, value);
        }

        private MutableComponent named(Component name, T value) {
            return CommonComponents.optionNameValue(name, shown.apply(value));
        }

        public Builder<T> withValues(Collection<T> values) {
            return withValues(ValueListSupplier.create(values));
        }

        @SafeVarargs
        public final Builder<T> withValues(T... values) {
            return withValues(List.of(values));
        }

        public Builder<T> withValues(List<T> defaultList, List<T> selectedList) {
            return withValues(ValueListSupplier.create(DEFAULT_ALT_LIST_SELECTOR, defaultList, selectedList));
        }

        public Builder<T> withValues(BooleanSupplier altListSelector, List<T> defaultList, List<T> selectedList) {
            return withValues(ValueListSupplier.create(altListSelector, defaultList, selectedList));
        }

        public Builder<T> withValues(ValueListSupplier<T> values) {
            this.values = values;
            return this;
        }

        public Builder<T> withTooltip(OptionInstance.TooltipSupplier<T> tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder<T> withInitialValue(T initialValue) {
            this.first = initialValue;
            return this;
        }

        public Builder<T> withCustomNarration(Function<CycleButton<T>, MutableComponent> narrationProvider) {
            this.narration = narrationProvider;
            return this;
        }

        public Builder<T> displayOnlyValue() {
            this.alone = true;
            return this;
        }

        public CycleButton<T> create(Component message, OnValueChange<T> onValueChange) {
            return create(0, 0, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT, message, onValueChange);
        }

        public CycleButton<T> create(int x, int y, int width, int height, Component name) {
            return create(x, y, width, height, name, (button, value) -> {});
        }

        public CycleButton<T> create(int x, int y, int width, int height, Component name, OnValueChange<T> onValueChange) {
            List<T> all = values.getDefaultList();
            if (all.isEmpty()) throw new IllegalStateException("No values for cycle button");
            return new CycleButton<>(x, y, width, height, name, this, first != null ? first : all.get(0), onValueChange);
        }
    }

    public interface OnValueChange<T> {
        void onValueChange(CycleButton<T> cycleButton, T value);
    }

    public interface ValueListSupplier<T> {
        List<T> getSelectedList();

        List<T> getDefaultList();

        static <T> ValueListSupplier<T> create(Collection<T> values) {
            List<T> all = List.copyOf(values);
            return new HorizonChoices<>(() -> false, all, all);
        }

        static <T> ValueListSupplier<T> create(BooleanSupplier altListSelector, List<T> defaultList, List<T> selectedList) {
            return new HorizonChoices<>(altListSelector, List.copyOf(defaultList), List.copyOf(selectedList));
        }
    }
}
