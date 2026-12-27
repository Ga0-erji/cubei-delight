package cubei.cubei_delight.effect;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;

/**
 * 花生味：降低移动速度。由游戏管理修饰符的生命周期，等级提高时按比例叠加。
 * 携带者站在水中时，附近鱼类会通过 FishApproachGoal 靠拢。
 */
public class SauceEffect extends StatusEffect {
    public SauceEffect() {
        // 效果颜色设为金黄色 (0xFFD700)
        super(StatusEffectCategory.HARMFUL, 0xFFD700);
        this.addAttributeModifier(
                EntityAttributes.MOVEMENT_SPEED,
                Identifier.of("cubei_delight", "peanut_flavor_speed"),
                -0.15,
                EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}
