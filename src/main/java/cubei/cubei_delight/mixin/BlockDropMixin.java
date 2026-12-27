package cubei.cubei_delight.mixin;

import cubei.cubei_delight.CubeiDelight;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * 红温粗贝镐特殊功能：挖掘矿物时直接把掉落物熔炼成烧炼产物。
 * 注入 Block.dropStacks(带实体与工具的重载) 的 HEAD，命中条件时自行生成熔炼后的掉落物并取消原掉落。
 */
@Mixin(Block.class)
public class BlockDropMixin {

    @Inject(
            method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void cubei_delight$smeltOreDrops(BlockState state, World world, BlockPos pos, BlockEntity blockEntity,
                                                    Entity entity, ItemStack tool, CallbackInfo ci) {
        if (!(world instanceof ServerWorld serverWorld)) return;
        if (!(entity instanceof LivingEntity)) return;
        if (tool == null || !tool.isOf(CubeiDelight.SHELL_PICKAXE)) return;
        if (!CubeiDelight.isOreBlock(state)) return;

        List<ItemStack> drops = Block.getDroppedStacks(state, serverWorld, pos, blockEntity, entity, tool);
        if (drops.isEmpty()) return;

        List<ItemStack> results = new ArrayList<>();
        boolean anySmelted = false;
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            SingleStackRecipeInput input = new SingleStackRecipeInput(drop);
            RecipeEntry<SmeltingRecipe> entry = serverWorld.getRecipeManager()
                    .getFirstMatch(RecipeType.SMELTING, input, serverWorld)
                    .orElse(null);
            if (entry != null) {
                ItemStack out = entry.value().craft(input, serverWorld.getRegistryManager()).copy();
                out.setCount(out.getCount() * drop.getCount());
                results.add(out);
                anySmelted = true;
            } else {
                results.add(drop.copy());
            }
        }
        if (!anySmelted) return;

        for (ItemStack stack : results) {
            if (!stack.isEmpty()) {
                ItemScatterer.spawn(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            }
        }
        ci.cancel();
    }
}