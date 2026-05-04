package com.wodowka.optimizer.item;

import com.wodowka.optimizer.MouseTwixGameplayConfig;
import com.wodowka.optimizer.events.DwellerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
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

public class TabletsItem extends Item {
    public static final int COOLDOWN_TICKS = 15 * 20;

    public TabletsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (!level.isClientSide) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            DwellerEvents.protectFromMouseTwix(serverPlayer, MouseTwixGameplayConfig.TABLET_PROTECTION_SECONDS.get() * 20);
            serverPlayer.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 20, 0, false, false));
            serverPlayer.awardStat(Stats.ITEM_USED.get(this));
            level.playSound(null, serverPlayer.blockPosition(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.9F, 0.7F);
            level.playSound(null, serverPlayer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.25F, 0.55F);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("MouseTwix will not come while the dose is active.").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Does not consume on use.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Cooldown: 15 seconds").withStyle(ChatFormatting.GRAY));
    }
}
