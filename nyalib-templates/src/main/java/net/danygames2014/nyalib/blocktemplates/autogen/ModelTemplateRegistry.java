package net.danygames2014.nyalib.blocktemplates.autogen;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.danygames2014.nyalib.NyaLib;
import net.modificationstation.stationapi.api.util.Identifier;

public class ModelTemplateRegistry {
    private static final ModelTemplateRegistry INSTANCE = new ModelTemplateRegistry();

    private final Object2ObjectOpenHashMap<Identifier, ModelTemplate> entries;

    public ModelTemplateRegistry() {
        entries = new Object2ObjectOpenHashMap<>();
    }

    public static ModelTemplateRegistry getInstance() {
        return INSTANCE;
    }

    public void register(Identifier id, ModelTemplate model) {
        entries.put(id, model);
    }

    public ModelTemplate get(Identifier id) {
        if (!entries.containsKey(id)) {
            NyaLib.LOGGER.error("No auto gen block model registered for " + id);
        }

        return entries.get(id);
    }
}
