package net.danygames2014.nyalib.blocktemplates.autogen;

import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.modificationstation.stationapi.api.util.Identifier;

@FunctionalInterface
public interface BlockStateJsonFactory {
    JsonObject create(Identifier blockIdentifier, Block block, String modelId);

    static BlockStateJsonFactory singleVariant() {
        return new BlockStateJsonFactory() {
            @Override
            public JsonObject create(Identifier blockIdentifier, Block block, String modelId) {
                return BlockStateBuilder.variants()
                        .put("", BlockStateBuilder.model(modelId))
                        .toJson();
            }
        };
    }

    static BlockStateJsonFactory axisColumn() {
        return new BlockStateJsonFactory() {
            @Override
            public JsonObject create(Identifier blockIdentifier, Block block, String modelId) {
                return BlockStateBuilder.variants()
                        .property("axis", "y").put(BlockStateBuilder.model(modelId))
                        .property("axis", "z").put(BlockStateBuilder.model(modelId).x(90))
                        .property("axis", "x").put(BlockStateBuilder.model(modelId).x(90).y(90))
                        .toJson();
            }
        };
    }
}
