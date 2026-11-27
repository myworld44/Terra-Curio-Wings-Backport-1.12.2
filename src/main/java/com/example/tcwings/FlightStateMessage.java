package com.example.tcwings;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server-to-client notification that powered wing flight was interrupted. */
public class FlightStateMessage implements IMessage {
    public FlightStateMessage() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class ClientHandler implements IMessageHandler<FlightStateMessage, IMessage> {
        @Override
        public IMessage onMessage(FlightStateMessage message, MessageContext context) {
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    EntityPlayerSP player = Minecraft.getMinecraft().player;
                    if (player != null) {
                        WingFlightLogic.depleteFlightPower(player);
                    }
                }
            });
            return null;
        }
    }
}
