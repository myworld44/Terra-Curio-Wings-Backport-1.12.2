package com.example.tcwings;
import net.minecraft.item.Item;
public class WingItem extends Item { public WingItem(String n){setRegistryName(TCWings.MODID,n);setTranslationKey(TCWings.MODID+"."+n);setCreativeTab(net.minecraft.creativetab.CreativeTabs.MISC);setMaxStackSize(1);} }
