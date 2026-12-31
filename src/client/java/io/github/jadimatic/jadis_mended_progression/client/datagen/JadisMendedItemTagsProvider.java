package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class JadisMendedItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
	public JadisMendedItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		super(output, registryLookupFuture);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		//region Item Tag References
		//This is necessary for the use of these tags in other tags, or else they will fail to generate.
		builder(BlockItemTags.LANTERNS.item());
		builder(BlockItemTags.LEAVES.item());
		//endregion

		builder(JadisMendedTags.Items.LANTERNS).addTag(BlockItemTags.LANTERNS.item());//Adds #minecraft:lanterns to the #jadis_mended_progression:lanterns tag.

		builder(JadisMendedTags.Items.THREADS).add(JadisMendedItems.getResourceKey(Items.STRING));
		builder(JadisMendedTags.Items.FLINTS).add(JadisMendedItems.getResourceKey(Items.FLINT));
		builder(JadisMendedTags.Items.CARBON_SOURCES)
			.add(JadisMendedItems.getResourceKey(Items.CHARCOAL))
			.add(JadisMendedItems.getResourceKey(Items.COAL));
		builder(JadisMendedTags.Items.BRONZE_INGOTS).add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_INGOT));
		builder(JadisMendedTags.Items.REPAIRS_BRONZE_GEAR).addTag(JadisMendedTags.Items.BRONZE_INGOTS);
		builder(JadisMendedTags.Items.REPAIRS_THREADED_GEAR).addTag(JadisMendedTags.Items.THREADS);
		builder(JadisMendedTags.Items.REPAIRS_FLINT_GEAR).addTag(JadisMendedTags.Items.FLINTS);

		builder(ItemTags.PICKAXES)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_PICKAXE));
		builder(ItemTags.SHOVELS)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_SHOVEL));
		builder(ItemTags.HOES)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_HOE));
		builder(ItemTags.AXES)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_AXE));
		builder(ItemTags.SWORDS)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_SWORD));
		builder(ItemTags.SPEARS)
			.add(JadisMendedItems.getResourceKey(JadisMendedItems.BRONZE_SPEAR));

		builder(ItemTags.HORSE_TEMPT_ITEMS)//Specifies what tag to register the items to.
			.add(ItemIds.SUGAR)
			.add(ItemIds.APPLE)
			.add(BlockItemIds.CARROT_CROP);//For some reason the block and item share the same id, so this is fine.

		builder(ItemTags.HORSE_FOOD)//Specifies what tag to register the items to.
			.add(ItemIds.BEETROOT);//Mojang probably just forgot to add this when they added the crop to the game.

		builder(JadisMendedTags.Items.BREAKABLE_ITEMS)
			.add(ItemIds.WARPED_FUNGUS_ON_A_STICK)
			.add(ItemIds.CARROT_ON_A_STICK);

		builder(JadisMendedTags.Items.SHEARS)
			.add(ItemIds.SHEARS);//Iron Shears.


		builder(JadisMendedTags.Items.WOODEN_TOOLS)
			.add(ItemIds.WOODEN_PICKAXE)
			.add(ItemIds.WOODEN_SHOVEL)
			.add(ItemIds.WOODEN_HOE)
			.add(ItemIds.WOODEN_AXE)
			.add(ItemIds.WOODEN_SWORD)
			.add(ItemIds.WOODEN_SPEAR);

		builder(JadisMendedTags.Items.LIGHTWEIGHT_REPAIRABLES)
			.add(ItemIds.BOW)
			.add(ItemIds.CROSSBOW)
			.add(ItemIds.FISHING_ROD)
			.addTag(JadisMendedTags.Items.WOODEN_TOOLS);

		builder(JadisMendedTags.Items.PLANT_FIBERS)
			.addTag(ItemTags.LEAVES)
			.add(BlockItemIds.VINE)
			.add(BlockItemIds.SHORT_GRASS)
			.add(BlockItemIds.TALL_GRASS)
			.add(BlockItemIds.BUSH)
			.add(BlockItemIds.FIREFLY_BUSH)
			.add(BlockItemIds.SMALL_DRIPLEAF)
			.add(BlockItemIds.BIG_DRIPLEAF)
			.add(BlockItemIds.AZALEA)
			.add(BlockItemIds.FLOWERING_AZALEA)
			.add(BlockItemIds.SEAGRASS);
	}
}
