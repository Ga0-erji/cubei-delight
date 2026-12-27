package cubei.cubei_delight.world;

import cubei.cubei_delight.CubeiDelight;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.Identifier;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VillagePoolInjector {
    private static final String[] TARGET_POOLS = {
            "minecraft:village/plains/houses",
            "minecraft:village/desert/houses",
            "minecraft:village/savanna/houses",
            "minecraft:village/snowy/houses",
            "minecraft:village/taiga/houses"
    };

    // 记录已经注入过的池，避免 reload 反复叠加
    private static final Set<String> INJECTED = new HashSet<>();

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(VillagePoolInjector::inject);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (success) {
                INJECTED.clear();
                inject(server);
            }
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void inject(MinecraftServer server) {
        try {
            Object templatePoolKey = null;
            for (String fieldName : new String[]{"TEMPLATE_POOL", "STRUCTURE_POOL"}) {
                try {
                    Field f = RegistryKeys.class.getField(fieldName);
                    templatePoolKey = f.get(null);
                    break;
                } catch (NoSuchFieldException ignored) {}
            }
            if (templatePoolKey == null) return;

            Registry registry = server.getRegistryManager()
                    .getOrThrow((RegistryKey<? extends Registry<?>>) templatePoolKey);

            var ourOpt = registry.getEntry(Identifier.of("cubei_delight", "village/peanut_crop"));
            if (ourOpt.isEmpty()) return;

            Object ourEntry = ourOpt.get();
            StructurePool ourPool = (StructurePool) ourEntry.getClass().getMethod("value").invoke(ourEntry);
            List<StructurePoolElement> ourElements = getElements(ourPool);
            if (ourElements.isEmpty()) return;

            for (String target : TARGET_POOLS) {
                if (INJECTED.contains(target)) continue;

                var targetOpt = registry.getEntry(Identifier.of(target));
                if (targetOpt.isEmpty()) continue;

                Object targetEntry = targetOpt.get();
                StructurePool targetPool = (StructurePool) targetEntry.getClass().getMethod("value").invoke(targetEntry);
                List<StructurePoolElement> existing = getElements(targetPool);

                // 关键：直接全部加入，保留 ourElements 里的权重重复项
                existing.addAll(ourElements);
                INJECTED.add(target);

                CubeiDelight.LOGGER.info("已向 {} 注入村庄花生模板池，元素数={}", target, ourElements.size());
            }
        } catch (Throwable t) {
            CubeiDelight.LOGGER.warn("村庄花生模板池注入失败", t);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<StructurePoolElement> getElements(StructurePool pool) throws Exception {
        Field f = StructurePool.class.getDeclaredField("elements");
        f.setAccessible(true);
        return (List<StructurePoolElement>) f.get(pool);
    }
}