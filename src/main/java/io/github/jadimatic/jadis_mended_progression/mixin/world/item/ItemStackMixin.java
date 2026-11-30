package io.github.jadimatic.jadis_mended_progression.mixin.world.item;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import io.github.jadimatic.jadis_mended_progression.item.ItemStackMixinDebug;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
@Debug(export = true)
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@Shadow
	public abstract boolean isBroken();

	@Shadow
	@Final
	private PatchedDataComponentMap components;

	@Unique
	private boolean shouldBreak() {
		return JadisMendedProgression.shouldBreak((ItemStack) (Object) this);
	}

	//region Stop Tools From Shattering
	@ModifyArg(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
	private int overrideItemDeletion(int amount, @Share("itemStackWasBreakable") LocalBooleanRef itemStackWasBreakable){


		itemStackWasBreakable.set(this.shouldBreak());//Save whether the item is in BREAKABLE_ITEMS before potentially deleting it.
		return JadisMendedProgression.shouldBreak((ItemStack) (Object) this) ? amount : 0;//If shouldBreak is true, the item should be deleted per vanilla logic, otherwise return 0 so it does nothing.
		//return ItemStackMixinDebug.overrideItemDeletionDebug((ItemStack) (Object) this, amount, itemStackWasBreakable);
	}

	@Inject(method = "applyDamage", at = @At("HEAD"))
	private void getIsBrokenBoolean(int newDamage, @Nullable ServerPlayer player, Consumer<ItemStack> onBreak, CallbackInfo ci, @Share("alreadyBroken")LocalBooleanRef alreadyBroken){
		alreadyBroken.set(this.isBroken());//Set the shared reference to the value of isBroken.
		//ItemStackMixinDebug.getIsBrokenBooleanDebug((ItemStack) (Object) this, newDamage, player, onBreak, ci, alreadyBroken);
	}

	@Definition(id = "onBreak", local = @Local(type = Consumer.class, name = "onBreak", argsOnly = true))
	@Definition(id = "accept", method = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V")
	@Expression("onBreak.accept(?)")
	@WrapWithCondition(method = "applyDamage", at = @At("MIXINEXTRAS:EXPRESSION"))
	private boolean makeOnBreakConditional(Consumer<?> instance, Object t, @Share("alreadyBroken")LocalBooleanRef alreadyBroken, @Share("itemStackWasBreakable") LocalBooleanRef itemStackWasBreakable){
		if(itemStackWasBreakable.get()){//If the item was in BREAKABLE_ITEMS and is now deleted...
			return true;//Ignore all following logic and return original.
		}
		else{//Otherwise...
			return !alreadyBroken.get();//If alreadyBroken is not true, return the original code, otherwise don't.
		}
		//return ItemStackMixinDebug.makeOnBreakConditionalDebug(instance, t, alreadyBroken, (ItemStack) (Object) this, itemStackWasBreakable);
	}
	//endregion
}
