package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedBlockItemIds;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockItemIds;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class JadisMendedBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public JadisMendedBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {

		builder(BlockTags.MINEABLE_WITH_PICKAXE)
			.add(JadisMendedBlockItemIds.CHISELED_IRON.block())
			.add(JadisMendedBlockItemIds.CHARCOAL_BLOCK.block())
			.add(JadisMendedBlockItemIds.TIN_ORE.block())
			.add(JadisMendedBlockItemIds.CUT_IRON.block())
			.add(JadisMendedBlockItemIds.CUT_IRON_STAIRS.block())
			.add(JadisMendedBlockItemIds.CUT_IRON_SLAB.block());

		builder(BlockTags.INFINIBURN_OVERWORLD)//Makes blocks burn forever.
			.add(BlockItemIds.SULFUR.block())
			.add(BlockItemIds.POTENT_SULFUR.block())
			.add(BlockItemIds.SULFUR_STAIRS.block())
			.add(BlockItemIds.SULFUR_SLAB.block());

		builder(BlockTags.NEEDS_STONE_TOOL)
			.add(JadisMendedBlockItemIds.CHARCOAL_BLOCK.block())
			.add(JadisMendedBlockItemIds.TIN_ORE.block());

		builder(JadisMendedTags.Blocks.NEEDS_BRONZE_TOOL)
			.add(BlockItemIds.IRON_ORE.block())
			.add(BlockItemIds.RAW_IRON_BLOCK.block())
			.add(BlockItemIds.IRON_BLOCK.block())
			.add(JadisMendedBlockItemIds.CUT_IRON.block())
			.add(JadisMendedBlockItemIds.CUT_IRON_STAIRS.block())
			.add(JadisMendedBlockItemIds.CUT_IRON_SLAB.block())
			.add(JadisMendedBlockItemIds.CHISELED_IRON.block());

		builder(JadisMendedTags.Blocks.NEEDS_STEEL_TOOL)
			.add(BlockItemIds.ANCIENT_DEBRIS)
			.add(BlockItemIds.NETHERITE_BLOCK);

		//builder(BlockTags.INCORRECT_FOR_WOODEN_TOOL).addTag(JadisMendedTags.Blocks.NEEDS_BRONZE_TOOL);//Should make wooden tools invalid for blocks in the NEEDS_BRONZE_TOOL tag.
		builder(BlockTags.INCORRECT_FOR_STONE_TOOL).addTag(JadisMendedTags.Blocks.NEEDS_BRONZE_TOOL);//Should make stone tools invalid for blocks in the NEEDS_BRONZE_TOOL tag.
		builder(BlockTags.INCORRECT_FOR_COPPER_TOOL).addTag(JadisMendedTags.Blocks.NEEDS_BRONZE_TOOL);//Should make copper tools invalid for blocks in the NEEDS_BRONZE_TOOL tag.
		builder(BlockTags.INCORRECT_FOR_DIAMOND_TOOL).addTag(JadisMendedTags.Blocks.NEEDS_STEEL_TOOL);

		//builder(BlockTags.NEEDS_STONE_TOOL)


		builder(JadisMendedTags.Blocks.VALID_FOR_CREEPER_SPAWN)
			.add(BlockItemIds.TUFF.block())
			.add(BlockItemIds.STONE.block())
			.add(BlockItemIds.GRAVEL.block())
			.add(BlockItemIds.SUSPICIOUS_GRAVEL.block())
			.add(BlockItemIds.COBBLESTONE.block())
			.add(BlockItemIds.MOSSY_COBBLESTONE.block())
			.add(BlockItemIds.CRACKED_STONE_BRICKS.block())
			.add(BlockItemIds.DEEPSLATE.block())
			.add(BlockItemIds.COBBLED_DEEPSLATE.block())
			.add(BlockItemIds.CRACKED_DEEPSLATE_BRICKS.block())
			.add(BlockItemIds.CRACKED_DEEPSLATE_TILES.block())
			.add(BlockItemIds.INFESTED_STONE.block())
			.add(BlockItemIds.INFESTED_COBBLESTONE.block())
			.add(BlockItemIds.INFESTED_CRACKED_STONE_BRICKS.block())
			.add(BlockItemIds.INFESTED_DEEPSLATE.block())
			.add(BlockItemIds.COARSE_DIRT.block());


        builder(BlockTags.SUPPORTS_CROPS)
			.add(BlockItemIds.FARMLAND.block())
			.add(BlockItemIds.GRASS_BLOCK.block());
        builder(BlockTags.GROWS_CROPS)
			.add(BlockItemIds.FARMLAND.block())
			.add(BlockItemIds.GRASS_BLOCK.block());

		builder(BlockTags.STAIRS).add(JadisMendedBlockItemIds.CUT_IRON_STAIRS);
		builder(BlockTags.SLABS).add(JadisMendedBlockItemIds.CUT_IRON_SLAB);

		builder(BlockItemTags.LEAVES.block());//Adds a reference to #minecraft:leaves(without this it fails to add this tag to #minecraft:climbable).
		builder(JadisMendedTags.Blocks.CLIMBABLE_LEAVES).addTag(BlockTags.LEAVES);
		builder(BlockTags.CLIMBABLE).addTag(JadisMendedTags.Blocks.CLIMBABLE_LEAVES);
    }
}
