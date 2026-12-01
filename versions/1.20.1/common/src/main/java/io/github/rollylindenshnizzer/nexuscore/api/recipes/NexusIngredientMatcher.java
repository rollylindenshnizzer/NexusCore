package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class NexusIngredientMatcher {
    private NexusIngredientMatcher() {
    }

    public static int requiredCount(List<NexusCountedIngredient> ingredients) {
        return ingredients.stream().mapToInt(NexusCountedIngredient::count).sum();
    }

    public static boolean matches(List<NexusCountedIngredient> ingredients, List<ItemStack> stacks) {
        return stacks.stream().mapToInt(ItemStack::getCount).sum() == requiredCount(ingredients) && acceptsPartial(ingredients, stacks);
    }

    public static int maximumAccepted(List<NexusCountedIngredient> ingredients, List<ItemStack> existing, ItemStack offered) {
        if (offered.isEmpty() || !acceptsPartial(ingredients, existing)) {
            return 0;
        }
        int present = existing.stream().mapToInt(ItemStack::getCount).sum();
        int upper = Math.min(offered.getCount(), requiredCount(ingredients) - present);
        if (upper <= 0) {
            return 0;
        }
        List<ItemStack> trial = new ArrayList<>(existing);
        trial.add(offered.copyWithCount(1));
        int lower = 0;
        while (lower < upper) {
            int middle = (lower + upper + 1) / 2;
            trial.set(trial.size() - 1, offered.copyWithCount(middle));
            if (acceptsPartial(ingredients, trial)) {
                lower = middle;
            } else {
                upper = middle - 1;
            }
        }
        return lower;
    }

    public static boolean acceptsPartial(List<NexusCountedIngredient> ingredients, List<ItemStack> stacks) {
        int required = requiredCount(ingredients);
        int total = stacks.stream().mapToInt(ItemStack::getCount).sum();
        if (total > required) {
            return false;
        }
        if (total == 0) {
            return true;
        }
        int nodes = stacks.size() + ingredients.size() + 2;
        int source = nodes - 2;
        int sink = nodes - 1;
        int[][] residual = new int[nodes][nodes];
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty() || stack.getCount() <= 0) {
                continue;
            }
            residual[source][i] = stack.getCount();
            boolean any = false;
            for (int j = 0; j < ingredients.size(); j++) {
                if (ingredients.get(j).ingredient().test(stack)) {
                    residual[i][stacks.size() + j] = stack.getCount();
                    any = true;
                }
            }
            if (!any) {
                return false;
            }
        }
        for (int j = 0; j < ingredients.size(); j++) {
            residual[stacks.size() + j][sink] = ingredients.get(j).count();
        }
        int flow = 0;
        while (flow < total) {
            int[] parent = new int[nodes];
            Arrays.fill(parent, -1);
            parent[source] = source;
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            queue.add(source);
            while (!queue.isEmpty() && parent[sink] < 0) {
                int current = queue.removeFirst();
                for (int next = 0; next < nodes; next++) {
                    if (parent[next] < 0 && residual[current][next] > 0) {
                        parent[next] = current;
                        queue.addLast(next);
                    }
                }
            }
            if (parent[sink] < 0) {
                return false;
            }
            int augment = total - flow;
            for (int next = sink; next != source; next = parent[next]) {
                augment = Math.min(augment, residual[parent[next]][next]);
            }
            for (int next = sink; next != source; next = parent[next]) {
                residual[parent[next]][next] -= augment;
                residual[next][parent[next]] += augment;
            }
            flow += augment;
        }
        return true;
    }
}
