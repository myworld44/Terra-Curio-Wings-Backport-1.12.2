package com.example.tcwings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(modid = TCWings.MODID, value = Side.CLIENT)
public final class WingTooltipEvents {
    private WingTooltipEvents() {}
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!AttachWingsRecipe.hasWing(stack)) return;
        String name = AttachWingsRecipe.getWingName(stack);
        if (name.isEmpty()) return;
        Item wing = Item.REGISTRY.getObject(new ResourceLocation(TCWings.MODID, name));
        if (!(wing instanceof WingItem)) return;
        TextFormatting color = colorForWing(name);
        event.getToolTip().add(color + "Wing: " + new ItemStack(wing).getDisplayName() + TextFormatting.RESET);
    }

    private static TextFormatting colorForWing(String name) {
        switch (name) {
            case "angel_wings": return TextFormatting.LIGHT_PURPLE;
            case "bat_wings": return TextFormatting.DARK_PURPLE;
            case "bee_wings": return TextFormatting.GOLD;
            case "beetle_wings": return TextFormatting.DARK_GREEN;
            case "betsys_wings": return TextFormatting.GOLD;
            case "bone_wings": return TextFormatting.GRAY;
            case "butterfly_wings": return TextFormatting.GOLD;
            case "demon_wings": return TextFormatting.DARK_PURPLE;
            case "empress_wings": return TextFormatting.LIGHT_PURPLE;
            case "fairy_wings": return TextFormatting.YELLOW;
            case "festive_wings": return TextFormatting.RED;
            case "fin_wings": return TextFormatting.BLUE;
            case "fishron_wings": return TextFormatting.DARK_AQUA;
            case "fledgling_wings": return TextFormatting.WHITE;
            case "flame_wings": return TextFormatting.RED;
            case "frozen_wings": return TextFormatting.AQUA;
            case "harpy_wings": return TextFormatting.DARK_AQUA;
            case "leaf_wings": return TextFormatting.GREEN;
            case "mothron_wings": return TextFormatting.GOLD;
            case "nebula_wings": return TextFormatting.DARK_PURPLE;
            case "solar_wings": return TextFormatting.GOLD;
            case "spectre_wings": return TextFormatting.AQUA;
            case "spooky_wings": return TextFormatting.GOLD;
            case "steampunk_wings": return TextFormatting.GOLD;
            case "tattered_wings": return TextFormatting.DARK_GRAY;
            case "stardust": return TextFormatting.AQUA;
            default: return TextFormatting.WHITE;
        }
    }
}
