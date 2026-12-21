package com.frnc.create_better_liquid_fuel.liquidburner;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 雪傀儡冷却室(流体包裹)的液体冷却配方: 液体 → 冷却时间。
 * {@code cooltime} 按满罐 1000 mB 定义("每 1000 mB 液体的冷却 tick 数"),
 * 实际消耗时按罐内液体量比例折算。
 */
public class LiquidCooling implements Recipe<FluidContainer>
{
	private final ResourceLocation id;
	private final FluidStack fluid;
	private final int cooltime;

	public LiquidCooling(ResourceLocation id, FluidStack fluid, int cooltime)
	{
		this.id = id;
		this.fluid = fluid;
		this.cooltime = cooltime;
	}

	public FluidStack getFluid()
	{
		return fluid;
	}

	public int getCooltime()
	{
		return cooltime;
	}

	@Override
	public boolean matches(FluidContainer container, Level level)
	{
		return fluid.isFluidEqual(container.getFluid());
	}

	@Override
	public ItemStack assemble(FluidContainer container, RegistryAccess access)
	{
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess access)
	{
		return ItemStack.EMPTY;
	}

	@Override
	public ResourceLocation getId()
	{
		return id;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return Serializer.INSTANCE;
	}

	@Override
	public RecipeType<?> getType()
	{
		return RecipeRegistry.LIQUIDCOOLING.get();
	}

	public static class Serializer implements RecipeSerializer<LiquidCooling>
	{
		public static final Serializer INSTANCE = new Serializer();

		@Override
		public LiquidCooling fromJson(ResourceLocation id, JsonObject json)
		{
			String fluidName = GsonHelper.getAsString(json, "fluid");
			ResourceLocation fluidId = ResourceLocation.tryParse(fluidName);
			Fluid fluid = fluidId == null ? null : ForgeRegistries.FLUIDS.getValue(fluidId);
			if (fluid == null)
			{
				throw new IllegalArgumentException("Unknown fluid: " + fluidName);
			}
			int cooltime = GsonHelper.getAsInt(json, "cooltime");
			return new LiquidCooling(id, new FluidStack(fluid, 1000), cooltime);
		}

		@Override
		public LiquidCooling fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
		{
			Fluid fluid = buf.readRegistryIdSafe(Fluid.class);
			int cooltime = buf.readVarInt();
			return new LiquidCooling(id, new FluidStack(fluid, 1000), cooltime);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, LiquidCooling recipe)
		{
			buf.writeRegistryId(ForgeRegistries.FLUIDS, recipe.fluid.getFluid());
			buf.writeVarInt(recipe.cooltime);
		}
	}
}
