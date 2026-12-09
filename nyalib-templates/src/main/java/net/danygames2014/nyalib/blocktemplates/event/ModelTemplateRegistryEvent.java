package net.danygames2014.nyalib.blocktemplates.event;

import net.danygames2014.nyalib.blocktemplates.autogen.ModelTemplate;
import net.danygames2014.nyalib.blocktemplates.autogen.ModelTemplateRegistry;
import net.mine_diver.unsafeevents.Event;

public class ModelTemplateRegistryEvent extends Event {
    public final ModelTemplateRegistry registry;

    public ModelTemplateRegistryEvent() {
        this.registry = ModelTemplateRegistry.getInstance();
    }

    public void register(ModelTemplate model) {
        registry.register(model.id, model);
    }
}
