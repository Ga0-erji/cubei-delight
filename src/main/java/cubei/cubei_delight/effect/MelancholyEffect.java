package cubei.cubei_delight.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public class MelancholyEffect extends StatusEffect {

    private static final Identifier ATTACK_DAMAGE_ID = Identifier.of("cubei_delight", "melancholy_attack_damage");
    private static final Identifier ATTACK_SPEED_ID = Identifier.of("cubei_delight", "melancholy_attack_speed");
    private static final Identifier DAY_SPEED_ID = Identifier.of("cubei_delight", "melancholy_day_speed");

    public MelancholyEffect() {
        super(StatusEffectCategory.BENEFICIAL, 0x5B7A9E);
    }

    // 原 shouldApplyEffectTickThisTick → canApplyUpdateEffect
    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }

    // 原 applyEffectTick(LivingEntity, int) → applyUpdateEffect(ServerWorld, LivingEntity, int)
    @Override
    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        if (!(entity instanceof PlayerEntity player)) return true;
        boolean isNight = world.isNight();

        applyOrRemove(player, EntityAttributes.ATTACK_DAMAGE,
                ATTACK_DAMAGE_ID, 0.15, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);

        applyOrRemove(player, EntityAttributes.ATTACK_SPEED,
                ATTACK_SPEED_ID, -0.10, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);

        applyOrRemove(player, EntityAttributes.MOVEMENT_SPEED,
                DAY_SPEED_ID, -0.05, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, !isNight);

        if (isNight && player.age % 100 == 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(1.0F);
        }
        return true;
    }

    // onRemoved 保持你当前环境中能编译通过的签名
    @Override
    public void onRemoved(AttributeContainer attributes) {
        // 临时修饰符由游戏自动清理，此处留空
    }

    private void applyOrRemove(PlayerEntity player, RegistryEntry<EntityAttribute> attribute, Identifier id,
                               double amount, EntityAttributeModifier.Operation op, boolean shouldApply) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) return;
        if (shouldApply && instance.getModifier(id) == null) {
            instance.addTemporaryModifier(new EntityAttributeModifier(id, amount, op));
        } else if (!shouldApply) {
            instance.removeModifier(id);
        }
    }
}