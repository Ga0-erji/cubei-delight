package cubei.cubei_delight.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * 红温：易伤与击杀爆炸由事件监听处理，不再逐刻改写移速基础值。
 */
public class PyrexiaEffect extends StatusEffect {
    public PyrexiaEffect() {
        // 效果颜色设为火红色 (0xFF4500)
        super(StatusEffectCategory.HARMFUL, 0xFF4500);
    }
}
