package com.example.tcwings;
import java.util.Collections;import java.util.Map;import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(value=Side.CLIENT,modid=TCWings.MODID)
public final class WingRenderEvents {
 private static final Map<RenderPlayer,Boolean> ADDED=Collections.synchronizedMap(new WeakHashMap<RenderPlayer,Boolean>());
 private WingRenderEvents(){}
 @SubscribeEvent public static void pre(RenderPlayerEvent.Pre e){RenderPlayer r=e.getRenderer();if(!ADDED.containsKey(r)){r.addLayer(new WingBackLayer(r));ADDED.put(r,Boolean.TRUE);}}
}
