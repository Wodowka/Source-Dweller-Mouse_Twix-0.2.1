package com.wodowka.optimizer;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MouseTwixGameplayConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue DAY_SPAWNS = BUILDER
            .comment("Allows MouseTwix to roll daytime spawns.")
            .define("daySpawns", false);

    public static final ForgeConfigSpec.DoubleValue NIGHT_SPAWN_CHANCE = BUILDER
            .comment("Chance per player per night phase.")
            .defineInRange("nightSpawnChance", 0.58D, 0.0D, 1.0D);

    public static final ForgeConfigSpec.DoubleValue DAY_SPAWN_CHANCE = BUILDER
            .comment("Chance per player per day phase when daySpawns is enabled.")
            .defineInRange("daySpawnChance", 0.0D, 0.0D, 1.0D);

    public static final ForgeConfigSpec.BooleanValue HUNT_DIRECTOR = BUILDER
            .comment("Enables the bigger MouseTwix hunt director: memory, phases, ambushes, and horror events.")
            .define("huntDirector", true);

    public static final ForgeConfigSpec.IntValue MAX_FEAR = BUILDER
            .comment("Maximum fear value used by the hunt director.")
            .defineInRange("maxFear", 220, 60, 500);

    public static final ForgeConfigSpec.BooleanValue BASE_MEMORY = BUILDER
            .comment("Allows MouseTwix to remember player beds and frequently visited places.")
            .define("baseMemory", true);

    public static final ForgeConfigSpec.BooleanValue HALLUCINATIONS = BUILDER
            .comment("Enables fake chat/actionbar, silhouettes, whispers, scratches, and sleep signs.")
            .define("hallucinations", true);

    public static final ForgeConfigSpec.BooleanValue SLEEP_HAUNTING = BUILDER
            .comment("Allows extra nightmare signs when a hunted player is sleeping.")
            .define("sleepHaunting", true);

    public static final ForgeConfigSpec.BooleanValue TORCH_DISTURBING = BUILDER
            .comment("Allows MouseTwix horror events to extinguish or drop nearby torches.")
            .define("torchDisturbing", true);

    public static final ForgeConfigSpec.BooleanValue SMART_AMBUSHES = BUILDER
            .comment("Allows MouseTwix to circle, fake out, and attack from side angles.")
            .define("smartAmbushes", true);

    public static final ForgeConfigSpec.BooleanValue FINAL_FORM = BUILDER
            .comment("Enables stronger low-health behavior for the lair boss.")
            .define("finalForm", true);

    public static final ForgeConfigSpec.BooleanValue BLOCK_BREAKING = BUILDER
            .comment("Allows MouseTwix to break weak blocks when chasing.")
            .define("blockBreaking", true);

    public static final ForgeConfigSpec.BooleanValue SMART_BLOCK_BREAKING = BUILDER
            .comment("Restricts block breaking to doors, trapdoors, glass, leaves, and weak blocks.")
            .define("smartBlockBreaking", true);

    public static final ForgeConfigSpec.DoubleValue PROTECTED_REPEL_RANGE = BUILDER
            .comment("Distance where protected players force MouseTwix to flee.")
            .defineInRange("protectedRepelRange", 56.0D, 8.0D, 96.0D);

    public static final ForgeConfigSpec.IntValue TABLET_PROTECTION_SECONDS = BUILDER
            .comment("Seconds of protection given by the infinite tablet.")
            .defineInRange("tabletProtectionSeconds", 60, 5, 600);

    public static final ForgeConfigSpec.BooleanValue FEAR_SYSTEM = BUILDER
            .comment("Enables staged fear, fake sightings, cursed books, and environmental signs.")
            .define("fearSystem", true);

    public static final ForgeConfigSpec.DoubleValue PORTAL_CHANCE = BUILDER
            .comment("Chance for a lair portal to appear when MouseTwix dies outside the lair.")
            .defineInRange("portalChance", 1.0D, 0.0D, 1.0D);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private MouseTwixGameplayConfig() {
    }
}
