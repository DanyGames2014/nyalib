package net.danygames2014.nyalib.mixin.multipart;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.danygames2014.nyalib.multipart.MultipartState;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

@Mixin(World.class)
public class MultipartDisplayTickMixin {
    @WrapOperation(method = "displayTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockId(III)I"))
    public int multipartDisplayTick(World instance, int x, int y, int z, Operation<Integer> original, @Local Random random) {
        MultipartState state = instance.getMultipartState(x, y, z);
        if(state != null){
            state.randomDisplayTick(random);
        }
        return original.call(instance, x, y, z);
    }
}
