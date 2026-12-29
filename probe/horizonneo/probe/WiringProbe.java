package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What nearly every mod ties its blocks and items to the game with (2026-12-29): a block entity's ticker, what a dispenser does of a thrown item, an item's food, a stack's changed components. In a server only. */
final class WiringProbe {
    private WiringProbe() {}

    /** A block of a mod's with a block entity, as most write one. */
    static final class Machine extends BaseEntityBlock {
        Machine() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
            return simpleCodec(p -> new Machine());
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }

        static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> helped(BlockEntityType<A> asked, BlockEntityType<E> own, BlockEntityTicker<? super E> ticker) {
            return createTickerHelper(asked, own, ticker);
        }
    }

    static void run() {
        BlockEntityTicker<BlockEntity> ticker = (level, pos, state, entity) -> {};
        p("a ticker for its own kind", () -> (Object) Machine.helped(BlockEntityType.FURNACE, BlockEntityType.FURNACE, ticker) == (Object) ticker);
        p("a ticker for another kind", () -> Machine.helped(BlockEntityType.FURNACE, BlockEntityType.CHEST, ticker) + " " + Machine.helped(null, BlockEntityType.CHEST, ticker) + " " + (Machine.helped(null, null, ticker) == null));

        ProjectileItem.DispenseConfig plain = ProjectileItem.DispenseConfig.DEFAULT;
        p("how a dispenser throws by default", () -> plain.uncertainty() + " " + plain.power() + " " + plain.overrideDispenseEvent());
        p("how a dispenser throws, said", () -> {
            ProjectileItem.DispenseConfig made = ProjectileItem.DispenseConfig.builder().uncertainty(2.5F).power(3).overrideDispenseEvent(1018).positionFunction((source, direction) -> new Vec3(1, 2, 3)).build();
            return made.uncertainty() + " " + made.power() + " " + made.overrideDispenseEvent() + " " + at(made.positionFunction().getDispensePosition(null, null)) + " " + made.equals(plain);
        });
        BlockPos pos = new BlockPos(10, 64, -7);
        for (Direction d : Direction.values()) {
            BlockSource source = new BlockSource(GameProbe.level(), pos, BlockItemProbe.FACED.get().defaultBlockState().setValue(DispenserBlock.FACING, d), null);
            p("before a dispenser's mouth " + d, () -> at(source.center()) + at(DispenserBlock.getDispensePosition(source)) + at(DispenserBlock.getDispensePosition(source, 1.25, new Vec3(0.5, -0.25, 3)))
                    + at(plain.positionFunction().getDispensePosition(source, d)));
            for (Item item : List.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW, Items.SNOWBALL, Items.EGG, Items.EXPERIENCE_BOTTLE, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.FIREWORK_ROCKET,
                    Items.FIRE_CHARGE, Items.WIND_CHARGE)) {
                p("how a dispenser throws " + item + " " + d, () -> {
                    ProjectileItem.DispenseConfig c = ((ProjectileItem) item).createDispenseConfig();
                    // Some are thrown from a place taken at random.
                    return c.uncertainty() + " " + c.power() + " " + c.overrideDispenseEvent() + (item == Items.FIRE_CHARGE ? "" : at(c.positionFunction().getDispensePosition(source, d)));
                });
            }
        }
        p("a dispenser throws what isn't thrown", () -> new ProjectileDispenseBehavior(Items.STICK));
        p("a dispenser throws an arrow", () -> new ProjectileDispenseBehavior(Items.ARROW) != null);

        FoodProperties food = new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).build();
        p("an item eaten", () -> {
            Item.Properties of = new Item.Properties();
            return of.food(food) == of;
        });
        p("an item asking for a feature", () -> {
            Item.Properties of = new Item.Properties();
            return of.requiredFeatures(net.minecraft.world.flag.FeatureFlags.VANILLA) == of && of.attributes(ItemAttributeModifiers.EMPTY) == of;
        });

        DataComponentMap base = DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 16).set(DataComponents.RARITY, Rarity.RARE).set(DataComponents.DAMAGE, 0).build();
        DataComponentPatch patch = DataComponentPatch.builder().set(DataComponents.DAMAGE, 5).remove(DataComponents.RARITY).set(DataComponents.CUSTOM_NAME, Component.literal("x")).build();
        p("components changed by a patch", () -> said(PatchedDataComponentMap.fromPatch(base, patch)) + said(PatchedDataComponentMap.fromPatch(base, DataComponentPatch.EMPTY))
                + said(PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch)));
        p("components changed by a patch, and again", () -> {
            PatchedDataComponentMap m = PatchedDataComponentMap.fromPatch(base, patch);
            m.set(DataComponents.DAMAGE, 0);
            m.set(DataComponents.RARITY, Rarity.EPIC);
            m.remove(DataComponents.MAX_STACK_SIZE);
            return said(m) + m.asPatch().size() + m.equals(PatchedDataComponentMap.fromPatch(base, patch)) + patch.size();
        });

        for (Block b : List.of(Blocks.STONE, Blocks.OAK_LOG)) p("what a plain block opens " + b, () -> b.defaultBlockState().getMenuProvider(GameProbe.level(), pos));
    }

    private static String said(PatchedDataComponentMap m) {
        TreeSet<String> all = new TreeSet<>();
        m.forEach(c -> all.add(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(c.type()) + "=" + c.value()));
        return m.size() + " " + all + " " + new TreeSet<>(m.asPatch().entrySet().stream().map(e -> BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(e.getKey()) + "=" + e.getValue()).toList()) + ";";
    }

    private static String at(Position p) {
        return "(" + p.x() + " " + p.y() + " " + p.z() + ")";
    }
}
