package io.github.jadimatic.jadis_mended_progression.item;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

public class ItemStackMixinDebug {
	public static int overrideItemDeletionDebug(ItemStack stack, int amount, @Share("itemStackWasBreakable") LocalBooleanRef itemStackWasBreakable){
		itemStackWasBreakable.set(JadisMendedProgression.shouldBreak(stack));//Save whether the item is in BREAKABLE_ITEMS before potentially deleting it.
		return JadisMendedProgression.shouldBreak(stack) ? amount : 0;//If shouldBreak is true, the item should be deleted per vanilla logic, otherwise return 0 so it does nothing.
	}

	public static void getIsBrokenBooleanDebug(ItemStack stack, int newDamage, @Nullable ServerPlayer player, Consumer<ItemStack> onBreak, CallbackInfo ci, @Share("alreadyBroken")LocalBooleanRef alreadyBroken){
		alreadyBroken.set(stack.isBroken());//Set the shared reference to the value of isBroken.
	}

	public static boolean makeOnBreakConditionalDebug(Consumer<?> instance, Object t, @Share("alreadyBroken") LocalBooleanRef alreadyBroken, ItemStack stack, @Share("itemStackWasBreakable") LocalBooleanRef itemStackWasBreakable){
		if(itemStackWasBreakable.get()){//If the item was in BREAKABLE_ITEMS and is now deleted...
			return true;//Ignore all following logic and return original.
		}
		else{//Otherwise...
			return !alreadyBroken.get();//If alreadyBroken is not true, return the original code, otherwise don't.
		}
	}
}
