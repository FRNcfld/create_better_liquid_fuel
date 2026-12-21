package com.frnc.create_better_liquid_fuel.compat.fluidlogistics.mixin;

import com.frnc.create_better_liquid_fuel.liquidburner.FluidContainer;
import com.frnc.create_better_liquid_fuel.liquidburner.LiquidCooling;
import com.frnc.create_better_liquid_fuel.liquidburner.RecipeRegistry;
import com.frnc.create_better_liquid_fuel.liquidburner.Tags;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.yision.fluidlogistics.content.processing.snowGolemFreezer.SnowGolemFreezerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * 为流体包裹(Create: FluidLogistics)的雪傀儡冷却室接入本 mod 的液体冷却液:
 * 复用冷却室自带的 1000 mB 储罐和 FLUID_HANDLER 能力(管道/桶装交互无需改动),
 * 只接管其液体消耗逻辑:
 * <ul>
 *   <li>优先匹配 {@code create_better_liquid_fuel:liquidcooling} 配方;</li>
 *   <li>未命中时按 {@code snow_golem_freezer_fuel_regular} 标签回退(默认 1600 tick / 1000 mB);</li>
 *   <li>冷却时间按罐内实际液体量折算, 耗尽后继续消耗剩余冷却液。</li>
 * </ul>
 * 不在本 mod 标签内的液体(如流体包裹自带的粉雪)仍走冷却室原有逻辑。
 * 仅当流体包裹已安装时本 mixin 的目标类才会加载, 软依赖边界安全。
 */
@Mixin(value = SnowGolemFreezerBlockEntity.class, remap = false)
public abstract class SnowGolemFreezerBlockEntityMixin extends SmartBlockEntity
{
	protected SnowGolemFreezerBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}

	/** 在冷却室自带的液体消耗入口接管本 mod 冷却液 */
	@Inject(method = "consumeFluidFuel", at = @At("HEAD"), cancellable = true, remap = false)
	private void liquidFuel$consumeFreezerLiquid(CallbackInfo ci)
	{
		SnowGolemFreezerBlockEntity self = (SnowGolemFreezerBlockEntity) (Object) this;
		if (self.isCreative() || self.getRemainingBurnTime() > 0)
		{
			return; // 冷却中/创造模式: 交给原方法(它同样直接返回)
		}
		IFluidHandler fuelInput = self.getFuelInput();
		FluidStack fluidStack = fuelInput.getFluidInTank(0);
		if (fluidStack.isEmpty())
		{
			return; // 空罐: 交给原方法(它同样直接返回)
		}
		if (!fluidStack.getFluid().is(Tags.SNOW_GOLEM_FREEZER_FUEL_ALL))
		{
			return; // 不是本 mod 的冷却液: 保留冷却室原有的流体燃料逻辑
		}
		ci.cancel();
		int amount = fluidStack.getAmount();
		int coolTime = liquidFuel$getCoolTime(fluidStack);
		if (amount <= 0 || coolTime <= 0)
		{
			return; // 标签命中但没有时间定义: 不消耗(与烈焰人燃烧室一致)
		}
		int capacity = fuelInput.getTankCapacity(0);
		if (capacity <= 0)
		{
			return;
		}
		// 按实际油量折算(配方/标签值按满罐 1000 mB 定义)
		SnowGolemFreezerFuelAccessor accessor = (SnowGolemFreezerFuelAccessor) (Object) this;
		accessor.liquidFuel$setRemainingBurnTime(Math.max(1, (int) ((long) coolTime * amount / capacity)));
		accessor.liquidFuel$setActiveFuel(BlazeBurnerBlockEntity.FuelType.NORMAL);
		self.updateBlockState();
		fuelInput.drain(amount, IFluidHandler.FluidAction.EXECUTE);
		self.notifyUpdate();
	}

	@Unique
	private int liquidFuel$getCoolTime(FluidStack fluidStack)
	{
		if (level != null)
		{
			Optional<LiquidCooling> recipe = level.getRecipeManager()
					.getRecipeFor(RecipeRegistry.LIQUIDCOOLING.get(), new FluidContainer(fluidStack), level);
			if (recipe.isPresent())
			{
				return recipe.get().getCooltime();
			}
		}
		if (fluidStack.getFluid().is(Tags.SNOW_GOLEM_FREEZER_FUEL_REGULAR))
		{
			return 1600;
		}
		return 0;
	}
}
