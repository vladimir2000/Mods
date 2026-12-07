package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.level.Level;

/**
 * SCP-3008 — «Бесконечный IKEA». Бесконечный магазин, чьи сотрудники
 * (SCP-3008-2) мирно бродят между стеллажами. Агрессию не проявляют,
 * но если их долго игнорировать… лучше не проверять.
 */
public class Scp3008Entity extends ScpEntity {

    public Scp3008Entity(EntityType<? extends Scp3008Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new RandomStrollingGoal(this, 1.0));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }
}
