package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-096 — «Скромняга». Спокойно бродит, пока кто-нибудь не посмотрит
 * на его лицо (в радиусе видимости). Тогда впадает в ярость: получает
 * скорость, сломленность и преследует наблюдателя до убийства.
 */
public class Scp096Entity extends ScpEntity {

    private int rageTicks = 0;

    public Scp096Entity(EntityType<? extends Scp096Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    public boolean isRaging() {
        return rageTicks > 0;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 10) {
            @Override
            protected void behaviorTick() {
                if (rageTicks > 0) {
                    rageTicks--;
                    getNavigation().setSpeedModifier(2.4D); // рывок ярости
                    setSpeed(0.52D);
                    LivingEntity t = targetOrNull();
                    if (t != null) setTarget(t);
                } else {
                    getNavigation().setSpeedModifier(1.0D);
                    setSpeed(0.22D);
                }
            }
        });
        goalSelector.addGoal(2, new RandomStrollingGoal(this, 1.0));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, LivingEntity.class, 8.0F));
    }

    /** Вызывается из SCPEvents, когда игрок смотрит на SCP-096. */
    public void onFaceSeen(LivingEntity watcher) {
        if (!isActive()) return;
        rageTicks = 200; // ~10 секунд неудержимой погони
        setTarget(watcher);
        watcher.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        LivingEntity attacker = source.getEntity() instanceof LivingEntity le ? le : null;
        boolean hit = super.hurt(source, amount);
        if (hit && attacker != null && random.nextFloat() < 0.35F) {
            onFaceSeen(attacker); // иногда случайное «взглянул в лицо»
        }
        return hit;
    }
}
