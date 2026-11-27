package com.woxayz.cinematicpenchant.mixin;

import com.woxayz.cinematicpenchant.CinematicPenchant;

import archives.tater.penchant.menu.PenchantmentMenu;
import archives.tater.penchant.registry.PenchantFlag;

import dev.dyslexic.cinematic.station.MenuActions;
import dev.dyslexic.cinematic.station.Sessions;
import dev.dyslexic.cinematic.station.StationKind;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraftforge.network.NetworkHooks;

/**
 * Cinematic Interactions 0.18.30 Forge.
 * {@code MenuActions.open} asks the block for {@code getMenuProvider}, which is still the vanilla enchanting menu.
 * Penchant 1.20.1 does not replace that provider. It opens {@link PenchantmentMenu} from {@code EnchantingTableBlock.use},
 * and Cinematic Interactions cancels that use. The bookshelf unlocks and the grindstone flag travel in the extra
 * screen data, so the open has to go through {@link NetworkHooks#openScreen}.
 */
@Mixin(value = MenuActions.class, remap = false)
public class MenuActionsOpenMixin {
    @Inject(method = "open(Lnet/minecraft/server/level/ServerPlayer;Ldev/dyslexic/cinematic/station/Sessions$Session;)Z", at = @At("HEAD"), cancellable = true)
    private static void cinematicpenchant$openPenchant(ServerPlayer player, Sessions.Session session, CallbackInfoReturnable<Boolean> cir) {
        if (session.kind() != StationKind.ENCHANTING || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        BlockPos pos = session.pos();
        ServerLevel level = player.serverLevel();
        NetworkHooks.openScreen(player, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("container.enchant");
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player opener) {
                return new PenchantmentMenu(id, inventory, ContainerLevelAccess.create(level, pos));
            }
        }, buf -> PenchantmentMenu.writeOpenData(buf, level, pos, player));
        if (!(player.containerMenu instanceof PenchantmentMenu menu)) {
            cir.setReturnValue(false);
            return;
        }
        menu.sendEnchantments();
        CinematicPenchant.LOGGER.info(
                "Opened Penchant for {} at {} (bookshelf unlocks={}, books={}, disenchanter={})",
                player.getScoreboardName(),
                pos,
                PenchantmentMenu.getUnlockedEnchantments(level, pos).size(),
                menu.getBookCount(),
                menu.hasDisenchanter());
        cir.setReturnValue(true);
    }
}
