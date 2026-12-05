package io.github.jadimatic.jadis_mended_progression.client.mixin.gui.screens.inventory;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilScreen.class)
public class AnvilScreenMixin {
	@Definition(id = "cost", local = @Local(type = int.class, name = "cost"))
	@Expression("cost >= 40")
	@ModifyExpressionValue(method = "extractLabels", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean removeCostCheck(boolean original){
		return false;//This replaces "cost >= 40" with "false", which will always fail if we understand correctly, since it isn't checking anything specific and so will by default check if the application is running.
	}






	//cost >= 40 && !this.minecraft.player.hasInfiniteMaterials()





}
