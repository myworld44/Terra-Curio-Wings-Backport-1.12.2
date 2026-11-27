package com.example.tcwings;

import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.ResourceLocation;

@Mod.EventBusSubscriber(modid = TCWings.MODID)
public final class ModRecipes {
    private ModRecipes() {}

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        AttachWingsRecipe recipe = new AttachWingsRecipe();
        recipe.setRegistryName(new ResourceLocation(TCWings.MODID, "attach_wings"));
        event.getRegistry().register(recipe);
        RemoveWingsRecipe remove = new RemoveWingsRecipe();
        remove.setRegistryName(new ResourceLocation(TCWings.MODID, "remove_wings"));
        event.getRegistry().register(remove);
    }
}
