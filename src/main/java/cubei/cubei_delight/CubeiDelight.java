package cubei.cubei_delight;

import cubei.cubei_delight.item.ChiliSeedsItem;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import com.axperty.delightlib.api.DelightAddon;
import com.axperty.delightlib.api.DelightApi;
import cubei.cubei_delight.block.ShellTrapBlock;
import cubei.cubei_delight.block.PeanutCropBlock;
import cubei.cubei_delight.block.ChiliCropBlock;
import cubei.cubei_delight.block.ShellTrapBlockEntity;
import cubei.cubei_delight.block.SuperShellTrapBlock;
import cubei.cubei_delight.block.SuperShellTrapBlockEntity;
import cubei.cubei_delight.effect.MelancholyEffect;
import cubei.cubei_delight.world.VillagePoolInjector;
import cubei.cubei_delight.effect.PyrexiaEffect;
import cubei.cubei_delight.effect.SauceEffect;
import cubei.cubei_delight.item.MelancholySoupItem;
import cubei.cubei_delight.item.PhotoItem;
import cubei.cubei_delight.network.ShowPhotoPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Box;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class CubeiDelight implements ModInitializer {
	public static final String MOD_ID = "cubei_delight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static DelightApi addon;

	// ===== 1. RegistryKey 定义 =====
	public static final RegistryKey<Item> RAW_SHELL_KEY = RegistryKey.of(RegistryKeys.ITEM, id("raw_shell"));
	public static final RegistryKey<Item> SHELL_KEY = RegistryKey.of(RegistryKeys.ITEM, id("shell"));
	public static final RegistryKey<Item> SHELL_MEAT_KEY = RegistryKey.of(RegistryKeys.ITEM, id("shell_meat"));
	public static final RegistryKey<Item> MELANCHOLY_SHELL_SOUP_KEY = RegistryKey.of(RegistryKeys.ITEM, id("melancholy_shell_soup"));
	public static final RegistryKey<Item> PHOTO_FRAGMENT_KEY = RegistryKey.of(RegistryKeys.ITEM, id("photo_fragment"));
	public static final RegistryKey<Item> PHOTO_KEY = RegistryKey.of(RegistryKeys.ITEM, id("photo"));
	public static final RegistryKey<Block> SHELL_TRAP_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, id("shell_trap"));
	public static final RegistryKey<Item> SHELL_TRAP_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, id("shell_trap"));
	public static final RegistryKey<Block> PEANUT_CROP_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, id("peanut_crop"));
	public static final RegistryKey<Item> PEANUT_KEY = RegistryKey.of(RegistryKeys.ITEM, id("peanut"));
		public static final RegistryKey<Item> PEANUT_BUTTER_KEY = RegistryKey.of(RegistryKeys.ITEM, id("peanut_butter"));
	public static final RegistryKey<Block> CHILI_CROP_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, id("chili_crop"));
	public static final RegistryKey<Item> CHILI_SEEDS_KEY = RegistryKey.of(RegistryKeys.ITEM, id("chili_seeds"));
	public static final RegistryKey<Item> CHILI_KEY = RegistryKey.of(RegistryKeys.ITEM, id("chili"));
	public static final RegistryKey<Item> PYREXIA_RAW_SHELL_KEY = RegistryKey.of(RegistryKeys.ITEM, id("pyrexia_raw_shell"));
	public static final RegistryKey<Item> SAUCE_RAW_SHELL_KEY = RegistryKey.of(RegistryKeys.ITEM, id("sauce_raw_shell"));
	public static final RegistryKey<Block> SUPER_SHELL_TRAP_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, id("super_shell_trap"));
	public static final RegistryKey<Item> SUPER_SHELL_TRAP_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, id("super_shell_trap"));

	public static final RegistryKey<Item> COMPRESSED_RAW_SHELL_1_KEY = RegistryKey.of(RegistryKeys.ITEM, id("compressed_raw_shell_1"));


	public static final RegistryKey<Item> SHELL_PICKAXE_KEY = RegistryKey.of(RegistryKeys.ITEM, id("pyrexia_shell_pickaxe"));
	public static final RegistryKey<Item> SHELL_SWORD_KEY = RegistryKey.of(RegistryKeys.ITEM, id("pyrexia_shell_sword"));
	public static final RegistryKey<Item> SAUCE_SHELL_SWORD_KEY = RegistryKey.of(RegistryKeys.ITEM, id("sauce_shell_sword"));

	// ===== 2. 标签与材质定义 =====
	public static final TagKey<Item> REPAIRS_SHELL_TOOL = TagKey.of(RegistryKeys.ITEM, id("repairs_shell_tool"));

	public static final ToolMaterial SHELL_TOOL_MATERIAL = new ToolMaterial(
			BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
			2500,
			10.0f,
			4.0f,
			15,
			REPAIRS_SHELL_TOOL
	);

	// ===== 3. 物品和方块定义 =====
	public static final Item RAW_SHELL = new Item(new Item.Settings().rarity(Rarity.COMMON).registryKey(RAW_SHELL_KEY));
	public static final Item SHELL = new Item(new Item.Settings().registryKey(SHELL_KEY));
	public static final Item SHELL_MEAT = new Item(
			new Item.Settings()
					.food(new FoodComponent.Builder()
							.nutrition(2)
							.saturationModifier(0.3f)
							.build())
					.registryKey(SHELL_MEAT_KEY)
	);

	public static final Item COMPRESSED_RAW_SHELL_1 = new Item(new Item.Settings().registryKey(COMPRESSED_RAW_SHELL_1_KEY));

	public static final Item PYREXIA_RAW_SHELL = new Item(new Item.Settings().registryKey(PYREXIA_RAW_SHELL_KEY));
	public static final Item SAUCE_RAW_SHELL = new Item(
			new Item.Settings()
					.food(new FoodComponent.Builder()
							.nutrition(8)
							.saturationModifier(0.8f)
							.build())
					.registryKey(SAUCE_RAW_SHELL_KEY)
	);
	public static final Item CHILI = new Item(
			new Item.Settings()
					.food(new FoodComponent.Builder()
							.nutrition(2)
							.saturationModifier(0.1f)
							.build())
					.registryKey(CHILI_KEY)
	);
	public static final Block CHILI_CROP = new ChiliCropBlock(
			AbstractBlock.Settings.copy(Blocks.WHEAT).registryKey(CHILI_CROP_BLOCK_KEY));
	public static final Item CHILI_SEEDS = new ChiliSeedsItem(CHILI_CROP, new Item.Settings().registryKey(CHILI_SEEDS_KEY));

	public static final Item SHELL_PICKAXE = new Item(new Item.Settings()
			.registryKey(SHELL_PICKAXE_KEY)
			.pickaxe(SHELL_TOOL_MATERIAL, 1.0f, -2.8f)
	);
	public static final Item SHELL_SWORD = new Item(new Item.Settings()
			.registryKey(SHELL_SWORD_KEY)
			.sword(SHELL_TOOL_MATERIAL, 3.0f, -2.4f)
	);
	public static final Item SAUCE_SHELL_SWORD = new Item(new Item.Settings()
			.registryKey(SAUCE_SHELL_SWORD_KEY)
			.sword(SHELL_TOOL_MATERIAL, 3.0f, -2.4f)
	);

	public static final Item MELANCHOLY_SHELL_SOUP = new MelancholySoupItem(
			new Item.Settings()
					.food(new FoodComponent.Builder()
							.nutrition(6)
							.saturationModifier(0.6f)
							.build())
					.registryKey(MELANCHOLY_SHELL_SOUP_KEY)
	);

	public static final Item PHOTO_FRAGMENT = new Item(new Item.Settings().registryKey(PHOTO_FRAGMENT_KEY));
	public static final Item PHOTO = new PhotoItem(new Item.Settings().registryKey(PHOTO_KEY));

	public static final Block SHELL_TRAP = new ShellTrapBlock(
			AbstractBlock.Settings.create().strength(1.5f).nonOpaque().registryKey(SHELL_TRAP_BLOCK_KEY));
	public static final Item SHELL_TRAP_ITEM = new BlockItem(SHELL_TRAP,
			new Item.Settings().registryKey(SHELL_TRAP_ITEM_KEY));

	public static final Block PEANUT_CROP = new PeanutCropBlock(
			AbstractBlock.Settings.copy(Blocks.WHEAT).registryKey(PEANUT_CROP_BLOCK_KEY));
	public static final Item PEANUT = new BlockItem(
			PEANUT_CROP, new Item.Settings().registryKey(PEANUT_KEY));

	public static final Item PEANUT_BUTTER = new Item(
			new Item.Settings()
					.food(new FoodComponent.Builder()
							.nutrition(6)
							.saturationModifier(0.8f)
							.build())
					.registryKey(PEANUT_BUTTER_KEY)
	);

	public static final Block SUPER_SHELL_TRAP = new SuperShellTrapBlock(
			AbstractBlock.Settings.create().strength(1.5f).nonOpaque().registryKey(SUPER_SHELL_TRAP_BLOCK_KEY));
	public static final Item SUPER_SHELL_TRAP_ITEM = new BlockItem(SUPER_SHELL_TRAP,
			new Item.Settings().registryKey(SUPER_SHELL_TRAP_ITEM_KEY));

	// ===== 4. 方块实体 =====
	public static final BlockEntityType<ShellTrapBlockEntity> SHELL_TRAP_ENTITY = FabricBlockEntityTypeBuilder.create(
			ShellTrapBlockEntity::new, SHELL_TRAP
	).build();

	public static final BlockEntityType<SuperShellTrapBlockEntity> SUPER_SHELL_TRAP_ENTITY = FabricBlockEntityTypeBuilder.create(
			SuperShellTrapBlockEntity::new, SUPER_SHELL_TRAP
	).build();

	// ===== 5. 状态效果注册 =====
	public static final RegistryEntry<StatusEffect> MELANCHOLY_EFFECT = Registry.registerReference(
			Registries.STATUS_EFFECT, id("melancholy"), new MelancholyEffect()
	);
	public static final RegistryEntry<StatusEffect> PYREXIA_EFFECT = Registry.registerReference(
			Registries.STATUS_EFFECT, id("pyrexia"), new PyrexiaEffect()
	);
	public static final RegistryEntry<StatusEffect> PEANUT_FLAVOR_EFFECT = Registry.registerReference(
			Registries.STATUS_EFFECT, id("peanut_flavor"), new SauceEffect()
	);

	// ===== 6. 物品组 =====
	public static final RegistryKey<ItemGroup> CUSTOM_ITEM_GROUP_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, id("main"));
	public static final ItemGroup CUSTOM_ITEM_GROUP = FabricItemGroup.builder()
			.icon(() -> new ItemStack(RAW_SHELL))
			.displayName(Text.translatable("itemGroup.cubei_delight.main"))
			.build();

	@SuppressWarnings({"unused", "deprecation"})
	@Override
	public void onInitialize() {
		LOGGER.info("Cubei Delight 正在初始化...");

		// 1. 注册网络包
		PayloadTypeRegistry.playS2C().register(ShowPhotoPayload.ID, ShowPhotoPayload.CODEC);

		VillagePoolInjector.register();

		addon = DelightAddon.create(MOD_ID);
		addon.build();

		// 2. 注册所有物品
		Registry.register(Registries.ITEM, RAW_SHELL_KEY, RAW_SHELL);
		Registry.register(Registries.ITEM, SHELL_KEY, SHELL);
		Registry.register(Registries.ITEM, SHELL_MEAT_KEY, SHELL_MEAT);
		Registry.register(Registries.ITEM, MELANCHOLY_SHELL_SOUP_KEY, MELANCHOLY_SHELL_SOUP);
		Registry.register(Registries.ITEM, PHOTO_FRAGMENT_KEY, PHOTO_FRAGMENT);
		Registry.register(Registries.ITEM, PHOTO_KEY, PHOTO);
		Registry.register(Registries.ITEM, COMPRESSED_RAW_SHELL_1_KEY, COMPRESSED_RAW_SHELL_1);
		Registry.register(Registries.ITEM, PYREXIA_RAW_SHELL_KEY, PYREXIA_RAW_SHELL);
		Registry.register(Registries.ITEM, SAUCE_RAW_SHELL_KEY, SAUCE_RAW_SHELL);
		Registry.register(Registries.ITEM, CHILI_KEY, CHILI);
		Registry.register(Registries.ITEM, CHILI_SEEDS_KEY, CHILI_SEEDS);
		Registry.register(Registries.BLOCK, CHILI_CROP_BLOCK_KEY, CHILI_CROP);
		Registry.register(Registries.ITEM, SHELL_PICKAXE_KEY, SHELL_PICKAXE);
		Registry.register(Registries.ITEM, SHELL_SWORD_KEY, SHELL_SWORD);
		Registry.register(Registries.ITEM, SAUCE_SHELL_SWORD_KEY, SAUCE_SHELL_SWORD);

		// 3. 注册方块与物品组
		Registry.register(Registries.BLOCK, SHELL_TRAP_BLOCK_KEY, SHELL_TRAP);
		Registry.register(Registries.BLOCK, PEANUT_CROP_BLOCK_KEY, PEANUT_CROP);
		Registry.register(Registries.ITEM, PEANUT_KEY, PEANUT);
		Registry.register(Registries.ITEM, PEANUT_BUTTER_KEY, PEANUT_BUTTER);
		Registry.register(Registries.ITEM, SHELL_TRAP_ITEM_KEY, SHELL_TRAP_ITEM);
		Registry.register(Registries.BLOCK_ENTITY_TYPE, id("shell_trap"), SHELL_TRAP_ENTITY);
		Registry.register(Registries.BLOCK, SUPER_SHELL_TRAP_BLOCK_KEY, SUPER_SHELL_TRAP);
		Registry.register(Registries.ITEM, SUPER_SHELL_TRAP_ITEM_KEY, SUPER_SHELL_TRAP_ITEM);
		Registry.register(Registries.BLOCK_ENTITY_TYPE, id("super_shell_trap"), SUPER_SHELL_TRAP_ENTITY);
		Registry.register(Registries.ITEM_GROUP, CUSTOM_ITEM_GROUP_KEY, CUSTOM_ITEM_GROUP);

		ItemGroupEvents.modifyEntriesEvent(CUSTOM_ITEM_GROUP_KEY).register(itemGroup -> {
			itemGroup.add(RAW_SHELL);
			itemGroup.add(SHELL_TRAP_ITEM);
			itemGroup.add(PEANUT);
			itemGroup.add(PEANUT_BUTTER);
			itemGroup.add(SUPER_SHELL_TRAP_ITEM);
			itemGroup.add(SHELL);
			itemGroup.add(SHELL_MEAT);
			itemGroup.add(MELANCHOLY_SHELL_SOUP);
			itemGroup.add(PHOTO_FRAGMENT);
			itemGroup.add(PHOTO);
			itemGroup.add(COMPRESSED_RAW_SHELL_1);
			itemGroup.add(PYREXIA_RAW_SHELL);
			itemGroup.add(SAUCE_RAW_SHELL);
			itemGroup.add(CHILI);
			itemGroup.add(CHILI_SEEDS);
			itemGroup.add(SHELL_PICKAXE);
			itemGroup.add(SHELL_SWORD);
			itemGroup.add(SAUCE_SHELL_SWORD);
		});

		// 4. 钓鱼战利品表
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (key.getValue().equals(Identifier.of("minecraft", "gameplay/fishing"))) {
				LootPool.Builder poolBuilder = LootPool.builder()
						.rolls(net.minecraft.loot.provider.number.ConstantLootNumberProvider.create(1))
						.conditionally(net.minecraft.loot.condition.RandomChanceLootCondition.builder(0.15f))
						.with(ItemEntry.builder(RAW_SHELL).weight(10));
				tableBuilder.pool(poolBuilder);
			}
		});

		// 5. 攻击事件：忧郁暴击 + 受击粒子 + 红温附加
		AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
			if (world.isClient()) return ActionResult.PASS;
			if (!(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

			// 忧郁暴击
			if (player.hasStatusEffect(MELANCHOLY_EFFECT)) {
				if (player.getRandom().nextFloat() < 0.10f) {
					float extra = (float) player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * 0.5f;
					target.damage(serverWorld, world.getDamageSources().playerAttack(player), extra);
				}
			}

			// 受击水滴粒子
			if (target instanceof PlayerEntity victim && victim.hasStatusEffect(MELANCHOLY_EFFECT)) {
				serverWorld.spawnParticles(
						ParticleTypes.FALLING_DRIPSTONE_WATER,
						victim.getX(), victim.getBodyY(0.5), victim.getZ(),
						8, 0.3, 0.3, 0.3, 0.0
				);
			}

			// 粗贝剑攻击附带红温
			if (player.getStackInHand(hand).isOf(SHELL_SWORD)) {
				if (target instanceof LivingEntity livingTarget) {
					livingTarget.addStatusEffect(new StatusEffectInstance(PYREXIA_EFFECT, 160, 0), player);
					spreadPyrexiaToNearbyPlayers(serverWorld, player, livingTarget, 160);
				}
			}

			// 酱香粗贝剑攻击附带花生味
			if (player.getStackInHand(hand).isOf(SAUCE_SHELL_SWORD)) {
				if (target instanceof LivingEntity livingTarget) {
					livingTarget.addStatusEffect(new StatusEffectInstance(PEANUT_FLAVOR_EFFECT, 160, 0), player);
				}
			}

			return ActionResult.PASS;
		});

		// 6. 红温易伤（受伤 +50%）——保留攻击者，防止击杀不计入玩家
		final java.util.Set<LivingEntity> processingPyrexia = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity.hasStatusEffect(PYREXIA_EFFECT) && source.getAttacker() != null) {
				if (processingPyrexia.contains(entity)) {
					return true; // 防止递归
				}
				if (!(entity.getEntityWorld() instanceof ServerWorld serverWorld)) {
					return true;
				}

				processingPyrexia.add(entity);
				try {
					DamageSource extraSource;
					if (source.getAttacker() instanceof PlayerEntity playerAttacker) {
						extraSource = serverWorld.getDamageSources().playerAttack(playerAttacker);
					} else if (source.getAttacker() instanceof LivingEntity livingAttacker) {
						extraSource = serverWorld.getDamageSources().mobAttack(livingAttacker);
					} else {
						extraSource = entity.getDamageSources().magic();
					}
					entity.damage(serverWorld, extraSource, amount * 0.5f);
				} finally {
					processingPyrexia.remove(entity);
				}
			}
			return true;
		});

		// 7. 红温死亡爆炸——连锁击杀也归属原攻击者
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (entity.hasStatusEffect(PYREXIA_EFFECT)) {
				if (!(entity.getEntityWorld() instanceof ServerWorld serverWorld)) return;

				float explosionRadius = 2.0f;
				float explosionDamage = 10.0f;
				Entity attacker = damageSource.getAttacker();

				Box area = entity.getBoundingBox().expand(explosionRadius);
				List<LivingEntity> nearbyEntities = serverWorld.getEntitiesByClass(
						LivingEntity.class, area,
						e -> e != entity
								&& e != attacker
								&& e.isAlive()
								&& !e.isSpectator()
				);

				for (LivingEntity nearby : nearbyEntities) {
					DamageSource explodeSource;
					if (attacker instanceof PlayerEntity playerAttacker) {
						explodeSource = serverWorld.getDamageSources().playerAttack(playerAttacker);
					} else if (attacker instanceof LivingEntity livingAttacker) {
						explodeSource = serverWorld.getDamageSources().mobAttack(livingAttacker);
					} else {
						explodeSource = serverWorld.getDamageSources().explosion(entity, null);
					}
					nearby.damage(serverWorld, explodeSource, explosionDamage);
					if (nearby.isAlive()) {
						nearby.addStatusEffect(new StatusEffectInstance(PYREXIA_EFFECT, 160, 0));
					}
				}

				serverWorld.spawnParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getBodyY(0.5), entity.getZ(), 3, 0.5, 0.5, 0.5, 0.0);
				serverWorld.spawnParticles(ParticleTypes.FLAME, entity.getX(), entity.getBodyY(0.5), entity.getZ(), 20, 1.0, 1.0, 1.0, 0.1);
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	/**
	 * 红温剑命中时，让攻击者附近的其余玩家也染上红温（不包括攻击者和被直接命中的目标）。
	 */
	private static void spreadPyrexiaToNearbyPlayers(ServerWorld world, PlayerEntity attacker,
			LivingEntity hitTarget, int duration) {
		Box area = attacker.getBoundingBox().expand(8.0);
		List<PlayerEntity> nearbyPlayers = world.getEntitiesByClass(
				PlayerEntity.class, area,
				other -> other != attacker
						&& other != hitTarget
						&& other.isAlive()
						&& !other.isSpectator()
		);
		for (PlayerEntity nearby : nearbyPlayers) {
			nearby.addStatusEffect(new StatusEffectInstance(PYREXIA_EFFECT, duration, 0), attacker);
		}
	}

	// 红温粗贝镐挖掘熔炼用：判断方块是否为矿石类（含各原版矿石标签、远古残骸与 c:ores 约定标签）
	public static boolean isOreBlock(BlockState state) {
		if (state.isIn(BlockTags.IRON_ORES) || state.isIn(BlockTags.GOLD_ORES)
				|| state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.REDSTONE_ORES)
				|| state.isIn(BlockTags.LAPIS_ORES) || state.isIn(BlockTags.COAL_ORES)
				|| state.isIn(BlockTags.EMERALD_ORES) || state.isIn(BlockTags.COPPER_ORES)
				|| state.isOf(Blocks.ANCIENT_DEBRIS) || state.isOf(Blocks.NETHER_GOLD_ORE)
				|| state.isOf(Blocks.NETHER_QUARTZ_ORE)) {
			return true;
		}
		return state.isIn(TagKey.of(RegistryKeys.BLOCK, Identifier.of("c", "ores")));
	}
}
