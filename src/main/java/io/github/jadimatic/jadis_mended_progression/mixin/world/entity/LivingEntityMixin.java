package io.github.jadimatic.jadis_mended_progression.mixin.world.entity;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Debug(export = true)
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity{

	public LivingEntityMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

	///Fixes awkward behavior where the sneaking function of ladders conflicts with descending.
	@Definition(id = "getInBlockState", method = "Lnet/minecraft/world/entity/LivingEntity;getInBlockState()Lnet/minecraft/world/level/block/state/BlockState;")
	@Definition(id = "is", method = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z")
	@Definition(id = "SCAFFOLDING", field = "Lnet/minecraft/world/level/block/Blocks;SCAFFOLDING:Lnet/minecraft/world/level/block/Block;")
	@Expression("@(this.getInBlockState().is(SCAFFOLDING))")
	@ModifyExpressionValue(method = "handleOnClimbable", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean overrideHandleOnClimbable (boolean original){
		return original || this.getInBlockState().is(BlockTags.LEAVES);
	}

	///Fixes vanilla code doing a redundant check for if an item is broken.
	@Definition(id = "current", local = @Local(type = ItemStack.class, name = "current"))
	@Definition(id = "isBroken", method = "Lnet/minecraft/world/item/ItemStack;isBroken()Z")
	@Expression("current.isBroken()")
	@ModifyExpressionValue(method = "collectEquipmentChanges", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean removeIsBrokenCheck(boolean original){
		return false;//This replaces "current.isBroken()" with "false" after "!", which creates a double negative "true" check, which always passes since it isn't checking anything specific.
	}
}
