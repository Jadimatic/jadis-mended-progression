package io.github.jadimatic.jadis_mended_progression.mixin.world.entity;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

	@Unique
	float elytraTestValue = 0;


	/*@Definition(id = "convert", local = @Local(type = double.class, name = "convert"))
	@Definition(id = "moveHorLength", local = @Local(type = double.class, name = "moveHorLength"))
	@Definition(id = "sin", method = "Lnet/minecraft/util/Mth;sin(D)F")
	@Definition(id = "leanAngle", local = @Local(type = float.class, name = "leanAngle"))
	@Expression("convert = @(?)")
	@ModifyExpressionValue(method = "updateFallFlyingMovement", at = @At("MIXINEXTRAS:EXPRESSION"))
	double eek(double original, @Local(name = "moveHorLength") double moveHorLength, @Local(name = "leanAngle") float leanAngle){

		//moveHorLength * -Mth.sin(leanAngle) * 0.04
		return moveHorLength * -Mth.sin(leanAngle) * 0.01F;
	}*/

	/*@ModifyReturnValue(method = "updateFallFlyingMovement", at = @At("RETURN"))
	private Vec3 oop(Vec3 original, @Local(argsOnly = true, name = "movement") Vec3 movementRef){//This has something to do with friction or something, still not entirely clear.
		return movementRef.multiply(elytraTestValue, elytraTestValue - 0.01F, elytraTestValue);//original.multiply(0.92F, 0.91F, 0.92F);//Should be a third of the original speed
	}*/




















	/*@Nullable
	public static Vec3 capElytraVelocity(Config config, Vec3 velocity) {
		// Check if speed capping is enabled, otherwise return null to indicate no capping is needed
		Speed speedConfig = config.speed;
		if (speedConfig == null) {
			return null;
		}

		double maxSpeedPerTick = speedConfig.max / Constants.TICKS_PER_SECOND;

		// Get the speed based on the configured calculation method
		double speed = switch (speedConfig.calculation) {
			case HORIZONTAL -> Math.sqrt(
				velocity.x * velocity.x + velocity.z * velocity.z
			);
			case ABSOLUTE -> velocity.length();
		};

		// Check if the current speed exceeds the maximum allowed speed per tick
		// If it does not exceed, return null to indicate no capping is needed
		if (speed <= maxSpeedPerTick) {
			return null;
		}

		// Scale the velocity vector down to the maximum allowed speed while maintaining its direction
		double factor = maxSpeedPerTick / speed;
		Vec3 capped = velocity.scale(factor);



		return capped;
	}*/




	@WrapOperation(method = "travelFallFlying", at = {@At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")}, require = 1, allow = 1)
	private void capFallFlyingSpeed(LivingEntity entity, Vec3 input, Operation<Void> original){
		Vec3 lookAngle = this.getLookAngle();//Gets the player's current lookAngle.
		double freeFallLookAngleThreshold = 0.9F;
		boolean freeFalling = (lookAngle.y > 0.9F) || (lookAngle.y < -0.9F);//If the player is looking up or down enough, they must be trying to enter a freefalling state.
		double currentSpeed = input.length();//Vector magnitude.
		double maxSpeed = 1.25F;//The maximum speed the player should be able to fly.
		//double speedDampener = freeFalling ? 0 : Math.max((currentSpeed - maxSpeed) / 3, 0);//How much to reduce the player's speed.


		double speedDampener = Math.max((currentSpeed - maxSpeed) / 3, 0) * Math.min(1, (1 - Math.abs(lookAngle.y)) / (1 - freeFallLookAngleThreshold));//How much to reduce the player's speed.



		original.call(entity, input.normalize().scale(currentSpeed - speedDampener));//Applies all the math and sets the player's flying speed.
	}

	@Definition(id = "liftForce", local = @Local(type = double.class, name = "liftForce"))
	@Definition(id = "square", method = "Lnet/minecraft/util/Mth;square(D)D")
	@Definition(id = "cos", method = "Ljava/lang/Math;cos(D)D")
	@Definition(id = "leanAngle", local = @Local(type = float.class, name = "leanAngle"))
	@Expression("liftForce = @(?)")
	@ModifyExpressionValue(method = "updateFallFlyingMovement", at = @At("MIXINEXTRAS:EXPRESSION"))
	double liftForceTest(double original) {//This has something to do with how much velocity the player gains.
		return original * 1.22/*1.18F*/;
	}


}
