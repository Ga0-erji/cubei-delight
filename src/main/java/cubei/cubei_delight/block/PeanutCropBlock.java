package cubei.cubei_delight.block;

import cubei.cubei_delight.CubeiDelight;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemConvertible;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public class PeanutCropBlock extends CropBlock {
    // 对应 4 个有效阶段 (0,1,2,3)
    private static final VoxelShape[] AGE_TO_SHAPE = new VoxelShape[]{
            Block.createCuboidShape(0, 0, 0, 16, 4, 16),
            Block.createCuboidShape(0, 0, 0, 16, 8, 16),
            Block.createCuboidShape(0, 0, 0, 16, 12, 16),
            Block.createCuboidShape(0, 0, 0, 16, 16, 16)
    };

    public PeanutCropBlock(Settings settings) {
        super(settings);
    }

    // 关键：最大年龄设为 3，作物只会长到第 4 阶段
    @Override
    public int getMaxAge() {
        return 3;
    }

    // 种子物品
    @Override
    protected ItemConvertible getSeedsItem() {
        return CubeiDelight.PEANUT;
    }

    // 碰撞箱：用 getAge(state) 来取对应的形状，并限制索引不超过 3
    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return AGE_TO_SHAPE[Math.min(getAge(state), 3)];
    }
}