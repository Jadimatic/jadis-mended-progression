package io.github.jadimatic.jadis_mended_progression.item;

import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import net.minecraft.world.item.ToolMaterial;

public class JadisMendedToolMaterials {


	public static final ToolMaterial BRONZE_TOOL_MATERIAL = new ToolMaterial(
		JadisMendedTags.Blocks.INCORRECT_FOR_BRONZE_TOOL, // incorrect blocks for drops
		455, // durability
		10.0F, // speed
		1.5F, // attack damage bonus
		22, // enchantment value
		JadisMendedTags.Items.REPAIRS_BRONZE_GEAR // repair items
	);

	public static final ToolMaterial STEEL_TOOL_MATERIAL = new ToolMaterial(
		JadisMendedTags.Blocks.INCORRECT_FOR_STEEL_TOOL, // incorrect blocks for drops
		455, // durability
		13.0F, // speed
		3.5F, // attack damage bonus
		22, // enchantment value
		JadisMendedTags.Items.REPAIRS_STEEL_GEAR // repair items
	);




}
