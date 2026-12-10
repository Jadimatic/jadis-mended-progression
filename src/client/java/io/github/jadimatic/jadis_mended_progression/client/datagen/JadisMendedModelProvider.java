package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.client.data.models.JadisMendedItemModelGenerators;
import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.Broken;
import net.minecraft.client.renderer.item.properties.conditional.ComponentMatches;
import net.minecraft.core.component.predicates.DamagePredicate;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.NonNull;

public class JadisMendedModelProvider extends FabricModelProvider {
    public JadisMendedModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators blockModelGenerators) {
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.CHARCOAL_BLOCK);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.CUT_IRON);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.CHISELED_IRON);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.TIN_ORE);
		blockModelGenerators.createTrivialCube(JadisMendedBlocks.DEEPSLATE_TIN_ORE);
    }

	public void generateBreakableItem(ItemModelGenerators itemModelGenerators, Item item, ModelTemplate template){
		boolean modelGenerated = false;

		/*if(item.getDefaultInstance().is(ItemTags.SPEARS) && !modelGenerated){//If the item is a spear.
			ItemModel.Unbaked flatModel = ItemModelUtils.conditional(
				new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
				ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, "_broken", template)),
				ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, template))
			);

			ItemModel.Unbaked inHandModel = ItemModelUtils.conditional(
				new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
				ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(item, TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand_broken")), itemModelGenerators.modelOutput)),
				ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(item, TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand")), itemModelGenerators.modelOutput))
			);

			itemModelGenerators.itemModelOutput.accept(item, ItemModelGenerators.createFlatModelDispatch(
				flatModel,
				inHandModel
			), new ClientItem.Properties(true, false, 1.95F));
			modelGenerated = true;
		}*/

		if (!modelGenerated){//If after everything above a model still hasn't been generated, then this item isn't a special case.
			itemModelGenerators.generateBooleanDispatch(
				item,
				new ComponentMatches(new DataComponentPredicate.Single<>(DataComponentPredicates.DAMAGE, DamagePredicate.durability(MinMaxBounds.Ints.exactly(0)))),
				ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, "_broken", template)),
				ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, template))
			);
		}
	}


    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(JadisMendedItems.EXAMPLE_ITEM, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.RAW_TIN, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.TIN_INGOT, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_INGOT, ModelTemplates.FLAT_ITEM);



		//region Modded Breakable Item Models
		generateBreakableItem(itemModelGenerators, JadisMendedItems.BRONZE_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateFlatItem(JadisMendedItems.BRONZE_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerators.generateSpear(JadisMendedItems.BRONZE_SPEAR);
		//endregion

		//region Vanilla Breakable Item Models
		generateBreakableItem(itemModelGenerators, Items.WOODEN_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
		generateBreakableItem(itemModelGenerators, Items.WOODEN_SPEAR, ModelTemplates.FLAT_ITEM);
		//endregion



    }
}
