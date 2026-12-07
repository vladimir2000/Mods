package ru.scpfoundation.scpmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
 * SCP-106 — «Старик». Проходит сквозь стены (коррозия), оставляет за собой
 * «карман» из тьмы и гнили. При контакте тащит жертву в своё измерение:
 * телепортирует её на 15 блоков вниз с сильным эффектом слепоты и урона.
 */
public class Scp106Entity extends ScpEntity {

    public Scp106Entity(EntityType<? extends Scp106Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 40) {
            @Override
            protected void behaviorTick() {
                // Коррозия: проходим сквозь блоки, преследуя цель напрямую
                LivingEntity t = targetOrNull();
                if (t == null) return;
                getNavigation().moveTo(t.getX(), t.getY(), t.getZ(), 1.1D);
                // оставляем гнилой след
                BlockPos below = blockPosition();
                for (int i = 0; i < 3; i++) {
                    int ox = random.nextInt(3) - 1, oz = random.nextInt(3) - 1;
                    var st = level().getBlockState(below.offset(ox, -1, oz));
                    if (st.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
                            || st.is(net.minecraft.world.level.block.Blocks.DIRT)) {
                        level().setBlock(below.offset(ox, -1, oz),
                                net.minecraft.world.level.block.Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                    }
                }
            }
        });
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Физический урон почти бесполезен — старик «растекается» сквозь удары
        float mult = source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) ? 0.1F : 0.35F;
        return super.hurt(source, amount * mult);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le) {
            // «Карман» — отправляем жертву вниз, в тёмное измерение
            double dx = le.getX() + (random.nextDouble() - 0.5) * 8;
            double dz = le.getZ() + (random.nextDouble() - 0.5) * 8;
            BlockPos ground = findGround((int) dx, (int) dz, le.blockPosition().getY());
            le.teleportTo(dx, ground.getY() + 1, dz);
            le.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0, false, true));
            le.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0, false, true));
            le.hurt(damageSources().magic(), 6.0F);
        }
        return hit;
    }

    private BlockPos findGround(int x, int z, int fromY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, fromY, z);
        for (int y = fromY; y > level().getMinBuildHeight(); y--) {
            pos.setY(y);
            if (level().getBlockState(pos).isAir()) continue;
            if (level().getBlockState(pos.above()).isAir()) return pos;
        }
        return new BlockPos(x, level().getMinBuildHeight() + 1, z);
    }
}
