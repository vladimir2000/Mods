package ru.scpfoundation.scpmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/**
 * Базовый класс для всех SCP-объектов мода.
 * Хранит номер объекта, состояние "активности" (для спавна в камерах)
 * и счётчик тиков.
 */
public abstract class ScpEntity extends Mob {

    private static final EntityDataAccessor<Boolean> DATA_ACTIVE =
            SynchedEntityData.defineId(ScpEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TICK =
            SynchedEntityData.defineId(ScpEntity.class, EntityDataSerializers.INT);

    /** Идентификатор вида, задаётся из SCPEntities при регистрации. */
    public static ScpTypeLookup TYPE_LOOKUP = (type) -> ScpType.UNKNOWN;

    protected ScpEntity(EntityType<? extends ScpEntity> type, Level level) {
        super(type, level);
        this.setNoAi(false);
    }

    public ScpType scpType() {
        return TYPE_LOOKUP.get(this.getType());
    }

    /** SCP считается "активным", если его выпустили из камеры. */
    public boolean isActive() {
        return this.entityData.get(DATA_ACTIVE);
    }

    public void setActive(boolean active) {
        this.entityData.set(DATA_ACTIVE, active);
    }

    protected int tickCounter() {
        return this.entityData.get(DATA_TICK);
    }

    protected void setTickCounter(int t) {
        this.entityData.set(DATA_TICK, t);
    }

    protected void bumpTick() {
        setTickCounter(tickCounter() + 1);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ACTIVE, false);
        this.entityData.define(DATA_TICK, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ScpActive", isActive());
        tag.putInt("ScpTick", tickCounter());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DATA_ACTIVE, tag.getBoolean("ScpActive"));
        entityData.set(DATA_TICK, tag.getInt("ScpTick"));
    }

    /** SCP нельзя приручить, он не разводится и не тонет по-дурацки. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() == this) return false;
        // выпускать активным при сильном уроне
        if (!isActive() && amount >= 4.0f) setActive(true);
        return super.hurt(source, amount);
    }

    /** Урон аномальной природы (используется SCP-173, 966 и др.). */
    protected void anomalyHurt(LivingEntity victim, float amount) {
        victim.hurt(victim.level().damageSources().magic(), amount);
    }

    /** Функция сопоставления EntityType -> ScpType. */
    public interface ScpTypeLookup {
        ScpType get(EntityType<?> type);
    }

    public static void setTypeLookup(ScpTypeLookup lookup) {
        TYPE_LOOKUP = lookup;
    }
}
