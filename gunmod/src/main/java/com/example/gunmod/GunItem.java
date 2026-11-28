package com.example.gunmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GunItem extends Item {
    private final GunStats stats;

    public GunItem(Properties properties, GunStats stats) {
        super(properties);
        this.stats = stats;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            fire(level, player, stack);
        }
        if (stats.automatic()) {
            player.startUsingItem(hand); // зажатая ПКМ = стрельба очередью
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (stats.automatic() && !level.isClientSide() && entity instanceof Player player) {
            fire(level, player, stack);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return stats.automatic() ? 72000 : 0;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    private void fire(Level level, Player player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(stack)) return;

        boolean creative = player.getAbilities().instabuild;
        if (!creative && !consumeAmmo(player)) {
            level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL,
                    SoundSource.PLAYERS, 0.6f, 1.5f);
            player.getCooldowns().addCooldown(stack, 10);
            player.stopUsingItem();
            return;
        }

        player.getCooldowns().addCooldown(stack, stats.cooldownTicks());
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.PLAYERS, 1.0f, stats.pitch());

        RandomSource rnd = level.getRandom();
        Vec3 eye = player.getEyePosition();
        Vec3 dir = player.getLookAngle().add(
                (rnd.nextDouble() - 0.5) * 2 * stats.spread(),
                (rnd.nextDouble() - 0.5) * 2 * stats.spread(),
                (rnd.nextDouble() - 0.5) * 2 * stats.spread()).normalize();
        Vec3 end = eye.add(dir.scale(stats.range()));

        BlockHitResult blockHit = level.clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : end;

        AABB box = player.getBoundingBox().expandTowards(dir.scale(stats.range())).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eye, stop, box,
                e -> !e.isSpectator() && e.isPickable(), stop.distanceToSqr(eye));

        if (level instanceof ServerLevel server) {
            if (entityHit != null) {
                stop = entityHit.getLocation();
                entityHit.getEntity().hurtServer(server,
                        server.damageSources().playerAttack(player), stats.damage());
            }
            // простая «трасса» из частиц
            double dist = stop.distanceTo(eye);
            for (double d = 1.5; d < dist; d += 1.0) {
                Vec3 p = eye.add(dir.scale(d));
                server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
            server.sendParticles(ParticleTypes.SMOKE, stop.x, stop.y, stop.z, 3, 0.05, 0.05, 0.05, 0.01);
        }
    }

    private static boolean consumeAmmo(Player player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(GunMod.BULLET.get())) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }
}
