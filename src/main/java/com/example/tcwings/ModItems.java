package com.example.tcwings;
import java.util.ArrayList;import java.util.List;
import net.minecraft.item.Item;import net.minecraftforge.event.RegistryEvent;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=TCWings.MODID)
public final class ModItems {
 public static final List<Item> WINGS=new ArrayList<Item>();
 public static final String[] NAMES={"angel_wings","bat_wings","bee_wings","beetle_wings","betsys_wings","bone_wings","butterfly_wings","demon_wings","empress_wings","fairy_wings","festive_wings","fin_wings","fishron_wings","fledgling_wings","flame_wings","frozen_wings","harpy_wings","leaf_wings","mothron_wings","nebula_wings","solar_wings","spectre_wings","spooky_wings","steampunk_wings","tattered_wings","stardust"};
 private ModItems(){} @SubscribeEvent public static void register(RegistryEvent.Register<Item> e){for(String n:NAMES){Item i=new WingItem(n);e.getRegistry().register(i);WINGS.add(i);}}
}
