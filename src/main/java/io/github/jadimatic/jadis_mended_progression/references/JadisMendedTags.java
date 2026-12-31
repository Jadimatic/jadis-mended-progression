package io.github.jadimatic.jadis_mended_progression.references;

import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class JadisMendedTags {

	public static class Blocks {
		private static TagKey<Block> createTag(String name) {
			return TagKey.create(Registries.BLOCK,//Specifies that these will be block tags.
				Identifier.fromNamespaceAndPath(JadisMendedProgression.MOD_ID, name));
		}
		public static final TagKey<Block> NEEDS_BRONZE_TOOL = createTag("needs_bronze_tool");
		public static final TagKey<Block> NEEDS_STEEL_TOOL = createTag("needs_steel_tool");
		public static final TagKey<Block> INCORRECT_FOR_BRONZE_TOOL = createTag("incorrect_for_bronze_tool");
		public static final TagKey<Block> INCORRECT_FOR_STEEL_TOOL = createTag("incorrect_for_steel_tool");
		public static final TagKey<Block> CLIMBABLE_LEAVES = createTag("climbable_leaves");
		public static final TagKey<Block> VALID_FOR_CREEPER_SPAWN = createTag("valid_for_creeper_spawn");
	}

	public static class Items {
		private static TagKey<Item> createTag(String name){
			return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(JadisMendedProgression.MOD_ID, name));
		}

		public static final TagKey<Item> LANTERNS = createTag("lanterns");
		public static final TagKey<Item> BRONZE_INGOTS = createTag("ingots/bronze");//Exists for mod compatibility uses.
		public static final TagKey<Item> THREADS = createTag("threads");//Exists for mod compatibility uses.
		public static final TagKey<Item> FLINTS = createTag("flint");//Exists for mod compatibility uses.
		public static final TagKey<Item> STEEL_INGOTS = createTag("ingots/steel");//Exists for mod compatibility uses.
		public static final TagKey<Item> CARBON_SOURCES = createTag("carbon_sources");
		public static final TagKey<Item> REPAIRS_BRONZE_GEAR = createTag("repairs_bronze_gear");
		public static final TagKey<Item> REPAIRS_STEEL_GEAR = createTag("repairs_steel_gear");
		public static final TagKey<Item> REPAIRS_THREADED_GEAR = createTag("repairs_threaded_gear");
		public static final TagKey<Item> REPAIRS_FLINT_GEAR = createTag("repairs_flint_gear");
		public static final TagKey<Item> REPAIRS_IRON_ANVIL = createTag("repairs_iron_anvil");
		public static final TagKey<Item> BREAKABLE_ITEMS = createTag("breakable_items");
		public static final TagKey<Item> PLANT_FIBERS = createTag("plant_fibers");
		public static final TagKey<Item> SHEARS = createTag("shears");
		public static final TagKey<Item> WOODEN_TOOLS = createTag("wooden_tools");
		public static final TagKey<Item> LIGHTWEIGHT_REPAIRABLES = createTag("lightweight_repairables");

	}
}
