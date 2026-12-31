package io.github.jadimatic.jadis_mended_progression;

import eu.midnightdust.lib.config.MidnightConfig;
import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlockEntities;
import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.events.CubbyShiftClickEvent;
import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import io.github.jadimatic.jadis_mended_progression.item.component.JadisMendedDataComponents;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import io.github.jadimatic.jadis_mended_progression.worldgen.gen.JadisMendedWorldGeneration;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.advancement.v1.AdvancementEvents;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.resources.Identifier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance;

public class JadisMendedProgression implements ModInitializer {
	public static final String MOD_ID = "jadis_mended_progression";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static double elytraMaxSpeed = 1.35F;//The maximum speed the player should be able to fly.

	public static boolean shouldBreak(ItemStack stack){
		return stack.is(JadisMendedTags.Items.BREAKABLE_ITEMS);
		//return !stack.is(JadisMendedTags.Items.BROKEN_BLACKLIST) && stack.getDamageValue() > 0 && stack.getDamageValue() >= stack.getMaxDamage() - (stack.getComponents().has(DataComponents.GLIDER) ? 1 : 0/*If the item is a glider return 1, if not return 0. this will tell isBroken that the item is 1 damage away from breaking if the item is a glider.*/);
	}

	private LootTable fishLootTable (ItemLike fishItem, ItemLike skeletalItem, ResourceKey<LootTable> key, HolderLookup.Provider holder){
		LootPool.Builder pool = LootPool.lootPool()// Create a new loot pool that will hold the bone.
			.add(LootItem.lootTableItem(fishItem)//Add the fish as an item...
				.when(LootItemEntityPropertyCondition.hasProperties(
						LootContext.EntityTarget.ATTACKER,
						EntityPredicate.Builder.entity().equipment(
							EntityEquipmentPredicate.Builder.equipment().mainhand(
								ItemPredicate.Builder.item().of(
									holder.lookupOrThrow(Registries.ITEM),
									ItemTags.SPEARS// When the weapon is a spear...
								)
							)
						)
					).and(randomChance(0.25f))// And this roll succeeds.(~1 in every 4 fish.)
				)
				.otherwise(LootItem.lootTableItem(skeletalItem)));// Otherwise, always drop a bone.
		return LootTable.lootTable().withPool(pool).build();// Create a new loot table with the loot pool.
	}

	private LootTable spiderLootTable (ItemLike eyeItem, ItemLike silkItem, ResourceKey<LootTable> key, HolderLookup.Provider holder){
		LootPool.Builder eyePool = LootPool.lootPool()// Create a loot pool to hold the spider eyes.
			.setRolls(ContextIntProviders.exactly(1))
			.add(
				LootItem.lootTableItem(eyeItem)
					.apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4)))
					.apply(EnchantedCountIncreaseFunction.lootingMultiplier(holder.lookupOrThrow(Registries.ENCHANTMENT), ContextFloatProviders.between(0.0F, 1.0F)))
			)
			.when(LootItemKilledByPlayerCondition.killedByPlayer());

		LootPool.Builder stringPool = LootPool.lootPool()// Create a loot pool to hold the string.
			.setRolls(ContextIntProviders.exactly(1))
			.add(
				LootItem.lootTableItem(silkItem)
					.apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 6)))
					.apply(EnchantedCountIncreaseFunction.lootingMultiplier(holder.lookupOrThrow(Registries.ENCHANTMENT), ContextFloatProviders.between(0.0F, 1.0F)))
			);

		return LootTable.lootTable().withPool(eyePool).withPool(stringPool).build();// Create a new loot table with the loot pool.
	}

	///This is a helper method for a reusable food poisoning effect.<br>
	///NOTE: The player has a bonus reserve of ??? invisible food pips.
	public MobEffectInstance FOOD_POISONING(int halfPipsConsumed){ return new MobEffectInstance(MobEffects.HUNGER, 60 * halfPipsConsumed, 12, false, true); }

	//context.modify(Items.SALMON, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
	//				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0, false, false), 0.3F)
	//			).build()));

	@Override
	public void onInitialize() {
		LOGGER.info("Progression Mending Initialized.");
		JadisMendedItems.registerMendedItems();
		JadisMendedBlocks.registerMendedBlocks();
		JadisMendedBlockEntities.registerMendedBlockEntities();
		JadisMendedDataComponents.registerMendedDataComponents();
		JadisMendedWorldGeneration.generateMendedWorldGen();
		CubbyShiftClickEvent.register();
		MidnightConfig.init(MOD_ID, JadisMendedProgressionConfig.class);


		DefaultItemComponentEvents.MODIFY.register(context -> {
			/*context.modify(Items.WOODEN_PICKAXE, builder -> builder //This is example code for how to make a tool unbreakable.
				.set(DataComponents.MAX_DAMAGE, 0)//This is the tool's durability
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.STONE.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 2.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);*/




			context.modify(Items.WOODEN_SHOVEL, builder -> builder
				.set(DataComponents.MAX_DAMAGE, 424)//This is the tool's durability.
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.WOOD.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), 2.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);

			context.modify(Items.COPPER_PICKAXE, builder -> builder
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.COPPER.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 5.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);

			context.modify(Items.GOLDEN_PICKAXE, builder -> builder
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.GOLD.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 9.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);

			context.modify(Items.IRON_PICKAXE, builder -> builder
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.IRON.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 8.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);

			context.modify(Items.NETHERITE_PICKAXE, builder -> builder
				.set(DataComponents.TOOL,
					new Tool(
						List.of(
							Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.NETHERITE.incorrectBlocksForDrops())),
							Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 11.0f)
						),
						1.0F,//NO TOUCHY THIS, IT ONLY EXISTS FOR THE METHOD TO FUNCTION!!!
						1,//How much durability is lost per block mined.
						true//Whether the tool can destroy blocks in creative, this is pretty much redundant, but still needs to exist.
					))
			);

			context.modify(Items.SHEARS, builder -> builder
				.set(DataComponents.MAX_DAMAGE, 424)//This is the tool's durability.
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(ItemTags.IRON_TOOL_MATERIALS)))//The vanilla tag used here is what determines the repair material, Mojang just named it weirdly.
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);

			context.modify(Items.FISHING_ROD, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_THREADED_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.BOW, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_THREADED_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.CROSSBOW, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_THREADED_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.STONE_PICKAXE, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.STONE_SHOVEL, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);

			context.modify(Items.STONE_HOE, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);

			context.modify(Items.STONE_AXE, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.STONE_SWORD, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);

			context.modify(Items.STONE_SPEAR, builder -> builder
				.set(DataComponents.REPAIRABLE, new Repairable(BuiltInRegistries.ITEM.getOrThrow(JadisMendedTags.Items.REPAIRS_FLINT_GEAR)))
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);



			FlammableBlockRegistry.getDefaultInstance().add(JadisMendedBlocks.CHARCOAL_BLOCK, 5, 5);


			/*context.modify(Items.STONE_PICKAXE, builder -> builder.set(DataComponents.TOOL,
				new Tool(
					List.of(
						Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(ToolMaterial.STONE.incorrectBlocksForDrops())),
						Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 4.0f)
					),
					1.0F,
					1,
					true
				)));*/

			context.modify(Items.ELYTRA, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);
			context.modify(Items.WOODEN_PICKAXE, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);
			context.modify(Items.COPPER_PICKAXE, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 0.50f)
			);

			context.modify(Items.WOODEN_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.STONE_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.GOLDEN_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.COPPER_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.DIAMOND_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.IRON_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);
			context.modify(Items.NETHERITE_SHOVEL, builder -> builder
				.set(JadisMendedDataComponents.REPAIR_AMOUNT, 1f)
			);


			//region Food Effects
			context.modify(Items.CARROT, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Gives fifteen seconds of night vision.
				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false), 0.75F)//NOTE: Duration is in ticks, not seconds.
			).build()));
			context.modify(Items.SWEET_BERRIES, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Gives fifteen seconds of haste and speed.
				new ApplyStatusEffectsConsumeEffect(List.of(
					new MobEffectInstance(MobEffects.HASTE, 300, 0, false, false),
					new MobEffectInstance(MobEffects.SPEED, 300, 0, false, false)
				), 0.80F)//Roughly every one in five berries will fail.
			).build()));
			context.modify(Items.COOKIE, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Gives thirty seconds of haste and speed.
				new ApplyStatusEffectsConsumeEffect(List.of(
					new MobEffectInstance(MobEffects.HASTE, 600, 0, false, false),
					new MobEffectInstance(MobEffects.SPEED, 600, 0, false, false)
				), 0.90F)//Roughly every one in ten cookies will fail.
			).build()));




			context.modify(Items.GLOW_BERRIES, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Gives fifteen seconds of the glowing effect.
				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false), 0.90F)
			).build()));
			context.modify(Items.BEETROOT, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Regenerates half a heart over three seconds.
				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false))
			).build()));
			context.modify(Items.BEETROOT_SOUP, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Regenerates three hearts over fifteen seconds.
				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 0, false, false))
			).build()));
			context.modify(Items.POTATO, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Regenerates three hearts over fifteen seconds.
				new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 0, false, false))
			).build()));
			context.modify(Items.PORKCHOP, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.3F)
			).build()));
			context.modify(Items.BEEF, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.3F)
			).build()));
			context.modify(Items.RABBIT, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.3F)
			).build()));
			context.modify(Items.COD, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.3F)
			).build()));
			context.modify(Items.SALMON, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.3F)
			).build()));
			context.modify(Items.ROTTEN_FLESH, builder -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().onConsume(//Risks the same hunger effect as raw chicken.
				new ApplyStatusEffectsConsumeEffect(FOOD_POISONING(6), 0.8F)
			).build()));
			//endregion


		});


		//region Creeper Spawn Weights
		Predicate<BiomeSelectionContext> creeperColdOceanBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.COLD_OCEAN);
		Predicate<BiomeSelectionContext> creeperDeepColdOceanBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.DEEP_COLD_OCEAN);
		Predicate<BiomeSelectionContext> creeperDeepFrozenOceanBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.DEEP_FROZEN_OCEAN);
		Predicate<BiomeSelectionContext> creeperFrozenOceanBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.FROZEN_OCEAN);
		Predicate<BiomeSelectionContext> creeperFrozenRiverBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.FROZEN_RIVER);
		Predicate<BiomeSelectionContext> creeperFrozenPeaksBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.FROZEN_PEAKS);
		Predicate<BiomeSelectionContext> creeperIceSpikesBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.ICE_SPIKES);
		Predicate<BiomeSelectionContext> creeperSnowyBeachBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.SNOWY_BEACH);
		Predicate<BiomeSelectionContext> creeperSnowyPlainsBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.SNOWY_PLAINS);
		Predicate<BiomeSelectionContext> creeperSnowyTaigaBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.SNOWY_TAIGA);
		Predicate<BiomeSelectionContext> creeperSnowySlopesBiomePredicate = (
			biomeSelectionContext) -> biomeSelectionContext.getBiomeKey().equals(Biomes.SNOWY_SLOPES);



		Consumer<BiomeModificationContext> reduceCreeperSpawnWeight = (biomeModificationContext) -> {
			MobSpawnSettings.SpawnerData creeperSpawnerData = null;
			for(Weighted<MobSpawnSettings.SpawnerData> spawnData : biomeModificationContext.getMobSpawnSettings().getMobs(MobCategory.MONSTER)){
				if (spawnData.value().type().equals(EntityTypes.CREEPER)){//If the selected SpawnerData is of a creeper...
					creeperSpawnerData = spawnData.value();//Store that SpawnerData in creeperSpawnerData...
					break;//Then break out of the for loop.
				}
			}
			if(creeperSpawnerData != null){//If the SpawnerData is not null...
				biomeModificationContext.getMobSpawnSettings().removeSpawns((mobCategory, spawnerData) -> spawnerData.type().equals(EntityTypes.CREEPER));//Remove creeper spawns
				biomeModificationContext.getMobSpawnSettings().addSpawn(EntityTypes.CREEPER, 50, creeperSpawnerData.count());//Add creeper spawns back with double the original weight, so they spawn much more frequently.
				// You can find the original weights in "BiomeDefaultFeatures.java".
			}
		};

		BiomeModifications.create(Identifier.fromNamespaceAndPath(JadisMendedProgression.MOD_ID, "creeper_biome_weights_reduction"))
			.add(ModificationPhase.REPLACEMENTS, creeperColdOceanBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperDeepColdOceanBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperDeepFrozenOceanBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperFrozenOceanBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperFrozenRiverBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperFrozenPeaksBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperIceSpikesBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperSnowyBeachBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperSnowyPlainsBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperSnowyTaigaBiomePredicate, reduceCreeperSpawnWeight)
			.add(ModificationPhase.REPLACEMENTS, creeperSnowySlopesBiomePredicate, reduceCreeperSpawnWeight);
		//endregion


		//region Modified Block Tables
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			// If the loot table is not overridden by a user...
			if(source.isBuiltin()){
				int plantFiberDropSize = 1;
				float dropPlantFiberChance = 0.125F;//Same odds as short and tall grass.

				// If the loot table is for a chiseled bookshelf
				if (Blocks.CHISELED_BOOKSHELF.getLootTable().orElseThrow().equals(key)) {
					// Create a new loot pool that will hold the bookshelf.
					LootPool.Builder pool = LootPool.lootPool()
						// Add the bookshelf...
						.add(LootItem.lootTableItem(Items.CHISELED_BOOKSHELF));
					// Add the loot pool to the loot table
					tableBuilder.withPool(pool);
				}


				//region Plant Fiber Drops
				ArrayList<Block> plantFiberBlockList = new ArrayList<>();
				plantFiberBlockList.add(Blocks.OAK_LEAVES);
				plantFiberBlockList.add(Blocks.SPRUCE_LEAVES);
				plantFiberBlockList.add(Blocks.BIRCH_LEAVES);
				plantFiberBlockList.add(Blocks.JUNGLE_LEAVES);
				plantFiberBlockList.add(Blocks.ACACIA_LEAVES);
				plantFiberBlockList.add(Blocks.DARK_OAK_LEAVES);
				plantFiberBlockList.add(Blocks.MANGROVE_LEAVES);
				plantFiberBlockList.add(Blocks.AZALEA_LEAVES);
				plantFiberBlockList.add(Blocks.FLOWERING_AZALEA_LEAVES);
				plantFiberBlockList.add(Blocks.SEAGRASS);
				plantFiberBlockList.add(Blocks.TALL_SEAGRASS);
				for (Block blocks : plantFiberBlockList) {
					Item blockItem = blocks.asItem();
					if(blocks.equals(Blocks.TALL_SEAGRASS)){plantFiberDropSize = 2; blockItem = Blocks.SEAGRASS.asItem();}
					if (blocks.getLootTable().orElseThrow().equals(key)) {
						// Create a new loot pool that will hold the item.
						LootPool.Builder pool = LootPool.lootPool()
							// Add the item...
							.add(LootItem.lootTableItem(blockItem).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(plantFiberDropSize)))
								.when(randomChance(dropPlantFiberChance)// If this roll succeeds...
								)).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), JadisMendedTags.Items.SHEARS)).invert());// And the tool is anything besides shears.
						// Add the loot pool to the loot table
						tableBuilder.withPool(pool);
					}
				}
				//endregion

				// If the loot table is for seagrass
				/*if (Blocks.SEAGRASS.getLootTable().orElseThrow().equals(key)) {
					// Create a new loot pool that will hold the seagrass.
					LootPool.Builder pool = LootPool.lootPool()
						// Add the seagrass...
						.add(LootItem.lootTableItem(Items.SEAGRASS)
							.when(randomChance(dropPlantFiberChance)// If this roll succeeds...
							)).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), JadisMendedTags.Items.SHEARS)).invert());// And the tool is anything besides shears.
					// Add the loot pool to the loot table
					tableBuilder.withPool(pool);
				}*/


			}
		});

		LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
			int grassDropSize = 0;
			int rawCopperDropSize = 0;
			int bronzeChargeDropSize = 0;
			float dropBronzeChargeChance = 0.125F;//Same odds as short and tall grass.
			boolean replaceWheatSeeds = false;

			//We need to figure out how to use RNG here, we forgor.
			/*boolean modifyCopperDrops =  ContextFloatProviders.exactly(dropBronzeChargeChance);

			if(holder.is(Blocks.COPPER_ORE.getLootTable().orElseThrow()) && drops.removeIf(stack -> stack.is(Items.RAW_COPPER))){
				drops.add(new ItemStack(Items.RAW_COPPER, rawCopperDropSize));
			}*/

			// Replace the wheat seeds dropped by short grass with making it drop itself.
			if (holder.is(Blocks.SHORT_GRASS.getLootTable().orElseThrow())) { replaceWheatSeeds = true; grassDropSize = 1; }
			if (holder.is(Blocks.TALL_GRASS.getLootTable().orElseThrow())){ replaceWheatSeeds = true; grassDropSize = 2; }
			if (replaceWheatSeeds && drops.removeIf(stack -> stack.is(Items.WHEAT_SEEDS))) {//If the drop ItemStack is wheat seeds and the block is either short or tall grass...
				drops.add(new ItemStack(Items.SHORT_GRASS, grassDropSize));//Replace it with an ItemStack of short grass with the appropriate count.
			}
		});

		//endregion


		AdvancementEvents.REPLACE.register((identifier, advancement, advancementSource, provider) ->{

			//return


			return null;
		});


		/*Data for the wither skeleton loot table.
		this.add(
			EntityTypes.WITHER_SKELETON,
			LootTable.lootTable()
				.withPool(
					LootPool.lootPool()
						.setRolls(ContextIntProviders.exactly(1))
						.add(
							LootItem.lootTableItem(Items.COAL)
								.apply(SetItemCountFunction.setCount(ContextIntProviders.between(-1, 1)))
								.apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F)))
						)
				)
				.withPool(
					LootPool.lootPool()
						.setRolls(ContextIntProviders.exactly(1))
						.add(
							LootItem.lootTableItem(Items.BONE)
								.apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2)))
								.apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F)))
						)
				)
				.withPool(
					LootPool.lootPool()
						.setRolls(ContextIntProviders.exactly(1))
						.add(LootItem.lootTableItem(Blocks.WITHER_SKELETON_SKULL))
						.when(LootItemKilledByPlayerCondition.killedByPlayer())
						.when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.enchantments, 0.025F, 0.01F))
				)
		);
		*/




		LootTableEvents.REPLACE.register((key, original, source, holder) -> {
			// If the loot table is for an <EntityType>, and it is not overridden by a user...
			if (source.isBuiltin()){// Check that the source is a vanilla loot table...
				//region Fish Loot Tables
				if (EntityTypes.COD.getDefaultLootTable().orElseThrow().equals(key)) {// And if the entity is a cod, then drop the appropriate loot.
					return fishLootTable(Items.COD, Items.BONE, key, holder);
				}
				if (EntityTypes.SALMON.getDefaultLootTable().orElseThrow().equals(key)) {// And if the entity is a cod, then drop the appropriate loot.
					return fishLootTable(Items.SALMON, Items.BONE, key, holder);
				}
				if (EntityTypes.TROPICAL_FISH.getDefaultLootTable().orElseThrow().equals(key)) {// And if the entity is a cod, then drop the appropriate loot.
					return fishLootTable(Items.TROPICAL_FISH, Items.BONE, key, holder);
				}
				if (EntityTypes.PUFFERFISH.getDefaultLootTable().orElseThrow().equals(key)) {// And if the entity is a cod, then drop the appropriate loot.
					return fishLootTable(Items.PUFFERFISH, Items.PUFFERFISH, key, holder);//Pufferfish have more sturdy bodies so the body survives more easily.
				}
				//endregion

				//region Spider Loot Tables
				if (EntityTypes.SPIDER.getDefaultLootTable().orElseThrow().equals(key) || EntityTypes.CAVE_SPIDER.getDefaultLootTable().orElseThrow().equals(key)) {// If the entity is either a cave or normal spider.
					return spiderLootTable(Items.SPIDER_EYE, Items.STRING, key, holder);
				}
				//endregion


				if (EntityTypes.WITHER_SKELETON.getDefaultLootTable().orElseThrow().equals(key)) {
					// Create a new loot pool that will hold the charcoal.
					LootPool.Builder pool = LootPool.lootPool()
						// Add the charcoal...
						.add(LootItem.lootTableItem(Items.CHARCOAL));
					// Create a new loot table with the loot pool
					return LootTable.lootTable().withPool(pool).build();
				}


			}
			return null;
		});



	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
