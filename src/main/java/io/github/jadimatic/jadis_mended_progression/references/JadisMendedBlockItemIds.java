package io.github.jadimatic.jadis_mended_progression.references;

import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
///Registers ItemIds for blocks added by this mod, e.g. "example_block".
public class JadisMendedBlockItemIds {
	private static BlockItemId create(String name) {
		Identifier id = JadisMendedProgression.id(name);
		return BlockItemId.create(id, id);
	}
	public static final BlockItemId ITEM_CUBBY = create("item_cubby");
	public static final BlockItemId VACUUM = create("vacuum");
	public static final BlockItemId CUT_IRON = create("cut_iron");
	public static final BlockItemId CUT_IRON_STAIRS = create("cut_iron_stairs");
	public static final BlockItemId CUT_IRON_SLAB = create("cut_iron_slab");
	public static final BlockItemId CHISELED_IRON = create("chiseled_iron");
	public static final BlockItemId CHARCOAL_BLOCK = create("charcoal_block");
	public static final BlockItemId TIN_ORE = create("tin_ore");
	public static final BlockItemId DEEPSLATE_TIN_ORE = create("deepslate_tin_ore");
}
