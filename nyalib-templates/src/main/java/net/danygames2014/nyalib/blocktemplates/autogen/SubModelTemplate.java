package net.danygames2014.nyalib.blocktemplates.autogen;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.modificationstation.stationapi.api.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;

/**
 * Describes an additional block model generated alongside a {@link ModelTemplate}'s primary model
 * (such as {@code _single}/{@code _double} for slabs or {@code /center}/{@code /side} for cables).
 */
public class SubModelTemplate {
    /** Suffix appended to the base model path (for example {@code "_single"} or {@code "/center"}). */
    public final String suffix;

    /** Parent model identifier for this sub-model. */
    public final Identifier parent;

    /** Optional per-sub-model texture slot patterns overriding or extending the parent template's slots. */
    public final Object2ObjectOpenHashMap<String, String> textures;

    /** Whether an item model override should also be generated for this sub-model. */
    public boolean generateItemModel;

    private JsonObject cachedBaseModel;
    
    /**
     * Creates a sub-model definition.
     *
     * @param suffix path suffix appended to {@code <namespace>:block/<path>}
     * @param parent parent block model identifier
     */
    public SubModelTemplate(String suffix, Identifier parent) {
        this.suffix = Objects.requireNonNull(suffix, "SubModel suffix cannot be null");
        this.parent = Objects.requireNonNull(parent, "SubModel parent cannot be null");
        this.textures = new Object2ObjectOpenHashMap<>(2);
        this.generateItemModel = false;
    }

    /**
     * Registers or overrides a texture pattern for this sub-model.
     *
     * @param slot    texture slot name
     * @param pattern texture pattern supporting tokens
     * @return this sub-model for chaining
     */
    public SubModelTemplate texture(String slot, String pattern) {
        Objects.requireNonNull(slot, "Texture slot cannot be null");
        Objects.requireNonNull(pattern, "Texture pattern cannot be null");
        this.textures.put(slot, pattern);
        return this;
    }

    /**
     * Enables or disables item model generation for this sub-model.
     *
     * @param generateItemModel {@code true} to generate an item model override pointing to this sub-model
     * @return this sub-model for chaining
     */
    public SubModelTemplate generateItemModel(boolean generateItemModel) {
        this.generateItemModel = generateItemModel;
        return this;
    }

    /**
     * Resolves a texture slot pattern for this sub-model using the given token map.
     *
     * @param parent owning template id (for error reporting)
     * @param slot       texture slot name
     * @param tokens     resolved token map
     * @return resolved texture {@link Identifier}
     */
    public Identifier resolveTexture(ModelTemplate parent, String slot, Map<String, String> tokens) {
        Objects.requireNonNull(parent, "Parent cannot be null");
        Objects.requireNonNull(slot, "Texture slot cannot be null");
        Objects.requireNonNull(tokens, "Tokens map cannot be null");

        String pattern = this.textures.get(slot);
        if (pattern == null) {
            pattern = parent.textures.get(slot);
        }
        if (pattern == null) {
            throw new IllegalArgumentException("Unknown texture slot '" + slot + "' for sub-model '" + this.suffix + "' on template " + parent.id);
        }

        String applied = ModelTemplate.applyTokens(pattern, tokens);
        return Identifier.of(applied);
    }

    public Map<String, Identifier> resolveTextures(ModelTemplate parent, Map<String, String> tokens) {
        Objects.requireNonNull(parent, "Parent cannot be null");
        Objects.requireNonNull(tokens, "Tokens map cannot be null");

        Map<String, String> slotPatterns = this.textures.isEmpty() ? parent.textures : this.textures;
        Object2ObjectOpenHashMap<String, Identifier> resolved = new Object2ObjectOpenHashMap<>(slotPatterns.size());

        for (Map.Entry<String, String> entry : slotPatterns.entrySet()) {
            String slot = entry.getKey();
            if (slot != null) {
                Identifier textureId = resolveTexture(parent, slot, tokens);
                resolved.put(slot, textureId);
            }
        }

        return resolved;
    }

    /**
     * Creates a base block model {@link JsonObject} containing {@code parent} and an empty {@code textures} object.
     *
     * @param blockId the target block identifier
     * @param block   the target block
     * @param context optional request context (may be {@code null})
     * @return a copy of the base block model {@link JsonObject}
     */
    public JsonObject createBaseBlockModel(Identifier blockId, Block block, @Nullable ModelTemplateContext context) {
        Objects.requireNonNull(blockId, "Block identifier cannot be null");
        
        if (this.cachedBaseModel == null) {
            JsonObject root = new JsonObject();
            root.addProperty("parent", this.parent.toString());
            root.add("textures", new JsonObject());
            this.cachedBaseModel = root;
        }
        
        return this.cachedBaseModel.deepCopy();
    }
}
