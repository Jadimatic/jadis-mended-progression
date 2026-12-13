package io.github.jadimatic.jadis_mended_progression.mixin.world.item;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingRodItem.class)
public class FishingRodItemMixin {

	@Definition(id = "player", local = @Local(type = Player.class, name = "player", argsOnly = true))
	@Definition(id = "awardStat", method = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/stats/Stat;)V")
	@Expression("player.awardStat(?)")
	@WrapWithCondition(method = "use", at = @At("MIXINEXTRAS:EXPRESSION"))
	private boolean makeAwardStatConditional(Player instance, Stat<?> stat, @Local(name = "itemStack") ItemStack itemStack){
		return !itemStack.isBroken();//If the ItemStack is broken, don't return the original, otherwise do.
	}

	@Definition(id = "level", local = @Local(type = Level.class, name = "level", argsOnly = true))
	@Definition(id = "ServerLevel", type = ServerLevel.class)
	@Expression("level instanceof ServerLevel")
	@ModifyExpressionValue(method = "use", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean makeFishingHookConditional(boolean original, @Local(name = "itemStack") ItemStack itemStack){
		if(itemStack.isBroken()){
			return false;
		}
		else {
			return original;
		}
	}

	@WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
	void changeItemUseSound(Level instance, Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(name = "itemStack") ItemStack itemStack){
		if(itemStack.isBroken()){
			original.call(instance, except, x, y, z, SoundEvents.FISHING_BOBBER_RETRIEVE, source, 1F, pitch);
		}
		else {
			original.call(instance, except, x, y, z, sound, source, volume, pitch);//Call the original code.
		}
	}
}
