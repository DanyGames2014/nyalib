package net.danygames2014.nyalib.blocktemplates.init;

import net.danygames2014.nyalib.NyaLib;
import net.danygames2014.nyalib.blocktemplates.autogen.BlockStateBuilder;
import net.danygames2014.nyalib.blocktemplates.autogen.ModelTemplate;
import net.danygames2014.nyalib.blocktemplates.autogen.SubModelTemplate;
import net.danygames2014.nyalib.blocktemplates.event.ModelTemplateRegistryEvent;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;

public class ModelTemplateListener {
    final Identifier MINECRAFT_ITEM_GENERATED = Identifier.of("minecraft:item/generated");
    final Identifier CUBE_ALL = Identifier.of("minecraft:block/cube_all");
    final Identifier CUBE_COLUMN = Identifier.of("minecraft:block/cube_column");
    final Identifier CUBE_BOTTOM_TOP = Identifier.of("minecraft:block/cube_bottom_top");
    
    final Identifier NYALIB_STAIRS = Identifier.of("nyalib-templates:block/stairs");
    final Identifier NYALIB_SLAB = Identifier.of("nyalib-templates:block/slab");
    final Identifier NYALIB_FENCE_POST = Identifier.of("nyalib-templates:block/fence_post");
    final Identifier NYALIB_FENCE_SIDE = Identifier.of("nyalib-templates:block/fence_side");
    final Identifier NYALIB_FENCE_INVENTORY = Identifier.of("nyalib-templates:block/fence_inventory");
    final Identifier NYALIB_FENCE_GATE_OPEN = Identifier.of("nyalib-templates:block/fence_gate_open");
    final Identifier NYALIB_FENCE_GATE_CLOSED = Identifier.of("nyalib-templates:block/fence_gate_closed");
    final Identifier NYALIB_FENCE_GATE_WALL_OPEN = Identifier.of("nyalib-templates:block/fence_gate_wall_open");
    final Identifier NYALIB_FENCE_GATE_WALL_CLOSED = Identifier.of("nyalib-templates:block/fence_gate_wall_closed");
    final Identifier NYALIB_BUTTON = Identifier.of("nyalib-templates:block/button");
    final Identifier NYALIB_BUTTON_PRESSED = Identifier.of("nyalib-templates:block/button_pressed");
    final Identifier NYALIB_BUTTON_INVENTORY = Identifier.of("nyalib-templates:block/button_inventory");
    final Identifier NYALIB_WALL_POST = Identifier.of("nyalib-templates:block/wall_post");
    final Identifier NYALIB_WALL_SIDE = Identifier.of("nyalib-templates:block/wall_side");
    final Identifier NYALIB_WALL_SIDE_TALL = Identifier.of("nyalib-templates:block/wall_side_tall");
    final Identifier NYALIB_WALL_INVENTORY = Identifier.of("nyalib-templates:block/wall_inventory");
    final Identifier NYALIB_PRESSURE_PLATE_UP = Identifier.of("nyalib-templates:block/pressure_plate_up");
    final Identifier NYALIB_PRESSURE_PLATE_DOWN = Identifier.of("nyalib-templates:block/pressure_plate_down");
    final Identifier NYALIB_PANE_POST = Identifier.of("nyalib-templates:block/pane_post");
    final Identifier NYALIB_PANE_SIDE = Identifier.of("nyalib-templates:block/pane_side");
    final Identifier NYALIB_PANE_SIDE_ALT = Identifier.of("nyalib-templates:block/pane_side_alt");
    final Identifier NYALIB_PANE_NOSIDE = Identifier.of("nyalib-templates:block/pane_noside");
    final Identifier NYALIB_PANE_NOSIDE_ALT = Identifier.of("nyalib-templates:block/pane_noside_alt");
    
    @EventListener
    public void registerModelTemplates(ModelTemplateRegistryEvent event) {
        // Generic Templates
        event.register(new ModelTemplate(Namespace.MINECRAFT.id("cube_all"), CUBE_ALL)
                .texture("all", "{namespace}:block/{path}"));

        event.register(new ModelTemplate(Namespace.MINECRAFT.id("cube_column"), CUBE_COLUMN)
                .texture("side", "{namespace}:block/{path}_side")
                .texture("end", "{namespace}:block/{path}_end"));

        event.register(new ModelTemplate(Namespace.MINECRAFT.id("cube_bottom_top"), CUBE_BOTTOM_TOP)
                .texture("top", "{namespace}:block/{path}_top")
                .texture("bottom", "{namespace}:block/{path}_bottom")
                .texture("side", "{namespace}:block/{path}_side"));
        
        // NyaLib Block Templates
        // Stairs
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("stairs"), NYALIB_STAIRS)
                .texture("all", "{texture}")
                .blockState((blockIdentifier, block, modelId) -> BlockStateBuilder.variants()
                        .property("facing", "east").put(BlockStateBuilder.model(modelId).y(0))
                        .property("facing", "south").put(BlockStateBuilder.model(modelId).y(90))
                        .property("facing", "west").put(BlockStateBuilder.model(modelId).y(180))
                        .property("facing", "north").put(BlockStateBuilder.model(modelId).y(270))
                        .toJson())
        );

        // Slab
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("slab"), NYALIB_SLAB)
                .texture("all", "{texture}")
                .subModel(new SubModelTemplate("_double", CUBE_ALL))
                .blockState((blockIdentifier, block, modelId) -> {
                    String doubleModel = modelId + "_double";
                    return BlockStateBuilder.variants()
                            .property("slab_type", "bottom").put(BlockStateBuilder.model(modelId))
                            .property("slab_type", "top").put(BlockStateBuilder.model(modelId).x(180).uvlock(true))
                            .property("slab_type", "double").put(BlockStateBuilder.model(doubleModel))
                            .toJson();
                })
        );

        // Fence
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("fence"), NYALIB_FENCE_INVENTORY)
                .texture("texture", "{texture}")
                .subModel(new SubModelTemplate("_post", NYALIB_FENCE_POST)
                        .texture("side", "{texture}")
                        .texture("end", "{texture}"))
                .subModel(new SubModelTemplate("_side", NYALIB_FENCE_SIDE)
                        .texture("texture", "{texture}"))
                .blockState((blockIdentifier, block, modelId) -> {
                    String postModel = modelId + "_post";
                    String sideModel = modelId + "_side";
                    return BlockStateBuilder.multipart()
                            .add(BlockStateBuilder.model(postModel)).end()
                            .add(BlockStateBuilder.model(sideModel).uvlock(true).y(270)).when("west", "true").end()
                            .add(BlockStateBuilder.model(sideModel).uvlock(true).y(0)).when("north", "true").end()
                            .add(BlockStateBuilder.model(sideModel).uvlock(true).y(90)).when("east", "true").end()
                            .add(BlockStateBuilder.model(sideModel).uvlock(true).y(180)).when("south", "true").end()
                            .toJson();
                })
        );

        // Fence Gate
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("fence_gate"), NYALIB_FENCE_GATE_CLOSED)
                .texture("texture", "{texture}")
                .subModel(new SubModelTemplate("_open", NYALIB_FENCE_GATE_OPEN))
                .subModel(new SubModelTemplate("_closed", NYALIB_FENCE_GATE_CLOSED))
                .subModel(new SubModelTemplate("_wall_open", NYALIB_FENCE_GATE_WALL_OPEN))
                .subModel(new SubModelTemplate("_wall_closed", NYALIB_FENCE_GATE_WALL_CLOSED))
                .blockState((blockIdentifier, block, modelId) -> {
                    String open = modelId + "_open";
                    String closed = modelId + "_closed";
                    String wallOpen = modelId + "_wall_open";
                    String wallClosed = modelId + "_wall_closed";

                    return BlockStateBuilder.variants()
                            .property("facing", "south").property("open", false).property("in_wall", false).put(BlockStateBuilder.model(closed).uvlock(true).y(0))
                            .property("facing", "west").property("open", false).property("in_wall", false).put(BlockStateBuilder.model(closed).uvlock(true).y(90))
                            .property("facing", "north").property("open", false).property("in_wall", false).put(BlockStateBuilder.model(closed).uvlock(true).y(180))
                            .property("facing", "east").property("open", false).property("in_wall", false).put(BlockStateBuilder.model(closed).uvlock(true).y(270))

                            .property("facing", "south").property("open", true).property("in_wall", false).put(BlockStateBuilder.model(open).uvlock(true).y(0))
                            .property("facing", "west").property("open", true).property("in_wall", false).put(BlockStateBuilder.model(open).uvlock(true).y(90))
                            .property("facing", "north").property("open", true).property("in_wall", false).put(BlockStateBuilder.model(open).uvlock(true).y(180))
                            .property("facing", "east").property("open", true).property("in_wall", false).put(BlockStateBuilder.model(open).uvlock(true).y(270))

                            .property("facing", "south").property("open", false).property("in_wall", true).put(BlockStateBuilder.model(wallClosed).uvlock(true).y(0))
                            .property("facing", "west").property("open", false).property("in_wall", true).put(BlockStateBuilder.model(wallClosed).uvlock(true).y(90))
                            .property("facing", "north").property("open", false).property("in_wall", true).put(BlockStateBuilder.model(wallClosed).uvlock(true).y(180))
                            .property("facing", "east").property("open", false).property("in_wall", true).put(BlockStateBuilder.model(wallClosed).uvlock(true).y(270))

                            .property("facing", "south").property("open", true).property("in_wall", true).put(BlockStateBuilder.model(wallOpen).uvlock(true).y(0))
                            .property("facing", "west").property("open", true).property("in_wall", true).put(BlockStateBuilder.model(wallOpen).uvlock(true).y(90))
                            .property("facing", "north").property("open", true).property("in_wall", true).put(BlockStateBuilder.model(wallOpen).uvlock(true).y(180))
                            .property("facing", "east").property("open", true).property("in_wall", true).put(BlockStateBuilder.model(wallOpen).uvlock(true).y(270))
                            .toJson();
                })
        );

        // Button
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("button"), NYALIB_BUTTON_INVENTORY)
                .texture("texture", "{texture}")
                //.itemModel(new ItemModelTemplate(NYALIB_BUTTON_INVENTORY).texture("texture", "{texture}"))
                .subModel(new SubModelTemplate("_normal", NYALIB_BUTTON))
                .subModel(new SubModelTemplate("_pressed", NYALIB_BUTTON_PRESSED))
                .blockState((blockIdentifier, block, modelId) -> {
                    String normal = modelId + "_normal";
                    String pressed = modelId + "_pressed";

                    return BlockStateBuilder.variants()
                            .property("type", "ceiling").property("facing", "north").property("powered", false).put(BlockStateBuilder.model(normal).x(180).y(180))
                            .property("type", "ceiling").property("facing", "north").property("powered", true).put(BlockStateBuilder.model(pressed).x(180).y(180))
                            .property("type", "ceiling").property("facing", "west").property("powered", false).put(BlockStateBuilder.model(normal).x(180).y(90))
                            .property("type", "ceiling").property("facing", "west").property("powered", true).put(BlockStateBuilder.model(pressed).x(180).y(90))
                            .property("type", "ceiling").property("facing", "east").property("powered", false).put(BlockStateBuilder.model(normal).x(180).y(270))
                            .property("type", "ceiling").property("facing", "east").property("powered", true).put(BlockStateBuilder.model(pressed).x(180).y(270))
                            .property("type", "ceiling").property("facing", "south").property("powered", false).put(BlockStateBuilder.model(normal).x(180).y(0))
                            .property("type", "ceiling").property("facing", "south").property("powered", true).put(BlockStateBuilder.model(pressed).x(180).y(0))

                            .property("type", "floor").property("facing", "north").property("powered", false).put(BlockStateBuilder.model(normal).y(0))
                            .property("type", "floor").property("facing", "north").property("powered", true).put(BlockStateBuilder.model(pressed).y(0))
                            .property("type", "floor").property("facing", "west").property("powered", false).put(BlockStateBuilder.model(normal).y(270))
                            .property("type", "floor").property("facing", "west").property("powered", true).put(BlockStateBuilder.model(pressed).y(270))
                            .property("type", "floor").property("facing", "east").property("powered", false).put(BlockStateBuilder.model(normal).y(90))
                            .property("type", "floor").property("facing", "east").property("powered", true).put(BlockStateBuilder.model(pressed).y(90))
                            .property("type", "floor").property("facing", "south").property("powered", false).put(BlockStateBuilder.model(normal).y(180))
                            .property("type", "floor").property("facing", "south").property("powered", true).put(BlockStateBuilder.model(pressed).y(180))

                            .property("type", "wall").property("facing", "north").property("powered", false).put(BlockStateBuilder.model(normal).uvlock(true).x(90).y(0))
                            .property("type", "wall").property("facing", "north").property("powered", true).put(BlockStateBuilder.model(pressed).uvlock(true).x(90).y(0))
                            .property("type", "wall").property("facing", "west").property("powered", false).put(BlockStateBuilder.model(normal).uvlock(true).x(90).y(270))
                            .property("type", "wall").property("facing", "west").property("powered", true).put(BlockStateBuilder.model(pressed).uvlock(true).x(90).y(270))
                            .property("type", "wall").property("facing", "east").property("powered", false).put(BlockStateBuilder.model(normal).uvlock(true).x(90).y(90))
                            .property("type", "wall").property("facing", "east").property("powered", true).put(BlockStateBuilder.model(pressed).uvlock(true).x(90).y(90))
                            .property("type", "wall").property("facing", "south").property("powered", false).put(BlockStateBuilder.model(normal).uvlock(true).x(90).y(180))
                            .property("type", "wall").property("facing", "south").property("powered", true).put(BlockStateBuilder.model(pressed).uvlock(true).x(90).y(180))
                            .toJson();
                })
        );

        // Wall
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("wall"), NYALIB_WALL_INVENTORY)
                .texture("texture", "{texture}")
                //.itemModel(new ItemModelTemplate(NYALIB_WALL_INVENTORY).texture("texture", "{texture}"))
                .subModel(new SubModelTemplate("_post", NYALIB_WALL_POST))
                .subModel(new SubModelTemplate("_side", NYALIB_WALL_SIDE))
                .subModel(new SubModelTemplate("_side_tall", NYALIB_WALL_SIDE_TALL))
                .blockState((blockIdentifier, block, modelId) -> {
                    String post = modelId + "_post";
                    String side = modelId + "_side";
                    String tall = modelId + "_side_tall";

                    return BlockStateBuilder.multipart()
                            .add(BlockStateBuilder.model(post)).when("up", true).end()

                            .add(BlockStateBuilder.model(side).uvlock(true).y(0)).when("north", "low").end()
                            .add(BlockStateBuilder.model(side).uvlock(true).y(90)).when("east", "low").end()
                            .add(BlockStateBuilder.model(side).uvlock(true).y(180)).when("south", "low").end()
                            .add(BlockStateBuilder.model(side).uvlock(true).y(270)).when("west", "low").end()

                            .add(BlockStateBuilder.model(tall).uvlock(true).y(0)).when("north", "tall").end()
                            .add(BlockStateBuilder.model(tall).uvlock(true).y(90)).when("east", "tall").end()
                            .add(BlockStateBuilder.model(tall).uvlock(true).y(180)).when("south", "tall").end()
                            .add(BlockStateBuilder.model(tall).uvlock(true).y(270)).when("west", "tall").end()
                            .toJson();
                })
        );
        
        // Pressure Plate
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("pressure_plate"), NYALIB_PRESSURE_PLATE_UP)
                .texture("texture", "{texture}")
                .subModel(new SubModelTemplate("_up", NYALIB_PRESSURE_PLATE_UP))
                .subModel(new SubModelTemplate("_down", NYALIB_PRESSURE_PLATE_DOWN))
                .blockState((blockIdentifier, block, modelId) -> {
                    String up = modelId + "_up";
                    String down = modelId + "_down";

                    return BlockStateBuilder.variants()
                            .property("powered", false).put(BlockStateBuilder.model(up))
                            .property("powered", true).put(BlockStateBuilder.model(down))
                            .toJson();
                })
        );
        
        // Pane
        event.register(new ModelTemplate(NyaLib.NAMESPACE.id("pane"), MINECRAFT_ITEM_GENERATED)
                .texture("layer0", "{texture}")
                .texture("pane", "{texture}")
                .texture("edge", "{edge}")
                //.itemModel(new ItemModelTemplate(MINECRAFT_ITEM_GENERATED).texture("layer0", "{texture}"))
                .subModel(new SubModelTemplate("_post", NYALIB_PANE_POST))
                .subModel(new SubModelTemplate("_side", NYALIB_PANE_SIDE))
                .subModel(new SubModelTemplate("_side_alt", NYALIB_PANE_SIDE_ALT))
                .subModel(new SubModelTemplate("_noside", NYALIB_PANE_NOSIDE)
                        .texture("pane", "{texture}"))
                .subModel(new SubModelTemplate("_noside_alt", NYALIB_PANE_NOSIDE_ALT)
                        .texture("pane", "{texture}"))
                .blockState((blockIdentifier, block, modelId) -> {
                    String post = modelId + "_post";
                    String side = modelId + "_side";
                    String sideAlt = modelId + "_side_alt";
                    String noside = modelId + "_noside";
                    String nosideAlt = modelId + "_noside_alt";

                    return BlockStateBuilder.multipart()
                            .add(BlockStateBuilder.model(post)).end()

                            .add(BlockStateBuilder.model(side).y(270)).when("west", true).end()
                            .add(BlockStateBuilder.model(side).y(0)).when("north", true).end()
                            .add(BlockStateBuilder.model(sideAlt).y(270)).when("east", true).end()
                            .add(BlockStateBuilder.model(sideAlt).y(0)).when("south", true).end()

                            .add(BlockStateBuilder.model(noside).y(270)).when("west", false).end()
                            .add(BlockStateBuilder.model(nosideAlt).y(270)).when("north", false).end()
                            .add(BlockStateBuilder.model(nosideAlt).y(0)).when("east", false).end()
                            .add(BlockStateBuilder.model(noside).y(180)).when("south", false).end()
                            .toJson();
                })
        );
        
        // TODO: Ladder
        // TODO: Door
        // TODO: Trapdoor
        // TODO: Flower Pots
        // TODO: Leaves (swipe decay code from GlassTech)
        // TODO: Carpet
        // TODO: Sign
        // TODO: Torch
        // TODO: Rotateable Block
    }
}
