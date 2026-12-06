package net.danygames2014.nyalib.blocktemplates.autogen;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.block.Block;
import net.modificationstation.stationapi.api.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A block model template with texture slot patterns and a blockstate factory
 */
@SuppressWarnings("unused")
public class ModelTemplate {
    /** Identifier of the template */
    public final Identifier id;

    /** Parent block model identifier */
    public final Identifier parent;

    /** Maps texture slots (such as {@code "all"} or {@code "side"}) to placeholder patterns. */
    public final Object2ObjectOpenHashMap<String, String> textures;

    /** Maps token keys (such as {@code "{namespace}"} or {@code "{path}"}) to replacement values. */
    public final Object2ObjectOpenHashMap<String, String> tokens;

    /** List of sub-models */
    private ObjectArrayList<SubModelTemplate> subModels;

    /** The factory which will be used to create the blockstate JSON */
    private BlockStateJsonFactory blockStateFactory;

    /**
     * Creates a new model template with a default single-variant blockstate factory.
     *
     * @param id     the template identifier
     * @param parent the parent block model identifier
     */
    public ModelTemplate(Identifier id, Identifier parent) {
        this.id = Objects.requireNonNull(id, "ModelTemplate id cannot be null");
        this.parent = Objects.requireNonNull(parent, "ModelTemplate parent cannot be null");
        this.textures = new Object2ObjectOpenHashMap<>(4);
        this.tokens = new Object2ObjectOpenHashMap<>(4);
        this.blockStateFactory = BlockStateJsonFactory.singleVariant();
    }

    /**
     * Registers a texture pattern for the given model texture slot.
     *
     * @param slot    the texture slot name ({@code "all"}, {@code "side"}, {@code "end"})
     * @param pattern the texture path pattern with optional tokens ({@code "{namespace}:block/{path}"}, {@code "{namespace}:block/{path}_side"})
     * @return this template for chaining
     */
    public ModelTemplate texture(String slot, String pattern) {
        Objects.requireNonNull(slot, "Texture slot cannot be null");
        Objects.requireNonNull(pattern, "Texture pattern cannot be null");
        textures.put(slot, pattern);
        return this;
    }

    /**
     * Adds a sub-model to be generated alongside this template's primary model.
     *
     * @param subModel the sub-model definition
     * @return this template for chaining
     */
    public ModelTemplate subModel(SubModelTemplate subModel) {
        Objects.requireNonNull(subModel, "SubModel cannot be null");
        if (this.subModels == null) {
            this.subModels = new ObjectArrayList<>(4);
        }
        this.subModels.add(subModel);
        return this;
    }

    /**
     * Returns registered sub-models, or an empty list if none are configured.
     *
     * @return list of sub-models
     */
    public List<SubModelTemplate> getSubModels() {
        if (this.subModels == null || this.subModels.isEmpty()) {
            return Collections.emptyList();
        }
        return this.subModels;
    }
    
    /**
     * Sets a custom {@link BlockStateJsonFactory} for generating blockstate JSON.
     *
     * @param blockStateFactory the blockstate factory to use
     * @return this template for chaining
     */
    public ModelTemplate blockState(BlockStateJsonFactory blockStateFactory) {
        this.blockStateFactory = Objects.requireNonNull(blockStateFactory, "BlockState factory cannot be null");
        return this;
    }

    /**
     * Registers a token replacement entry on this template.
     *
     * @param token the token placeholder ({@code "{namespace}"}, {@code "{path}"})
     * @param value the replacement value ({@code "minecraft"}, {@code "stone"})
     * @return this template for chaining
     */
    public ModelTemplate token(String token, String value) {
        Objects.requireNonNull(token, "Token cannot be null");
        Objects.requireNonNull(value, "Token value cannot be null");
        tokens.put(token, value);
        return this;
    }
    
    /**
     * Populates default tokens for the given block identifier.
     * <p>Extending classes can override this method to register custom tokens.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional additional request context (may be {@code null})
     * @param tokens  the target token map to populate
     */
    protected void populateTokens(Identifier blockId, Block block, @Nullable ModelTemplateContext context, Map<String, String> tokens) {
        Objects.requireNonNull(blockId, "Block identifier cannot be null");
        Objects.requireNonNull(tokens, "Tokens map cannot be null");
        
        tokens.put("{namespace}", blockId.namespace.toString());
        tokens.put("{path}", blockId.path);
    }

    /**
     * Builds a token map for the given block identifier using {@link #populateTokens(Identifier, Block, ModelTemplateContext, Map)}
     * along with any tokens registered on this template via {@link #token(String, String)}.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional additional request context (may be {@code null})
     * @return a token map for the block
     */
    public Map<String, String> resolveTokens(Identifier blockId, Block block, @Nullable ModelTemplateContext context) {
        Objects.requireNonNull(blockId, "Block identifier cannot be null");

        Map<String, String> contextTokens = context != null ? context.getTokens() : Collections.emptyMap();
        Object2ObjectOpenHashMap<String, String> resolvedTokens = new Object2ObjectOpenHashMap<>(this.tokens.size() + contextTokens.size() + 2);
        
        // Tokens added inside ModelTemplate#populateTokens
        populateTokens(blockId, block, context, resolvedTokens);
        
        // Tokens registered on this template via ModelTemplate#token
        if (!tokens.isEmpty()) {
            resolvedTokens.putAll(tokens);
        }
        
        // Tokens supplied by the ModelTemplateContext passed into ModelTemplateManager#request
        if (!contextTokens.isEmpty()) {
            resolvedTokens.putAll(contextTokens);
        }
        
        return resolvedTokens;
    }

    /**
     * Creates a base block model JSON object containing {@code parent} and an empty {@code textures} object.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional additional request context (may be {@code null})
     * @return the base block model {@link JsonObject}
     */
    public JsonObject createBaseBlockModel(Identifier blockId, Block block, @Nullable ModelTemplateContext context) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", this.parent.toString());
        root.add("textures", new JsonObject());
        return root;
    }

    /**
     * Resolves a registered texture slot into an {@link Identifier} for the given block identifier.
     *
     * @param blockId the target block identifier
     * @param block   the target block 
     * @param context optional additional request context (may be {@code null})
     * @param slot    the texture slot name ({@code "all"}, {@code "side"}, {@code "end"})
     * @return the resolved texture {@link Identifier}
     */
    public Identifier resolveTexture(Identifier blockId, Block block, @Nullable ModelTemplateContext context, String slot) {
        Map<String, String> blockTokens = resolveTokens(blockId, block, context);
        return resolveTexture(blockId, block, context, slot, blockTokens);
    }

    /**
     * Resolves a registered texture slot into an {@link Identifier} using the provided token map.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional additional request context (may be {@code null})
     * @param slot    the texture slot name ({@code "all"}, {@code "side"}, {@code "end"})
     * @param tokens  placeholder replacements to apply to the slot pattern
     * @return the resolved texture {@link Identifier}
     */
    public Identifier resolveTexture(Identifier blockId, Block block, @Nullable ModelTemplateContext context, String slot, Map<String, String> tokens) {
        Objects.requireNonNull(slot, "Texture slot cannot be null");
        String pattern = this.textures.get(slot);
        if (pattern == null) {
            throw new IllegalArgumentException("Unknown texture slot '" + slot + "' for template " + this.id);
        }

        String resolved = applyTokens(pattern, tokens);
        return Identifier.of(resolved);
    }

    /**
     * Generates a blockstate {@link JsonObject} for the given model identifier.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional additional request context (may be {@code null})
     * @param modelId the target block model identifier string
     * @return the generated blockstate {@link JsonObject}
     */
    public JsonObject createBlockState(Identifier blockId, Block block, @Nullable ModelTemplateContext context, String modelId) {
        return this.blockStateFactory.create(blockId, block, modelId);
    }

    /**
     * Replaces tokens (such as {@code {namespace}}) in the {@code pattern} with their corresponding values from {@code tokens}.
     *
     * @param pattern the source pattern string
     * @param tokens  map of tokens to replacement values
     * @return the pattern string after token substitution
     */
    public static String applyTokens(String pattern, Map<String, String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return pattern;
        }

        String result = pattern;
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                result = result.replace(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }
}
