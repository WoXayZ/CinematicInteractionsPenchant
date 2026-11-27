package com.woxayz.cinematicpenchant.client;

import com.woxayz.cinematicpenchant.network.SlotBooks;

import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;

/**
 * Cinematic Interactions drops its enchant display on chunk unload, level unload and logout.
 * The slot-1 book is not in that map, so it leaves on the same three paths.
 */
public final class SlotBookEvents {
    private SlotBookEvents() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(SlotBookEvents::onChunkUnload);
        MinecraftForge.EVENT_BUS.addListener(SlotBookEvents::onLevelUnload);
        MinecraftForge.EVENT_BUS.addListener(SlotBookEvents::onLogout);
    }

    private static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) SlotBooks.unloadChunk(event.getChunk().getPos());
    }

    private static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) SlotBooks.clear();
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SlotBooks.clear();
    }
}
