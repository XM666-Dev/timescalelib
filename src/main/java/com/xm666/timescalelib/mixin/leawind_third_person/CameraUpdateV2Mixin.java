package com.xm666.timescalelib.mixin.leawind_third_person;

import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.core.CameraAgent;
import com.github.leawind.thirdperson.util.math.smoothvalue.ExpSmoothVector3d;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.xm666.timescalelib.handler.TimeScaleHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(value = CameraAgent.class, remap = false)
public class CameraUpdateV2Mixin {
    @ModifyArg(method = "updateTempCameraRotationPosition", at = @At(value = "INVOKE", target = "Lcom/github/leawind/thirdperson/core/CameraAgent;getRotateCenterFinally(F)Lorg/joml/Vector3d;"))
    private float modifyRotateCenterPartialTick(float partialTick) {
        return TimeScaleHandler.getEnforceablePartialTick(ThirdPerson.ENTITY_AGENT.getRawCameraEntity(), partialTick);
    }

    @WrapWithCondition(method = "onClientTickStart", at = @At(value = "INVOKE", target = "Lcom/github/leawind/thirdperson/util/math/smoothvalue/ExpSmoothVector3d;update(D)V"))
    private boolean wrapRotateCenterUpdate(ExpSmoothVector3d instance, double deltaSeconds) {
        return TimeScaleHandler.clientTimer.runsTravelling(ThirdPerson.ENTITY_AGENT.getRawCameraEntity());
    }
}
