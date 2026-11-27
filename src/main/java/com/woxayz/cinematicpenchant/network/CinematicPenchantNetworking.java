package com.woxayz.cinematicpenchant.network;

import com.woxayz.cinematicpenchant.CinematicPenchant;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CinematicPenchantNetworking {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CinematicPenchant.MOD_ID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals
    );

    private CinematicPenchantNetworking() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, SlotBookPayload.class, SlotBookPayload::encode, SlotBookPayload::decode,
                (payload, context) -> {
                    context.get().enqueueWork(() -> SlotBooks.set(payload));
                    context.get().setPacketHandled(true);
                });
    }

    public static void sendBook(ServerLevel level, ChunkPos chunk, SlotBookPayload payload) {
        CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunk(chunk.x, chunk.z)), payload);
    }
}
