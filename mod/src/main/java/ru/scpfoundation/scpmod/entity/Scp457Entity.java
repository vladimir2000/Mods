package ru.scpfoundation.scpmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-457 — «Огненное существо». Живой огонь: поджигает всё в радиусе,
 * неуязвим для огня, боится воды (как магма-куб), оставляет горящие блоки.
 */
public class Scp457Entity extends ScpEntity {

    public Scp457Entity(EntityType<? extends Scp457Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 30) {
            @Override
            protected void behaviorTick() {
                // аура пламени: поджигает соседей и блоки
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                        scp.getBoundingBox().inflate(3.0D))) {
                    if (e != scp) e.setSecondsOnFire(3);
                }
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                for (int i = 0; i < 4; i++) {
                    p.set(scp.blockPosition().getX() + random.nextInt(5) - 2,
                          scp.blockPosition().getY() + random.nextInt(3) - 1,
                          scp.blockPosition().getZ() + random.nextInt(5) - 2);
                    if (level().getBlockState(p).isAir() && level().getBlockState(p.below()).isSolidRender(level(), p.below())) {
                        level().setBlock(p, Blocks.FIRE.defaultBlockState(), 3);
                    }
                }
            }
        });
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false; // огонь лечит
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_WATER)) amount *= 4.0F; // вода губительна
        return super.hurt(source, amount);
    }
}
