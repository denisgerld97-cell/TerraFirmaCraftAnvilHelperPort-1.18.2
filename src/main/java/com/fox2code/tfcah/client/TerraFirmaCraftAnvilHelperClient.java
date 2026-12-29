package com.fox2code.tfcah.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dries007.tfc.client.screen.AnvilScreen;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.ForgeSteps;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class TerraFirmaCraftAnvilHelperClient {
    private static ForgeStep nextForgeStep = null;

    // Cache last observed state so BFS only runs when something changes
    private static int cachedWork = Integer.MIN_VALUE;
    private static int cachedTarget = Integer.MIN_VALUE;
    private static AnvilRecipe cachedRecipe = null;
    private static ForgeStep cachedLast = null;
    private static ForgeStep cachedSecondLast = null;
    private static ForgeStep cachedThirdLast = null;

    private TerraFirmaCraftAnvilHelperClient() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(TerraFirmaCraftAnvilHelperClient.class);
    }

    @SubscribeEvent
    public static void onScreenDrawPre(ScreenEvent.DrawScreenEvent.Pre event) {
        Level level = Minecraft.getInstance().level;
        if (level == null || !(event.getScreen() instanceof AnvilScreen screen)) {
            clearState();
            return;
        }
        if (!(screen instanceof AnvilScreenAccessor accessor)) {
            clearState();
            return;
        }
        AnvilBlockEntity anvil = accessor.tfcah$getAnvilBlockEntity();
        if (anvil == null) {
            clearState();
            return;
        }

        Forging forging = anvil.getMainInputForging();
        if (forging == null) {
            clearState();
            return;
        }

        AnvilRecipe recipe = forging.getRecipe(level);
        if (recipe == null) {
            clearState();
            return;
        }

        int work = forging.getWork();
        int target = forging.getWorkTarget();
        ForgeSteps steps = forging.getSteps();
        ForgeStep last = steps != null ? steps.last() : null;
        ForgeStep secondLast = steps != null ? steps.secondLast() : null;
        ForgeStep thirdLast = steps != null ? steps.thirdLast() : null;

        if (work != cachedWork
                || target != cachedTarget
                || recipe != cachedRecipe
                || last != cachedLast
                || secondLast != cachedSecondLast
                || thirdLast != cachedThirdLast) {
            cachedWork = work;
            cachedTarget = target;
            cachedRecipe = recipe;
            cachedLast = last;
            cachedSecondLast = secondLast;
            cachedThirdLast = thirdLast;
            nextForgeStep = OptimalAnvilSolver.findNextStep(forging, level);
        }
    }

    private static void clearState() {
        nextForgeStep = null;
        cachedRecipe = null;
    }

    public static boolean shouldGlow(ForgeStep step) {
        return step != null && step == nextForgeStep;
    }

    public static void drawYellowBlinkBorder(PoseStack poseStack, int x, int y, int width, int height) {
        double time = (System.currentTimeMillis() % 1000L) / 1000.0;
        double pulse = 0.5 + 0.5 * Math.sin(time * Math.PI * 2.0);
        int alpha = (int) (110 + pulse * 145);
        int color = (alpha << 24) | 0xFFE600;

        int fillAlpha = (int) (35 + pulse * 70);
        int fillColor = (fillAlpha << 24) | 0xFFE600;
        GuiComponent.fill(poseStack, x, y, x + width, y + height, fillColor);
        GuiComponent.fill(poseStack, x, y, x + width, y + 1, color);
        GuiComponent.fill(poseStack, x, y + height - 1, x + width, y + height, color);
        GuiComponent.fill(poseStack, x, y, x + 1, y + height, color);
        GuiComponent.fill(poseStack, x + width - 1, y, x + width, y + height, color);
    }
}
