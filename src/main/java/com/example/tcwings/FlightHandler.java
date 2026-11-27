package com.example.tcwings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid=TCWings.MODID)
public final class FlightHandler {
 private FlightHandler(){}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END || e.side.isClient() || !(e.player instanceof EntityPlayerMP))return;
  WingFlightLogic.update((EntityPlayerMP)e.player);
 }
 @SubscribeEvent public static void fall(LivingFallEvent e){
  if(e.getEntityLiving() instanceof EntityPlayerMP){EntityPlayerMP p=(EntityPlayerMP)e.getEntityLiving();if(WingFlightLogic.isGlidingOrFlying(p)){e.setCanceled(true);p.fallDistance=0;}}
 }
}
