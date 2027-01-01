package com.xm666.timescalelib.mixin.octolib;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.xm666.timescalelib.handler.TimeScaleHandler;
import it.hurts.octostudios.octolib.event.LevelRenderEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@OnlyIn(Dist.CLIENT)
@Mixin(value = LevelRenderEvents.class, remap = false)
public class TrailRenderMixin {
    @WrapOperation(method = "onRenderLevelStage", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/event/RenderLevelStageEvent;getPartialTick()F"))
    private static float wrapPartialTick(RenderLevelStageEvent instance, Operation<Float> original) {
        return TimeScaleHandler.getScalablePartialTick(false);
    }
}
