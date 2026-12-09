package net.danygames2014.nyalib.blocktemplates.init;

import net.danygames2014.nyalib.NyaLib;
import net.danygames2014.nyalib.blocktemplates.event.ModelTemplateRegistryEvent;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.modificationstation.stationapi.api.StationAPI;
import net.modificationstation.stationapi.api.event.mod.InitEvent;

public class InitEventListener {
    @EventListener
    public void initEvent(InitEvent event) {
        long nanoTime = System.nanoTime();
        StationAPI.EVENT_BUS.post(new ModelTemplateRegistryEvent());
        NyaLib.LOGGER.info("ModelTemplateRegistryEvent took " + (System.nanoTime() - nanoTime) / 1000000 + "ms");
    }
}
