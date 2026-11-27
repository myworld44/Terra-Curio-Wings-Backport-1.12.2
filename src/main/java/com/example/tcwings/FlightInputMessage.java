package com.example.tcwings;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
public class FlightInputMessage implements IMessage {
 public boolean jump,forward,back,left,right,shift;
 public FlightInputMessage(){}
 public FlightInputMessage(boolean j,boolean f,boolean b,boolean l,boolean r,boolean sh){jump=j;forward=f;back=b;left=l;right=r;shift=sh;}
 public void fromBytes(ByteBuf b){jump=b.readBoolean();forward=b.readBoolean();back=b.readBoolean();left=b.readBoolean();right=b.readBoolean();shift=b.readBoolean();}
 public void toBytes(ByteBuf b){b.writeBoolean(jump);b.writeBoolean(forward);b.writeBoolean(back);b.writeBoolean(left);b.writeBoolean(right);b.writeBoolean(shift);}
 public static class Handler implements IMessageHandler<FlightInputMessage,IMessage>{
  public IMessage onMessage(final FlightInputMessage m,final MessageContext c){final EntityPlayerMP p=c.getServerHandler().player;p.getServerWorld().addScheduledTask(new Runnable(){public void run(){if(p.isEntityAlive()){p.getEntityData().setBoolean("tcw_jump",m.jump);p.getEntityData().setBoolean("tcw_fwd",m.forward);p.getEntityData().setBoolean("tcw_back",m.back);p.getEntityData().setBoolean("tcw_left",m.left);p.getEntityData().setBoolean("tcw_right",m.right);p.getEntityData().setBoolean("tcw_shift",m.shift);}}});return null;}
 }
}
