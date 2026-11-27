package com.example.tcwings;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Depletes powered wing flight after the player actually takes damage. */
@Mod.EventBusSubscriber(modid = TCWings.MODID)
public final class FlightDamageHandler {
    private FlightDamageHandler() {}

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!TCWings.loseFlightPowerOnHit) return;
        if (!(event.getEntityLiving() instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        if (!WingFlightLogic.isPoweredFlight(player)) return;

        WingFlightLogic.depleteFlightPower(player);
        if (TCWings.NETWORK != null) {
            TCWings.NETWORK.sendTo(new FlightStateMessage(), player);
        }
    }
}
