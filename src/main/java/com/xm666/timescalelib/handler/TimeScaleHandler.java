package com.xm666.timescalelib.handler;

import com.xm666.timescalelib.TimeScaleLib;
import com.xm666.timescalelib.network.ApplyScalePayload;
import com.xm666.timescalelib.network.RemoveScalePayload;
import com.xm666.timescalelib.timer.ScalableTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = TimeScaleLib.MODID)
public class TimeScaleHandler {
    public static ScalableTimer.Client clientTimer = new ScalableTimer.Client();
    public static ScalableTimer.Dummy serverTimer = new ScalableTimer.Dummy();
    public static boolean scaleRunNormally = false;
    public static boolean disableRunNormally = false;
    public static boolean scalePartialTick = false;

    @SubscribeEvent
    public static void onClientLogging(ClientPlayerNetworkEvent.LoggingIn event) {
        clientTimer = new ScalableTimer.Client();
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        serverTimer = new ScalableTimer.Server(event.getServer());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientTick(ClientTickEvent.Pre event) {
        clientTimer.tick();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Pre event) {
        serverTimer.tick();
    }

    public static void handlePayload(final ApplyScalePayload payload, final IPayloadContext context) {
        var level = context.player().level();
        clientTimer.addScaler(payload.scale(), payload.duration(), payload.transition(), level.getEntity(payload.target()));
    }

    public static void handlePayload(final RemoveScalePayload payload, final IPayloadContext context) {
        clientTimer.clearScaler();
    }

    public static void applyScale(float scale, int duration) {
        applyScale(null, scale, duration, ScalableTimer.getDefaultTransition());
    }

    public static void applyScale(float scale, int duration, int transition) {
        applyScale(null, scale, duration, transition);
    }

    public static void applyScale(Entity target, float scale, int duration) {
        applyScale(target, scale, duration, ScalableTimer.getDefaultTransition());
    }

    public static void applyScale(Entity target, float scale, int duration, int transition) {
        var targetId = target != null ? target.getId() : 0;
        serverTimer.addScaler(scale, duration, transition, target);
        PacketDistributor.sendToAllPlayers(new ApplyScalePayload(scale, duration, transition, targetId));
    }

    public static void removeScale() {
        serverTimer.clearScaler();
        PacketDistributor.sendToAllPlayers(new RemoveScalePayload());
    }

    public static ScalableTimer getTimer(boolean isClientSide) {
        return isClientSide ? clientTimer : serverTimer;
    }

    public static boolean isEntityOriginalFrozen(Entity entity) {
        var mc = Minecraft.getInstance();
        var tickRateManager = mc.level.tickRateManager();

        return tickRateManager.isEntityFrozen(entity);
    }

    public static boolean isEntityScalableFrozen(Entity entity) {
        var mc = Minecraft.getInstance();
        var tickRateManager = mc.level.tickRateManager();

        TimeScaleHandler.disableRunNormally = true;
        var frozen = tickRateManager.isEntityFrozen(entity);
        TimeScaleHandler.disableRunNormally = false;

        return frozen;
    }

    public static boolean isEntityEnforceableFrozen(Entity entity) {
        var mc = Minecraft.getInstance();
        var tickRateManager = mc.level.tickRateManager();

        TimeScaleHandler.disableRunNormally = true;
        var frozen = tickRateManager.isEntityFrozen(entity) || TimeScaleHandler.clientTimer.scalesTravelling(entity);
        TimeScaleHandler.disableRunNormally = false;

        return frozen;
    }

    public static float getScalablePartialTick(boolean runsNormally) {
        var mc = Minecraft.getInstance();
        var timer = mc.getTimer();

        TimeScaleHandler.scalePartialTick = true;
        var partialTick = timer.getGameTimeDeltaPartialTick(runsNormally);
        TimeScaleHandler.scalePartialTick = false;

        return partialTick;
    }

    public static float getEnforceablePartialTick(Entity entity, float original) {
        return isEntityEnforceableFrozen(entity)
                ? getScalablePartialTick(!isEntityOriginalFrozen(entity))
                : original;
    }
}
