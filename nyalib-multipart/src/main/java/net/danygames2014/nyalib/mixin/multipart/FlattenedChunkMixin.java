package net.danygames2014.nyalib.mixin.multipart;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import net.danygames2014.nyalib.mixininterface.ChunkWithMultipart;
import net.danygames2014.nyalib.multipart.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.modificationstation.stationapi.api.world.chunk.StationFlatteningChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("AddedMixinMembersNamePattern")
@Mixin(Chunk.class)
public abstract class FlattenedChunkMixin implements ChunkWithMultipart, StationFlatteningChunk {
    @Shadow
    public World world;
    @Shadow
    @Final
    public int x;
    @Shadow
    @Final
    public int z;
    @Unique
    private Int2ObjectOpenHashMap<MultipartState> multipartStates;

    @Unique
    private final MultipartTickScheduler tickScheduler = new MultipartTickScheduler();;
    
    @Inject(method = "<init>(Lnet/minecraft/world/World;II)V", at = @At(value = "TAIL"))
    public void initMultipartStates(World world, int xPos, int zPos, CallbackInfo ci) {
        multipartStates = new Int2ObjectOpenHashMap<>();
    }

    @Inject(method = "load", at = @At("TAIL"))
    public void multipartLoad(CallbackInfo ci) {
        world.addMultipartTickScheduler(tickScheduler);
        for(MultipartState state : multipartStates.values()) {
            state.chunkLoaded();
        }
    }

    @Inject(method = "unload", at = @At("TAIL"))
    public void multipartUnload(CallbackInfo ci) {
        for(MultipartState state : multipartStates.values()) {
            state.chunkUnloaded();
        }
        world.removeMultipartTickScheduler(tickScheduler);
    }
    
    @Override
    public MultipartState getMultipartState(int chunkX, int y, int chunkZ) {
        int hashCode = (chunkX & 15) << 16 | (y << 8) | (chunkZ & 15);
        return multipartStates.get(hashCode);
    }

    @Override
    public boolean setMultipartState(int chunkX, int y, int chunkZ, MultipartState state) {
        int hashCode = (chunkX & 15) << 16 | (y << 8) | (chunkZ & 15);

        if(multipartStates.containsKey(hashCode)) {
            MultipartState prev = multipartStates.get(hashCode);
            for(MultipartComponent component : prev.components) {
                if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && component instanceof DynamicRenderComponent renderer) {
                    MultipartDynamicRenderDispatcher.INSTANCE.removeDynamicRenderer(renderer);
                }
            }
            prev.removed = true;
        }

        if (state == null) {
            multipartStates.remove(hashCode);
            updateLightLevel((this.x * 16) + chunkX, y, (this.z * 16) + chunkZ);
            return true;
        }
        
        state.world = this.world;
        state.x = this.x * 16 + chunkX;
        state.y = y;
        state.z = this.z * 16 + chunkZ;
        multipartStates.put(hashCode, state);
        state.markDirty();
        return true;
    }

    @Unique
    private void updateLightLevel(int x, int y, int z) {
        world.queueLightUpdate(LightType.BLOCK, x, y, z, x, y, z);
        if (!world.dimension.hasCeiling) {
            world.queueLightUpdate(LightType.SKY, x, y, z, x, y, z);
        }
    }

    @Override
    public ObjectCollection<MultipartState> getMultipartStates() {
        return multipartStates.values();
    }

    @Override
    public MultipartTickScheduler getMultipartTickScheduler() {
        return tickScheduler;
    }
}
