package com.xm666.timescalelib.mixin.octolib;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.xm666.timescalelib.handler.WrapHandler;
import it.hurts.octostudios.octolib.event.LevelRenderEvents;
import net.minecraft.client.DeltaTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@OnlyIn(Dist.CLIENT)
@Mixin(LevelRenderEvents.class)
public class TrailRenderMixin {
    @WrapOperation(method = "renderLevelRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/DeltaTracker;getGameTimeDeltaPartialTick(Z)F"))
    private static float wrapPartialTick(DeltaTracker instance, boolean b, Operation<Float> original) {
        return WrapHandler.callScaled(original, instance, b);
    }
}
