package net.danygames2014.nyalib.blocktemplates.autogen;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.Map;
import java.util.Objects;

/**
 * Optional object carrying additional data when calling {@link ModelTemplateManager#request(Identifier, Block, Identifier)}.
 */
public class ModelTemplateContext {
    private final Object2ObjectOpenHashMap<String, String> tokens;

    public ModelTemplateContext() {
        this.tokens = new Object2ObjectOpenHashMap<>(4);
    }

    /**
     * Adds a request-scoped token replacement (such as {@code "{variant}"} -> {@code "polished"}).
     *
     * @param token the token placeholder
     * @param value the replacement value
     * @return this context for chaining
     */
    public ModelTemplateContext token(String token, String value) {
        Objects.requireNonNull(token, "Token cannot be null");
        Objects.requireNonNull(value, "Token value cannot be null");
        tokens.put(token, value);
        return this;
    }

    /**
     * Adds a request-scoped token replacement from an {@link Identifier} (such as {@code "{texture}"} -> {@code "minecraft:block/stone"}).
     *
     * @param token      the token placeholder
     * @param identifier the identifier replacement value
     * @return this context for chaining
     */
    public ModelTemplateContext token(String token, Identifier identifier) {
        Objects.requireNonNull(identifier, "Token identifier cannot be null");
        return token(token, identifier.toString());
    }

    /**
     * @return extra tokens supplied by this context
     */
    public Map<String, String> getTokens() {
        return tokens;
    }
}
