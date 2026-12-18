package io.github.jadimatic.jadis_mended_progression.mixin.world.inventory;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import io.github.jadimatic.jadis_mended_progression.item.component.JadisMendedDataComponents;
import io.github.jadimatic.jadis_mended_progression.references.JadisMendedTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Debug(export = true)
@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {

	@Shadow
	private boolean onlyRenaming;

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

	@Definition(id = "cost", field = "Lnet/minecraft/world/inventory/AnvilMenu;cost:Lnet/minecraft/world/inventory/DataSlot;")
	@Definition(id = "get", method = "Lnet/minecraft/world/inventory/DataSlot;get()I")
	@Expression("this.cost.get() > 0")
	@ModifyExpressionValue(method = "mayPickup", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean removeRedundantCostCheckBug(boolean original){return true;}// Functionally removes a stupid check Mojang added that was probably to spite future mod developers. This may not reflect their current views since anvils haven't been changed in ages.

	//@Definition(id = "namingCost", local = @Local(type = int.class, name = "namingCost"))
	@ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(JJJ)J"))
	long removeAnvilTax(long original, @Local(name = "namingCost") int namingCost, @Share("namingCostRef") LocalIntRef namingCostRef){
		namingCostRef.set(namingCost);//Saves the value of namingCost.

		return namingCost; }//Returns the namingCost value so nothing else will cost experience. We can add other things to this return later if we want them to also cost experience.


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

	@Inject(method = "onTake", at = @At("HEAD"))
	private void getOnlyRenamingBoolean(CallbackInfo ci, @Share("onlyRenaming") LocalBooleanRef onlyRenaming){
		onlyRenaming.set(this.onlyRenaming);//Saves the value of "onlyRenaming" at the start of "onTake".
	}

	@Unique
	private static final ScopedValue<ItemStack> CARRIED_PARAM = ScopedValue.newInstance();

	@Unique
	private static final ScopedValue<Boolean> ONLY_RENAMING_PARAM = ScopedValue.newInstance();

	@WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"))
	void passParamsToLambda(ContainerLevelAccess instance, BiConsumer<Level, BlockPos> action, Operation<Void> original, Player player, ItemStack carried, @Share("onlyRenaming") LocalBooleanRef onlyRenaming){
		ScopedValue.where(CARRIED_PARAM, carried).where(ONLY_RENAMING_PARAM, onlyRenaming.get()).run(() -> original.call(instance, action));
	}

	@Definition(id = "state", local = @Local(type = BlockState.class, name = "state"))
	@Definition(id = "is", method = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z")
	@Definition(id = "ANVIL", field = "Lnet/minecraft/tags/BlockTags;ANVIL:Lnet/minecraft/tags/TagKey;")
	@Expression("state.is(ANVIL)")
	@ModifyExpressionValue(method = "onTake -> Ljava/util/function/BiConsumer;", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static boolean makeAnvilDamageConditional(boolean original){
		if (CARRIED_PARAM.isBound() && ONLY_RENAMING_PARAM.isBound()) {
			ItemStack carried = CARRIED_PARAM.get();
			boolean onlyRenaming = ONLY_RENAMING_PARAM.get();
			// All the method's code must be inside this body to access "carried" from the "onTake" method.

			if(carried.is(JadisMendedTags.Items.LIGHTWEIGHT_REPAIRABLES) || onlyRenaming){
				return false;
			}
			else {return original;}
		}
		else {return original;}

	}
}
