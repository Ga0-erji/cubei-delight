package cubei.cubei_delight.client;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.render.BlockRenderLayer;
import cubei.cubei_delight.CubeiDelight;

import cubei.cubei_delight.network.ShowPhotoPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.client.gl.RenderPipelines;

@SuppressWarnings({"unused", "resource", "deprecation"})
public class CubeiDelightClient implements ClientModInitializer {

	// 控制显示的计时器（100 tick = 5秒）
	public static int showTicks = 0;
	private static final Identifier PHOTO_TEXTURE = Identifier.of("cubei_delight", "textures/item/photo.png");

	@Override
	public void onInitializeClient() {
        // 花生作物使用镂空渲染，避免交叉平面变成实心绿墙
		// 使用 Yarn 映射下的 BlockRenderLayer.CUTOUT
				BlockRenderLayerMap.putBlock(CubeiDelight.PEANUT_CROP, BlockRenderLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(CubeiDelight.CHILI_CROP, BlockRenderLayer.CUTOUT);

		// 接收服务端的开图信号
		ClientPlayNetworking.registerGlobalReceiver(ShowPhotoPayload.ID, (payload, context) -> context.client().execute(() -> {
            showTicks = 100; // 收到包后，开始计时 5 秒
        }));

		// 渲染 HUD
		HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
			if (showTicks > 0) {
				showTicks--;
				MinecraftClient client = MinecraftClient.getInstance();
				int screenWidth = client.getWindow().getScaledWidth();
				int screenHeight = client.getWindow().getScaledHeight();

				// 我们希望照片占屏幕高度的 80%，居中显示
				int size = (int) (screenHeight * 0.8);
				int x = (screenWidth - size) / 2;
				int y = (screenHeight - size) / 2;

				// 画图。注意：如果你用的是 1.21.2+ 版本，第一个参数可能需要加上 RenderLayer::getGuiTextured
				// 将原来的 drawContext.drawTexture(...) 替换为：
				drawContext.drawTexture(
						RenderPipelines.GUI_TEXTURED, // 新增的参数：指定使用 GUI 纹理渲染管线
						PHOTO_TEXTURE,
						x, y, 0, 0,
						size, size, size, size
				);
			}
		});
	}
}