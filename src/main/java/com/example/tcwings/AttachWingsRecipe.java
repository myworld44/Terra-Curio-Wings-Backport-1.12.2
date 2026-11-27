package com.example.tcwings;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraft.item.crafting.IRecipe;

/**
 * One chestplate + one TC Wings item, in any two crafting-grid slots.
 * The chestplate stack is copied before adding the attachment tag.
 */
public class AttachWingsRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private static final String TAG_WING = "TCWingsType";

    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return find(inv, false) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        return find(inv, true);
    }

    private ItemStack find(InventoryCrafting inv, boolean makeResult) {
        ItemStack chest = ItemStack.EMPTY;
        String wingName = null;
        int chestCount = 0;
        int wingCount = 0;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof WingItem) {
                wingCount++;
                ResourceLocation regName = stack.getItem().getRegistryName();
                if (regName == null) {
                    return null;
                }
                wingName = regName.getPath();
            } else if (stack.getItem() instanceof ItemArmor
                    && ((ItemArmor) stack.getItem()).armorType == EntityEquipmentSlot.CHEST) {
                chestCount++;
                chest = stack;
            } else {
                return null;
            }
        }

        if (chestCount != 1 || wingCount != 1) return null;
        if (chest.hasTagCompound() && chest.getTagCompound().hasKey(TAG_WING, Constants.NBT.TAG_STRING)) {
            return null; // no stacking multiple wing attachments
        }

        if (!makeResult) return ItemStack.EMPTY;
        ItemStack result = chest.copy();
        NBTTagCompound tag = result.hasTagCompound() ? result.getTagCompound().copy() : new NBTTagCompound();
        tag.setString(TAG_WING, wingName);
        result.setTagCompound(tag);
        return result;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        return NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
    }

    public static boolean hasWing(ItemStack chestplate) {
        return !chestplate.isEmpty() && chestplate.hasTagCompound()
                && chestplate.getTagCompound().hasKey(TAG_WING, Constants.NBT.TAG_STRING);
    }

    public static String getWingName(ItemStack chestplate) {
        return hasWing(chestplate) ? chestplate.getTagCompound().getString(TAG_WING) : "";
    }

    static {
        // no-op; kept here to make the recipe tag key easy to find during prototype work
    }
}
