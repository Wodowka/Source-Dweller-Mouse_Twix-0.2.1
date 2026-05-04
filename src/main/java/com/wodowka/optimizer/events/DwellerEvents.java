package com.wodowka.optimizer.events;

import com.mojang.brigadier.Command;
import com.wodowka.optimizer.MouseTwixGameplayConfig;
import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.entity.NightDweller;
import com.wodowka.optimizer.registry.ModBlocks;
import com.wodowka.optimizer.registry.ModEntities;
import com.wodowka.optimizer.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = WodowkaOptimizer.MOD_ID)
public final class DwellerEvents {
    public static final String PROTECTION_UNTIL_TAG = "MouseTwixProtectedUntil";
    private static final String GIVEN_TABLETS_TAG = "MouseTwixGivenTablets";
    private static final String RUN_BOOK_TAG = "MouseTwixRunBook";
    private static final String RUN_BOOK_OPENED_TAG = "MouseTwixRunBookOpened";
    private static final Map<UUID, Integer> LAST_SPAWN_PHASE = new HashMap<>();
    private static final Map<UUID, Integer> LAST_ROLL_PHASE = new HashMap<>();
    private static final Map<UUID, Long> NEXT_SILHOUETTE_TICK = new HashMap<>();
    private static final Map<UUID, Long> NEXT_RUN_BOOK_TICK = new HashMap<>();
    private static final Map<UUID, Long> NEXT_HUNT_SIGN_TICK = new HashMap<>();
    private static final Map<UUID, Long> NEXT_SLEEP_HAUNT_TICK = new HashMap<>();
    private static final Map<UUID, BlockPos> HOME_MEMORY = new HashMap<>();
    private static final Map<UUID, BlockPos> VISIT_MEMORY = new HashMap<>();
    private static final Map<UUID, NightmareSleep> NIGHTMARE_SLEEPERS = new HashMap<>();
    private static final Map<UUID, Integer> FEAR = new HashMap<>();

    private DwellerEvents() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(dwellerCommand("mousetwix"));
        event.getDispatcher().register(dwellerCommand("nightdweller"));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> dwellerCommand(String name) {
        return Commands.literal(name)
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("summon")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            spawnEmergingDweller(player.getLevel(), player.blockPosition().offset(0, 0, 6), player, false);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("tablet")
                        .executes(context -> {
                            giveTablet(context.getSource().getPlayerOrException());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("lore")
                        .executes(context -> {
                            giveLoreBook(context.getSource().getPlayerOrException());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("lair")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            teleportToLair(player, player.blockPosition());
                            return Command.SINGLE_SUCCESS;
                        }));
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(GIVEN_TABLETS_TAG) || !hasTablet(player)) {
            giveTablet(player);
            data.putBoolean(GIVEN_TABLETS_TAG, true);
            player.displayClientMessage(Component.literal("таблетка выдана. Она одна, но не тратится."), true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        tickNightmareSleepers(event.getServer().getTickCount());

        if (event.getServer().getTickCount() % 200 != 0) {
            return;
        }

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() != Level.OVERWORLD) {
                continue;
            }

            int phaseId = (int) (level.getDayTime() / 12000L);
            for (ServerPlayer player : level.players()) {
                if (player.isCreative() || player.isSpectator()) {
                    continue;
                }

                tickFear(level, player);
                tickMemory(level, player);
                tickHuntDirector(level, player);
                tickSilhouettes(level, player);
                tickRunBook(level, player);

                UUID playerId = player.getUUID();
                if (isProtectedFromMouseTwix(player)) {
                    continue;
                }
                if (LAST_SPAWN_PHASE.getOrDefault(playerId, -1) == phaseId) {
                    continue;
                }
                if (LAST_ROLL_PHASE.getOrDefault(playerId, -1) == phaseId) {
                    continue;
                }

                LAST_ROLL_PHASE.put(playerId, phaseId);
                float spawnChance = level.isNight()
                        ? MouseTwixGameplayConfig.NIGHT_SPAWN_CHANCE.get().floatValue()
                        : MouseTwixGameplayConfig.DAY_SPAWNS.get() ? MouseTwixGameplayConfig.DAY_SPAWN_CHANCE.get().floatValue() : 0.0F;
                spawnChance += Math.min(0.35F, getFear(player) / 360.0F);
                if (level.random.nextFloat() < spawnChance) {
                    BlockPos spawnPos = findDirectedSpawnPos(level, player);
                    if (spawnPos != null && spawnEmergingDweller(level, spawnPos, player, false)) {
                        LAST_SPAWN_PHASE.put(playerId, phaseId);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof NightDweller dweller) {
            handleDwellerDeath(dweller, event.getSource());
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Entity source = event.getSource().getEntity();
        if (source instanceof NightDweller) {
            Vec3 deathPosition = player.position();
            event.setCanceled(true);
            player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.35F));
            player.removeAllEffects();
            addFear(player, 45);
            giveRunBook(player);
            NightDweller.sendVictimToNightmareWakeup(player, deathPosition);
            pullNearbyDropsToPlayer(player, deathPosition);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 6 * 20, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 5 * 20, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3 * 20, 1, false, false));
            player.getLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 0.75F, 0.55F);
            player.getLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 1.0D, player.getZ(), 26, 0.8D, 0.45D, 0.8D, 0.02D);
            player.displayClientMessage(Component.literal("опять ты лох умер | разраб Wodowka"), false);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && NIGHTMARE_SLEEPERS.containsKey(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack stack = event.getItemStack();
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.getBoolean(RUN_BOOK_TAG) || tag.getBoolean(RUN_BOOK_OPENED_TAG)) {
            return;
        }

        tag.putBoolean(RUN_BOOK_OPENED_TAG, true);
        player.hurt(DamageSource.MAGIC, 1.0F);
        player.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.8F, 0.55F);
        player.displayClientMessage(Component.literal("-1 HP"), true);
    }

    public static void teleportToLair(ServerPlayer player, BlockPos portalPos) {
        startNightmareSleep(player, portalPos);
    }

    private static void teleportToRealLair(ServerPlayer player, BlockPos portalPos) {
        ServerLevel level = player.getLevel();
        BlockPos center = getLairCenter(player);
        buildLair(level, center);
        player.teleportTo(level, center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D, player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 5 * 20, 0, false, false));
        level.playSound(null, center, SoundEvents.PORTAL_TRAVEL, SoundSource.HOSTILE, 0.8F, 0.55F);
        spawnEmergingDweller(level, center.offset(0, 0, -9), player, true);
        level.removeBlock(portalPos, false);
    }

    private static void startNightmareSleep(ServerPlayer player, BlockPos portalPos) {
        ServerLevel level = player.getLevel();
        removePortal(level, portalPos);
        BlockPos bedPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, portalPos).above();
        bedPos = prepareNightmareBed(level, bedPos, player);
        NightmareSleep sleep = new NightmareSleep(level.dimension().location().toString(), bedPos, player.getDirection());
        NIGHTMARE_SLEEPERS.put(player.getUUID(), sleep);

        player.setInvulnerable(true);
        player.teleportTo(level, bedPos.getX() + 0.5D, bedPos.getY() + 0.2D, bedPos.getZ() + 0.5D, player.getYRot(), 0.0F);
        player.startSleepInBed(bedPos);
        player.setPose(Pose.SLEEPING);
        player.setDeltaMovement(Vec3.ZERO);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 16 * 20, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16 * 20, 255, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 16 * 20, 255, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 16 * 20, 10, false, false));
        level.playSound(null, bedPos, SoundEvents.PORTAL_TRAVEL, SoundSource.HOSTILE, 0.75F, 0.45F);
        level.playSound(null, bedPos, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 0.7F);
    }

    private static void tickNightmareSleepers(int serverTick) {
        if (NIGHTMARE_SLEEPERS.isEmpty()) {
            return;
        }

        NIGHTMARE_SLEEPERS.entrySet().removeIf(entry -> {
            ServerPlayer player = findPlayer(entry.getKey());
            if (player == null) {
                return true;
            }

            NightmareSleep sleep = entry.getValue();
            sleep.ticks++;
            ServerLevel level = player.getLevel();
            BlockPos bedPos = sleep.bedPos();

            if (!isNightmareBed(level, bedPos)) {
                finishNightmareSleep(player, sleep, "сон порвался");
                return true;
            }

            player.setInvulnerable(true);
            player.setDeltaMovement(Vec3.ZERO);
            if (!player.isSleeping() || sleep.ticks % 10 == 0) {
                player.teleportTo(level, bedPos.getX() + 0.5D, bedPos.getY() + 0.2D, bedPos.getZ() + 0.5D, player.getYRot(), 0.0F);
                player.startSleepInBed(bedPos);
            }
            player.setPose(Pose.SLEEPING);

            if (sleep.ticks == 10) {
                dreamMessage(player, "о боже где я что я делаю тут почему я тут сплю");
                level.playSound(null, bedPos, SoundEvents.WARDEN_SNIFF, SoundSource.HOSTILE, 0.6F, 1.6F);
            }
            if (sleep.ticks == 45) {
                spawnNightmareProjection(player, bedPos);
            }
            if (sleep.ticks == 75) {
                level.playSound(null, bedPos, SoundEvents.FOX_SCREECH, SoundSource.HOSTILE, 0.8F, 0.55F);
                level.playSound(null, bedPos, SoundEvents.FOX_AMBIENT, SoundSource.HOSTILE, 0.7F, 0.45F);
            }
            if (sleep.ticks == 130) {
                removeProjection(level, sleep.projectionId());
                dreamMessage(player, "ох спать хочется");
                level.playSound(null, bedPos, SoundEvents.WARDEN_SNIFF, SoundSource.PLAYERS, 0.45F, 0.7F);
            }
            if (sleep.ticks == 220) {
                dreamMessage(player, "ух надо вставать уже чет");
                finishNightmareSleep(player, sleep, "проснулся");
                return true;
            }

            return false;
        });
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        NightmareSleep sleep = NIGHTMARE_SLEEPERS.remove(player.getUUID());
        if (sleep != null) {
            finishNightmareSleep(player, sleep, null);
        }
    }

    private static ServerPlayer findPlayer(UUID id) {
        for (ServerLevel level : net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer().getAllLevels()) {
            Player player = level.getPlayerByUUID(id);
            if (player instanceof ServerPlayer serverPlayer) {
                return serverPlayer;
            }
        }
        return null;
    }

    private static void spawnNightmareProjection(ServerPlayer player, BlockPos bedPos) {
        ServerLevel level = player.getLevel();
        NightDweller projection = ModEntities.NIGHT_DWELLER.get().create(level);
        if (projection == null) {
            return;
        }

        Direction footDirection = isNightmareBed(level, bedPos)
                ? level.getBlockState(bedPos).getValue(BedBlock.FACING).getOpposite()
                : player.getDirection().getOpposite();
        BlockPos pos = bedPos.relative(footDirection, 2);
        float yawToPlayer = (float) (Mth.atan2(player.getZ() - (pos.getZ() + 0.5D), player.getX() - (pos.getX() + 0.5D)) * (180.0D / Math.PI)) - 90.0F;
        projection.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yawToPlayer, 0.0F);
        projection.setYBodyRot(yawToPlayer);
        projection.setYHeadRot(yawToPlayer);
        projection.markAsNightmareProjection();
        projection.playNightmareCrawlAnimation();
        level.addFreshEntity(projection);

        NightmareSleep sleep = NIGHTMARE_SLEEPERS.get(player.getUUID());
        if (sleep != null) {
            sleep.setProjectionId(projection.getUUID());
        }

        level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.0F, 0.55F);
        level.playSound(null, pos, SoundEvents.FOX_AMBIENT, SoundSource.HOSTILE, 0.65F, 0.45F);
    }

    private static void removeProjection(ServerLevel level, UUID projectionId) {
        if (projectionId == null) {
            return;
        }

        Entity entity = level.getEntity(projectionId);
        if (entity != null) {
            level.playSound(null, entity.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 0.8F, 0.55F);
            entity.discard();
        }
    }

    private static void removePortal(ServerLevel level, BlockPos portalPos) {
        if (level.getBlockState(portalPos).is(ModBlocks.LAIR_PORTAL.get())) {
            level.removeBlock(portalPos, false);
        }
    }

    private static BlockPos prepareNightmareBed(ServerLevel level, BlockPos preferred, ServerPlayer player) {
        net.minecraft.core.Direction facing = player.getDirection();
        BlockPos foot = preferred;
        BlockPos head = foot.relative(facing);

        level.setBlock(head.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
        level.setBlock(foot.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
        level.setBlock(head, Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, facing)
                .setValue(BedBlock.PART, BedPart.HEAD)
                .setValue(BedBlock.OCCUPIED, false), 3);
        level.setBlock(foot, Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, facing)
                .setValue(BedBlock.PART, BedPart.FOOT)
                .setValue(BedBlock.OCCUPIED, false), 3);
        level.setBlock(head.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(foot.above(), Blocks.AIR.defaultBlockState(), 3);
        return foot;
    }

    private static void cleanupNightmareBed(ServerLevel level, BlockPos foot) {
        if (!level.getBlockState(foot).is(Blocks.RED_BED)) {
            return;
        }

        net.minecraft.core.Direction facing = level.getBlockState(foot).getValue(BedBlock.FACING);
        BlockPos head = foot.relative(facing);
        if (level.getBlockState(head).is(Blocks.RED_BED)) {
            level.removeBlock(head, false);
        }
        level.removeBlock(foot, false);
    }

    private static boolean isNightmareBed(ServerLevel level, BlockPos foot) {
        if (!level.getBlockState(foot).is(Blocks.RED_BED)) {
            return false;
        }
        Direction facing = level.getBlockState(foot).getValue(BedBlock.FACING);
        return level.getBlockState(foot.relative(facing)).is(Blocks.RED_BED);
    }

    private static void finishNightmareSleep(ServerPlayer player, NightmareSleep sleep, String message) {
        ServerLevel level = player.getLevel();
        if (message != null) {
            dreamMessage(player, message);
        }
        player.setInvulnerable(false);
        player.setDeltaMovement(Vec3.ZERO);
        player.stopSleepInBed(true, true);
        player.setPose(Pose.STANDING);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        removeProjection(level, sleep.projectionId());
        cleanupNightmareBed(level, sleep.bedPos());
    }

    private static void dreamMessage(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message), true);
    }

    public static void protectFromMouseTwix(ServerPlayer player, int ticks) {
        player.getPersistentData().putLong(PROTECTION_UNTIL_TAG, player.getLevel().getGameTime() + ticks);
        addFear(player, -80);
        repelNearbyDwellers(player);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 5 * 20, 0, false, false));
        player.getLevel().playSound(null, player.blockPosition(), SoundEvents.CAT_HISS, SoundSource.HOSTILE, 0.9F, 0.35F);
    }

    public static boolean isProtectedFromMouseTwix(ServerPlayer player) {
        return player.getPersistentData().getLong(PROTECTION_UNTIL_TAG) > player.getLevel().getGameTime();
    }

    public static void repelNearbyDwellers(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(36.0D, 12.0D, 36.0D);
        for (NightDweller dweller : player.getLevel().getEntitiesOfClass(NightDweller.class, area)) {
            dweller.repelFrom(player);
        }
        player.getLevel().playSound(null, player.blockPosition(), SoundEvents.CAT_HISS, SoundSource.HOSTILE, 0.8F, 0.45F);
    }

    private static void handleDwellerDeath(NightDweller dweller, DamageSource source) {
        if (!(dweller.level instanceof ServerLevel level)) {
            return;
        }

        Entity killer = source.getEntity();
        if (dweller.isLairBoss()) {
            if (killer instanceof ServerPlayer player) {
                player.spawnAtLocation(new ItemStack(ModItems.MOUSETWIX_TOOTH.get()));
                addFear(player, -120);
                teleportToWakeup(player);
                player.displayClientMessage(Component.literal("логово выплюнуло тебя обратно"), false);
            }
            return;
        }

        if (killer instanceof ServerPlayer player) {
            addFear(player, 25);
            if (level.random.nextFloat() < 0.35F) {
                dweller.spawnAtLocation(new ItemStack(ModItems.MOUSETWIX_TOOTH.get()));
            }
        }

        if (level.random.nextFloat() <= MouseTwixGameplayConfig.PORTAL_CHANCE.get()) {
            createPortal(level, dweller.blockPosition());
        }
    }

    private static void createPortal(ServerLevel level, BlockPos origin) {
        BlockPos center = origin;
        if (!level.getBlockState(center).isAir()) {
            center = center.above();
        }
        if (!level.getBlockState(center).isAir()) {
            center = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin);
        }
        level.setBlock(center.below(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
        level.setBlock(center, ModBlocks.LAIR_PORTAL.get().defaultBlockState(), 3);
        level.playSound(null, center, SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 1.0F, 0.45F);
    }

    private static void buildLair(ServerLevel level, BlockPos center) {
        for (int x = -13; x <= 13; x++) {
            for (int y = -4; y <= 8; y++) {
                for (int z = -13; z <= 13; z++) {
                    double shape = (x * x) / 150.0D + (z * z) / 150.0D + ((y - 1) * (y - 1)) / 55.0D;
                    BlockPos pos = center.offset(x, y, z);
                    if (shape < 1.0D) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    } else if (shape < 1.25D) {
                        level.setBlock(pos, Blocks.DEEPSLATE.defaultBlockState(), 3);
                    }
                }
            }
        }

        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                BlockPos floor = center.offset(x, -1, z);
                if (level.random.nextInt(5) == 0) {
                    level.setBlock(floor, Blocks.SCULK.defaultBlockState(), 3);
                } else {
                    level.setBlock(floor, Blocks.DEEPSLATE.defaultBlockState(), 3);
                }
            }
        }

        for (BlockPos pos : new BlockPos[]{
                center.offset(7, 0, 7),
                center.offset(-7, 0, 7),
                center.offset(7, 0, -7),
                center.offset(-7, 0, -7)
        }) {
            level.setBlock(pos, Blocks.SCULK_SHRIEKER.defaultBlockState(), 3);
        }

        level.setBlock(center, Blocks.SCULK_CATALYST.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 0, 11), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 1, 11), Blocks.TORCH.defaultBlockState(), 3);
    }

    private static BlockPos getLairCenter(ServerPlayer player) {
        int hash = Math.abs(player.getUUID().hashCode());
        int x = 5000 + (hash % 2000);
        int z = 5000 + ((hash / 31) % 2000);
        return new BlockPos(x, 24, z);
    }

    private static void teleportToWakeup(ServerPlayer player) {
        ServerLevel level = player.getLevel();
        BlockPos target = player.getRespawnPosition();
        if (target != null) {
            ServerLevel respawnLevel = player.server.getLevel(player.getRespawnDimension());
            if (respawnLevel != null) {
                level = respawnLevel;
            }
        } else {
            target = level.getSharedSpawnPos();
        }

        BlockPos safe = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target);
        player.teleportTo(level, safe.getX() + 0.5D, safe.getY() + 1.0D, safe.getZ() + 0.5D, player.getYRot(), player.getXRot());
    }

    private static void pullNearbyDropsToPlayer(ServerPlayer player, Vec3 deathPosition) {
        AABB area = new AABB(deathPosition.subtract(12.0D, 8.0D, 12.0D), deathPosition.add(12.0D, 8.0D, 12.0D));
        for (ItemEntity item : player.getLevel().getEntitiesOfClass(ItemEntity.class, area)) {
            item.teleportTo(player.getX(), player.getY() + 0.5D, player.getZ());
        }
    }

    private static BlockPos findSpawnPos(ServerLevel level, Player player) {
        for (int attempts = 0; attempts < 18; attempts++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 18 + level.random.nextInt(18);
            int x = player.blockPosition().getX() + mthFloor(Math.cos(angle) * distance);
            int z = player.blockPosition().getZ() + mthFloor(Math.sin(angle) * distance);
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, player.blockPosition().getY(), z));
            if (isSafeSpawn(level, surface)) {
                return surface;
            }
        }
        return null;
    }

    private static BlockPos findDirectedSpawnPos(ServerLevel level, ServerPlayer player) {
        if (!MouseTwixGameplayConfig.BASE_MEMORY.get() || getFear(player) < 80 || level.random.nextInt(4) != 0) {
            return findSpawnPos(level, player);
        }

        BlockPos remembered = HOME_MEMORY.getOrDefault(player.getUUID(), VISIT_MEMORY.get(player.getUUID()));
        if (remembered == null || remembered.distSqr(player.blockPosition()) > 80 * 80) {
            return findSpawnPos(level, player);
        }

        for (int attempts = 0; attempts < 12; attempts++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 10 + level.random.nextInt(16);
            BlockPos aroundMemory = remembered.offset(mthFloor(Math.cos(angle) * distance), 0, mthFloor(Math.sin(angle) * distance));
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, aroundMemory);
            if (isSafeSpawn(level, surface) && surface.distSqr(player.blockPosition()) >= 12 * 12) {
                return surface;
            }
        }
        return findSpawnPos(level, player);
    }

    private static boolean spawnEmergingDweller(ServerLevel level, BlockPos requestedPos, Player target, boolean lairBoss) {
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, requestedPos);
        if (lairBoss) {
            pos = requestedPos;
        } else if (!isSafeSpawn(level, pos)) {
            BlockPos safe = findNearestSafeSpawn(level, pos);
            if (safe == null) {
                return false;
            }
            pos = safe;
        }

        NightDweller dweller = ModEntities.NIGHT_DWELLER.get().create(level);
        if (dweller == null) {
            return false;
        }

        float yaw = level.random.nextFloat() * 360.0F;
        if (target != null) {
            yaw = (float) (Mth.atan2(target.getZ() - (pos.getZ() + 0.5D), target.getX() - (pos.getX() + 0.5D)) * (180.0D / Math.PI)) - 90.0F;
        }
        dweller.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        dweller.setYBodyRot(yaw);
        dweller.setYHeadRot(yaw);
        if (lairBoss) {
            dweller.markAsLairBoss();
        }
        if (target instanceof ServerPlayer player) {
            dweller.setTarget(player);
        }
        dweller.setHealth(100.0F);
        level.addFreshEntity(dweller);
        level.playSound(null, pos, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.6F, 0.7F);
        return true;
    }

    private static BlockPos findNearestSafeSpawn(ServerLevel level, BlockPos origin) {
        for (int radius = 1; radius <= 8; radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin.offset(x, 0, z));
                    if (isSafeSpawn(level, surface)) {
                        return surface;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isSafeSpawn(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.noCollision(new AABB(
                pos.getX() + 0.1D,
                pos.getY(),
                pos.getZ() + 0.1D,
                pos.getX() + 0.9D,
                pos.getY() + 2.0D,
                pos.getZ() + 0.9D
        ));
    }

    private static void giveTablet(ServerPlayer player) {
        ItemStack tablet = new ItemStack(ModItems.TABLETS.get(), 1);
        if (!player.getInventory().add(tablet)) {
            player.drop(tablet, false);
        }
    }

    private static boolean hasTablet(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.TABLETS.get())) {
                return true;
            }
        }
        return false;
    }

    private static void tickRunBook(ServerLevel level, ServerPlayer player) {
        long now = level.getGameTime();
        long next = NEXT_RUN_BOOK_TICK.computeIfAbsent(player.getUUID(), ignored -> now + 1800L + level.random.nextInt(3600));
        if (now < next || hasRunBook(player)) {
            return;
        }

        NEXT_RUN_BOOK_TICK.put(player.getUUID(), now + 3600L + level.random.nextInt(4800));
        if (level.random.nextFloat() <= 0.32F + Math.min(0.45F, getFear(player) / 220.0F)) {
            giveRunBook(player);
        }
    }

    private static boolean hasRunBook(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            CompoundTag tag = stack.getTag();
            if (tag != null && tag.getBoolean(RUN_BOOK_TAG)) {
                return true;
            }
        }
        return false;
    }

    private static void giveRunBook(ServerPlayer player) {
        ItemStack book = createRunBook();
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        player.getLevel().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 0.6F);
    }

    private static ItemStack createRunBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putBoolean(RUN_BOOK_TAG, true);
        tag.putString("title", "???");
        tag.putString("author", "Wodowka");
        ListTag pages = new ListTag();
        pages.add(StringTag.valueOf(Component.Serializer.toJson(
                Component.literal("беги беги беги").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
        )));
        tag.put("pages", pages);
        return book;
    }

    private static void giveLoreBook(ServerPlayer player) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", "MouseTwix: Lore");
        tag.putString("author", "Wodowka");

        ListTag pages = new ListTag();
        addPage(pages, "MouseTwix не родился как обычная тварь. Его впервые заметили после ночей, где пропадали не люди, а следы людей: кровати были теплыми, двери открытыми, а память рваной.");
        addPage(pages, "Он охотится не ради еды. Он охотится за вниманием. Если игрок забывает таблетку, MouseTwix считает, что его снова пригласили в мир.");
        addPage(pages, "Когда его убивают в обычном мире, под телом может раскрыться портал. Это не награда, а след к его логову.");
        addPage(pages, "Логово выглядит как сдавленная пещера из глубинного камня и скалка. Там он не гость, а хозяин.");
        addPage(pages, "Если убить MouseTwix в логове, пещера выплевывает игрока обратно: к кровати, а если кровати нет, к спавну мира.");
        addPage(pages, "Книга с красными словами не появляется случайно. Она появляется тогда, когда MouseTwix уже заметил пустое место в твоем инвентаре.");
        addPage(pages, "Если открыть такую книгу, она бьет на 1 HP. Не сильно. Достаточно, чтобы ты понял: он уже рядом.");

        tag.put("pages", pages);
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
    }

    private static void addPage(ListTag pages, String text) {
        pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(text))));
    }

    private static void tickSilhouettes(ServerLevel level, ServerPlayer player) {
        if (!MouseTwixGameplayConfig.HALLUCINATIONS.get()) {
            return;
        }

        long now = level.getGameTime();
        UUID playerId = player.getUUID();
        long next = NEXT_SILHOUETTE_TICK.computeIfAbsent(playerId, ignored -> now + 2400L + level.random.nextInt(3600));
        if (now < next || isProtectedFromMouseTwix(player)) {
            return;
        }

        NEXT_SILHOUETTE_TICK.put(playerId, now + 2400L + level.random.nextInt(4800));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 5 * 20, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5 * 20, 0, false, false));
        level.playSound(null, player.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.45F, 0.45F);

        for (int i = 0; i < 5; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 7 + level.random.nextInt(7);
            BlockPos pos = level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    player.blockPosition().offset(mthFloor(Math.cos(angle) * distance), 0, mthFloor(Math.sin(angle) * distance))
            );
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 18, 0.2D, 0.9D, 0.2D, 0.01D);
        }
    }

    private static void tickFear(ServerLevel level, ServerPlayer player) {
        if (!MouseTwixGameplayConfig.FEAR_SYSTEM.get()) {
            return;
        }

        if (isProtectedFromMouseTwix(player) || player.getInventory().contains(new ItemStack(ModItems.MOUSETWIX_TOOTH.get()))) {
            addFear(player, -4);
            return;
        }

        addFear(player, level.isNight() ? 4 : 2);
        int fear = getFear(player);

        if (fear >= 25 && MouseTwixGameplayConfig.HALLUCINATIONS.get() && level.random.nextInt(5) == 0) {
            playWallScratch(level, player);
        }
        if (fear >= 55 && MouseTwixGameplayConfig.HALLUCINATIONS.get() && level.random.nextInt(4) == 0) {
            fakeSight(level, player);
        }
        if (fear >= 85 && !hasRunBook(player) && level.random.nextInt(3) == 0) {
            giveRunBook(player);
        }
        if (fear >= 115 && MouseTwixGameplayConfig.TORCH_DISTURBING.get() && level.random.nextInt(4) == 0) {
            disturbLight(level, player);
        }
    }

    private static void tickMemory(ServerLevel level, ServerPlayer player) {
        if (!MouseTwixGameplayConfig.BASE_MEMORY.get()) {
            return;
        }

        BlockPos respawn = player.getRespawnPosition();
        if (respawn != null) {
            HOME_MEMORY.put(player.getUUID(), respawn);
        }

        BlockPos previous = VISIT_MEMORY.get(player.getUUID());
        if (previous == null || previous.distSqr(player.blockPosition()) > 24 * 24) {
            VISIT_MEMORY.put(player.getUUID(), player.blockPosition());
        }
    }

    private static void tickHuntDirector(ServerLevel level, ServerPlayer player) {
        if (!MouseTwixGameplayConfig.HUNT_DIRECTOR.get() || isProtectedFromMouseTwix(player)) {
            return;
        }

        long now = level.getGameTime();
        int fear = getFear(player);
        int phase = getHuntPhase(fear);

        if (MouseTwixGameplayConfig.SLEEP_HAUNTING.get() && player.isSleeping()) {
            long nextSleep = NEXT_SLEEP_HAUNT_TICK.computeIfAbsent(player.getUUID(), ignored -> now + 100L + level.random.nextInt(160));
            if (now >= nextSleep) {
                NEXT_SLEEP_HAUNT_TICK.put(player.getUUID(), now + 220L + level.random.nextInt(300));
                sleepHaunt(level, player, phase);
            }
        }

        long nextSign = NEXT_HUNT_SIGN_TICK.computeIfAbsent(player.getUUID(), ignored -> now + 600L + level.random.nextInt(1200));
        if (now < nextSign || phase <= 0) {
            return;
        }

        NEXT_HUNT_SIGN_TICK.put(player.getUUID(), now + Math.max(240L, 1500L - phase * 260L) + level.random.nextInt(900));
        if (phase == 1) {
            playFootstepBehind(level, player);
        } else if (phase == 2) {
            fakeChat(player, level.random.nextBoolean() ? "..." : "не спи");
            playWallScratch(level, player);
        } else if (phase == 3) {
            fakeSight(level, player);
            if (MouseTwixGameplayConfig.TORCH_DISTURBING.get() && level.random.nextBoolean()) {
                disturbLight(level, player);
            }
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
            fakeChat(player, level.random.nextBoolean() ? "он помнит кровать" : "не оборачивайся");
            playFootstepBehind(level, player);
            if (!hasRunBook(player) && level.random.nextInt(3) == 0) {
                giveRunBook(player);
            }
        }
    }

    private static int getHuntPhase(int fear) {
        if (fear >= 170) {
            return 4;
        }
        if (fear >= 120) {
            return 3;
        }
        if (fear >= 70) {
            return 2;
        }
        if (fear >= 25) {
            return 1;
        }
        return 0;
    }

    private static void playFootstepBehind(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle().normalize();
        BlockPos behind = player.blockPosition().offset(mthFloor(-look.x * 5.0D), 0, mthFloor(-look.z * 5.0D));
        level.playSound(null, behind, SoundEvents.WARDEN_STEP, SoundSource.HOSTILE, 0.55F, 1.7F);
        level.playSound(null, behind, SoundEvents.SCULK_BLOCK_PLACE, SoundSource.HOSTILE, 0.35F, 0.55F);
    }

    private static void fakeChat(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.DARK_RED), true);
    }

    private static void sleepHaunt(ServerLevel level, ServerPlayer player, int phase) {
        BlockPos pos = player.blockPosition();
        level.playSound(null, pos, SoundEvents.WARDEN_SNIFF, SoundSource.HOSTILE, 0.45F + phase * 0.08F, 1.7F);
        if (phase >= 2) {
            level.playSound(null, pos, SoundEvents.FOX_AMBIENT, SoundSource.HOSTILE, 0.45F, 0.35F);
            fakeChat(player, "под кроватью");
        }
        if (phase >= 3) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, false, false));
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D, 22, 0.5D, 0.1D, 0.5D, 0.01D);
        }
    }

    private static void playWallScratch(ServerLevel level, ServerPlayer player) {
        BlockPos pos = player.blockPosition().offset(level.random.nextInt(9) - 4, level.random.nextInt(3), level.random.nextInt(9) - 4);
        level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 0.35F, 0.45F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.15D, 0.15D, 0.15D, 0.01D);
    }

    private static void fakeSight(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        int distance = 9 + level.random.nextInt(7);
        BlockPos pos = level.getHeightmapPos(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                player.blockPosition().offset(mthFloor(Math.cos(angle) * distance), 0, mthFloor(Math.sin(angle) * distance))
        );
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 30, 0.18D, 1.2D, 0.18D, 0.01D);
        level.playSound(null, pos, SoundEvents.FOX_AMBIENT, SoundSource.HOSTILE, 0.45F, 0.35F);
    }

    private static void disturbLight(ServerLevel level, ServerPlayer player) {
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-5, -2, -5), player.blockPosition().offset(5, 3, 5))) {
            if (level.getBlockState(pos).is(Blocks.TORCH) || level.getBlockState(pos).is(Blocks.WALL_TORCH)) {
                Block.dropResources(level.getBlockState(pos), level, pos);
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 0.5F, 0.6F);
                return;
            }
        }
    }

    public static int getFearLevel(ServerPlayer player) {
        return getFear(player);
    }

    private static int getFear(ServerPlayer player) {
        return FEAR.getOrDefault(player.getUUID(), 0);
    }

    private static void addFear(ServerPlayer player, int amount) {
        int maxFear = MouseTwixGameplayConfig.MAX_FEAR.get();
        int next = Math.max(0, Math.min(maxFear, getFear(player) + amount));
        FEAR.put(player.getUUID(), next);
    }

    private static int mthFloor(double value) {
        int integer = (int) value;
        return value < integer ? integer - 1 : integer;
    }

    private static final class NightmareSleep {
        private final String dimension;
        private final BlockPos bedPos;
        private final Direction facing;
        private int ticks;
        private UUID projectionId;

        private NightmareSleep(String dimension, BlockPos bedPos, Direction facing) {
            this.dimension = dimension;
            this.bedPos = bedPos;
            this.facing = facing;
        }

        private BlockPos bedPos() {
            return this.bedPos;
        }

        private UUID projectionId() {
            return this.projectionId;
        }

        private Direction facing() {
            return this.facing;
        }

        private void setProjectionId(UUID projectionId) {
            this.projectionId = projectionId;
        }
    }
}
