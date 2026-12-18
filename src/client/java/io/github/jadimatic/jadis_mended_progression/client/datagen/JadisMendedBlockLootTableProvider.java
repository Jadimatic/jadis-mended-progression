package io.github.jadimatic.jadis_mended_progression.client.datagen;

import io.github.jadimatic.jadis_mended_progression.block.JadisMendedBlocks;
import io.github.jadimatic.jadis_mended_progression.client.datagen.util.provider.ModBlockLootSubProvider;
import io.github.jadimatic.jadis_mended_progression.item.JadisMendedItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;

import java.util.concurrent.CompletableFuture;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.loot.functions.SetContainerLootTable;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import static net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance;

public class JadisMendedBlockLootTableProvider extends ModBlockLootSubProvider {
    public JadisMendedBlockLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {

		add(JadisMendedBlocks.TIN_ORE, createOreDrop(JadisMendedBlocks.TIN_ORE, JadisMendedItems.RAW_TIN));


        add(//Contains instructions to generate a block loot table. This one specifically gives gravel a 10% chance to drop itself when not using a shovel, and is always guaranteed to drop 1 flint.
                Blocks.GRAVEL,//Assigns the following loot table to this block.
                LootTable.lootTable()//Creates a loot table.
                        .withPool(
                                new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS))
                                        .add(LootItem.lootTableItem(Items.GRAVEL))
                        )
                        .withPool(
                                new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS).invert())
                                        .add(LootItem.lootTableItem(Items.FLINT))
                        )
                        .withPool(
                                new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS).invert())
                                        .add(LootItem.lootTableItem(Items.GRAVEL)).when(randomChance(0.1f))//randomChance randomizes whether this loot will drop.
                        )
        );

		add(
			Blocks.AMETHYST_CLUSTER,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.PICKAXES))//Using a pickaxe drops the cluster block to reward smart thinking.
						.add(LootItem.lootTableItem(Items.AMETHYST_CLUSTER))
				)
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.PICKAXES).invert())//Using bare hands always drops two shards.
						.add(LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2))))
				)
		);




		add(//Makes grass blocks drop themselves when using a shovel and dirt when not.
			Blocks.GRASS_BLOCK,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS))
						.add(LootItem.lootTableItem(Items.GRASS_BLOCK))
				)
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS).invert())
						.add(LootItem.lootTableItem(Items.DIRT))
				)
		);

		add(//Makes farmland blocks drop itself when using a shovel and dirt when not.
			Blocks.FARMLAND,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS))
						.add(LootItem.lootTableItem(Items.FARMLAND))
				)
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS).invert())
						.add(LootItem.lootTableItem(Items.DIRT))
				)
		);

		add(//Makes suspicious gravel drop itself when using a shovel.
			Blocks.SUSPICIOUS_GRAVEL,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder().when(hasItemTag(ItemTags.SHOVELS))
						.add(LootItem.lootTableItem(Items.SUSPICIOUS_GRAVEL))//Fix this, it currently doesn't retain loot.
				)
		);

		add(//Makes bookshelves always drop themselves.
			Blocks.BOOKSHELF,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder()
						.add(LootItem.lootTableItem(Items.BOOKSHELF))
				)
		);

		add(//Since the tool requirements are handled elsewhere for this one, it merely specifies what loot should be dropped.
				JadisMendedBlocks.CHARCOAL_BLOCK,
				LootTable.lootTable()
						.withPool(
							new LootPool.Builder()
								.add(LootItem.lootTableItem(JadisMendedBlocks.CHARCOAL_BLOCK))
						)
		);

		add(//Since the tool requirements are handled elsewhere for this one, it merely specifies what loot should be dropped.
			JadisMendedBlocks.ITEM_CUBBY,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder()
						.add(LootItem.lootTableItem(JadisMendedBlocks.ITEM_CUBBY))
				)
		);

		add(//Since the tool requirements are handled elsewhere for this one, it merely specifies what loot should be dropped.
			JadisMendedBlocks.CUT_IRON,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder()
						.add(LootItem.lootTableItem(JadisMendedBlocks.CUT_IRON))
				)
		);

		add(//Since the tool requirements are handled elsewhere for this one, it merely specifies what loot should be dropped.
			JadisMendedBlocks.CHISELED_IRON,
			LootTable.lootTable()
				.withPool(
					new LootPool.Builder()
						.add(LootItem.lootTableItem(JadisMendedBlocks.CHISELED_IRON))
				)
		);


        //The following is just testing stuff, do not include these in the final mod!
       /* add(
                Blocks.SHORT_GRASS,
                createShovelOnlyDrop(Items.EMERALD)
                        .withPool(//Adds an extra item to drop.
                                new LootPool.Builder()
                                        .add(LootItem.lootTableItem(Items.DIAMOND)).when(hasItem(Items.STONE_SWORD))
                        )
        );*/


            // Make condensed dirt drop its block item.
            // Also adds the condition that it survives the explosion that broke it, if applicable,
        //dropSelf(ModBlocks.CONDENSED_DIRT);
            // Make prismarine lamps drop themselves with silk touch only
        //dropWhenSilkTouch(ModBlocks.PRISMARINE_LAMP);
            // Make condensed oak logs drop between 7 and 9 oak logs
        //add(ModBlocks.CONDENSED_OAK_LOG, LootTable.lootTable().withPool(applyExplosionCondition(Items.OAK_LOG, LootPool.lootPool()
        //        .setRolls(new UniformGenerator(new ConstantValue(7), new ConstantValue(9)))
        //        .add(LootItem.lootTableItem(Items.OAK_LOG))))
        //);
    }
}
