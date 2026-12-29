package com.fox2code.tfcah.client;

import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;

public final class ForgeRuleAccessor {
    public enum Order {
        ANY,
        LAST,
        NOT_LAST,
        SECOND_LAST,
        THIRD_LAST
    }

    private ForgeRuleAccessor() {}

    public static ForgeStep getForgeStep(ForgeRule rule) {
        String name = rule.name();
        if (name.startsWith("HIT_")) return ForgeStep.HIT_LIGHT;
        if (name.startsWith("DRAW_")) return ForgeStep.DRAW;
        if (name.startsWith("PUNCH_")) return ForgeStep.PUNCH;
        if (name.startsWith("BEND_")) return ForgeStep.BEND;
        if (name.startsWith("UPSET_")) return ForgeStep.UPSET;
        if (name.startsWith("SHRINK_")) return ForgeStep.SHRINK;
        return null;
    }

    public static boolean isHitRule(ForgeRule rule) {
        return rule.name().startsWith("HIT_");
    }

    public static Order getOrder(ForgeRule rule) {
        String name = rule.name();
        if (name.endsWith("_SECOND_LAST")) return Order.SECOND_LAST;
        if (name.endsWith("_THIRD_LAST")) return Order.THIRD_LAST;
        if (name.endsWith("_NOT_LAST")) return Order.NOT_LAST;
        if (name.endsWith("_LAST")) return Order.LAST;
        return Order.ANY;
    }
}
