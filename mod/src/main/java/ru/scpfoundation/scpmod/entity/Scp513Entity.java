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
 * SCP-513 — «Колокольчик страха». Крошечный колокольчик. Любое существо,
 * подошедшее ближе 8 блоков, впадает в панику: слепота, тошнота и случайное
 * бегство. Чем дольше рядом — тем сильнее эффект.
 */
public class Scp513Entity extends ScpEntity {

    public Scp513Entity(EntityType<? extends Scp513Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 20) {
            @Override
            protected void behaviorTick() {
                if (!(level() instanceof ServerLevel sl)) return;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class,
                        scp.getBoundingBox().inflate(8.0D))) {
                    if (e == scp || e.isSpectator()) continue;
                    double d = scp.distanceTo(e);
                    int amp = d < 3.0 ? 2 : d < 5.0 ? 1 : 0;
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, amp, false, true));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, amp, false, true));
                    if (amp >= 1) {
                        e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, true));
                    }
                }
            }
        });
    }
}
