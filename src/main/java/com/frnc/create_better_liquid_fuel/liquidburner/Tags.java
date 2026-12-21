package com.frnc.create_better_liquid_fuel.liquidburner;

import com.frnc.create_better_liquid_fuel.CreateBetterLiquidFuel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/**
 * 液体燃料标签定义(数据包驱动):
 * <ul>
 *   <li>{@code blaze_burner_fuel_regular} — 烈焰人燃烧室的普通燃料(默认 1600 tick / 1000 mB)</li>
 *   <li>{@code blaze_burner_fuel_special} — 烈焰人燃烧室的喷火/超热燃料(默认 1000 tick / 1000 mB)</li>
 *   <li>{@code blaze_burner_fuel_all} — 烈焰人燃烧室储罐验证器门槛</li>
 *   <li>{@code snow_golem_freezer_fuel_regular} — 雪傀儡冷却室的普通冷却液(默认 1600 tick / 1000 mB)</li>
 *   <li>{@code snow_golem_freezer_fuel_all} — 雪傀儡冷却室储罐验证器门槛</li>
 * </ul>
 * 烈焰人燃烧室与雪傀儡冷却室的数据文件彼此独立, 互不影响。
 */
public class Tags
{
	public static final TagKey<Fluid> BLAZE_BURNER_FUEL_SPECIAL = tag("blaze_burner_fuel_special");
	public static final TagKey<Fluid> BLAZE_BURNER_FUEL_REGULAR = tag("blaze_burner_fuel_regular");
	public static final TagKey<Fluid> BLAZE_BURNER_FUEL_ALL = tag("blaze_burner_fuel_all");
	public static final TagKey<Fluid> SNOW_GOLEM_FREEZER_FUEL_REGULAR = tag("snow_golem_freezer_fuel_regular");
	public static final TagKey<Fluid> SNOW_GOLEM_FREEZER_FUEL_ALL = tag("snow_golem_freezer_fuel_all");

	private static TagKey<Fluid> tag(String name)
	{
		return FluidTags.create(ResourceLocation.fromNamespaceAndPath(CreateBetterLiquidFuel.MOD_ID, name));
	}
}
