package com.example.tcwings;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
@Mod(modid=TCWings.MODID,name=TCWings.NAME,version=TCWings.VERSION)
public class TCWings {
 public static final String MODID="tcwings", NAME="TC Wings", VERSION="0.2.0";
 public static SimpleNetworkWrapper NETWORK;
 public static boolean loseFlightPowerOnHit = true;
 @Mod.EventHandler public void preInit(FMLPreInitializationEvent e){
  Configuration config = new Configuration(e.getSuggestedConfigurationFile());
  config.load();
  Property hitFlightProperty = config.get("flight", "loseFlightPowerOnHit", true,
      "When enabled, taking damage during powered wing flight depletes all remaining flight fuel. Gliding remains available until landing. "
      + "Changing this option requires a full Minecraft restart to take effect.");
  hitFlightProperty.setRequiresMcRestart(true);
  loseFlightPowerOnHit = hitFlightProperty.getBoolean();
  if(config.hasChanged()) config.save();
  NETWORK=NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
  NETWORK.registerMessage(FlightInputMessage.Handler.class,FlightInputMessage.class,0,Side.SERVER);
  NETWORK.registerMessage(FlightStateMessage.ClientHandler.class,FlightStateMessage.class,1,Side.CLIENT);
 }
 @Mod.EventHandler public void init(FMLInitializationEvent e){ }
}
