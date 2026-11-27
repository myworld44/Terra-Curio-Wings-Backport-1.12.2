package com.example.tcwings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(value=Side.CLIENT,modid=TCWings.MODID)
public final class ClientFlightHandler {
 private ClientFlightHandler(){}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;Minecraft mc=Minecraft.getMinecraft();EntityPlayerSP p=mc.player;if(p==null||mc.world==null||mc.isGamePaused()||TCWings.NETWORK==null)return;if(!AttachWingsRecipe.hasWing(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST))){WingFlightLogic.update(p);p.getEntityData().setBoolean("tcw_particle_active",false);return;}boolean j=mc.gameSettings.keyBindJump.isKeyDown(),f=mc.gameSettings.keyBindForward.isKeyDown(),b=mc.gameSettings.keyBindBack.isKeyDown(),l=mc.gameSettings.keyBindLeft.isKeyDown(),r=mc.gameSettings.keyBindRight.isKeyDown(),sh=mc.gameSettings.keyBindSneak.isKeyDown();
p.getEntityData().setBoolean("tcw_jump",j);p.getEntityData().setBoolean("tcw_fwd",f);p.getEntityData().setBoolean("tcw_back",b);p.getEntityData().setBoolean("tcw_left",l);p.getEntityData().setBoolean("tcw_right",r);p.getEntityData().setBoolean("tcw_shift",sh);
WingFlightLogic.update(p);
spawnTakeoffBurstIfNeeded(mc, p);
TCWings.NETWORK.sendToServer(new FlightInputMessage(mc.gameSettings.keyBindJump.isKeyDown(),mc.gameSettings.keyBindForward.isKeyDown(),mc.gameSettings.keyBindBack.isKeyDown(),mc.gameSettings.keyBindLeft.isKeyDown(),mc.gameSettings.keyBindRight.isKeyDown(),sh));}

 private static void spawnTakeoffBurstIfNeeded(Minecraft mc, EntityPlayerSP p){
  NBTTagCompound data=p.getEntityData();
  boolean active=WingFlightLogic.isPoweredFlight(p);
  boolean wasActive=data.getBoolean("tcw_particle_active");
  String wing=AttachWingsRecipe.getWingName(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST));
  float[] color=particleColor(wing);
  if(active && !wasActive){
   spawnWingBurst(mc, p, color[0], color[1], color[2]);
   data.setInteger("tcw_trail_tick", 0);
  }
  if(active){
   // Three-particle trail generation every 4 client ticks (5 generations/second).
   int trailTick=data.getInteger("tcw_trail_tick")+1;
   if(trailTick>=4){
    spawnWingTrail(mc, p, color[0], color[1], color[2]);
    trailTick=0;
   }
   data.setInteger("tcw_trail_tick", trailTick);
  }else{
   data.setInteger("tcw_trail_tick", 0);
  }
  data.setBoolean("tcw_particle_active", active);
 }

 // Takeoff burst emitted around the player's feet, tinted to match the equipped wings.
 private static void spawnWingBurst(Minecraft mc, EntityPlayerSP p, float red, float green, float blue){
  for(int i=0;i<20;i++){
   double angle=mc.world.rand.nextDouble()*Math.PI*2.0D;
   double radius=0.12D+mc.world.rand.nextDouble()*0.38D;
   double x=p.posX+Math.cos(angle)*radius;
   double y=p.posY+0.05D+mc.world.rand.nextDouble()*0.22D;
   double z=p.posZ+Math.sin(angle)*radius;
   mc.world.spawnParticle(EnumParticleTypes.REDSTONE,x,y,z,red,green,blue);
  }
 }

 // Three particles per generation, spread across the feet to leave a periodic trail.
 private static void spawnWingTrail(Minecraft mc, EntityPlayerSP p, float red, float green, float blue){
  for(int i=0;i<3;i++){
   double x=p.posX+(mc.world.rand.nextDouble()-0.5D)*0.42D;
   double y=p.posY+0.04D+mc.world.rand.nextDouble()*0.16D;
   double z=p.posZ+(mc.world.rand.nextDouble()-0.5D)*0.42D;
   mc.world.spawnParticle(EnumParticleTypes.REDSTONE,x,y,z,red,green,blue);
  }
 }

 private static float[] particleColor(String wing){
  switch(wing){
   case "angel_wings": return new float[]{0.78F,0.55F,1.0F};
   case "bat_wings": case "demon_wings": case "nebula_wings": return new float[]{0.38F,0.12F,0.62F};
   case "bee_wings": case "betsys_wings": case "butterfly_wings": case "mothron_wings": case "solar_wings": case "spooky_wings": case "steampunk_wings": return new float[]{1.0F,0.68F,0.12F};
   case "beetle_wings": case "leaf_wings": return new float[]{0.18F,0.55F,0.16F};
   case "bone_wings": return new float[]{0.72F,0.72F,0.72F};
   case "empress_wings": return new float[]{0.88F,0.55F,1.0F};
   case "fairy_wings": return new float[]{1.0F,0.92F,0.18F};
   case "festive_wings": case "flame_wings": return new float[]{1.0F,0.24F,0.08F};
   case "fin_wings": return new float[]{0.18F,0.35F,0.95F};
   case "fishron_wings": case "harpy_wings": return new float[]{0.08F,0.55F,0.68F};
   case "fledgling_wings": return new float[]{0.92F,0.92F,0.92F};
   case "frozen_wings": case "spectre_wings": case "stardust": return new float[]{0.25F,0.85F,1.0F};
   case "tattered_wings": return new float[]{0.32F,0.32F,0.32F};
   default: return new float[]{1.0F,1.0F,1.0F};
  }
 }
}
