package io.github.jadimatic.jadis_mended_progression.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;

import java.util.List;
import java.util.function.Function;

public class AirExposedOreFeature extends AbstractOreFeature {

	protected final float discardChanceInSolids;
	public AirExposedOreFeature(List<BlockReplacement> targetStates, int size, float discardChanceInSolids) {
		super(targetStates, size, discardChanceInSolids);
		this.discardChanceInSolids = discardChanceInSolids;
	}
	public final float discardChanceInSolids() {
		return this.discardChanceInSolids;
	}

	@Override
	public MapCodec<? extends AbstractOreFeature> codec() {
		return null;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		return false;
	}

	@Override
	public boolean canPlaceOre(final BlockState state, final Function<BlockPos, BlockState> blockGetter, final RandomSource random, final BlockReplacement targetState, final BlockPos.MutableBlockPos orePos){
		if (!targetState.target().test(state, orePos, random)) {
			return false;
		} else if (shouldSkipSolidCheck(random, this.discardChanceInSolids)) {
			return true;
		} else {
			return isAdjacentToNonSolid(blockGetter, orePos);
		}
	}

	private static boolean shouldSkipSolidCheck(final RandomSource random, final float discardChanceInSolids) {
		if (discardChanceInSolids <= 0.0F) {
			return true;
		} else if (discardChanceInSolids >= 1.0F) {
			return false;
		} else {
			return random.nextFloat() >= discardChanceInSolids;
		}
	}

	public static boolean isAdjacentToNonSolid(final Function<BlockPos, BlockState> blockGetter, final BlockPos pos) {
		return checkNeighbors(blockGetter, pos, BlockBehaviour.BlockStateBase::isLightPermeable);
	}




}
