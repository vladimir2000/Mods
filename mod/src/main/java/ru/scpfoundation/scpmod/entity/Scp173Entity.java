package ru.scpfoundation.scpmod.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-173 — «Скульптура». Не может двигаться, пока на него смотрит игрок.
 * Как только линия взгляда теряется — телепортируется к ближайшей цели
 * и ломает ей шею (очень сильный урон).
 */
public class Scp173Entity extends ScpEntity {

    public Scp173Entity(EntityType<? extends Scp173Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)   // статичен сам по себе
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 5) {
            @Override
            protected void behaviorTick() {
                if (!(targetOrNull() instanceof ServerPlayer player)) return;
                if (isLookedAt(player)) {
                    // За нами следят — замираем, страх парализует цель
                    setDeltaMovement(Vec3.ZERO);
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, true));
                } else if (closerThan(player, 4.0D)) {
                    // Взгляд потерян и цель рядом — «перелом шеи»
                    player.hurt(damageSources().mobAttack(Scp173Entity.this), 19.0F);
                } else if (distanceToSqr(player) < 64.0D * 64.0D) {
                    // Взгляд потерян — телепорт к цели
                    teleportNear(player);
                }
            }
        });
    }

    /** Смотрит ли игрок прямо на SCP-173. */
    private boolean isLookedAt(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 toScp = position().add(0, getBbHeight() / 2.0, 0).subtract(player.getEyePosition());
        double len = toScp.length();
        if (len > 48.0D || len < 1.0E-4D) return false;
        return look.dot(toScp.scale(1.0D / len)) > 0.75D && hasLineOfSight(player);
    }

    private void teleportNear(ServerPlayer player) {
        for (int i = 0; i < 16; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = 1.5 + random.nextDouble() * 2.5;
            Vec3 pos = player.position().add(Math.cos(a) * r, 0.0D, Math.sin(a) * r);
            if (level().noCollision(this, getBoundingBox().move(pos.subtract(position())))) {
                teleportTo(pos.x, pos.y, pos.z);
                break;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // По канону почти неуязвим: весь урон режется до 1, но объект «выпускается»
        return super.hurt(source, Math.min(amount, 1.0F));
    }
}
