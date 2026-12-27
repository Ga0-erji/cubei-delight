package cubei.cubei_delight.block;

import cubei.cubei_delight.CubeiDelight;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class ShellTrapBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private int tickCounter = 0;
    private static final int CATCH_TIME = 180; // 9秒产出一个物品

    public ShellTrapBlockEntity(BlockPos pos, BlockState state) {
        this(CubeiDelight.SHELL_TRAP_ENTITY, pos, state);
    }

    protected ShellTrapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.inventory.addListener(inv -> this.markDirty());
    }

    // 普通捕贝笼 9 秒；超级捕贝笼会覆盖成 20 tick
    protected int getCatchTime() {
        return CATCH_TIME;
    }

    public SimpleInventory getInventory() {
        return this.inventory;
    }

    // ===== GUI =====
    @Override
    public Text getDisplayName() {
        return Text.translatable("block.cubei_delight.shell_trap");
    }

    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new GenericContainerScreenHandler(
                ScreenHandlerType.GENERIC_9X1,
                syncId,
                playerInventory,
                this,
                1
        );
    }

    // ===== 漏斗：0~8 全部可抽，禁止塞入 =====
    @Override
    public int[] getAvailableSlots(Direction side) {
        return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return true;
    }

    // ===== Inventory =====
    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); }
    @Override public void clear() { inventory.clear(); }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        if (this.world == null || this.pos == null) return false;
        return player.squaredDistanceTo(
                (double) this.pos.getX() + 0.5,
                (double) this.pos.getY() + 0.5,
                (double) this.pos.getZ() + 0.5
        ) <= 64.0;
    }

    private int findFirstEmptySlot() {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ShellTrapBlockEntity be) {
        if (world.isClient()) return;

        boolean hasWater = world.getFluidState(pos).isIn(FluidTags.WATER) ||
                world.getFluidState(pos.up()).isIn(FluidTags.WATER) ||
                world.getFluidState(pos.north()).isIn(FluidTags.WATER) ||
                world.getFluidState(pos.south()).isIn(FluidTags.WATER) ||
                world.getFluidState(pos.east()).isIn(FluidTags.WATER) ||
                world.getFluidState(pos.west()).isIn(FluidTags.WATER);

        if (!hasWater) return;

        be.tickCounter++;
        if (be.tickCounter >= be.getCatchTime()) {
            be.tickCounter = 0;

            int targetSlot = be.findFirstEmptySlot();
            if (targetSlot != -1) {
                int rand = world.random.nextInt(100);
                ItemStack loot;
                if (rand < 50) {
                    loot = new ItemStack(CubeiDelight.RAW_SHELL);
                } else if (rand < 80) {
                    loot = new ItemStack(Items.KELP, 1 + world.random.nextInt(2));
                } else {
                    loot = new ItemStack(Items.BONE_MEAL);
                }
                be.inventory.setStack(targetSlot, loot);
                be.markDirty();
            }
        }
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putInt("TickCounter", this.tickCounter);
        Inventories.writeData(view, this.inventory.getHeldStacks());
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        this.tickCounter = view.getInt("TickCounter", 0);
        Inventories.readData(view, this.inventory.getHeldStacks());
    }
}