package net.minecraft.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's HoverEvent: what a text shows under the mouse, another text, an item or a being (observed: TextProbe). Its codec isn't here. */
public class HoverEvent {
    private final Action<?> action;
    private final Object value;

    public <T> HoverEvent(Action<T> action, T value) {
        this.action = action;
        this.value = value;
    }

    public Action<?> getAction() {
        return action;
    }

    /** Null when it shows another kind. */
    @SuppressWarnings("unchecked")
    public <T> T getValue(Action<T> actionType) {
        return action == actionType ? (T) value : null;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof HoverEvent e && action == e.action && Objects.equals(value, e.value);
    }

    @Override
    public String toString() {
        return "TypedHoverEvent[action=" + action + ", value=" + value + "]";
    }

    @Override
    public int hashCode() {
        return 31 * action.hashCode() + (value != null ? value.hashCode() : 0);
    }

    /** The stand-in for HoverEvent.Action: the three kinds. */
    public static class Action<T> implements net.minecraft.util.StringRepresentable {
        public static final Action<Component> SHOW_TEXT = new Action<>("show_text");
        public static final Action<ItemStackInfo> SHOW_ITEM = new Action<>("show_item");
        public static final Action<EntityTooltipInfo> SHOW_ENTITY = new Action<>("show_entity");
        private final String name;

        private Action(String name) {
            this.name = name;
        }

        public boolean isAllowedFromServer() {
            return true;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Override
        public String toString() {
            return "<action " + name + ">";
        }
    }

    /** The stand-in for HoverEvent.ItemStackInfo. */
    public static class ItemStackInfo {
        private final ItemStack stack;

        public ItemStackInfo(ItemStack stack) {
            this.stack = stack.copy();
        }

        public ItemStack getItemStack() {
            return stack.copy();
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof ItemStackInfo other && ItemStack.matches(stack, other.stack);
        }

        @Override
        public int hashCode() {
            return 31 * ItemStack.hashItemAndComponents(stack) + stack.getCount();
        }
    }

    /** The stand-in for HoverEvent.EntityTooltipInfo. */
    public static class EntityTooltipInfo {
        public final EntityType<?> type;
        public final UUID id;
        public final Optional<Component> name;

        public EntityTooltipInfo(EntityType<?> type, UUID id, Component name) {
            this(type, id, Optional.ofNullable(name));
        }

        public EntityTooltipInfo(EntityType<?> type, UUID id, Optional<Component> name) {
            this.type = type;
            this.id = id;
            this.name = name;
        }

        public List<Component> getTooltipLines() {
            List<Component> lines = new ArrayList<>();
            name.ifPresent(lines::add);
            lines.add(Component.translatable("gui.entity_tooltip.type", type.getDescription()));
            lines.add(Component.literal(id.toString()));
            return lines;
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof EntityTooltipInfo other && type == other.type && id.equals(other.id) && name.equals(other.name);
        }

        @Override
        public int hashCode() {
            return 31 * (31 * type.hashCode() + id.hashCode()) + name.hashCode();
        }
    }
}
