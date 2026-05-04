package com.wodowka.optimizer.client;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.WodowkaOptimizerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.CloudStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;

@Mod.EventBusSubscriber(modid = WodowkaOptimizer.MOD_ID, value = Dist.CLIENT)
public final class ClientOptimizer {
    private static boolean fastOptionsApplied;
    private static int ticks;
    private static int lastFpsLimit = -1;

    private ClientOptimizer() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options == null) {
            return;
        }

        ticks++;
        if (!fastOptionsApplied && WodowkaOptimizerConfig.APPLY_FAST_CLIENT_OPTIONS.get()) {
            applyFastOptions(minecraft.options);
            fastOptionsApplied = true;
        }

        if (WodowkaOptimizerConfig.DYNAMIC_IDLE_FPS.get() && ticks % 20 == 0) {
            applyDynamicFps(minecraft);
        }
    }

    private static void applyFastOptions(Options options) {
        setOption(options, "graphicsMode", GraphicsStatus.FAST);
        setOption(options, "particles", ParticleStatus.MINIMAL);
        setOption(options, "renderClouds", CloudStatus.OFF);
        setOption(options, "biomeBlendRadius", WodowkaOptimizerConfig.BIOME_BLEND_RADIUS.get());
        setOption(options, "renderDistance", WodowkaOptimizerConfig.RENDER_DISTANCE.get());
        setOption(options, "simulationDistance", WodowkaOptimizerConfig.SIMULATION_DISTANCE.get());
        setOption(options, "entityDistanceScaling", WodowkaOptimizerConfig.ENTITY_DISTANCE_SCALE.get());
        options.save();
        WodowkaOptimizer.LOGGER.info("Applied fast client options");
    }

    private static void applyDynamicFps(Minecraft minecraft) {
        int targetLimit = isWindowActive(minecraft)
                ? WodowkaOptimizerConfig.ACTIVE_FPS_LIMIT.get()
                : WodowkaOptimizerConfig.IDLE_FPS_LIMIT.get();

        if (targetLimit != lastFpsLimit && setOption(minecraft.options, "framerateLimit", targetLimit)) {
            lastFpsLimit = targetLimit;
        }
    }

    private static boolean isWindowActive(Minecraft minecraft) {
        try {
            Method method = Minecraft.class.getDeclaredMethod("isWindowActive");
            method.setAccessible(true);
            Object result = method.invoke(minecraft);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException ignored) {
            return true;
        }
    }

    private static boolean setOption(Options options, String optionMethodName, Object value) {
        try {
            Method optionMethod = Options.class.getMethod(optionMethodName);
            Object optionInstance = optionMethod.invoke(options);
            Method setMethod = optionInstance.getClass().getMethod("set", Object.class);
            setMethod.invoke(optionInstance, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            WodowkaOptimizer.LOGGER.debug("Skipped client option '{}': {}", optionMethodName, exception.toString());
            return false;
        }
    }
}
