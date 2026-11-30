package io.github.jadimatic.jadis_mended_progression.mixin.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CakeBlock.class)
public class CakeBlockMixin {
	@Inject(method = "eat", at = @At("TAIL"))
	private static void modifyEatEvent(LevelAccessor level, BlockPos pos, BlockState state, Player player, CallbackInfoReturnable<InteractionResult> cir){
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, 1800, 0, false, false), player);//Gives fifteen seconds of speed.
		player.addEffect(new MobEffectInstance(MobEffects.HASTE, 1800, 0, false, false), player);//Gives fifteen seconds of haste.
	}//600(30 seconds) + 600 = 1200(1 minute) + 600 = 1800(1 minute, 30 seconds)
	//1200 * 3 = 3600(3 minutes) / 7 = 514.285(round down before multiplying) * 7 = 5398(~4 minutes and 30 seconds)
	//Since return trips to the cake for the effects costs precious seconds, maybe we could balance it by adding 1-2 more seconds to each slice.
	//Gonna try 520(26 seconds).


}
