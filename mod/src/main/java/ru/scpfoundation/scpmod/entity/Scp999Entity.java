package ru.scpfoundation.scpmod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * SCP-999 — «Слизень Тикки». Дружелюбный оранжевый слизень.
 * Не атакует никого. При контакте с игроком дарит эйфорию
 * (регенерация + снятие негативных эффектов).
 */
public class Scp999Entity extends ScpEntity {

    public Scp999Entity(EntityType<? extends Scp999Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowMobGoal(this, 1.0F, 6.0F, 16.0F));
        goalSelector.addGoal(2, new RandomStrollingGoal(this, 0.9));
        setActive(true); // Тикки всегда активно и дружелюбно
    }

    /** Слизень не выбирает целей. */
    @Override
    public void setTarget(LivingEntity target) {
        // Тикки никого не атакует
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EFFECT,
                    getX() + (random.nextDouble() - 0.5), getY() + 0.4,
                    getZ() + (random.nextDouble() - 0.5), 1, 0.2, 0.1, 0.2, 0.0);

            AABB box = getBoundingBox().inflate(1.2);
            for (Player p : sl.getEntitiesOfClass(Player.class, box)) {
                if (tickCounter() % 40 == 0 && !p.isSpectator()) {
                    hug(p);
                }
            }
        }
    }

    private void hug(Player p) {
        p.removeAllPotionEffects();
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, true));
        p.heal(2.0F);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // Тикки не отвечает агрессией — он просто убегает
        boolean hit = super.hurt(source, Math.min(amount, 2.0F));
        if (hit && source.getEntity() instanceof LivingEntity attacker) {
            getNavigation().moveTo(getX() * 2 - attacker.getX(),
                    getY(), getZ() * 2 - attacker.getZ(), 1.4D);
        }
        return hit;
    }
}
