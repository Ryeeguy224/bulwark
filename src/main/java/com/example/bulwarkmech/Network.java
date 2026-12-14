package com.example.bulwarkmech;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Network {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BulwarkMod.MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Input(boolean fire, boolean rocket, boolean sprint) {}

    public static void register() {
        CHANNEL.registerMessage(0, Input.class,
                (msg, buf) -> {
                    buf.writeBoolean(msg.fire());
                    buf.writeBoolean(msg.rocket());
                    buf.writeBoolean(msg.sprint());
                },
                buf -> new Input(buf.readBoolean(), buf.readBoolean(), buf.readBoolean()),
                (msg, context) -> {
                    context.get().enqueueWork(() -> {
                        ServerPlayer player = context.get().getSender();
                        if (player != null && player.getVehicle() instanceof BulwarkEntity mech
                                && mech.getControllingPassenger() == player) {
                            mech.pilotInput(player, msg.fire(), msg.rocket(), msg.sprint());
                        }
                    });
                    context.get().setPacketHandled(true);
                });
    }
}
