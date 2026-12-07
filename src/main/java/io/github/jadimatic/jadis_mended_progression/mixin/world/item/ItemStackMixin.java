package io.github.jadimatic.jadis_mended_progression.mixin.world.item;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.jadimatic.jadis_mended_progression.JadisMendedProgression;
import net.minecraft.core.Holder;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.apache.commons.lang3.function.TriConsumer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
@Debug(export = true)
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@Shadow
	public abstract boolean isBroken();

	@Shadow
	@Final
	private PatchedDataComponentMap components;

	@Shadow
	public abstract int getDamageValue();

	@Shadow
	public abstract int getMaxDamage();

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


	//region Change Item Attributes When Broken
	@Unique
	private double calculateBrokenItemAttackDamage(double amount){
		return amount / 2;
	}

	@Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V", at = @At("HEAD"))
	private void overrideItemAttributes(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> consumer, CallbackInfo ci, @Local(argsOnly = true, name = "consumer") LocalRef<BiConsumer<Holder<Attribute>, AttributeModifier>> consumerRef){
		BiConsumer<Holder<Attribute>, AttributeModifier> consumerLambda = (attributeHolder, attributeModifier) -> {
			//Holder<Attribute> otherHolder = Attributes.BLOCK_BREAK_SPEED;
			if(this.getDamageValue() < this.getMaxDamage()){
				consumer.accept(attributeHolder, attributeModifier);
			}
			else {
				if(attributeHolder.value().equals(Attributes.ATTACK_DAMAGE.value())){
					consumer.accept(attributeHolder, new AttributeModifier(attributeModifier.id(), calculateBrokenItemAttackDamage(attributeModifier.amount()), AttributeModifier.Operation.ADD_VALUE));
				}
				else{
					consumer.accept(attributeHolder, attributeModifier);
				}
			}
		};
		consumerRef.set(consumerLambda);
	}
	@Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V", at = @At("HEAD"))
	private void overrideToolTip(EquipmentSlotGroup slot, TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer, CallbackInfo ci, @Local(argsOnly = true, name = "consumer") LocalRef<TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display>> consumerRef){
		TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumerLambda = (attributeHolder, attributeModifier, display) ->{
			if(this.getDamageValue() < this.getMaxDamage()){
				consumer.accept(attributeHolder, attributeModifier, display);
			}
			else {
				if (attributeHolder.value().equals(Attributes.ATTACK_DAMAGE.value())){
					consumer.accept(attributeHolder, new AttributeModifier(attributeModifier.id(), calculateBrokenItemAttackDamage(attributeModifier.amount()), AttributeModifier.Operation.ADD_VALUE), display);
				}
				else{
					consumer.accept(attributeHolder, attributeModifier, display);
				}
			}
		};
		consumerRef.set(consumerLambda);
	}

	@Unique
	private float calculateMiningSpeed(float speed){
		return (speed / 3.3F);//This exact math was found through hours of debugging and is very precise, changing it would through things off.
	}

	@ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
	private float overrideGetDestroySpeed(float original){

		/*
		if (this.isBroken() && this.getMaxDamage() > 0){//If the tool is broken.
			return calculateMiningSpeed(1.0F);//Return the desired speed. This is currently the same as the default mining speed.
		} else { return original; }//Otherwise return the original speed.
		*/

		return this.isBroken() ? calculateMiningSpeed(1.0F):original;


		//return this.isBroken() ? calculateMiningSpeed(1.0F) : original;
	}
	//endregion






}
