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
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import ru.scpfoundation.scpmod.ai.ScpBehaviorGoal;

/**
 * SCP-914 — «Часы». Огромный механизм, который периодически «перерабатывает»
 * предметы и существ рядом: случайным образом улучшает или разрушает всё
 * в радиусе 5 блоков (по канону — режимы Rough/Ultra-Clean).
 */
public class Scp914Entity extends ScpEntity {

    public Scp914Entity(EntityType<? extends Scp914Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)   // почти нерушимый механизм
                .add(Attributes.MOVEMENT_SPEED, 0.1D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new RandomStrollingGoal(this, 0.5));
        goalSelector.addGoal(1, new ScpBehaviorGoal(this, 100) {
            @Override
            protected void behaviorTick() {
                refineNearby();
            }
        });
    }

    private void refineNearby() {
        if (!(level() instanceof ServerLevel sl)) return;
        // частицы работы механизма
        for (int i = 0; i < 20; i++) {
            sl.sendParticles(ParticleTypes.CRIT,
                    getX() + (random.nextDouble() - 0.5) * 4, getY() + random.nextDouble() * 3,
                    getZ() + (random.nextDouble() - 0.5) * 4, 1, 0.1, 0.1, 0.1, 0.5);
        }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(5.0D))) {
            if (e == this) continue;
            double roll = random.nextDouble();
            if (roll < 0.4) {
                // Ultra-Clean: исцеляет и даёт регенерацию
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true));
                e.setHealth(Math.min(e.getMaxHealth(), e.getHealth() + 6.0F));
            } else if (roll < 0.7) {
                // Rough: повреждает
                e.hurt(damageSources().magic(), 4.0F);
            }
            // остальное — без изменений
        }
        // иногда «выплёвывает» переработанный предмет
        if (random.nextFloat() < 0.5F) {
            ItemStack drop = new ItemStack(random.nextBoolean() ? Items.GOLD_NUGGET : Items.IRON_NUGGET);
            popResource(getX(), getY(), getZ(), drop);
        }
    }
}
