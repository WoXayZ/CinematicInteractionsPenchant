package com.woxayz.cinematicpenchant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.woxayz.cinematicpenchant.client.SlotBookEvents;
import com.woxayz.cinematicpenchant.network.CinematicPenchantNetworking;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(CinematicPenchant.MOD_ID)
public class CinematicPenchant {
    public static final String MOD_ID = "cinematicpenchant";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CinematicPenchant() {
        LOGGER.info("Cinematic Interactions: Penchant is present");
        CinematicPenchantNetworking.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> SlotBookEvents::register);
    }
}
