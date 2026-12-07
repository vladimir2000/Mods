package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ChestBeholdNearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-966 — «Ведьма». Невидимый охотник: постоянно невидим, атакует игроков
 * исподтишка. После удара на секунду материализуется.
 */
public class Scp966Entity extends ScpEntity {

    public Scp966Entity(EntityType<? extends Scp966Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ChestBeholdNearestAttackableTargetGoal<>(this, Player.class, true));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3D, true));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 10) {
            @Override
            protected void behaviorTick() {
                scp.setInvisible(true); // невидимость по умолчанию
            }
        });
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, true));
            setInvisible(false); // материализация после удара
            getBrain().removeRunningBehaviors(); // сброс невидимости на пару секунд
        }
        return hit;
    }
}
