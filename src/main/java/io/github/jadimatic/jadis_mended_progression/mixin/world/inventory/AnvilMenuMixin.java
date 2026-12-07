package io.github.jadimatic.jadis_mended_progression.mixin.world.inventory;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.jadimatic.jadis_mended_progression.item.component.JadisMendedDataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {

///Used in the process of fixing the material cost of anvil repairs.
	@Definition(id = "repairAmount", local = @Local(type = int.class, name = "repairAmount"))
	@Definition(id = "min", method = "Ljava/lang/Math;min(II)I")
	@Definition(id = "result", local = @Local(type = ItemStack.class, name = "result"))
	@Definition(id = "getDamageValue", method = "Lnet/minecraft/world/item/ItemStack;getDamageValue()I")
	@Definition(id = "getMaxDamage", method = "Lnet/minecraft/world/item/ItemStack;getMaxDamage()I")
	@Expression("repairAmount = min(result.getDamageValue(), @(result.getMaxDamage() / 4))")
	@ModifyExpressionValue(method = "createResult", at = @At("MIXINEXTRAS:EXPRESSION"))
	public int mendedRepairAmount(int original, @Local(name = "result") ItemStack result){

		Float repairAmount = result.get(JadisMendedDataComponents.REPAIR_AMOUNT);
		if(repairAmount == null){
			return original;
		}
		else {
			return (int) (result.getMaxDamage() * repairAmount);
		}
	}

	@Definition(id = "cost", field = "Lnet/minecraft/world/inventory/AnvilMenu;cost:Lnet/minecraft/world/inventory/DataSlot;")
	@Definition(id = "get", method = "Lnet/minecraft/world/inventory/DataSlot;get()I")
	@Expression("this.cost.get() >= 40")
	@ModifyExpressionValue(method = "createResult", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean removeTooExpensiveCheck(boolean original){ return false; }//Replaces "this.cost.get() >= 40" with "false", which will always fail because when not checking against anything it checks if the app is running by default, or in this case if it isn't running.

	//@Definition(id = "namingCost", local = @Local(type = int.class, name = "namingCost"))
	@ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(JJJ)J"))
	long removeAnvilTax(long original, @Local(name = "namingCost") int namingCost){ return namingCost; }//Returns the namingCost value so nothing else will cost experience. We can add other things to this return later if we want them to also cost experience.

	@Definition(id = "addition", local = @Local(type = ItemStack.class, name = "addition"))
	@Definition(id = "has", method = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z")
	@Definition(id = "STORED_ENCHANTMENTS", field = "Lnet/minecraft/core/component/DataComponents;STORED_ENCHANTMENTS:Lnet/minecraft/core/component/DataComponentType;")
	@Expression("addition.has(STORED_ENCHANTMENTS)")
	@ModifyExpressionValue(method = "createResult", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean banEnchantedBooksFromAnvil(boolean original){
		return false;
	}

	@Definition(id = "fee", local = @Local(type = int.class, name = "fee"))
	@Definition(id = "enchantment", local = @Local(type = Enchantment.class, name = "enchantment"))
	@Definition(id = "getAnvilCost", method = "Lnet/minecraft/world/item/enchantment/Enchantment;getAnvilCost()I")
	@Expression("enchantment.getAnvilCost()")
	@ModifyExpressionValue(method = "createResult", at = @At("MIXINEXTRAS:EXPRESSION"))
	int removeEnchantedRepairCost(int original){
		return 0;//This may be redundant, but we'll cross that bridge when we get to it.
	}
}
