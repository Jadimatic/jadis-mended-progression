package io.github.jadimatic.jadis_mended_progression.mixin.world.entity.projectile;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin {


	@Shadow
	private @Nullable LivingEntity attachedToEntity;


	@Definition(id = "attachedToEntity", field = "Lnet/minecraft/world/entity/projectile/FireworkRocketEntity;attachedToEntity:Lnet/minecraft/world/entity/LivingEntity;")
	@Definition(id = "setDeltaMovement", method = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
	@Expression("this.attachedToEntity.setDeltaMovement(?)")
	@ModifyArg(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	private Vec3 ooga(Vec3 original){

		assert this.attachedToEntity != null;
		Vec3 lookAngle = this.attachedToEntity.getLookAngle();
		Vec3 entityMovement = this.attachedToEntity.getDeltaMovement();
		Vec3 boostDirection = lookAngle.normalize();
		double currentSpeed = entityMovement.length();//Vector magnitude.
		double boostSpeed = 0.5;

		return currentSpeed < boostSpeed ? entityMovement.add(//If the currentSpeed is less than boostSpeed, return entityMovement with the boost added.
			lookAngle.x * 0.1 + ((lookAngle.x * boostSpeed - entityMovement.x) * 0.5),
			lookAngle.y * 0.1 + ((lookAngle.y * boostSpeed - entityMovement.y) * 0.5),
			lookAngle.z * 0.1 + ((lookAngle.z * boostSpeed - entityMovement.z) * 0.5)
		) : boostDirection.scale(currentSpeed);//Otherwise return boostDirection scaled to the original speed.
	}
}
