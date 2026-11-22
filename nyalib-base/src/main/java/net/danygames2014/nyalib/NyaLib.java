package net.danygames2014.nyalib;

import net.danygames2014.nyalib.config.Config;
import net.glasslauncher.mods.gcapi3.api.ConfigRoot;
import net.modificationstation.stationapi.api.util.Namespace;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NyaLib {
    public static Logger LOGGER = LogManager.getLogger("NyaLib");

    public static Namespace NAMESPACE = Namespace.of("nyalib");

    @ConfigRoot(value = "item", visibleName = "Item API")
    public static final Config.ItemConfig ITEM_CONFIG = new Config.ItemConfig();
    
    @ConfigRoot(value = "fluid", visibleName = "Fluid API")
    public static final Config.FluidConfig FLUID_CONFIG = new Config.FluidConfig();
    
    // TODO: ItemDrainer (unify Bucket and Handler logic with min/max withdrawal and deposit)
    // TODO: ManagedEnergyHandler (idk about this one)
    // TODO: Implement FluidHandler on buckets
    
    // TODO: CapabilityProvider writeNbt/readNbt with storing to a .dat file in the data folder
    // TODO: Modder will then implement and call writeNbt/readNbt on their capabilities if they cache them
    // TODO: Could have an SavingCapability interface to have those implemented and somehow handle the saving for them
    
    // TODO: Move block templates json out of the base module
    // TODO: Full rewrite od block templates to use a Chisel-like AutoGen, maybe call it ModelGen?
}
