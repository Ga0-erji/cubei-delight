package cubei.cubei_delight.entity.ai.goal;

import cubei.cubei_delight.CubeiDelight;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

/**
 * 让处于水中的鱼靠近带有花生味、且正接触水的活体标靶。
 * 该目标仅控制 MOVE，以高于原版逃跑、随机游动的优先级运行。
 * 到达标靶附近后停下寻路但继续占位，避免原版 FleeEntityGoal 把鱼带走。
 * 标靶离开水中、失去效果或远离后立即释放控制，鱼恢复原版 AI。
 */
public class FishApproachGoal extends Goal {
    private static final double SEARCH_RANGE = 8.0;
    private static final double ARRIVAL_DISTANCE_SQUARED = 2.2 * 2.2;
    private static final double RESUME_DISTANCE_SQUARED = 2.8 * 2.8;
    private static final double LEAVE_DISTANCE_SQUARED = 10.0 * 10.0;
    private static final double TARGET_MOVED_DISTANCE_SQUARED = 1.0;
    private static final double APPROACH_SPEED = 1.3;
    private static final int REPATH_INTERVAL = 10;

    private final FishEntity fish;
    private LivingEntity target;
    private int repathTimer;
    private Vec3d lastPathTarget;

    public FishApproachGoal(FishEntity fish) {
        this.fish = fish;
        this.setControls(EnumSet.of(Goal.Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (!(this.fish.getEntityWorld() instanceof ServerWorld world)
                || !this.fish.isAlive() || !this.fish.isTouchingWater()) {
            this.target = null;
            return false;
        }

        LivingEntity nearest = this.findNearestTarget(world);
        if (nearest == null || this.fish.squaredDistanceTo(nearest) <= RESUME_DISTANCE_SQUARED) {
            this.target = null;
            return false;
        }
        this.target = nearest;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.target != null
                && this.fish.isAlive()
                && this.fish.isTouchingWater()
                && this.isValidTarget(this.target)
                && this.fish.squaredDistanceTo(this.target) <= LEAVE_DISTANCE_SQUARED;
    }

    @Override
    public void start() {
        this.repathTimer = 0;
        this.lastPathTarget = null;
    }

    @Override
    public void stop() {
        this.fish.getNavigation().stop();
        this.target = null;
        this.lastPathTarget = null;
        this.repathTimer = 0;
    }

    @Override
    public boolean shouldRunEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.target == null) return;

        double distanceSquared = this.fish.squaredDistanceTo(this.target);
        if (distanceSquared <= ARRIVAL_DISTANCE_SQUARED) {
            if (!this.fish.getNavigation().isIdle()) {
                this.fish.getNavigation().stop();
            }
            this.lastPathTarget = null;
            return;
        }

        if (--this.repathTimer > 0) return;
        this.repathTimer = REPATH_INTERVAL;

        // 已有路线时只在标靶明显移动后重算；路线失效或走完时按间隔重试，避免失败时每刻寻路。
        if (!this.fish.getNavigation().isIdle()) {
            if (this.lastPathTarget != null
                    && this.lastPathTarget.squaredDistanceTo(this.target.getEntityPos()) <= TARGET_MOVED_DISTANCE_SQUARED) {
                return;
            }
        }

        this.lastPathTarget = this.target.getEntityPos();
        this.fish.getNavigation().startMovingTo(this.target, APPROACH_SPEED);
    }

    private LivingEntity findNearestTarget(ServerWorld world) {
        LivingEntity nearest = null;
        double nearestDistanceSquared = SEARCH_RANGE * SEARCH_RANGE;
        for (LivingEntity candidate : world.getEntitiesByClass(
                LivingEntity.class,
                this.fish.getBoundingBox().expand(SEARCH_RANGE),
                this::isValidTarget)) {
            double distanceSquared = this.fish.squaredDistanceTo(candidate);
            if (distanceSquared <= nearestDistanceSquared) {
                nearest = candidate;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }

    private boolean isValidTarget(LivingEntity candidate) {
        return candidate != this.fish
                && candidate.isAlive()
                && !candidate.isSpectator()
                && candidate.isTouchingWater()
                && candidate.hasStatusEffect(CubeiDelight.PEANUT_FLAVOR_EFFECT);
    }
}
