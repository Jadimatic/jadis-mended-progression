package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.client.data.models.JadisMendedItemModelGenerators;
import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.Broken;
import net.minecraft.client.renderer.item.properties.conditional.ComponentMatches;
import net.minecraft.client.renderer.item.properties.conditional.FishingRodCast;
import net.minecraft.core.component.predicates.DamagePredicate;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class JadisMendedModelProvider extends FabricModelProvider {
	public JadisMendedModelProvider(FabricPackOutput output/*, Consumer<BlockModelDefinitionGenerator> blockStateOutput, BiConsumer<Identifier, ModelInstance> modelOutput, Map<ModelTemplate, Identifier> models, TextureMapping mapping*/) {
        super(output);
		/*this.blockStateOutput = blockStateOutput;
		this.modelOutput = modelOutput;
		this.models = models;
		this.mapping = mapping;*/
    }

	/*public final Consumer<BlockModelDefinitionGenerator> blockStateOutput;
	public final BiConsumer<Identifier, ModelInstance> modelOutput;
	private final Map<ModelTemplate, Identifier> models;
	private final TextureMapping mapping;

	private Identifier createUniqueModel(final ModelTemplate modelTemplate, final Block block) {
		return (Identifier)this.models.computeIfAbsent(modelTemplate, (template) -> template.create(block, this.mapping, this.modelOutput));
	}

	public BlockModelGenerators.BlockFamilyProvider uniqueStairs(final Block stairs) {
		MultiVariant inner = BlockModelGenerators.plainVariant(this.createUniqueModel(ModelTemplates.STAIRS_INNER, stairs));
		Identifier straight = this.createUniqueModel(ModelTemplates.STAIRS_STRAIGHT, stairs);
		MultiVariant outer = BlockModelGenerators.plainVariant(this.createUniqueModel(ModelTemplates.STAIRS_OUTER, stairs));
		this.blockStateOutput.accept(BlockModelGenerators.createStairs(stairs, inner, BlockModelGenerators.plainVariant(straight), outer));
		BlockModelGenerators.registerSimpleItemModel(stairs, straight);
		return this;
	}*/


    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators blockModelGenerators) {
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.CHARCOAL_BLOCK);
		//blockModelGenerators.createTrivialCube(JadisMendedBlocks.CUT_IRON);
		//blockModelGenerators.createTrivialCube(JadisMendedBlocks.CUT_IRON_STAIRS);
		//blockModelGenerators.createTrivialCube(JadisMendedBlocks.CUT_IRON_SLAB);

		/*blockModelGenerators.createStairs(JadisMendedBlocks.CUT_IRON_STAIRS, );

		blockModelGenerators.createSlab(JadisMendedBlocks.CUT_IRON_SLAB,
			new MultiVariant(WeightedList.<Variant>builder().build()),
			new MultiVariant(WeightedList.<Variant>builder().build()),
			new MultiVariant(WeightedList.<Variant>builder().build())
		);*/

		blockModelGenerators.family(JadisMendedBlocks.CUT_IRON)
			.stairs(JadisMendedBlocks.CUT_IRON_STAIRS)
			.slab(JadisMendedBlocks.CUT_IRON_SLAB);



		blockModelGenerators.createTrivialCube(JadisMendedBlocks.CHISELED_IRON);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.TIN_ORE);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.DEEPSLATE_TIN_ORE);
    }


	public void generateBreakableSpear(ItemModelGenerators itemModelGenerators, Item item, ModelTemplate template){
		ItemModel.Unbaked flatModel = ItemModelUtils.conditional(
			new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
			ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, "_broken", template)),
			ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, template))
		);

		ItemModel.Unbaked inHandModel = ItemModelUtils.conditional(
			new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
			ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(ModelLocationUtils.getModelLocation(item, "_in_hand_broken"), TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand_broken")), itemModelGenerators.modelOutput)),
			ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(item, TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand")), itemModelGenerators.modelOutput))
		);

		itemModelGenerators.itemModelOutput.accept(item, ItemModelGenerators.createFlatModelDispatch(
			flatModel,
			inHandModel
		), new ClientItem.Properties(true, false, 1.95F));
	}

	public void generateBreakableFishingRod(ItemModelGenerators itemModelGenerators, Item item) {
		ItemModel.Unbaked cast = ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, "_cast", ModelTemplates.FLAT_HANDHELD_ROD_ITEM));
		ItemModel.Unbaked normal = ItemModelUtils.conditional(
			new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
			cast,//This may be good
			ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, ModelTemplates.FLAT_HANDHELD_ROD_ITEM))
		);
		itemModelGenerators.generateBooleanDispatch(item, new FishingRodCast(), cast, normal);
	}

	public void generateBreakableItem(ItemModelGenerators itemModelGenerators, Item item, ModelTemplate template){
		itemModelGenerators.generateBooleanDispatch(
			item,
			new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
			ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, "_broken", template)),
			ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, template))
		);
	}


    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(JadisMendedItems.EXAMPLE_ITEM, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.RAW_TIN, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_CHARGE, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.TIN_INGOT, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_INGOT, ModelTemplates.FLAT_ITEM);

		//region Modded Breakable Item Models
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateSpear(JadisMendedItems.BRONZE_SPEAR);

		generateBreakableItem(itemModelGenerators, JadisMendedItems.STEEL_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.STEEL_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.STEEL_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.STEEL_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, JadisMendedItems.STEEL_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableSpear(itemModelGenerators, JadisMendedItems.STEEL_SPEAR, ModelTemplates.FLAT_ITEM);
		//endregion

		//region Vanilla Breakable Item Models
		generateBreakableItem(itemModelGenerators, Items.WOODEN_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableSpear(itemModelGenerators, Items.WOODEN_SPEAR, ModelTemplates.FLAT_ITEM);
		generateBreakableItem(itemModelGenerators, Items.STONE_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.STONE_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.STONE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.STONE_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.STONE_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableSpear(itemModelGenerators, Items.STONE_SPEAR, ModelTemplates.FLAT_ITEM);
		generateBreakableItem(itemModelGenerators, Items.COPPER_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.COPPER_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.COPPER_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.COPPER_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.COPPER_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableSpear(itemModelGenerators, Items.COPPER_SPEAR, ModelTemplates.FLAT_ITEM);
		generateBreakableItem(itemModelGenerators, Items.GOLDEN_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.GOLDEN_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.GOLDEN_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.GOLDEN_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.GOLDEN_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableSpear(itemModelGenerators, Items.GOLDEN_SPEAR, ModelTemplates.FLAT_ITEM);
		generateBreakableFishingRod(itemModelGenerators, Items.FISHING_ROD);
		//endregion



    }
}
