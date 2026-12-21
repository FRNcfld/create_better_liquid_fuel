package com.frnc.create_better_liquid_fuel.compat.fluidlogistics.mixin;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 雪傀儡冷冻室继承自 {@link BlazeBurnerBlockEntity}，燃料相关字段实际声明在父类。
 * Mixin 的 {@code @Shadow} 字段不会向父类查找，直接阴影这些字段会导致
 * "activeFuel was not located in the target class"。
 * 这里针对父类生成访问器，供冷冻室的 mixin 读写继承自父类的燃料状态。
 */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public interface SnowGolemFreezerFuelAccessor
{
	@Accessor("remainingBurnTime")
	void liquidFuel$setRemainingBurnTime(int remainingBurnTime);

	@Accessor("activeFuel")
	void liquidFuel$setActiveFuel(BlazeBurnerBlockEntity.FuelType activeFuel);
}
