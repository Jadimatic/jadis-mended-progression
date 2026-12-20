package io.github.jadimatic.jadis_mended_progression.mixin.world.entity.projectile;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin {


	@Shadow
	private @Nullable LivingEntity attachedToEntity;




	/*@Definition(id = "attachedToEntity", field = "Lnet/minecraft/world/entity/projectile/FireworkRocketEntity;attachedToEntity:Lnet/minecraft/world/entity/LivingEntity;")
	@Definition(id = "setDeltaMovement", method = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
	@Expression("this.attachedToEntity.setDeltaMovement(?)")
	@ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	private Vec3 ooga(Vec3 original){

		assert this.attachedToEntity != null;
		Vec3 lookAngle = this.attachedToEntity.getLookAngle();
		Vec3 movement = this.attachedToEntity.getDeltaMovement();
		return movement.add(
			lookAngle.x * 0.1 + (lookAngle.x * 1.5 - movement.x) * 0.5,
			lookAngle.y * 0.1 + (lookAngle.y * 1.5 - movement.y) * 0.5,
			lookAngle.z * 0.1 + (lookAngle.z * 1.5 - movement.z) * 0.5
		);
	}*/
}
