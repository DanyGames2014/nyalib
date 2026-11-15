package net.danygames2014.nyalib.multipart;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.danygames2014.nyalib.NyaLibMultipart;
import net.danygames2014.nyalib.util.BoxUtil;
import net.danygames2014.nyalib.util.MultipartDirectionUtil;
import net.danygames2014.nyalib.util.MultipartOcclusionUtil;
import net.danygames2014.nyalib.util.MultipartRedstoneUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.SideUtil;
import net.modificationstation.stationapi.api.util.math.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class MultipartState {
    public int x;
    public int y;
    public int z;
    public World world;

    public MultipartComponent[] slottedMultiparts = null;
    public int slotState;

    public ObjectArrayList<MultipartComponent> components;

    public boolean removed = false;

    public MultipartState() {
        this.components = new ObjectArrayList<>();
    }

    public void init() {
        for (MultipartComponent component : components) {
            component.init();
        }
    }

    public boolean addComponent(MultipartComponent component, boolean notify) {
        return this.addComponent(component, notify, true);
    }

    public boolean addComponent(MultipartComponent component, boolean notify, boolean placed) {
        component.world = world;
        component.x = x;
        component.y = y;
        component.z = z;
        component.state = this;
        if (components.add(component)) {
            if(component instanceof SlottedComponent slottedComponent && MultipartSlot.fromMask(slottedComponent.getMask()).slotIndex >= 0) {
                this.slotState |= slottedComponent.getMask();
                if(this.slottedMultiparts == null) {
                    this.slottedMultiparts = new MultipartComponent[27];
                }
                this.slottedMultiparts[MultipartSlot.fromMask(slottedComponent.getMask()).slotIndex] = component;
            }

            if(component instanceof TickableComponent tickable) {
                world.addTickableMultipartComponent(tickable);
            }

            if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && component instanceof DynamicRenderComponent renderer) {
                MultipartDynamicRenderDispatcher.INSTANCE.addDynamicRenderer(renderer);
            }

            if(placed) {
                component.onPlaced();
            }

            if(placed) {
                for (var comp : components) {
                    comp.onStateUpdated(component, StateUpdateType.COMPONENT_ADD);
                    updateLightLevel();
                }
            }

            if (notify) {
                this.markDirty();
                world.notifyNeighbors(x, y, z, world.getBlockId(x, y, z));
            }
            return true;
        }

        return false;
    }

    public boolean removeComponent(int index, boolean notify) {
        return removeComponent(components.get(index), notify);
    }

    public boolean removeComponent(MultipartComponent component, boolean notify) {
        if (components.remove(component)) {

            if(component instanceof SlottedComponent slottedComponent && MultipartSlot.fromMask(slottedComponent.getMask()).slotIndex >= 0) {
                this.slotState &= ~slottedComponent.getMask();

                if(this.slottedMultiparts != null) {
                    this.slottedMultiparts[MultipartSlot.fromMask(slottedComponent.getMask()).slotIndex] = null;
                }

                if(slotState == 0) {
                    this.slottedMultiparts = null;
                }
            }

            if(component instanceof TickableComponent tickable) {
                world.removeTickableMultipartComponent(tickable);
            }

            if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && component instanceof DynamicRenderComponent renderer) {
                MultipartDynamicRenderDispatcher.INSTANCE.removeDynamicRenderer(renderer);
            }

            if (components.isEmpty()) {
                world.setMultipartState(x, y, z, null);
                removed = true;
            }

            for (var comp : components) {
                comp.onStateUpdated(component, StateUpdateType.COMPONENT_REMOVE);
                updateLightLevel();
            }

            if (notify) {
                this.markDirty();
                world.notifyNeighbors(x, y, z, world.getBlockId(x, y, z));
            }
            return true;
        }

        return false;
    }

    public void markDirty() {
        if (world != null) {
            if (!world.isRemote) {
                world.blockUpdateEvent(x, y, z);
                //noinspection Convert2MethodRef
                SideUtil.runServer(() -> sendUpdateToClient());
            }

            world.setBlockDirty(x, y, z);
        }
    }

    @Environment(EnvType.SERVER)
    public void sendUpdateToClient() {
        //noinspection deprecation
        if (FabricLoader.getInstance().getGameInstance() instanceof MinecraftServer server) {
            server.playerManager.markMultipartDirty(x, y, z, world.dimension.id);
        }
    }

    public void neighborBlockUpdate() {
        for (MultipartComponent component : components) {
            component.neighborBlockUpdate();
        }
        updateLightLevel();
    }

    public boolean isSlotOccupied(MultipartSlot slot) {
        if (slot == null || slot.slotIndex < 0) {
            return false;
        }
        return (this.slotState & slot.mask) != 0;
    }

    @Nullable
    public MultipartComponent getSlottedMultipartComponent(MultipartSlot slot) {
        if(slot == null || this.slottedMultiparts == null || slot.slotIndex < 0) {
            return null;
        }

        return this.slottedMultiparts[slot.slotIndex];
    }

    // Collision and Bounds checking
    public void getCollisionBoxes(ObjectArrayList<Box> boxes) {
        for (MultipartComponent component : components) {
            component.getCollisionBoxes(boxes);
        }
    }

    public boolean isBoxOccupied(Box box) {
        ObjectArrayList<Box> boxes = new ObjectArrayList<>();

        for (MultipartComponent component : components) {
            boxes.clear();
            component.getCollisionBoxes(boxes);

            for (Box compBox : boxes) {
                if (compBox.intersects(box)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isBoxFullyCovered(Box box) {
        ObjectArrayList<Box> boxes = new ObjectArrayList<>();

        for (MultipartComponent component : components) {
            component.getCollisionBoxes(boxes);
        }

        return BoxUtil.isFullyCovered(box, boxes);
    }

    // Rendering
    public boolean render(Tessellator tessellator, BlockRenderManager blockRenderManager, int renderLayer) {
        boolean rendered = false;
        for (MultipartComponent component : components) {
            rendered |= component.render(tessellator, blockRenderManager, renderLayer);
        }
        return rendered;
    }

    public float getLuminance() {
        float highestLuminance = 0;
        for (MultipartComponent component : components) {
            highestLuminance = Math.max(highestLuminance, component.getLuminance());
        }
        return highestLuminance;
    }

    public int getLightLevel() {
        int highestLightLevel = 0;
        for (MultipartComponent component : components) {
            highestLightLevel = Math.max(highestLightLevel, component.getLightLevel());
        }
        return highestLightLevel;
    }

    public void updateLightLevel() {
        world.queueLightUpdate(LightType.BLOCK, x, y, z, x, y, z);
        if (!world.dimension.hasCeiling) {
            world.queueLightUpdate(LightType.SKY, x, y, z, x, y, z);
        }
    }

    // Redstone
    public int getStrongPowerLevel(Direction side) {
        int level = 0;
        for(MultipartComponent component : components) {
            if(component instanceof RedstoneComponent redstone) {
                level = Math.max(level, redstone.getStrongPowerLevel(side));
            }
        }
        return level;
    }

    public int getPowerLevel(Direction side) {
        return this.powerLevel(side, MultipartRedstoneUtil.getOtherBlockConnectionMask(world, x, y, z, side, true));
    }

    public boolean connectRedstone(Direction side) {
        return (getConnectionMask(side) & MultipartRedstoneUtil.getOtherBlockConnectionMask(world, x, y, z, side, true)) > 0;
    }

    public int powerLevel(Direction side, int mask) {
        int redstoneMask = this.getRedstoneMask(side) & mask;
        int level = 0;
        for (MultipartComponent component : components) {
            if ((MultipartRedstoneUtil.getMultipartComponentConnectionMask(component, side) & redstoneMask) > 0) {
                int l = ((RedstoneComponent) component).getPowerLevel(side);
                if (l > level) {
                    level = l;
                }
            }
        }
        return level;
    }

    public int getConnectionMask(Direction side) {
        int redstoneMask = getRedstoneMask(side);
        int mask = 0;
        for (MultipartComponent component : components) {
            mask |= MultipartRedstoneUtil.getMultipartComponentConnectionMask(component, side) & redstoneMask;
        }
        return mask;
    }

    public int getRedstoneMask(Direction side) {
        int mask = 0x10;

        for(int i = 0; i < 4; i++) {
            if(edgeRedstonePassthrough(MultipartSlot.fromSlotIndex(MultipartSlot.edgeBetween(side.getId(), MultipartDirectionUtil.getAdjacentSide(side, i).getId())))) {
                mask |= 1 << i;
            }
        }

        return mask & faceRedstonePassthrough(side);
    }

    private int faceRedstonePassthrough(Direction direction) {
        MultipartComponent component = getSlottedMultipartComponent(MultipartSlot.fromSlotIndex(direction.getId()));
        if(component instanceof FaceComponentRedstonePassthrough passthrough) {
            return passthrough.getRedstonePassthroughMask();
        }
        return 0x1F;
    }

    private boolean edgeRedstonePassthrough(MultipartSlot slot) {
        MultipartComponent component = getSlottedMultipartComponent(slot);
        if(component instanceof EdgeComponentRedstonePassthrough passthrough) {
            return passthrough.redstonePassthrough();
        }
        return component == null;
    }

    // NBT
    public void writeNbt(NbtCompound nbt) {
        NbtList componentNbtList = new NbtList();

        for (MultipartComponent component : components) {
            NbtCompound componentTag = new NbtCompound();
            componentTag.putString("id", MultipartComponentRegistry.getIdentifier(component.getClass()).toString());
            component.writeNbt(componentTag);
            componentNbtList.add(componentTag);
        }

        nbt.put("components", componentNbtList);
    }

    public void readNbt(NbtCompound nbt) {
        components.clear();

        this.slotState = 0;
        this.slottedMultiparts = null;

        NbtList componentNbtList = nbt.getList("components");
        for (int i = 0; i < componentNbtList.size(); i++) {
            try {
                NbtCompound componentNbt = (NbtCompound) componentNbtList.get(i);

                MultipartComponentFactory factory = MultipartComponentRegistry.get(Identifier.of(componentNbt.getString("id"))).factory;

                if (factory == null) {
                    NyaLibMultipart.LOGGER.warn("Could not find MultipartComponent with id " + componentNbt.getString("id"));
                    continue;
                }

                MultipartComponent component = factory.create();
                component.readNbt(componentNbt);
                addComponent(component, false, false);
            } catch (Exception e) {
                NyaLibMultipart.LOGGER.error("Error reading MultipartComponent", e);
            }
        }
    }

    // Occlusion

    public boolean canAddComponent(MultipartComponent component) {
        return !components.contains(component) && occlusionTest(components, component);
    }

    public boolean canReplaceComponent(MultipartComponent existingComponent, MultipartComponent newComponent) {
        if(existingComponent != newComponent && components.contains(newComponent)) {
            return false;
        }
        ObjectArrayList<MultipartComponent> remainingComponents = components.stream().filter(component -> component != existingComponent).collect(ObjectArrayList.toList());
        return occlusionTest(remainingComponents, newComponent);
    }

    public boolean occlusionTest(ObjectArrayList<MultipartComponent> existingComponents, MultipartComponent newComponent) {
        if(newComponent instanceof PartialOcclusionComponent partial) {
            if(!MultipartOcclusionUtil.partialOcclusionTest(existingComponents, partial)) {
                return false;
            }
        }

        return existingComponents.stream().allMatch((component -> component.occlusionTest(newComponent) && newComponent.occlusionTest(component)));
    }

    public void chunkLoaded() {
        for(MultipartComponent component : components) {
            component.onChunkLoaded();
        }
    }

    public void chunkUnloaded() {
        for(MultipartComponent component : components) {
            component.onChunkUnloaded();
            if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && component instanceof DynamicRenderComponent renderer) {
                MultipartDynamicRenderDispatcher.INSTANCE.removeDynamicRenderer(renderer);
            }
        }
        this.removed = true;
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(Random random) {
        for(MultipartComponent component : components){
            component.randomDisplayTick(random);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        //noinspection StringConcatenationInsideStringBufferAppend
        sb.append("MultipartState { x= " + x + ", y= " + y + ", z= " + z + ", world= " + world + " }");
        for (var component : components) {
            sb.append("\n").append(component);
        }

        return sb.toString();
    }

    public enum StateUpdateType {
        COMPONENT_ADD,
        COMPONENT_REMOVE,
        COMPONENT_UPDATE,
        SERVER_UPDATE
    }
}
