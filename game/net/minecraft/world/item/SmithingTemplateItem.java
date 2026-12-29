package net.minecraft.world.item;

/** The stand-in for the game's SmithingTemplateItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SmithingTemplateItem extends net.minecraft.world.item.Item {

    public SmithingTemplateItem(net.minecraft.network.chat.Component p0, net.minecraft.network.chat.Component p1, net.minecraft.network.chat.Component p2, net.minecraft.network.chat.Component p3, net.minecraft.network.chat.Component p4, java.util.List<net.minecraft.resources.ResourceLocation> p5, java.util.List<net.minecraft.resources.ResourceLocation> p6, net.minecraft.world.flag.FeatureFlag[] p7) {
        super(new net.minecraft.world.item.Item.Properties());
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.appendHoverText");
    }

    public static net.minecraft.world.item.SmithingTemplateItem createNetheriteUpgradeTemplate() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.createNetheriteUpgradeTemplate");
    }

    public static net.minecraft.world.item.SmithingTemplateItem createArmorTrimTemplate(net.minecraft.resources.ResourceKey p0, net.minecraft.world.flag.FeatureFlag[] p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.createArmorTrimTemplate");
    }

    public static net.minecraft.world.item.SmithingTemplateItem createArmorTrimTemplate(net.minecraft.resources.ResourceLocation p0, net.minecraft.world.flag.FeatureFlag[] p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.createArmorTrimTemplate");
    }

    public net.minecraft.network.chat.Component getBaseSlotDescription() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.getBaseSlotDescription");
    }

    public net.minecraft.network.chat.Component getAdditionSlotDescription() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.getAdditionSlotDescription");
    }

    public java.util.List<net.minecraft.resources.ResourceLocation> getBaseSlotEmptyIcons() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.getBaseSlotEmptyIcons");
    }

    public java.util.List<net.minecraft.resources.ResourceLocation> getAdditionalSlotEmptyIcons() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SmithingTemplateItem.getAdditionalSlotEmptyIcons");
    }
}
