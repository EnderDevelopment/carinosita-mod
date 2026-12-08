package com.enderdevelopment.carinosa;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * The Carino Scepter: a reusable tool that hugs a target player or entity.
 * Hugging gives strong positive effects and heals the target, and sends a
 * friendly chat message. The scepter takes durability damage instead of being
 * consumed.
 */
public class CarinoScepterItem extends Item {

    private static final double HUG_RANGE = 5.0;
    private static final int REGEN_DURATION_TICKS = 20 * 20;
    private static final int ABSORPTION_DURATION_TICKS = 20 * 40;

    public CarinoScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.distanceToSqr(target) > HUG_RANGE * HUG_RANGE) {
            return InteractionResult.PASS;
        }
        hug((ServerLevel) level, player, target, stack);
        return InteractionResult.SUCCESS;
    }

    private void hug(ServerLevel level, Player player, LivingEntity target, ItemStack stack) {
        // Effects for the hugged friend
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_DURATION_TICKS, 1));
        target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_DURATION_TICKS, 1));
        target.heal(6.0F);

        // A little warmth for the hugger too
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 10, 0));

        // Hearts particle burst around the target
        level.sendParticles(
                ParticleTypes.HEART,
                target.getX(), target.getY() + target.getBbHeight() + 0.4, target.getZ(),
                7, 0.5, 0.5, 0.5, 0.0
        );

        level.playSound(
                null,
                target.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                1.0F,
                1.6F
        );

        if (target instanceof ServerPlayer huggedPlayer) {
            huggedPlayer.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "\u2661 " + player.getName().getString() + " te ha dado un abrazo cari\u00f1oso \u2661"
                    )
            );
        }

        stack.hurtAndBreak(1, level, (ServerPlayer) player, item -> {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "Tu Cetro de Cari\u00f1o se ha roto... pero el amor permanece."));
        });
    }
}
