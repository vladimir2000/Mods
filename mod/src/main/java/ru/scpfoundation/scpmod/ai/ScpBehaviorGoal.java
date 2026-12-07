package ru.scpfoundation.scpmod.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import ru.scpfoundation.scpmod.entity.ScpEntity;

import java.util.EnumSet;

/**
 * Базовая цель (Goal) для SCP-поведений: тикает раз в {@code interval} тиков,
 * передавая управление конкретной логике объекта.
 */
public abstract class ScpBehaviorGoal extends Goal {

    protected final ScpEntity scp;
    private final int interval;
    private int cooldown;

    public ScpBehaviorGoal(ScpEntity scp, int interval) {
        this.scp = scp;
        this.interval = Math.max(1, interval);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Вызывается каждые {@code interval} тиков, пока цель активна. */
    protected abstract void behaviorTick();

    @Override
    public boolean canUse() {
        return scp.isActive();
    }

    @Override
    public void tick() {
        if (--cooldown > 0) return;
        cooldown = interval;
        behaviorTick();
    }

    protected LivingEntity targetOrNull() {
        return scp.getTarget();
    }

    protected double distTo(LivingEntity e) {
        return scp.distanceToSqr(e);
    }
}
