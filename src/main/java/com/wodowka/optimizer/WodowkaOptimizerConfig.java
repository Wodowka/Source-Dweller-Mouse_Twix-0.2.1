package com.wodowka.optimizer;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WodowkaOptimizerConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue APPLY_FAST_CLIENT_OPTIONS = BUILDER
            .comment("Applies fast vanilla client options on startup and when the client is ticking.")
            .define("applyFastClientOptions", true);

    public static final ForgeConfigSpec.BooleanValue DYNAMIC_IDLE_FPS = BUILDER
            .comment("Lowers the FPS limit while the Minecraft window is inactive.")
            .define("dynamicIdleFps", true);

    public static final ForgeConfigSpec.IntValue ACTIVE_FPS_LIMIT = BUILDER
            .comment("FPS limit used while the Minecraft window is active. Use 260 for effectively uncapped vanilla play.")
            .defineInRange("activeFpsLimit", 260, 10, 260);

    public static final ForgeConfigSpec.IntValue IDLE_FPS_LIMIT = BUILDER
            .comment("FPS limit used while the Minecraft window is inactive.")
            .defineInRange("idleFpsLimit", 15, 5, 60);

    public static final ForgeConfigSpec.IntValue RENDER_DISTANCE = BUILDER
            .comment("Render distance applied by the optimizer.")
            .defineInRange("renderDistance", 8, 2, 32);

    public static final ForgeConfigSpec.IntValue SIMULATION_DISTANCE = BUILDER
            .comment("Simulation distance applied by the optimizer.")
            .defineInRange("simulationDistance", 5, 2, 32);

    public static final ForgeConfigSpec.DoubleValue ENTITY_DISTANCE_SCALE = BUILDER
            .comment("Entity render distance scale. Lower values reduce entity rendering cost.")
            .defineInRange("entityDistanceScale", 0.6D, 0.5D, 5.0D);

    public static final ForgeConfigSpec.IntValue BIOME_BLEND_RADIUS = BUILDER
            .comment("Biome blend radius. Zero is fastest.")
            .defineInRange("biomeBlendRadius", 0, 0, 7);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private WodowkaOptimizerConfig() {
    }
}
