package com.frnc.create_better_liquid_fuel.compat.jei;

import com.frnc.create_better_liquid_fuel.CreateBetterLiquidFuel;
import com.frnc.create_better_liquid_fuel.compat.fluidlogistics.FreezerJeiCompat;
import com.frnc.create_better_liquid_fuel.liquidburner.LiquidCooling;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.ITextWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;

import java.util.List;
import java.util.Locale;

/**
 * JEI 分类:{@code create_better_liquid_fuel:liquidcooling} 配方 —— 液体冷却液在雪傀儡冷却室里用多久。
 *
 * <p>左槽显示配方流体(一整罐 1000 mB),右半部分文字显示冷却时间。
 * 界面尺寸与绘制方式与 {@link LiquidBurningCategory} 保持一致。
 */
public class LiquidCoolingCategory implements IRecipeCategory<LiquidCooling>
{
	/** 与 {@link com.frnc.create_better_liquid_fuel.liquidburner.RecipeRegistry} 注册的配方类型同 ID。 */
	public static final RecipeType<LiquidCooling> TYPE =
			new RecipeType<>(CreateBetterLiquidFuel.id("liquidcooling"), LiquidCooling.class);

	private static final int WIDTH = 148;
	/** 一行文字 + 一个流体槽 */
	private static final int HEIGHT = 36;
	private static final int SLOT_X = 5;
	private static final int SLOT_Y = 20;
	private static final int TEXT_X = 30;
	private static final int TEXT_Y = 5;
	private static final int LINE_SPACING = 4;
	/** 深灰:与 JEI 浅色配方底板对比足够,和原版 GUI 文字观感一致 */
	private static final int TEXT_COLOR = 0xFF404040;

	private final IDrawable background;
	private final IDrawable icon;

	public LiquidCoolingCategory(IGuiHelper guiHelper)
	{
		this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
		// 图标用雪傀儡冷却室;未安装流体包裹时退回雪球,避免在此直接引用可选模组的类
		ItemStack iconStack = ModList.get().isLoaded(FreezerJeiCompat.MOD_ID)
				? FreezerJeiCompat.getSnowGolemFreezerStack()
				: new ItemStack(Items.SNOWBALL);
		this.icon = guiHelper.createDrawableItemStack(iconStack);
	}

	@Override
	public RecipeType<LiquidCooling> getRecipeType()
	{
		return TYPE;
	}

	@Override
	public Component getTitle()
	{
		return Component.translatable("create_better_liquid_fuel.jei.liquid_cooling");
	}

	@Override
	public IDrawable getBackground()
	{
		return background;
	}

	@Override
	public IDrawable getIcon()
	{
		return icon;
	}

	/** 输入:一整罐(1000 mB)流体,槽内按容量显示流体量 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, LiquidCooling recipe, IFocusGroup focuses)
	{
		builder.addInputSlot(SLOT_X, SLOT_Y)
				.setStandardSlotBackground()
				.setFluidRenderer(recipe.getFluid().getAmount(), true, 16, 16)
				.addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluid())
				.setSlotName("fluid");
	}

	/** 右侧文字:冷却时间(配方数值按满罐 1000 mB 定义) */
	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, LiquidCooling recipe, IFocusGroup focuses)
	{
		List<FormattedText> lines = List.of(
				Component.translatable("create_better_liquid_fuel.jei.cooling_time",
						seconds(recipe.getCooltime())));

		ITextWidget text = builder.addText(lines, WIDTH - TEXT_X, HEIGHT)
				.setPosition(TEXT_X, TEXT_Y)
				.setColor(TEXT_COLOR)
				.setShadow(true);
		text.setLineSpacing(LINE_SPACING);
	}

	/** 配方里的时间是 tick(20 tick = 1 秒),展示成秒;不能整除时保留一位小数 */
	private static String seconds(int ticks)
	{
		if (ticks % 20 == 0)
		{
			return Integer.toString(ticks / 20);
		}
		return String.format(Locale.ROOT, "%.1f", ticks / 20.0);
	}
}
