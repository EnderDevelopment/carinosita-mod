package com.enderdevelopment.carinosa;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Loving Heart: right-click (or use on a friend) to share love.
 * Gives regeneration, absorption and a resistance boost to nearby players
 * and heals passive mobs around the user.
 */
public class LovingHeartItem extends Item {

    private static final double EFFECT_RADIUS = 8.0;
    private static final int REGEN_DURATION_TICKS = 20 * 15;
    private static final int ABSORPTION_DURATION_TICKS = 20 * 30;
    private static final int RESISTANCE_DURATION_TICKS = 20 * 10;

    public LovingHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            spreadLove((ServerLevel) level, player, stack);
        }
        playHeartSound(level, player);
        player.getCooldowns().addCooldown(stack, 100);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide()) {
            // Hug a specific friend: extra strong effects for them
            target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_DURATION_TICKS * 2, 1));
            target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_DURATION_TICKS * 2, 1));
            target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, RESISTANCE_DURATION_TICKS * 2, 0));
            target.heal(8.0F);
            spreadLove((ServerLevel) player.level(), player, stack);
            playHeartSound(player.level(), player);
            player.getCooldowns().addCooldown(stack, 100);
            stack.shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private void spreadLove(ServerLevel level, Player player, ItemStack stack) {
        List<LivingEntity> friends = level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(EFFECT_RADIUS),
                entity -> entity != player && entity.isAlive()
        );
        for (LivingEntity friend : friends) {
            if (friend instanceof Player || !friend.isBaby() && friend.getHealth() < friend.getMaxHealth()) {
                friend.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_DURATION_TICKS, 0));
                friend.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_DURATION_TICKS, 0));
                friend.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, RESISTANCE_DURATION_TICKS, 0));
                friend.heal(4.0F);
            }
        }
        // The user also feels the warmth
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_DURATION_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_DURATION_TICKS, 0));
        stack.shrink(1);
    }

    private void playHeartSound(Level level, Player player) {
        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                1.0F,
                1.4F
        );
    }
}
