package cubei.cubei_delight.item;

import cubei.cubei_delight.network.ShowPhotoPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class PhotoItem extends Item {
    public PhotoItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        if (user instanceof ServerPlayerEntity serverPlayer) {
            // 发送网络包给客户端，触发屏幕渲染
            ServerPlayNetworking.send(serverPlayer, new ShowPhotoPayload());

            // 可选：如果你想右键一次消耗一张照片，取消下面这行的注释
            // user.getStackInHand(hand).decrement(1);
        }

        return ActionResult.SUCCESS;
    }
}