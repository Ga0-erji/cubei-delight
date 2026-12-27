package cubei.cubei_delight.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class MelancholySoupItem extends Item {

    public MelancholySoupItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        // 先让原版逻辑处理饱食度、消耗物品等
        ItemStack result = super.finishUsing(stack, world, user);

        // 只在服务端施加效果，避免客户端重复执行
        if (world.isClient()) {
            return result;
        }

        // 忧郁效果（引用主类里注册的 Holder）
        user.addStatusEffect(new StatusEffectInstance(
                cubei.cubei_delight.CubeiDelight.MELANCHOLY_EFFECT, 2400, 0
        ));

        // 农夫乐事的滋养效果：从注册表动态获取
        RegistryEntry<StatusEffect> nourishment = Registries.STATUS_EFFECT
                .getEntry(Identifier.of("farmersdelight", "nourishment"))
                .orElse(null);
        if (nourishment != null) {
            user.addStatusEffect(new StatusEffectInstance(nourishment, 600, 0));
        }

        return result;
    }
}