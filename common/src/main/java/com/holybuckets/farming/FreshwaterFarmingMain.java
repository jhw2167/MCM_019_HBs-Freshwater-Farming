package com.holybuckets.farming;


import com.holybuckets.farming.config.FreshwaterFarmingConfig;
import com.holybuckets.farming.config.ModConfig;
import com.holybuckets.farming.core.AlmanacRecipe;
import com.holybuckets.farming.core.CropAlmanac;
import com.holybuckets.farming.core.CropGrowthManager;
import com.holybuckets.foundation.GeneralConfig;
import com.holybuckets.foundation.event.EventRegistrar;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.EventPriority;
import net.blay09.mods.balm.api.event.LevelLoadingEvent;
import net.blay09.mods.balm.api.event.server.ServerStartingEvent;
import net.blay09.mods.balm.api.event.server.ServerStoppedEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;

import javax.annotation.Nullable;

/**
 * Main instance of the mod, initialize this class statically via commonClass
 * This class will init all major Manager instances and events for the mod
 */
public class FreshwaterFarmingMain {
    private static boolean DEV_MODE = false;
    public static FreshwaterFarmingMain INSTANCE;

    private static GeneralConfig GENERAL_CONFIG;
    public static FreshwaterFarmingConfig CONFIG;
    public static ModConfig MOD_CONFIG;

    public FreshwaterFarmingMain()
    {
        super();
        INSTANCE = this;
        init();
        // LoggerProject.logInit( "001000", this.getClass().getName() ); // Uncomment if you have a logging system in place
    }

    private void init()
    {

        /*
        Proxy for external APIs which are platform dependent
        this.portalApi = (PortalApi) Balm.platformProxy()
            .withFabric("com.holybuckets.challengetemple.externalapi.FabricPortalApi")
            .withForge("com.holybuckets.challengetemple.externalapi.ForgePortalApi")
            .build();
            */

        //Events
        EventRegistrar registrar = EventRegistrar.getInstance();
        CropGrowthManager.init(registrar);
        CropAlmanac.init(registrar);
        AlmanacRecipe.init(registrar);

        //register local events
        registrar.registerOnBeforeServerStarted(FreshwaterFarmingMain::onBeforeServerStarted, EventPriority.High);
        registrar.registerOnLevelLoad(this::onLevelLoad, EventPriority.Normal);
        registrar.registerOnLevelUnload(this::onLevelUnload, EventPriority.Low);
        registrar.registerOnServerStopped(this::onServerStopped, EventPriority.Low);

    }


    private static void onBeforeServerStarted(ServerStartingEvent e) {

        CONFIG = Balm.getConfig().getActiveConfig(FreshwaterFarmingConfig.class);
        DEV_MODE = false;
        MOD_CONFIG = ModConfig.init(CONFIG);

        CropGrowthManager.onServerStarting(CONFIG, MOD_CONFIG);
    }

    private void onLevelLoad(LevelLoadingEvent.Load e) {
        if (e.getLevel() instanceof ServerLevel level) {
            CropGrowthManager.onLevelLoad(level);
        }
    }

    private void onLevelUnload(LevelLoadingEvent.Unload e) {
        CropGrowthManager.onLevelUnload(e.getLevel());
    }

    private void onServerStopped(ServerStoppedEvent e) {
        CropGrowthManager.onServerStopped();
        MOD_CONFIG = null;
        CONFIG = null;
        ModConfig.clear();
    }


    public FreshwaterFarmingConfig getGeneralConfig() {
        return CONFIG;
    }

    public ModConfig getModConfig() {
        return MOD_CONFIG;
    }

    @Nullable
    public CropGrowthManager getCropGrowthManager(LevelAccessor level) {
        return CropGrowthManager.get(level);
    }

}
