package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedBlockItemIds;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class JadisMendedRecipeProvider extends FabricRecipeProvider {
    public JadisMendedRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull BootstrapContext<Recipe<?>> recipes, @NonNull BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                HolderLookup.RegistryLookup<Item> itemLookup = registries.lookupOrThrow(Registries.ITEM);


				List<ItemLike> TIN_SMELTABLES = List.of(JadisMendedItems.RAW_TIN, JadisMendedBlocks.TIN_ORE);
				oreSmelting(TIN_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, JadisMendedItems.TIN_INGOT, 0f, 200, "tin");
				oreBlasting(TIN_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, JadisMendedItems.TIN_INGOT, 0f, 200, "tin");

				List<ItemLike> BRONZE_SMELTABLES = List.of(JadisMendedItems.BRONZE_CHARGE);
				oreSmelting(BRONZE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, JadisMendedItems.BRONZE_INGOT, 0f, 200, "bronze");
				oreBlasting(BRONZE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, JadisMendedItems.BRONZE_INGOT, 0f, 200, "bronze");



				/*
                shapeless(RecipeCategory.MISC, Items.FLINT) // You can also specify an int to produce more than one
                        .requires(Items.FLINT) // You can also specify an int to require more than one, or a tag to accept multiple things
                        // Create an advancement that gives you the recipe
                        .unlockedBy(getHasName(Items.FLINT), has(Items.FLINT))
                        .save(output, "flint_from_flint");//This is just a silly test recipe.

                shaped(RecipeCategory.MISC, Items.FLINT)
                        .pattern("CC")
                        .pattern("CC")
                        .define('C', Items.COBBLESTONE)
                        .unlockedBy(getHasName(Items.FLINT), has(Items.FLINT))
                        .save(output, "flint_from_cobblestone");//This is to test alternate recipes for the same item in the recipe book.
				*/


				shapeless(RecipeCategory.MISC, Items.STICK, 7)
					.requires(Items.LADDER)
					.unlockedBy(getHasName(Items.LADDER), has(Items.LADDER))
					.save(output, "sticks_from_ladder");

				shapeless(RecipeCategory.MISC, JadisMendedItems.BRONZE_CHARGE)//Change this to bronze charge.
					.requires(JadisMendedItems.TIN_INGOT)
					.requires(Items.COPPER_INGOT, 3)
					.unlockedBy(getHasName(JadisMendedItems.TIN_INGOT), has(JadisMendedItems.TIN_INGOT))
					.unlockedBy(getHasName(JadisMendedItems.BRONZE_CHARGE), has(JadisMendedItems.BRONZE_CHARGE))
					.unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
					.save(output);

				shapeless(RecipeCategory.MISC, Items.DYE.green(), 2)
					.requires(Items.DYE.blue())
					.requires(Items.DYE.yellow())
					.unlockedBy(getHasName(Items.DYE.yellow()), has(Items.DYE.yellow()))
					.unlockedBy(getHasName(Items.DYE.blue()), has(Items.DYE.blue()))
					.save(output, "green_dye_from_blue_and_yellow_dye");


				shaped(RecipeCategory.MISC, JadisMendedBlocks.CHARCOAL_BLOCK)
					.pattern("CCC")
					.pattern("CCC")
					.pattern("CCC")
					.define('C', Items.CHARCOAL)
					.unlockedBy(getHasName(Items.CHARCOAL), has(Items.CHARCOAL))
					.save(output);

				shaped(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON, 16)
					.pattern("II")
					.pattern("II")
					.define('I', Items.IRON_BLOCK)
					.unlockedBy(getHasName(Items.IRON_BLOCK), has(Items.IRON_BLOCK))
					.save(output);

				shaped(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CHISELED_IRON, 2)
					.pattern("SS")
					.pattern("SS")
					.define('S', JadisMendedBlocks.CUT_IRON_SLAB)
					.unlockedBy(getHasName(JadisMendedBlocks.CUT_IRON_SLAB), has(JadisMendedBlocks.CUT_IRON_SLAB))
					.save(output);

				shapeless(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON_SLAB, 2)
					.requires(JadisMendedBlocks.CHISELED_IRON)
					.unlockedBy(getHasName(JadisMendedBlocks.CHISELED_IRON), has(JadisMendedBlocks.CHISELED_IRON))
					.save(output, "cut_iron_slabs_from_chiseled_block");

				shaped(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON_STAIRS, 4)
					.pattern("I ")
					.pattern("II")
					.define('I', JadisMendedBlocks.CUT_IRON)
					.unlockedBy(getHasName(JadisMendedBlocks.CUT_IRON), has(JadisMendedBlocks.CUT_IRON))
					.save(output);

				shapeless(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON, 3)
					.requires(JadisMendedBlocks.CUT_IRON_STAIRS, 4)
					.unlockedBy(getHasName(JadisMendedBlocks.CUT_IRON_STAIRS), has(JadisMendedBlocks.CUT_IRON_STAIRS))
					.save(output, "cut_iron_from_stairs");

				shaped(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON)
					.pattern("S")
					.pattern("S")
					.define('S', JadisMendedBlocks.CUT_IRON_SLAB)
					.unlockedBy(getHasName(JadisMendedBlocks.CUT_IRON_SLAB), has(JadisMendedBlocks.CUT_IRON_SLAB))
					.save(output, "cut_iron_from_slabs");

				shapeless(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON_SLAB, 2)
					.requires(JadisMendedBlocks.CUT_IRON)
					.unlockedBy(getHasName(JadisMendedBlocks.CUT_IRON), has(JadisMendedBlocks.CUT_IRON))
					.save(output);

				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON,Items.IRON_BLOCK, 4);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CHISELED_IRON,Items.IRON_BLOCK, 4);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CHISELED_IRON, JadisMendedBlocks.CUT_IRON, 1);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, JadisMendedBlocks.CUT_IRON, JadisMendedBlocks.CHISELED_IRON, 1);

				shaped(RecipeCategory.BUILDING_BLOCKS, Items.AMETHYST_CLUSTER)
					.pattern("CC")
					.define('C', Items.AMETHYST_SHARD)
					.unlockedBy(getHasName(Items.AMETHYST_SHARD), has(Items.AMETHYST_SHARD))
					.save(output);

				shapeless(RecipeCategory.MISC, Items.AMETHYST_SHARD, 2)
					.requires(Items.AMETHYST_CLUSTER)
					.unlockedBy(getHasName(Items.AMETHYST_CLUSTER), has(Items.AMETHYST_CLUSTER))
					.save(output, "amethyst_shards_from_amethyst_cluster");

				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.AMETHYST_CLUSTER, 2)
					.requires(Items.AMETHYST_BLOCK)
					.unlockedBy(getHasName(Items.AMETHYST_BLOCK), has(Items.AMETHYST_BLOCK))
					.save(output, "amethyst_cluster_from_amethyst_block");

				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.ROOTED_DIRT)
					.requires(Items.DIRT)
					.requires(Items.HANGING_ROOTS)
					.unlockedBy(getHasName(Items.HANGING_ROOTS), has(Items.HANGING_ROOTS))
					.save(output);

				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.DIRT)
					.requires(Items.ROOTED_DIRT)
					.unlockedBy(getHasName(Items.ROOTED_DIRT), has(Items.ROOTED_DIRT))
					.save(output);

				shaped(RecipeCategory.BUILDING_BLOCKS, Items.END_PORTAL_FRAME)
					.pattern("P P")
					.pattern("EOE")
					.pattern("EEE")
					.define('P', Items.PRISMARINE)//Only change if we can find out what the weird blue stuff seen in the End in Dungeons 1 is and if it makes sense.
					.define('O', Items.OBSIDIAN)
					.define('E', Items.END_STONE)
					.unlockedBy(getHasName(Items.END_STONE), has(Items.END_STONE))
					.save(output);

				shaped(RecipeCategory.BUILDING_BLOCKS, Items.SOUL_SOIL)
					.pattern("SS")
					.pattern("SS")
					.define('S', Items.SOUL_SAND)
					.unlockedBy(getHasName(Items.SOUL_SAND), has(Items.SOUL_SAND))
					.save(output);

				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.TALL_GRASS)
					.requires(Items.DRY_TALL_GRASS)
					.requires(Items.POTION)//Fix this to not consume the bottle!
					.unlockedBy(getHasName(Items.DRY_TALL_GRASS), has(Items.DRY_TALL_GRASS))
					.save(output, "tall_grass_from_dry_tall_grass");

				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.SHORT_GRASS)
					.requires(Items.DRY_SHORT_GRASS)
					.requires(Items.POTION)
					.unlockedBy(getHasName(Items.DRY_SHORT_GRASS), has(Items.DRY_SHORT_GRASS))
					.save(output, "short_grass_from_dry_short_grass");



				oreSmelting(List.of(Items.TALL_GRASS), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.DRY_TALL_GRASS, 0, 25, "dry_tall_grass_from_tall_grass");
				oreSmelting(List.of(Items.SHORT_GRASS), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.DRY_SHORT_GRASS, 0, 25, "dry_short_grass_from_short_grass");

				buildPickaxeRecipe(Items.STICK, JadisMendedTags.Items.BRONZE_INGOTS, JadisMendedItems.BRONZE_PICKAXE).save(output);
			}

			///Generates a generic pickaxe recipe.
			private ShapedRecipeBuilder buildPickaxeRecipe(Item handleMaterial, TagKey<Item> headMaterial, Item pickaxe){
				return shaped(RecipeCategory.TOOLS, pickaxe)
					.pattern("MMM")
					.pattern(" H ")
					.pattern(" H ")
					.define('M', headMaterial)
					.define('H', handleMaterial)
					.unlockedBy("has_needed_materials", has(headMaterial));// "has_needed_materials" exists purely so the advancement doesn't break.

			}
        };
    }




    @Override
    public @NonNull String getName() {
        return "JadisMendedProgressionRecipeProvider";
    }
}
