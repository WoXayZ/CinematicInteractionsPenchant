package com.woxayz.cinematicpenchant.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/**
 * Slot 1 when it is not lapis. Cinematic Interactions' enchant display can only carry a lapis count.
 */
public record SlotBookPayload(BlockPos pos, int side, ItemStack book) {
    public static void encode(SlotBookPayload payload, FriendlyByteBuf buf) {
        buf.writeBlockPos(payload.pos());
        buf.writeByte(payload.side());
        buf.writeItem(payload.book());
    }

    public static SlotBookPayload decode(FriendlyByteBuf buf) {
        return new SlotBookPayload(buf.readBlockPos(), buf.readByte(), buf.readItem());
    }
}
