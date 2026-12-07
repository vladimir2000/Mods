package ru.scpfoundation.scpmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollingGoal;
import net.minecraft.world.level.Level;

/**
 * SCP-131 — «Глазастые». Два дружелюбных существа с глазами на антеннах.
 * Мирные наблюдатели: следуют за ближайшим игроком и никогда не атакуют.
 */
public class Scp131Entity extends ScpEntity {

    public Scp131Entity(EntityType<? extends Scp131Entity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowMobGoal(this, 1.0F, 5.0F, 20.0F));
        goalSelector.addGoal(2, new RandomStrollingGoal(this, 1.0));
        setActive(true); // всегда активны
    }

    @Override
    public void setTarget(LivingEntity target) {
        // не атакуют
    }
}
