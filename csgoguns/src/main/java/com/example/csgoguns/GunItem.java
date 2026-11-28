package com.example.csgoguns;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Hitscan-оружие. Патроны: csgoguns:bullet (в креативе не тратятся). Автоматы стреляют при зажатой ПКМ. */
public class GunItem extends Item {
    private final float damage, spread, pitch;
    private final int cooldown;
    private final double range;
    private final boolean automatic;

    public GunItem(Properties p, float damage, int cooldown, float spread, double range, boolean automatic, float pitch) {
        super(p);
        this.damage = damage; this.cooldown = cooldown; this.spread = spread;
        this.range = range; this.automatic = automatic; this.pitch = pitch;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (!hasAmmo(player)) return InteractionResult.FAIL;
        if (automatic) {
            player.startUsingItem(hand);
        }
        fire(level, player, stack);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return automatic ? 72000 : 0;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!automatic || !(entity instanceof Player player)) return;
        int used = getUseDuration(stack, entity) - remaining;
        if (used > 0 && used % Math.max(1, cooldown) == 0) {
            if (!hasAmmo(player)) { player.stopUsingItem(); return; }
            fire(level, player, stack);
        }
    }

    private boolean hasAmmo(Player p) {
        return p.getAbilities().instabuild || p.getInventory().contains(new ItemStack(CsgoGuns.BULLET.get()));
    }

    private void consumeAmmo(Player p) {
        if (p.getAbilities().instabuild) return;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(CsgoGuns.BULLET.get())) { s.shrink(1); return; }
        }
    }

    private void fire(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        consumeAmmo(player);
        if (!automatic) player.getCooldowns().addCooldown(stack, cooldown);

        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle().add(
                (player.getRandom().nextFloat() - 0.5) * 2 * spread,
                (player.getRandom().nextFloat() - 0.5) * 2 * spread,
                (player.getRandom().nextFloat() - 0.5) * 2 * spread).normalize();
        Vec3 end = start.add(dir.scale(range));

        BlockHitResult blockHit = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();

        AABB box = player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.0);
        EntityHitResult eh = ProjectileUtil.getEntityHitResult(level, player, start, stop, box,
                e -> !e.isSpectator() && e.isPickable());
        if (eh != null) {
            Entity target = eh.getEntity();
            stop = eh.getLocation();
            target.hurtServer(server, level.damageSources().playerAttack(player), damage);
        }

        // трасса пули
        double dist = start.distanceTo(stop);
        for (double d = 1.5; d < dist; d += 1.0) {
            Vec3 p = start.add(dir.scale(d));
            server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.PLAYERS, 1.0f, pitch);
    }
}
