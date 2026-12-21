package com.frnc.create_better_liquid_fuel.compat.fluidlogistics.mixin;

import com.frnc.create_better_liquid_fuel.liquidburner.Tags;
import com.yision.fluidlogistics.content.processing.snowGolemFreezer.SnowGolemFreezerFuelManager;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让雪傀儡冷却室的储罐校验与桶装交互接受本 mod 的冷却液标签。
 * 这里只返回一个占位 {@link SnowGolemFreezerFuelManager.Fuel}(1 tick / 1 mB)让 {@code find} 非空;
 * 本 mod 冷却液的真实消耗由 {@link SnowGolemFreezerBlockEntityMixin} 接管,
 * 不会走到流体包裹用占位值消耗的分支。
 */
@Mixin(value = SnowGolemFreezerFuelManager.class, remap = false)
public abstract class SnowGolemFreezerFuelManagerMixin
{
	@Inject(
			method = "find(Lnet/minecraftforge/fluids/FluidStack;)Lcom/yision/fluidlogistics/content/processing/snowGolemFreezer/SnowGolemFreezerFuelManager$Fuel;",
			at = @At("HEAD"), cancellable = true, remap = false)
	private static void liquidFuel$acceptFreezerFluid(FluidStack stack,
			CallbackInfoReturnable<SnowGolemFreezerFuelManager.Fuel> cir)
	{
		if (stack.isEmpty())
		{
			return;
		}
		if (stack.getFluid().is(Tags.SNOW_GOLEM_FREEZER_FUEL_ALL))
		{
			cir.setReturnValue(new SnowGolemFreezerFuelManager.Fuel(1, 1));
		}
	}
}
