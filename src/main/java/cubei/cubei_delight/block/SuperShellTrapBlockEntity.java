package cubei.cubei_delight.block;

import cubei.cubei_delight.CubeiDelight;
import net.minecraft.block.BlockState;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SuperShellTrapBlockEntity extends ShellTrapBlockEntity {

    public SuperShellTrapBlockEntity(BlockPos pos, BlockState state) {
        super(CubeiDelight.SUPER_SHELL_TRAP_ENTITY, pos, state);
    }

    @Override
    protected int getCatchTime() {
        return 20; // 1 秒产出一次
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("block.cubei_delight.super_shell_trap");
    }

    public static void tick(World world, BlockPos pos, BlockState state, SuperShellTrapBlockEntity be) {
        ShellTrapBlockEntity.tick(world, pos, state, be);
    }
}
