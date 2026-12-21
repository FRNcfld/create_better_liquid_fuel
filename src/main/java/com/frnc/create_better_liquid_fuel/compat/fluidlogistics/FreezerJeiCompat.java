package com.frnc.create_better_liquid_fuel.compat.fluidlogistics;

import com.yision.fluidlogistics.registry.AllBlocks;
import net.minecraft.world.item.ItemStack;

/**
 * 流体包裹(可选软依赖)的 JEI 联动辅助。
 * 只有先用 {@link net.minecraftforge.fml.ModList#isLoaded(String)} 确认模组已加载时才可调用本类,
 * 未安装时本类不会被类加载, 不会因为缺少可选模组而报错。
 */
public final class FreezerJeiCompat
{
	/** 流体包裹的 modId */
	public static final String MOD_ID = "fluidlogistics";

	private FreezerJeiCompat()
	{
	}

	/** 雪傀儡冷却室方块物品, 用作 JEI 分类催化剂与图标 */
	public static ItemStack getSnowGolemFreezerStack()
	{
		return AllBlocks.SNOW_GOLEM_FREEZER.asStack();
	}
}
