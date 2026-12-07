package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * SCP-049-2 — «пациент», созданный SCP-049 из убитых им существ.
 * Послушный: сражается за доктора и не атакует его.
 */
public class Scp0492Entity extends ScpEntity {

    public Scp0492Entity(EntityType<? extends Scp0492Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ProtectDoctorGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        setActive(true); // пациент всегда активен
    }

    /** Атакует тех, кто ударил SCP-049 поблизости. */
    private class ProtectDoctorGoal extends Goal {
        private LivingEntity doctorTarget;

        { setFlags(EnumSet.of(Flag.TARGET)); }

        @Override
        public boolean canUse() {
            var nearby = level().getEntities(Scp0492Entity.this,
                    Scp0492Entity.this.getBoundingBox().inflate(24.0D),
                    e -> e instanceof Scp049Entity);
            if (!nearby.isEmpty()) {
                Scp049Entity doc = (Scp049Entity) nearby.get(0);
                if (doc.getLastHurtByMob() != null && doc.getTarget() == null) {
                    doctorTarget = doc.getLastHurtByMob();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            setTarget(doctorTarget);
        }

        @Override
        public void stop() {
            doctorTarget = null;
        }
    }
}
