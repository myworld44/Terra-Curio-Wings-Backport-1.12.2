package com.example.tcwings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public final class WingFlightLogic {
 private static final String TYPE="tcw_type",FUEL="tcw_fuel",ACTIVE="tcw_active";
 private static final String GLIDE="tcw_glide", WAS_AIRBORNE="tcw_was_airborne", LANDING_LOCK="tcw_landing_lock";
 private WingFlightLogic(){}
 // Flight duration is in game ticks (20 ticks = 1 second). Values are the Terraria wiki flight times
 // with a light nerf (Terraria ticks x 2/3, i.e. 2x Terraria's real-time duration).
 // Horizontal speeds are the Terraria wiki speeds in tiles/second, scaled by H_SCALE into blocks/second.
 // Only wings that can hover in Terraria (Betsy's, Nebula) have a hoverTps value; everything else cannot hover.
 private static final double H_SCALE=0.7935D;
 private static final class Stats {final int ticks;final double tps,hoverTps,lift,upCap,glideCap;
  Stats(int t,double tps,double hoverTps,double l,double u,double g){ticks=t;this.tps=tps;this.hoverTps=hoverTps;lift=l;upCap=u;glideCap=g;}
  boolean canHover(){return hoverTps>0.0D;}
  double hCap(boolean hovering){return (hovering&&canHover()?hoverTps:tps)*H_SCALE/20.0D;}}
 private static Stats stats(String n){
  // Fledgling: 19 ticks (28 x 2/3), 11.25 tiles/s
  if(n.equals("fledgling_wings"))return new Stats(19,11.25D,0,0.018,0.30,0.12);
  // Angel, Demon: 67 ticks, 23.44 tiles/s
  if(n.equals("angel_wings")||n.equals("demon_wings"))return new Stats(67,23.4375D,0,0.024,0.42,0.14);
  // Fairy: 87 ticks, 25.31 tiles/s
  if(n.equals("fairy_wings"))return new Stats(87,25.3125D,0,0.024,0.42,0.14);
  // Leaf, Bat, Bee, Butterfly: 107 ticks, 28.13 tiles/s
  if(n.equals("leaf_wings")||n.equals("bat_wings")||n.equals("bee_wings")||n.equals("butterfly_wings"))return new Stats(107,28.125D,0,0.024,0.42,0.14);
  // Fin, Frozen, Harpy: 87 ticks, 25.31 tiles/s
  if(n.equals("fin_wings")||n.equals("frozen_wings")||n.equals("harpy_wings"))return new Stats(87,25.3125D,0,0.027,0.46,0.15);
  // Flame: 107 ticks, 28.13 tiles/s
  if(n.equals("flame_wings"))return new Stats(107,28.125D,0,0.027,0.46,0.15);
  // Beetle, Bone, Mothron, Spectre: 113 ticks, 28.13 tiles/s
  if(n.equals("beetle_wings")||n.equals("bone_wings")||n.equals("mothron_wings")||n.equals("spectre_wings"))return new Stats(113,28.125D,0,0.027,0.46,0.15);
  // Steampunk, Spooky, Tattered, Festive: 120 ticks, 28.13 tiles/s
  if(n.equals("steampunk_wings")||n.equals("spooky_wings")||n.equals("tattered_wings")||n.equals("festive_wings"))return new Stats(120,28.125D,0,0.027,0.46,0.15);
  // Betsy's: 100 ticks, 26.25 tiles/s, hovers at 45 tiles/s
  if(n.equals("betsys_wings"))return new Stats(100,26.25D,45.0D,0.032,0.55,0.16);
  // Empress: 100 ticks, 30 tiles/s, no hover
  if(n.equals("empress_wings"))return new Stats(100,30.0D,0,0.034,0.58,0.16);
  // Fishron: 120 ticks, 30 tiles/s, no hover
  if(n.equals("fishron_wings"))return new Stats(120,30.0D,0,0.030,0.52,0.16);
  // Nebula: 120 ticks, 24.38 tiles/s, hovers at 45 tiles/s
  if(n.equals("nebula_wings"))return new Stats(120,24.375D,45.0D,0.032,0.55,0.16);
  // Solar, Stardust: 120 ticks, 33.75 tiles/s, no hover
  if(n.equals("solar_wings")||n.equals("stardust"))return new Stats(120,33.75D,0,0.032,0.55,0.16);
  return new Stats(113,28.125D,0,0.027,0.46,0.15);
 }
 public static void update(EntityPlayer p){
  NBTTagCompound n=p.getEntityData();
  if(p.capabilities.isFlying || p.isElytraFlying()){
   n.setBoolean(GLIDE,false);n.setBoolean(ACTIVE,false);n.setBoolean(WAS_AIRBORNE,false);n.setBoolean(LANDING_LOCK,false);return;
  }
  ItemStack chest=p.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
  if(!AttachWingsRecipe.hasWing(chest)){
   // Keep the shared fuel and airborne state when wings are removed. Otherwise,
   // removing/re-equipping a different pair could reset flight without landing.
   n.setBoolean(ACTIVE,false);n.setBoolean(GLIDE,false);
   if(!p.onGround){
    n.setBoolean(WAS_AIRBORNE,true);
   }else{
    if(n.getBoolean(WAS_AIRBORNE)){
     String lastWing=n.getString(TYPE);
     if(!lastWing.isEmpty())n.setInteger(FUEL,stats(lastWing).ticks);
    }else if(!n.getString(TYPE).isEmpty()){
     n.setInteger(FUEL,stats(n.getString(TYPE)).ticks);
    }
    n.setBoolean(WAS_AIRBORNE,false);n.setBoolean(LANDING_LOCK,false);
   }
   return;
  }
  String wing=AttachWingsRecipe.getWingName(chest);Stats s=stats(wing);
  if(!wing.equals(n.getString(TYPE))){
   n.setString(TYPE,wing);
   // A new wing may have a shorter duration, but changing wings never grants fuel.
   if(n.hasKey(FUEL))n.setInteger(FUEL,Math.min(n.getInteger(FUEL),s.ticks));
   else n.setInteger(FUEL,s.ticks);
   n.setBoolean(ACTIVE,false);
  }

  boolean jump=n.getBoolean("tcw_jump");
  int fuel=n.getInteger(FUEL);
  n.setBoolean(GLIDE,false);

  // Detect an actual landing. Refill fuel, but latch flight until Space is released
  // so holding Space through a glide landing cannot repeatedly launch the player.
  if(!p.onGround){
   n.setBoolean(WAS_AIRBORNE,true);
  }else if(n.getBoolean(WAS_AIRBORNE)){
   n.setBoolean(WAS_AIRBORNE,false);
   n.setBoolean(LANDING_LOCK,true);
   n.setInteger(FUEL,s.ticks);
   n.setBoolean(ACTIVE,false);
   fuel=s.ticks;
  }

  if(p.onGround && !jump){
   n.setInteger(FUEL,s.ticks);
   n.setBoolean(ACTIVE,false);
   n.setBoolean(GLIDE,false);
   n.setBoolean(LANDING_LOCK,false);
   return;
  }
  if(p.onGround && jump && n.getBoolean(LANDING_LOCK)){
   n.setBoolean(ACTIVE,false);
   n.setBoolean(GLIDE,false);
   return;
  }

  if(jump && fuel>0){
   n.setBoolean(ACTIVE,true);
   n.setInteger(FUEL,fuel-1);
   if(p.onGround){
    p.motionY=Math.max(p.motionY,0.42D);
   }else if(s.canHover() && n.getBoolean("tcw_shift")){
    p.motionY=0.0D;p.fallDistance=0;
   }else{
    p.motionY=Math.min(s.upCap,Math.max(p.motionY,0.0D)+0.08D+s.lift);
   }
   p.isAirBorne=true;p.fallDistance=0;
   applyHorizontalMovement(p,n,s,!p.onGround && s.canHover() && n.getBoolean("tcw_shift"));
   // Exhaustion is applied only on the logical server, preventing double hunger drain.
   if(!p.world.isRemote && !p.capabilities.isCreativeMode)p.addExhaustion(0.01F);
  }else if(jump && fuel<=0 && !p.onGround){
   n.setBoolean(GLIDE,true);
   // Hold jump after exhausting fuel to glide. Releasing jump allows normal falling.
   if(p.motionY < -s.glideCap*2.0D)p.motionY=-s.glideCap*2.0D;
   applyHorizontalMovement(p,n,s,false);
   p.fallDistance=0;
   if(!p.world.isRemote && !p.capabilities.isCreativeMode)p.addExhaustion(0.0025F);
  }
  if(!jump)n.setBoolean(ACTIVE,false);
 }
 private static void applyHorizontalMovement(EntityPlayer p,NBTTagCompound n,Stats s,boolean hovering){
  double f=(n.getBoolean("tcw_fwd")?1:0)-(n.getBoolean("tcw_back")?1:0);double st=(n.getBoolean("tcw_right")?1:0)-(n.getBoolean("tcw_left")?1:0);
  double len=Math.sqrt(f*f+st*st);if(len>1){f/=len;st/=len;}
  double yaw=Math.toRadians(p.rotationYaw),sin=Math.sin(yaw),cos=Math.cos(yaw);
  double ax=-sin*f-cos*st,az=cos*f-sin*st;
  double cap=s.hCap(hovering);
  // Sprinting provides a 10% horizontal flight-speed bonus without changing wing stats.
  if(p.isSprinting())cap*=1.10D;
  double targetX=ax*cap,targetZ=az*cap;
  p.motionX+=(targetX-p.motionX)*0.30D;
  p.motionZ+=(targetZ-p.motionZ)*0.30D;clampHorizontal(p,cap);
 }
 private static void clampHorizontal(EntityPlayer p,double cap){double h=Math.sqrt(p.motionX*p.motionX+p.motionZ*p.motionZ);if(h>cap){p.motionX=p.motionX/h*cap;p.motionZ=p.motionZ/h*cap;}}
 public static boolean isPoweredFlight(EntityPlayer p){
  return AttachWingsRecipe.hasWing(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST))
      && !p.capabilities.isFlying && !p.isElytraFlying()
      && p.getEntityData().getBoolean(ACTIVE);
 }
 public static void depleteFlightPower(EntityPlayer p){
  if(!AttachWingsRecipe.hasWing(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST)))return;
  if(p.capabilities.isFlying || p.isElytraFlying())return;
  NBTTagCompound n=p.getEntityData();
  n.setInteger(FUEL,0);
  n.setBoolean(ACTIVE,false);
  n.setBoolean(GLIDE,false);
 }
 public static boolean isGlidingOrFlying(EntityPlayer p){return AttachWingsRecipe.hasWing(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST));}
}
