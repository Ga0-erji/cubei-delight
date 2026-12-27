package cubei.cubei_delight.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SuperShellTrapBlock extends ShellTrapBlock {

    public SuperShellTrapBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SuperShellTrapBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient()) return null; // 修复点：isClient() 是方法
        return (world1, pos, state1, blockEntity) -> {
            if (blockEntity instanceof SuperShellTrapBlockEntity superBe) {
                SuperShellTrapBlockEntity.tick(world1, pos, state1, superBe);
            }
        };
    }
}