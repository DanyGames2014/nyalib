package net.danygames2014.nyalib.blocktemplates.autogen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.danygames2014.nyalib.NyaLib;
import net.danygames2014.nyalib.blocktemplates.registry.JsonOverrideRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.modificationstation.stationapi.api.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class ModelTemplateManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void request(@NotNull Identifier blockIdentifier, @NotNull Block block, @NotNull Identifier templateId) {
        request(blockIdentifier, block, templateId, null);
    }
    
    public static void request(@NotNull Identifier blockIdentifier, @NotNull Block block, @NotNull Identifier templateId, @Nullable ModelTemplateContext context) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
            return;
        }

        long nanoTime = System.nanoTime();
        
        // Get the ModelTemplate from the registry
        ModelTemplate template = ModelTemplateRegistry.getInstance().get(templateId);
        if (template == null) {
            return;
        }

        // Resolve all the tokens on the template like {namespace}
        Map<String, String> blockTokens = template.resolveTokens(blockIdentifier, block, context);
        
        // Get the path of the block model
        String blockModelPath = getBlockModelPath(blockIdentifier);

        // Construct the base block model JSON and register it
        String baseBlockModelJson = GSON.toJson(template.createBaseBlockModel(blockIdentifier, block, context));
        JsonOverrideRegistry.registerBlockModelOverride(blockIdentifier, baseBlockModelJson);
        
        // Resolve all the textures and register those textures
        for (String slot : template.textures.keySet()) {
            Identifier resolvedTexture = template.resolveTexture(blockIdentifier, block, context, slot, blockTokens);
            JsonOverrideRegistry.registerBlockModelTextureOverride(blockIdentifier, slot, resolvedTexture);
        }

        // Process sub-model templates (e.g. _single/_double for slabs, /center//side for cables)
        List<SubModelTemplate> subModels = template.getSubModels();
        for (SubModelTemplate subModel : subModels) {
            Identifier subModelId = Identifier.of(blockIdentifier.namespace, blockIdentifier.path + subModel.suffix);

            JsonObject subBaseModel = subModel.createBaseBlockModel(blockIdentifier, block, context);
            JsonOverrideRegistry.registerBlockModelOverride(subModelId, GSON.toJson(subBaseModel));

            Map<String, Identifier> resolvedTextures = subModel.resolveTextures(template, blockTokens);
            for (Map.Entry<String, Identifier> entry : resolvedTextures.entrySet()) {
                JsonOverrideRegistry.registerBlockModelTextureOverride(subModelId, entry.getKey(), entry.getValue());
            }

            if (subModel.generateItemModel) {
                String subModelPath = getBlockModelPath(subModelId);
                JsonObject subItemModel = new JsonObject();
                subItemModel.addProperty("parent", subModelPath);
                JsonOverrideRegistry.registerItemModelOverride(subModelId, GSON.toJson(subItemModel));
            }
        }
        
        // Create the item model JSON and register it
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", blockModelPath);
        JsonOverrideRegistry.registerItemModelOverride(blockIdentifier, GSON.toJson(itemModel));

        // Create the block state JSON and register it
        String blockStateJson = GSON.toJson(template.createBlockState(blockIdentifier, block, context, blockModelPath));
        JsonOverrideRegistry.registerBlockstateOverride(blockIdentifier, blockStateJson);
        
        NyaLib.LOGGER.info("ModelTemplateManager.request took " + (System.nanoTime() - nanoTime) / 1000 + "µs");
    }

    public static String getBlockModelPath(Identifier blockIdentifier) {
        return blockIdentifier.namespace + ":block/" + blockIdentifier.path;
    }

    // Template Items
    public static void registerGeneratedItem(Identifier itemIdentifier, Identifier texture) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
            return;
        }

        JsonOverrideRegistry.registerItemModelOverride(itemIdentifier, generatedItemJson);
        JsonOverrideRegistry.registerItemModelTextureOverride(itemIdentifier, "layer0", texture);
    }

    public static final String generatedItemJson = ("""
            {
              "parent": "minecraft:item/generated",
              "textures": {
              }
            }"""
    );
}
