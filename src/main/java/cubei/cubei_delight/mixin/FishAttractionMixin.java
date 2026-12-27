package cubei.cubei_delight.mixin;

import cubei.cubei_delight.entity.ai.goal.FishApproachGoal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.passive.FishEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为所有鱼类（含群游鱼类）注册花生味靠近目标。
 * 目标自身检查花生味和水中条件，条件不成立时不会介入原版 AI。
 */
@Mixin(FishEntity.class)
public abstract class FishAttractionMixin {
    @Shadow
    protected GoalSelector goalSelector;

    @Inject(method = "initGoals", at = @At("TAIL"))
    private void cubei_delight$addPeanutFlavorApproachGoal(CallbackInfo ci) {
        // 高于原版 EscapeDangerGoal(0) 与 FleeEntityGoal(2)，确保能接管移动控制。
        this.goalSelector.add(-1, new FishApproachGoal((FishEntity) (Object) this));
    }
}
