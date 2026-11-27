package com.example.tcwings;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(value=Side.CLIENT,modid=TCWings.MODID)
public final class ClientModelRegistry {
 private ClientModelRegistry(){}
 @SubscribeEvent public static void register(ModelRegistryEvent e){for(Item i:ModItems.WINGS)ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));}
}
