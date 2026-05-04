package com.wodowka.optimizer.item;

import com.wodowka.optimizer.events.DwellerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class MouseTwixToothItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 20;

    public MouseTwixToothItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DwellerEvents.protectFromMouseTwix(serverPlayer, 20 * 20);
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 8 * 20, 0, false, false));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 12 * 20, 0, false, false));
            serverPlayer.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            level.playSound(null, serverPlayer.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS, 0.55F, 1.85F);
            level.playSound(null, serverPlayer.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 0.55F);
            ((ServerLevel) level).sendParticles(ParticleTypes.SCULK_SOUL, serverPlayer.getX(), serverPlayer.getY() + 1.0D, serverPlayer.getZ(), 34, 0.8D, 0.45D, 0.8D, 0.02D);
            serverPlayer.displayClientMessage(Component.literal("зуб шипит и отгоняет MouseTwix").withStyle(ChatFormatting.DARK_PURPLE), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Right click to repel MouseTwix for a short time.").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Trophy charm. Cooldown: 20 seconds.").withStyle(ChatFormatting.GRAY));
    }
}
