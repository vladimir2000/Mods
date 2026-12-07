package ru.scpfoundation.scpmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-012 — «Ненаписанная книга». Заставляет существ вокруг писать в неё:
 * накладывает гипноз (тошноту и сломленность) и лишает контроля,
 * подтягивая жертву к себе.
 */
public class Scp012Entity extends ScpEntity {

    public Scp012Entity(EntityType<? extends Scp012Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 30) {
            @Override
            protected void behaviorTick() {
                if (!(level() instanceof ServerLevel sl)) return;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class,
                        scp.getBoundingBox().inflate(12.0D))) {
                    if (e == scp || e.isSpectator()) continue;
                    // «Желание писать» — гипнотическое притяжение
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, true));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, false, true));
                    var dir = scp.position().subtract(e.position()).normalize();
                    e.setDeltaMovement(e.getDeltaMovement().add(dir.x * 0.05, 0, dir.z * 0.05));
                }
            }
        });
    }
}
