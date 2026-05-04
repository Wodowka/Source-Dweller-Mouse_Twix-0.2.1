package com.wodowka.optimizer.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import com.wodowka.optimizer.events.DwellerEvents;
import com.wodowka.optimizer.MouseTwixGameplayConfig;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NightDweller extends Monster {
    private static final EntityDataAccessor<Integer> ANIMATION_STATE =
            SynchedEntityData.defineId(NightDweller.class, EntityDataSerializers.INT);

    public static final int ANIMATION_EMERGE = 1;
    public static final int ANIMATION_NOTICE = 2;
    public static final int ANIMATION_ATTACK = 3;
    public static final int ANIMATION_TEETH = 4;
    public static final int ANIMATION_DIG = 5;
    public static final int ANIMATION_CLIMB = 6;
    public static final int ANIMATION_SHIELD_BREAK = 7;
    public static final int ANIMATION_STALK = 8;
    public static final int ANIMATION_LEAP = 9;
    public static final int ANIMATION_HURT = 10;
    public static final int ANIMATION_ROAR = 11;
    public static final int ANIMATION_HISS = 12;
    public static final int ANIMATION_LISTEN = 13;
    public static final int ANIMATION_FAKEOUT = 14;
    public static final int ANIMATION_BURROW = 15;
    public static final int ANIMATION_POUNCE_READY = 16;
    public static final int ANIMATION_WATCH = 17;
    public static final int ANIMATION_SNIFF = 18;
    public static final int ANIMATION_CIRCLE = 19;
    public static final int ANIMATION_VANISH = 20;
    public static final int ANIMATION_FINAL_FORM = 21;
    public static final int ANIMATION_BED_CRAWL = 22;
    public static final int ANIMATION_CLAW_SWIPE = 23;
    public static final int ANIMATION_STARE = 24;
    public static final int ANIMATION_DODGE = 25;
    public static final int ANIMATION_HEAVY_SWING = 26;

    private int emergeTicks = 70;
    private int noticeTicks;
    private int attackAnimationTicks;
    private int specialAnimationTicks;
    private int brainDecisionCooldown;
    private int blockBreakCooldown;
    private int breathCooldown;
    private int leapCooldown;
    private int idleTrickCooldown;
    private int repelCooldown;
    private int darknessCooldown;
    private int finalFormCooldown;
    private int dodgeCooldown;
    private int heavyAttackCooldown;
    private int stuckTicks;
    private double lastAiX;
    private double lastAiZ;

    public NightDweller(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 20;
    }

    public void markAsLairBoss() {
        this.getPersistentData().putBoolean("MouseTwixLairBoss", true);
        this.emergeTicks = 30;
        this.setAnimationState(ANIMATION_EMERGE);
    }

    public void markAsNightmareProjection() {
        this.getPersistentData().putBoolean("MouseTwixNightmareProjection", true);
        this.setNoAi(true);
        this.setInvulnerable(true);
        this.emergeTicks = 45;
        this.setAnimationState(ANIMATION_EMERGE);
    }

    public boolean isLairBoss() {
        return this.getPersistentData().getBoolean("MouseTwixLairBoss");
    }

    public boolean isNightmareProjection() {
        return this.getPersistentData().getBoolean("MouseTwixNightmareProjection");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.55D)
                .add(Attributes.FOLLOW_RANGE, 58.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIMATION_STATE, ANIMATION_EMERGE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DwellerAttackGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.05D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.emergeTicks > 0) {
            this.emergeTicks--;
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.25D, 0.0D, 0.25D));
            if (this.level instanceof ServerLevel serverLevel && this.tickCount % 5 == 0) {
                spawnDirtBurst(serverLevel);
            }
            if (this.emergeTicks == 0) {
                this.setAnimationState(0);
            }
        }

        if (this.noticeTicks > 0) {
            this.noticeTicks--;
            if (this.noticeTicks == 0 && this.getAnimationState() == ANIMATION_NOTICE) {
                this.setAnimationState(0);
            }
        }

        if (this.attackAnimationTicks > 0) {
            this.attackAnimationTicks--;
            if (this.attackAnimationTicks == 0 && this.getAnimationState() == ANIMATION_ATTACK) {
                this.setAnimationState(0);
            }
        }

        if (this.specialAnimationTicks > 0) {
            this.specialAnimationTicks--;
            if (this.specialAnimationTicks == 0 && this.getAnimationState() >= ANIMATION_TEETH) {
                this.setAnimationState(0);
            }
        }

        if (this.blockBreakCooldown > 0) {
            this.blockBreakCooldown--;
        }

        if (this.brainDecisionCooldown > 0) {
            this.brainDecisionCooldown--;
        }

        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }

        if (this.idleTrickCooldown > 0) {
            this.idleTrickCooldown--;
        }

        if (this.repelCooldown > 0) {
            this.repelCooldown--;
        }

        if (this.darknessCooldown > 0) {
            this.darknessCooldown--;
        }

        if (this.dodgeCooldown > 0) {
            this.dodgeCooldown--;
        }

        if (this.heavyAttackCooldown > 0) {
            this.heavyAttackCooldown--;
        }

        if (this.horizontalCollision && this.getTarget() != null && !this.isEmerging()) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.32D, this.getDeltaMovement().z);
            if (this.getAnimationState() == 0) {
                this.playSpecialAnimation(ANIMATION_CLIMB, 20);
            }
        }

        if (!this.level.isClientSide && !this.isEmerging() && fleeFromProtectedPlayers()) {
            return;
        }

        if (!this.level.isClientSide && this.getTarget() != null && !this.isEmerging()) {
            if (handleProtectedTarget()) {
                return;
            }
            tryFinalForm();
            tuneAggression();
            handleStuckInCorner();
            runTacticalBrain();
            tryDarkenTarget();
            tryBreakBlockingBlock();
            tryLeapAtTarget();
            playBreathingSound();
            playIdleTrick();
        }
    }

    @Override
    public void setTarget(LivingEntity target) {
        LivingEntity oldTarget = this.getTarget();
        super.setTarget(target);
        if (oldTarget == null && target != null && this.emergeTicks <= 0) {
            this.noticeTicks = 45;
            this.setAnimationState(ANIMATION_TEETH);
            this.specialAnimationTicks = 45;
            this.playSound(SoundEvents.FOX_SCREECH, 1.0F, 0.45F);
            this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.55F, 0.65F);
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof Player player && player.isBlocking() && player.getUseItem().is(Items.SHIELD)) {
            player.getCooldowns().addCooldown(Items.SHIELD, 100);
            player.stopUsingItem();
            this.playSpecialAnimation(ANIMATION_SHIELD_BREAK, 25);
            this.level.broadcastEntityEvent(player, (byte) 30);
            this.level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.0F, 0.75F);
        }

        if (entity instanceof LivingEntity livingEntity) {
            if (this.getRandom().nextBoolean()) {
                this.playSpecialAnimation(ANIMATION_CLAW_SWIPE, 12);
            }
            boolean heavy = this.heavyAttackCooldown <= 0 && this.getRandom().nextInt(4) == 0;
            float damage = heavy ? 5.0F + this.getRandom().nextInt(2) : 2.0F + this.getRandom().nextInt(2);
            if (heavy) {
                this.heavyAttackCooldown = 95 + this.getRandom().nextInt(45);
                this.playSpecialAnimation(ANIMATION_HEAVY_SWING, 18);
                Vec3 knock = livingEntity.position().subtract(this.position()).normalize();
                livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().add(knock.x * 0.65D, 0.18D, knock.z * 0.65D));
                this.level.playSound(null, livingEntity.blockPosition(), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 0.65F, 1.65F);
            }
            if (livingEntity instanceof ServerPlayer player) {
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, heavy ? 55 : 28, 0, false, false));
                if (heavy) {
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 80, 0, false, false));
                }
            }
            boolean hurt = livingEntity.hurt(DamageSource.mobAttack(this).bypassArmor(), damage);
            if (hurt && this.level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, livingEntity.getX(), livingEntity.getY() + 1.0D, livingEntity.getZ(), heavy ? 4 : 1, 0.45D, 0.25D, 0.45D, 0.02D);
                serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, livingEntity.getX(), livingEntity.getY() + 1.0D, livingEntity.getZ(), heavy ? 12 : 5, 0.35D, 0.35D, 0.35D, 0.01D);
            }
            return hurt;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.emergeTicks > 0) {
            return false;
        }
        if (this.isNightmareProjection()) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level.isClientSide) {
            this.playSpecialAnimation(ANIMATION_HURT, 14);
            this.playSound(SoundEvents.FOX_HURT, 0.7F, 0.45F);
            LivingEntity target = this.getTarget();
            if (target != null && this.dodgeCooldown <= 0 && this.getRandom().nextInt(3) == 0) {
                tacticalDodge(target, 0.62D);
            }
        }
        return hurt;
    }

    public boolean isEmerging() {
        return this.emergeTicks > 0;
    }

    public int getAnimationState() {
        return this.entityData.get(ANIMATION_STATE);
    }

    public void playAttackAnimation() {
        this.attackAnimationTicks = 18;
        this.setAnimationState(ANIMATION_ATTACK);
        this.playSound(SoundEvents.FOX_BITE, 0.8F, 0.6F);
    }

    public void playNightmareCrawlAnimation() {
        this.playSpecialAnimation(ANIMATION_BED_CRAWL, 70);
    }

    public void repelFrom(ServerPlayer player) {
        Vec3 away = this.position().subtract(player.position());
        if (away.lengthSqr() < 0.01D) {
            away = new Vec3(this.getRandom().nextDouble() - 0.5D, 0.0D, this.getRandom().nextDouble() - 0.5D);
        }
        away = away.normalize();
        this.setDeltaMovement(away.x * 0.9D, 0.18D, away.z * 0.9D);
        this.hasImpulse = true;
        this.setTarget(null);
        this.getNavigation().stop();
        this.getNavigation().moveTo(this.getX() + away.x * 18.0D, this.getY(), this.getZ() + away.z * 18.0D, 1.55D);
        this.repelCooldown = 45;
        this.playSpecialAnimation(ANIMATION_HISS, 28);
        this.playSound(SoundEvents.FOX_SCREECH, 1.0F, 0.35F);
        this.playSound(SoundEvents.CAT_HISS, 0.9F, 0.45F);
    }

    private void setAnimationState(int state) {
        this.entityData.set(ANIMATION_STATE, state);
    }

    private void playSpecialAnimation(int state, int ticks) {
        this.specialAnimationTicks = ticks;
        this.setAnimationState(state);
    }

    private void spawnDirtBurst(ServerLevel serverLevel) {
        BlockPos groundPos = this.blockPosition().below();
        BlockState groundState = serverLevel.getBlockState(groundPos);
        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, groundState),
                this.getX(),
                this.getY() + 0.15D,
                this.getZ(),
                24,
                0.65D,
                0.15D,
                0.65D,
                0.08D
        );
        serverLevel.playSound(null, groundPos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 0.8F, 0.55F);
    }

    private boolean handleProtectedTarget() {
        LivingEntity target = this.getTarget();
        if (target instanceof ServerPlayer player && DwellerEvents.isProtectedFromMouseTwix(player)) {
            if (this.repelCooldown <= 0) {
                repelFrom(player);
            }
            return true;
        }
        return false;
    }

    private boolean fleeFromProtectedPlayers() {
        if (!(this.level instanceof ServerLevel serverLevel) || this.repelCooldown > 0) {
            return false;
        }

        double range = MouseTwixGameplayConfig.PROTECTED_REPEL_RANGE.get();
        AABB area = this.getBoundingBox().inflate(range, 10.0D, range);
        ServerPlayer closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, area)) {
            if (!DwellerEvents.isProtectedFromMouseTwix(player)) {
                continue;
            }
            double distance = this.distanceToSqr(player);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = player;
            }
        }

        if (closest != null) {
            repelFrom(closest);
            if (closestDistance < 100.0D) {
                this.playSpecialAnimation(ANIMATION_VANISH, 18);
            }
            return true;
        }
        return false;
    }

    private void tuneAggression() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }

        double distance = this.distanceToSqr(target);
        boolean enraged = this.isLairBoss() && this.getHealth() <= this.getMaxHealth() * 0.35F;
        double speed = enraged ? 0.54D : distance > 144.0D ? 0.46D : distance > 36.0D ? 0.42D : 0.36D;
        if (this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() != speed) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        }
    }

    private void tryFinalForm() {
        if (!MouseTwixGameplayConfig.FINAL_FORM.get() || !this.isLairBoss() || this.getHealth() > this.getMaxHealth() * 0.35F) {
            return;
        }
        if (this.finalFormCooldown > 0) {
            this.finalFormCooldown--;
            return;
        }

        this.finalFormCooldown = 90 + this.getRandom().nextInt(80);
        this.playSpecialAnimation(ANIMATION_FINAL_FORM, 34);
        this.playSound(SoundEvents.WARDEN_ROAR, 0.9F, 1.55F);
        LivingEntity target = this.getTarget();
        if (target instanceof ServerPlayer player) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 90, 0, false, false));
        }
    }

    private void runTacticalBrain() {
        LivingEntity target = this.getTarget();
        if (target == null || this.brainDecisionCooldown > 0 || this.attackAnimationTicks > 0 || this.specialAnimationTicks > 0) {
            return;
        }

        this.brainDecisionCooldown = 12 + this.getRandom().nextInt(24);
        double distance = this.distanceToSqr(target);
        boolean lineOfSight = this.hasLineOfSight(target);

        if (this.getRandom().nextInt(5) == 0) {
            int fear = target instanceof ServerPlayer player ? DwellerEvents.getFearLevel(player) : 0;
            if (fear >= 120) {
                this.playSpecialAnimation(ANIMATION_STARE, 24);
                this.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.45F, 0.7F);
                return;
            }
        }

        if (!lineOfSight && distance < 100.0D) {
            if (this.getRandom().nextBoolean()) {
                this.playSpecialAnimation(this.getRandom().nextBoolean() ? ANIMATION_LISTEN : ANIMATION_SNIFF, 24);
                this.playSound(SoundEvents.WARDEN_LISTENING_ANGRY, 0.45F, 1.65F);
            } else {
                this.playSpecialAnimation(ANIMATION_BURROW, 30);
                this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 0.75F, 0.55F);
                this.blockBreakCooldown = Math.min(this.blockBreakCooldown, 12);
            }
            this.getNavigation().moveTo(target, 1.28D);
            return;
        }

        if (target.getY() - this.getY() > 2.25D && distance < 196.0D) {
            this.playSpecialAnimation(ANIMATION_CLIMB, 26);
            this.setDeltaMovement(this.getDeltaMovement().x, 0.38D, this.getDeltaMovement().z);
            this.hasImpulse = true;
            return;
        }

        if (distance > 225.0D) {
            this.playSpecialAnimation(this.getRandom().nextBoolean() ? ANIMATION_STALK : ANIMATION_WATCH, 34);
            this.getNavigation().moveTo(target, 1.35D);
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.50D);
            return;
        }

        if (distance > 49.0D) {
            this.playSpecialAnimation(ANIMATION_POUNCE_READY, 20);
            this.getNavigation().moveTo(target, 1.42D);
            if (this.leapCooldown <= 0 && lineOfSight) {
                leapAtTarget(target, 0.72D, 0.38D);
            }
            return;
        }

        if (distance < 36.0D && this.dodgeCooldown <= 0 && this.getRandom().nextInt(4) == 0) {
            tacticalDodge(target, 0.52D);
            return;
        }

        if (distance < 30.0D && this.heavyAttackCooldown <= 0 && this.getRandom().nextInt(5) == 0) {
            this.playSpecialAnimation(ANIMATION_HEAVY_SWING, 18);
            this.heavyAttackCooldown = 70 + this.getRandom().nextInt(45);
            this.getNavigation().moveTo(target, 1.5D);
            this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 0.45F, 1.8F);
            return;
        }

        if (distance > 12.0D) {
            this.playSpecialAnimation(MouseTwixGameplayConfig.SMART_AMBUSHES.get() && this.getRandom().nextBoolean() ? ANIMATION_CIRCLE : this.getRandom().nextBoolean() ? ANIMATION_FAKEOUT : ANIMATION_TEETH, 22);
            Vec3 side = target.position().subtract(this.position()).normalize().yRot((float) (this.getRandom().nextBoolean() ? Math.PI * 0.5D : -Math.PI * 0.5D));
            double sidePower = MouseTwixGameplayConfig.SMART_AMBUSHES.get() ? 0.28D : 0.18D;
            this.setDeltaMovement(this.getDeltaMovement().add(side.x * sidePower, 0.0D, side.z * sidePower));
            this.hasImpulse = true;
            this.playSound(SoundEvents.CAT_HISS, 0.45F, 0.5F);
            return;
        }

        if (this.getRandom().nextInt(3) == 0) {
            this.playSpecialAnimation(ANIMATION_HISS, 16);
            this.playSound(SoundEvents.FOX_SCREECH, 0.55F, 0.45F);
        }
    }

    private void handleStuckInCorner() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.stuckTicks = 0;
            this.lastAiX = this.getX();
            this.lastAiZ = this.getZ();
            return;
        }

        double moved = (this.getX() - this.lastAiX) * (this.getX() - this.lastAiX) + (this.getZ() - this.lastAiZ) * (this.getZ() - this.lastAiZ);
        this.lastAiX = this.getX();
        this.lastAiZ = this.getZ();
        if (moved < 0.0025D && this.distanceToSqr(target) > 4.0D) {
            this.stuckTicks++;
        } else {
            this.stuckTicks = Math.max(0, this.stuckTicks - 2);
        }

        if (this.stuckTicks >= 12) {
            this.stuckTicks = 0;
            Vec3 away = this.position().subtract(target.position());
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(this.getRandom().nextDouble() - 0.5D, 0.0D, this.getRandom().nextDouble() - 0.5D);
            }
            Vec3 side = away.normalize().yRot((float) (this.getRandom().nextBoolean() ? Math.PI * 0.5D : -Math.PI * 0.5D));
            this.getNavigation().stop();
            this.setDeltaMovement(side.x * 0.78D, 0.22D, side.z * 0.78D);
            this.hasImpulse = true;
            this.playSpecialAnimation(ANIMATION_DODGE, 18);
            this.playSound(SoundEvents.FOX_TELEPORT, 0.55F, 0.8F);
            this.getNavigation().moveTo(target, 1.42D);
        }
    }

    private void tacticalDodge(LivingEntity target, double power) {
        Vec3 side = target.position().subtract(this.position()).normalize().yRot((float) (this.getRandom().nextBoolean() ? Math.PI * 0.5D : -Math.PI * 0.5D));
        this.setDeltaMovement(side.x * power, 0.12D, side.z * power);
        this.hasImpulse = true;
        this.dodgeCooldown = 45 + this.getRandom().nextInt(35);
        this.brainDecisionCooldown = 12;
        this.playSpecialAnimation(ANIMATION_DODGE, 16);
        this.playSound(SoundEvents.FOX_TELEPORT, 0.45F, 0.9F);
    }

    private void tryDarkenTarget() {
        LivingEntity target = this.getTarget();
        if (!(target instanceof ServerPlayer player) || this.darknessCooldown > 0 || this.distanceToSqr(player) > 81.0D) {
            return;
        }
        if (this.getRandom().nextInt(6) != 0) {
            return;
        }

        this.darknessCooldown = 140 + this.getRandom().nextInt(100);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 70, 0, false, false));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 35, 0, false, false));
        this.playSpecialAnimation(ANIMATION_TEETH, 30);
        this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.45F, 0.55F);
        if (this.level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.6D, 0.45D, 0.6D, 0.02D);
        }
    }

    private void tryBreakBlockingBlock() {
        if (!MouseTwixGameplayConfig.BLOCK_BREAKING.get() || !(this.level instanceof ServerLevel serverLevel) || this.blockBreakCooldown > 0 || this.getRandom().nextInt(8) != 0) {
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || this.distanceToSqr(target) > 64.0D || this.hasLineOfSight(target)) {
            return;
        }

        BlockPos base = this.blockPosition();
        BlockPos best = null;
        for (BlockPos pos : new BlockPos[]{
                base.relative(this.getDirection()),
                base.relative(this.getDirection()).above(),
                base.above(),
                target.blockPosition()
        }) {
            BlockState state = serverLevel.getBlockState(pos);
            float hardness = state.getDestroySpeed(serverLevel, pos);
            Material material = state.getMaterial();
            if (!state.isAir() && material.isSolid() && hardness >= 0.0F && hardness <= 4.0F && canSmartBreak(state)) {
                best = pos;
                break;
            }
        }

        if (best != null) {
            this.blockBreakCooldown = 70 + this.getRandom().nextInt(55);
            this.playSpecialAnimation(ANIMATION_DIG, 35);
            serverLevel.destroyBlock(best, true, this);
            serverLevel.playSound(null, best, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 0.65F, 0.55F);
            spawnDirtBurst(serverLevel);
        }
    }

    private boolean canSmartBreak(BlockState state) {
        if (!MouseTwixGameplayConfig.SMART_BLOCK_BREAKING.get()) {
            return true;
        }
        Material material = state.getMaterial();
        return material == Material.WOOD
                || material == Material.GLASS
                || material == Material.LEAVES
                || state.is(Blocks.COBWEB)
                || state.is(Blocks.OAK_DOOR)
                || state.is(Blocks.SPRUCE_DOOR)
                || state.is(Blocks.BIRCH_DOOR)
                || state.is(Blocks.JUNGLE_DOOR)
                || state.is(Blocks.ACACIA_DOOR)
                || state.is(Blocks.DARK_OAK_DOOR)
                || state.is(Blocks.MANGROVE_DOOR)
                || state.is(Blocks.OAK_TRAPDOOR)
                || state.is(Blocks.SPRUCE_TRAPDOOR)
                || state.is(Blocks.BIRCH_TRAPDOOR)
                || state.is(Blocks.JUNGLE_TRAPDOOR)
                || state.is(Blocks.ACACIA_TRAPDOOR)
                || state.is(Blocks.DARK_OAK_TRAPDOOR)
                || state.is(Blocks.MANGROVE_TRAPDOOR);
    }

    private void tryLeapAtTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || this.leapCooldown > 0 || this.distanceToSqr(target) < 16.0D || this.distanceToSqr(target) > 100.0D) {
            return;
        }
        if (!this.hasLineOfSight(target) || this.getRandom().nextInt(5) != 0) {
            return;
        }

        leapAtTarget(target, 0.62D, 0.32D);
    }

    private void leapAtTarget(LivingEntity target, double horizontalPower, double verticalPower) {
        Vec3 toward = target.position().subtract(this.position()).normalize();
        this.setDeltaMovement(toward.x * horizontalPower, verticalPower, toward.z * horizontalPower);
        this.hasImpulse = true;
        this.leapCooldown = 80 + this.getRandom().nextInt(60);
        this.playSpecialAnimation(ANIMATION_LEAP, 24);
        this.playSound(SoundEvents.FOX_TELEPORT, 0.85F, 0.55F);
        if (this.level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2D, this.getZ(), 14, 0.35D, 0.12D, 0.35D, 0.03D);
        }
    }

    private void playIdleTrick() {
        if (this.idleTrickCooldown > 0 || this.getRandom().nextInt(12) != 0) {
            return;
        }

        this.idleTrickCooldown = 110 + this.getRandom().nextInt(140);
        if (this.getRandom().nextBoolean()) {
            this.playSpecialAnimation(ANIMATION_STALK, 45);
            this.playSound(SoundEvents.WARDEN_SNIFF, 0.55F, 1.75F);
        } else {
            this.playSpecialAnimation(ANIMATION_ROAR, 35);
            this.playSound(SoundEvents.WARDEN_ROAR, 0.6F, 1.8F);
        }
    }

    private void playBreathingSound() {
        if (this.breathCooldown > 0) {
            this.breathCooldown--;
            return;
        }

        this.breathCooldown = 80 + this.getRandom().nextInt(80);
        this.playSound(SoundEvents.WARDEN_AGITATED, 0.35F, 1.65F);
        if (this.level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.1D, this.getZ(), 6, 0.25D, 0.35D, 0.25D, 0.01D);
        }
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision || super.onClimbable();
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    public static void sendVictimToNightmareWakeup(ServerPlayer player, Vec3 deathPosition) {
        ServerLevel level = player.getLevel();
        BlockPos respawnPos = player.getRespawnPosition();
        if (respawnPos != null) {
            level = player.server.getLevel(player.getRespawnDimension());
        }

        if (level == null) {
            level = player.getLevel();
        }

        BlockPos target = respawnPos != null ? respawnPos : level.getSharedSpawnPos();
        BlockPos safeTarget = findSafeWakeupSpot(level, target);
        player.teleportTo(level, safeTarget.getX() + 0.5D, safeTarget.getY(), safeTarget.getZ() + 0.5D, player.getYRot(), 0.0F);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 80, 0, false, false));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 45, 1, false, false));
        level.playSound(null, safeTarget, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.55F, 0.45F);
    }

    private static BlockPos findSafeWakeupSpot(ServerLevel level, BlockPos target) {
        BlockPos.MutableBlockPos cursor = target.mutable();
        int surfaceY = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target).getY();
        cursor.set(target.getX(), Mth.clamp(Math.max(target.getY(), surfaceY), level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - 2), target.getZ());

        for (int y = cursor.getY(); y < level.getMaxBuildHeight() - 2; y++) {
            cursor.setY(y);
            if (level.getBlockState(cursor).isAir() && level.getBlockState(cursor.above()).isAir()) {
                return cursor.immutable();
            }
        }

        return new BlockPos(target.getX(), surfaceY + 1, target.getZ());
    }

    private static final class DwellerAttackGoal extends MeleeAttackGoal {
        private final NightDweller dweller;
        private int cooldownTicks;

        private DwellerAttackGoal(NightDweller dweller) {
            super(dweller, 1.05D, true);
            this.dweller = dweller;
        }

        @Override
        public boolean canUse() {
            return !this.dweller.isEmerging() && super.canUse();
        }

        @Override
        public void tick() {
            super.tick();
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
            }
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
            double reach = this.getAttackReachSqr(target);
            if (distanceSquared <= reach && this.cooldownTicks <= 0) {
                this.dweller.playAttackAnimation();
                this.mob.doHurtTarget(target);
                this.cooldownTicks = 14 + this.dweller.getRandom().nextInt(7);
            }
        }
    }
}
