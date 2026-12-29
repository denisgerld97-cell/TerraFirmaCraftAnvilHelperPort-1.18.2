package com.fox2code.tfcah.client;

import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.ForgeSteps;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Exact BFS solver for TerraFirmaCraft 1.18.2 anvils.
 * Guarantees the shortest valid sequence of ForgeSteps to reach target while
 * staying inside [0, ForgeStep.LIMIT] and satisfying all recipe rules (for "Perfectly Forged").
 */
public final class OptimalAnvilSolver {
    private static final int MIN_WORK = 0;
    private static final int MAX_WORK = ForgeStep.LIMIT;
    private static final ForgeStep[] STEPS = ForgeStep.VALUES;
    private static final int NONE = STEPS.length;
    private static final int BASE = NONE + 1; // 9 when there are 8 steps

    private OptimalAnvilSolver() {}

    public static ForgeStep findNextStep(Forging forging, Level level) {
        if (forging == null || level == null) return null;
        AnvilRecipe recipe = forging.getRecipe(level);
        if (recipe == null) return null;

        int target = forging.getWorkTarget();
        int work = forging.getWork();
        ForgeSteps last = forging.getSteps();

        ForgeRule[] rules = recipe.getRules();
        if (rules == null) return null;

        int s0 = last != null ? stepIndex(last.last()) : NONE;
        int s1 = last != null ? stepIndex(last.secondLast()) : NONE;
        int s2 = last != null ? stepIndex(last.thirdLast()) : NONE;

        if (work == target && rulesSatisfied(rules, s0, s1, s2)) {
            return null;
        }

        final int base2 = BASE * BASE;
        final int base3 = base2 * BASE;
        final int totalStates = (MAX_WORK + 1) * base3;

        boolean[] visited = new boolean[totalStates];
        int[] firstMove = new int[totalStates];
        Arrays.fill(firstMove, -1);

        int start = encode(work, s0, s1, s2, base3, base2);
        if (start < 0 || start >= totalStates) return null;

        ArrayDeque<Integer> queue = new ArrayDeque<>();
        visited[start] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            int state = queue.poll();
            int curWork = state / base3;
            int rem = state % base3;
            int cs0 = rem / base2;
            rem %= base2;
            int cs1 = rem / BASE;
            int fm = firstMove[state];

            for (int m = 0; m < STEPS.length; m++) {
                int nextWork = curWork + STEPS[m].step();
                if (nextWork < MIN_WORK || nextWork > MAX_WORK) continue;

                int ns0 = m;
                int ns1 = cs0;
                int ns2 = cs1;
                int nextFirst = (fm == -1) ? m : fm;

                if (nextWork == target && rulesSatisfied(rules, ns0, ns1, ns2)) {
                    return STEPS[nextFirst];
                }

                int nextState = encode(nextWork, ns0, ns1, ns2, base3, base2);
                if (!visited[nextState]) {
                    visited[nextState] = true;
                    firstMove[nextState] = nextFirst;
                    queue.add(nextState);
                }
            }
        }
        return null;
    }

    private static int encode(int work, int s0, int s1, int s2, int base3, int base2) {
        if (work < MIN_WORK || work > MAX_WORK) return -1;
        return work * base3 + s0 * base2 + s1 * BASE + s2;
    }

    private static int stepIndex(ForgeStep step) {
        if (step == null) return NONE;
        for (int i = 0; i < STEPS.length; i++) {
            if (STEPS[i] == step) return i;
        }
        return NONE;
    }

    private static boolean rulesSatisfied(ForgeRule[] rules, int s0, int s1, int s2) {
        for (ForgeRule rule : rules) {
            if (!matchesRule(rule, s0, s1, s2)) return false;
        }
        return true;
    }

    private static boolean matchesRule(ForgeRule rule, int s0, int s1, int s2) {
        if (rule == null) return true;
        ForgeRuleAccessor.Order order = ForgeRuleAccessor.getOrder(rule);
        return switch (order) {
            case LAST -> stepMatchesRule(rule, s0);
            case SECOND_LAST -> stepMatchesRule(rule, s1);
            case THIRD_LAST -> stepMatchesRule(rule, s2);
            case NOT_LAST -> stepMatchesRule(rule, s1) || stepMatchesRule(rule, s2);
            case ANY -> stepMatchesRule(rule, s0) || stepMatchesRule(rule, s1) || stepMatchesRule(rule, s2);
        };
    }

    private static boolean stepMatchesRule(ForgeRule rule, int idx) {
        if (idx == NONE) return false;
        ForgeStep step = STEPS[idx];
        if (ForgeRuleAccessor.isHitRule(rule)) {
            return step == ForgeStep.HIT_LIGHT || step == ForgeStep.HIT_MEDIUM || step == ForgeStep.HIT_HARD;
        }
        ForgeStep expected = ForgeRuleAccessor.getForgeStep(rule);
        return expected != null && step == expected;
    }
}
