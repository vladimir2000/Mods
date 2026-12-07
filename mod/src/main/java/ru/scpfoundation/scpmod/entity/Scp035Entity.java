package ru.scpfoundation.scpmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-035 — «Обладатель». Маска, захватывающая разум существ рядом:
 * превращает мобов в своих «носителей», которые сражаются за неё.
 */
public class Scp035Entity extends ScpEntity {

    public Scp035Entity(EntityType<? extends Scp035Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 60) {
            @Override
            protected void behaviorTick() {
                if (!(level() instanceof ServerLevel sl)) return;
                for (Mob m : sl.getEntitiesOfClass(Mob.class, scp.getBoundingBox().inflate(10.0D))) {
                    if (m == scp || m.getTarget() != null) continue;
                    // «обладание»: моб начинает защищать маску
                    if (random.nextFloat() < 0.3F) {
                        m.setTarget(scp.getTeam() == null ? nearestHostile(sl) : m.getTarget());
                    }
                }
            }
        });
    }

    private LivingEntity nearestHostile(ServerLevel sl) {
        return sl.getNearestPlayer(scp, 16.0D);
    }
}
