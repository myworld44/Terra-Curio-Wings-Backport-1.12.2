package com.example.tcwings;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;
public class RemoveWingsRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
 private ItemStack[] inputs(InventoryCrafting inv) {
  ItemStack chest=ItemStack.EMPTY, shears=ItemStack.EMPTY;
  for(int i=0;i<inv.getSizeInventory();i++){
   ItemStack s=inv.getStackInSlot(i); if(s.isEmpty()) continue;
   if(AttachWingsRecipe.hasWing(s) && chest.isEmpty()) chest=s;
   else if(s.getItem() instanceof ItemShears && shears.isEmpty()) shears=s;
   else return null;
  }
  return chest.isEmpty()||shears.isEmpty()?null:new ItemStack[]{chest,shears};
 }
 public boolean matches(InventoryCrafting inv,World world){return inputs(inv)!=null;}
 public ItemStack getCraftingResult(InventoryCrafting inv){
  ItemStack[] a=inputs(inv); if(a==null)return ItemStack.EMPTY;
  ItemStack result=a[0].copy(); result.getTagCompound().removeTag("TCWingsType");
  return result;
 }
 public boolean canFit(int w,int h){return w*h>=2;}
 public ItemStack getRecipeOutput(){return ItemStack.EMPTY;}
 public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv){
  NonNullList<ItemStack> list=NonNullList.withSize(inv.getSizeInventory(),ItemStack.EMPTY);
  for(int i=0;i<inv.getSizeInventory();i++){
   ItemStack s=inv.getStackInSlot(i);
   if(s.getItem() instanceof ItemShears){
    ItemStack tool=s.copy(); tool.setCount(1); tool.setItemDamage(tool.getItemDamage()+1);
    if(tool.getItemDamage()<tool.getMaxDamage())list.set(i,tool);
   }
  }
  return list;
 }
}