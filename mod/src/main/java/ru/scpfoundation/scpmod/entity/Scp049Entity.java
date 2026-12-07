package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.init.SCPEntities;

/**
 * SCP-049 — «Чумной доктор». Считает, что лечит «чуму». Убивает живую цель
 * касанием и поднимает её как SCP-049-2 — послушного зомби-«пациента».
 */
public class Scp049Entity extends ScpEntity {

    public Scp049Entity(EntityType<? extends Scp049Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        goalSelector.addGoal(3, new RandomStrollingGoal(this, 0.9));
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity victim && victim.getHealth() <= 12.0F) {
            // «Лечение» завершено: жертва становится SCP-049-2
            cure(victim);
        } else if (hit && target instanceof LivingEntity victim) {
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WEAKNESS, 200, 1, false, true));
        }
        return hit;
    }

    private void cure(LivingEntity victim) {
        Level level = victim.level();
        if (level.isClientSide) return;
        victim.die(damageSources().mobAttack(this));
        Scp0492Entity patient = SCPEntities.SCP_049_2.get().create(level);
        if (patient != null) {
            patient.setPos(victim.getX(), victim.getY(), victim.getZ());
            level.addFreshEntity(patient);
        }
    }
}
