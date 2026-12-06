package net.danygames2014.nyalib.blocktemplates.autogen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings("unused")
public class BlockStateBuilder {

    public static Model model(String id) {
        return new Model(id);
    }

    public static Condition condition() {
        return new Condition();
    }

    public static Multipart multipart() {
        return new Multipart();
    }

    public static Variants variants() {
        return new Variants();
    }

    public static final class Model {
        private final String id;
        private Integer x;
        private Integer y;
        private Boolean uvlock;
        private Integer weight;

        private Model(String id) {
            this.id = Objects.requireNonNull(id, "Tried to create a BlockStateBuilder.Model with a null id");
        }

        private static int validateRotation(int degrees, String axis) {
            if (degrees % 90 != 0) {
                throw new IllegalArgumentException("The rotation of a BlockStateBuilder.Model on axis " + axis + " must be a multiple of 90, got: " + degrees);
            }

            return Math.floorMod(degrees, 360);
        }

        public Model x(int x) {
            this.x = validateRotation(x, "x");
            return this;
        }

        public Model y(int y) {
            this.y = validateRotation(y, "y");
            return this;
        }

        public Model uvlock(boolean uvlock) {
            this.uvlock = uvlock;
            return this;
        }

        public Model weight(int weight) {
            if (weight <= 0) {
                throw new IllegalArgumentException("The weight of a BlockStateBuilder.Model must be positive");
            }

            this.weight = weight;
            return this;
        }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();

            obj.addProperty("model", this.id);

            if (this.x != null) {
                obj.addProperty("x", this.x);
            }

            if (this.y != null) {
                obj.addProperty("y", this.y);
            }

            if (this.uvlock != null) {
                obj.addProperty("uvlock", this.uvlock);
            }

            if (this.weight != null) {
                obj.addProperty("weight", this.weight);
            }

            return obj;
        }
    }

    @SuppressWarnings("unused")
    public static final class Condition {
        private final Map<String, String> properties = new LinkedHashMap<>(4);
        private List<Condition> or;
        private List<Condition> and;

        private static List<Condition> buildBranches(String clause, Condition... branches) {
            Objects.requireNonNull(branches, clause + " branches array cannot be null");

            if (branches.length == 0) {
                throw new IllegalArgumentException(clause + " condition requires at least one branch");
            }

            ObjectArrayList<Condition> list = new ObjectArrayList<>(branches.length);
            for (int i = 0; i < branches.length; i++) {
                Condition branch = Objects.requireNonNull(branches[i], clause + " branch at index " + i + " cannot be null");
                list.add(branch);
            }

            return list;
        }

        private static JsonArray toArray(List<Condition> list) {
            JsonArray arr = new JsonArray(list.size());
            for (Condition c : list) {
                arr.add(c.toJson());
            }
            return arr;
        }

        public Condition property(String key, String value) {
            if (this.or != null || this.and != null) {
                throw new IllegalStateException("Cannot add direct properties to a Condition that already uses OR or AND");
            }

            Objects.requireNonNull(key, "Blockstate property key cannot be null");
            Objects.requireNonNull(value, "Blockstate property value for key " + key + " cannot be null");

            this.properties.put(key, value);

            return this;
        }

        public Condition property(String key, boolean value) {
            return property(key, Boolean.toString(value));
        }

        public Condition property(String key, int value) {
            return property(key, Integer.toString(value));
        }

        public Condition any(String key, String... values) {
            Objects.requireNonNull(key, "Blockstate 'any' property key cannot be null");

            if (values == null || values.length == 0) {
                throw new IllegalArgumentException("Blockstate \"any\" for key " + key + " requires at least one value");
            }

            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    throw new NullPointerException("Blockstate 'any' value for '" + key + "' at index " + i + " cannot be null");
                }
            }

            return property(key, String.join("|", values));
        }

        public Condition or(Condition... branches) {
            if (this.and != null) {
                throw new IllegalStateException("Cannot use both OR and AND on the same Condition");
            }

            this.or = buildBranches("OR", branches);
            return this;
        }

        public Condition and(Condition... branches) {
            if (this.or != null) {
                throw new IllegalStateException("Cannot use both AND and OR on the same Condition");
            }

            this.and = buildBranches("AND", branches);
            return this;
        }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();

            for (Map.Entry<String, String> prop : this.properties.entrySet()) {
                obj.addProperty(prop.getKey(), prop.getValue());
            }

            if (this.or != null && !this.or.isEmpty()) {
                obj.add("OR", toArray(this.or));
            }

            if (this.and != null && !this.and.isEmpty()) {
                obj.add("AND", toArray(this.and));
            }

            return obj;
        }
    }

    @SuppressWarnings("unused")
    public static final class MultipartCase {
        private final List<Model> models;
        private final Multipart parent;
        private Condition when;

        private MultipartCase(Multipart parent, List<Model> models) {
            this.parent = parent;
            this.models = models;
        }

        public Multipart end() {
            return this.parent;
        }

        public MultipartCase when(Condition condition) {
            this.when = Objects.requireNonNull(condition, "MultipartCase when condition cannot be null");
            return this;
        }

        public MultipartCase when(String key, String value) {
            if (this.when == null) {
                this.when = new Condition();
            }
            this.when.property(key, value);
            return this;
        }

        public MultipartCase when(String key, boolean value) {
            return when(key, Boolean.toString(value));
        }

        public MultipartCase when(String key, int value) {
            return when(key, Integer.toString(value));
        }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();

            if (this.models.size() == 1) {
                obj.add("apply", this.models.get(0).toJson());
            } else {
                JsonArray arr = new JsonArray(this.models.size());
                for (Model model : this.models) {
                    arr.add(model.toJson());
                }
                obj.add("apply", arr);
            }

            if (this.when != null) {
                obj.add("when", this.when.toJson());
            }

            return obj;
        }
    }

    @SuppressWarnings("unused")
    public static final class Multipart {
        private final List<MultipartCase> cases = new ObjectArrayList<>(8);

        public MultipartCase add(Model... models) {
            Objects.requireNonNull(models, "Multipart models array cannot be null");

            if (models.length == 0) {
                throw new IllegalArgumentException("Multipart case requires at least one model");
            }

            ObjectArrayList<Model> list = new ObjectArrayList<>(models.length);
            for (int i = 0; i < models.length; i++) {
                list.add(Objects.requireNonNull(models[i], "Multipart model at index " + i + " cannot be null"));
            }

            MultipartCase entry = new MultipartCase(this, list);
            this.cases.add(entry);
            return entry;
        }

        public JsonObject toJson() {
            JsonArray arr = new JsonArray(this.cases.size());
            
            for (MultipartCase multipartCase : this.cases) {
                arr.add(multipartCase.toJson());
            }

            JsonObject root = new JsonObject();
            root.add("multipart", arr);
            return root;
        }
    }

    /**
     * Builder for a blockstate {@code "variants"} object, mapping variant state keys
     * (such as {@code "facing=north,lit=false"} or {@code ""}) to one or more {@link Model} entries.
     */
    @SuppressWarnings("unused")
    public static final class Variants {
        private final Map<String, List<Model>> entries = new LinkedHashMap<>(8);
        private final Map<String, String> pendingProperties = new LinkedHashMap<>(4);

        /**
         * Adds a blockstate property value for the next variant built via {@link #put(Model...)}.
         *
         * @param key   the blockstate property name ({@code "facing"}, {@code "lit"})
         * @param value the property value string ({@code "north"}, {@code "false"})
         * @return the builder instance itself for chaining
         * @throws NullPointerException if {@code key} or {@code value} is {@code null}
         */
        public Variants property(String key, String value) {
            Objects.requireNonNull(key, "Variant property key cannot be null");
            Objects.requireNonNull(value, "Variant property value for key " + key + " cannot be null");

            this.pendingProperties.put(key, value);
            return this;
        }

        /**
         * Adds a {@code boolean} blockstate property for the next variant built via {@link #put(Model...)}.
         *
         * @param key   the blockstate property name ({@code "lit"}, {@code "powered"})
         * @param value the boolean property value ({@code true}, {@code false})
         * @return the builder instance itself for chaining
         * @throws NullPointerException if {@code key} is {@code null}
         */
        public Variants property(String key, boolean value) {
            return property(key, Boolean.toString(value));
        }

        /**
         * Adds an {@code int} blockstate property for the next variant built via {@link #put(Model...)}.
         *
         * @param key   the blockstate property name ({@code "age"}, {@code "power"})
         * @param value the integer property value ({@code 0}, {@code 15})
         * @return the builder instance itself for chaining
         * @throws NullPointerException if {@code key} is {@code null}
         */
        public Variants property(String key, int value) {
            return property(key, Integer.toString(value));
        }

        /**
         * Builds properties added via {@link #property} into a variant key and pairs them
         * with the given models.
         *
         * @param models one or more models for the variant
         * @return the builder instance itself for chaining
         * @throws IllegalStateException    if no properties were added
         * @throws NullPointerException     if {@code models} or any element is {@code null}
         * @throws IllegalArgumentException if {@code models} is empty
         */
        public Variants put(Model... models) {
            if (this.pendingProperties.isEmpty()) {
                throw new IllegalStateException("No variant properties set before put(Model...); call property(...) first or pass a variant key to put(String, Model...)");
            }

            String resolvedKey = buildVariantKey();
            return putVariant(resolvedKey, models);
        }

        /**
         * Adds an variant key (such as {@code "facing=north,lit=false"} or {@code ""}) and pairs it
         * with one or more models.
         *
         * @param variantKey the variant key (such as {@code "facing=north,lit=false"} or {@code ""})
         * @param models     one or more models for the variant
         * @return the builder instance itself for chaining
         * @throws NullPointerException     if {@code variantKey}, {@code models}, or any model element is {@code null}
         * @throws IllegalArgumentException if {@code models} is empty
         */
        public Variants put(String variantKey, Model... models) {
            Objects.requireNonNull(variantKey, "Variant key cannot be null");
            return putVariant(variantKey, models);
        }

        /**
         * Validates {@code models} and stores them under {@code key} in {@link #entries}.
         */
        private Variants putVariant(String key, Model... models) {
            Objects.requireNonNull(models, "Variant models array cannot be null");

            if (models.length == 0) {
                throw new IllegalArgumentException("Variant '" + key + "' requires at least one model");
            }

            ObjectArrayList<Model> list = new ObjectArrayList<>(models.length);
            for (int i = 0; i < models.length; i++) {
                list.add(
                        Objects.requireNonNull(
                                models[i],
                                "Variant '" + key + "' model at index " + i + " cannot be null"
                        )
                );
            }

            this.entries.put(key, list);
            return this;
        }

        /**
         * Builds the {@link #pendingProperties} into a {@code key=value,...} string and clears the pending properties
         */
        private String buildVariantKey() {
            StringBuilder sb = new StringBuilder(this.pendingProperties.size() * 16);
            boolean first = true;
            for (Map.Entry<String, String> entry : this.pendingProperties.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(entry.getKey()).append('=').append(entry.getValue());
            }

            this.pendingProperties.clear();
            return sb.toString();
        }

        /**
         * Serializes all recorded variants into a {@link JsonObject} containing a {@code "variants"} member.
         * Single-model entries serialize as a JSON object; multi-model entries serialize as a JSON array.
         *
         * @return A {@link JsonObject} containing the blockstate definition
         * @throws IllegalStateException if {@link #pendingProperties} still has pending properties
         */
        public JsonObject toJson() {
            if (!this.pendingProperties.isEmpty()) {
                throw new IllegalStateException("Unfinished variant properties left before build()");
            }

            JsonObject variantsObj = new JsonObject();
            for (Map.Entry<String, List<Model>> entry : this.entries.entrySet()) {
                List<Model> list = entry.getValue();
                if (list.size() == 1) {
                    variantsObj.add(entry.getKey(), list.get(0).toJson());
                } else {
                    JsonArray arr = new JsonArray(list.size());
                    for (Model model : list) {
                        arr.add(model.toJson());
                    }
                    variantsObj.add(entry.getKey(), arr);
                }
            }

            JsonObject root = new JsonObject();
            root.add("variants", variantsObj);
            return root;
        }
    }
}
