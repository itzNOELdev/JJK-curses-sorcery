package radon.jujutsu_kaisen.util;


import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class CuriosUtil {
    public static ItemStack findSlot(LivingEntity entity, String identifier) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(entity);

        if (optional.isEmpty()) return ItemStack.EMPTY;

        ICuriosItemHandler inventory = optional.get();

        Optional<SlotResult> result = inventory.findCurio(identifier, 0);

        if (result.isEmpty()) return ItemStack.EMPTY;

        return result.get().stack();
    }

    public static List<ItemStack> findSlots(LivingEntity entity, String... identifiers) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(entity);

        if (optional.isEmpty()) return List.of();

        ICuriosItemHandler inventory = optional.get();
        Map<String, ICurioStacksHandler> curios = inventory.getCurios();
        List<ItemStack> stacks = new ArrayList<>();

        for (String identifier : identifiers) {
            ICurioStacksHandler handler = curios.get(identifier);
            if (handler == null) continue;
            IDynamicStackHandler stackHandler = handler.getStacks();
            var activeStates = handler.getActiveStates();
            int slots = stackHandler.getSlots();
            for (int i = 0; i < slots; i++) {
                if (activeStates.size() > i && !activeStates.get(i)) continue;
                ItemStack stack = stackHandler.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    stacks.add(stack);
                }
            }
        }
        return stacks;
    }

    public static void forEachHandSlot(LivingEntity entity, Consumer<ItemStack> consumer) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(entity);
        if (optional.isEmpty()) return;

        Map<String, ICurioStacksHandler> curios = optional.get().getCurios();
        forEachSlotInHandler(curios.get("right_hand"), consumer);
        forEachSlotInHandler(curios.get("left_hand"), consumer);
    }

    private static void forEachSlotInHandler(ICurioStacksHandler handler, Consumer<ItemStack> consumer) {
        if (handler == null) return;
        IDynamicStackHandler stackHandler = handler.getStacks();
        var activeStates = handler.getActiveStates();
        int slots = stackHandler.getSlots();
        for (int i = 0; i < slots; i++) {
            if (activeStates.size() > i && !activeStates.get(i)) continue;
            ItemStack stack = stackHandler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                consumer.accept(stack);
            }
        }
    }

    public static int getMaxHandEnchantmentLevel(LivingEntity entity, Holder<Enchantment> enchantment, int baseLevel) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(entity);
        if (optional.isEmpty()) return baseLevel;

        Map<String, ICurioStacksHandler> curios = optional.get().getCurios();
        int best = maxEnchantmentLevel(curios.get("right_hand"), enchantment, baseLevel);
        return maxEnchantmentLevel(curios.get("left_hand"), enchantment, best);
    }

    private static int maxEnchantmentLevel(ICurioStacksHandler handler, Holder<Enchantment> enchantment, int best) {
        if (handler == null) return best;
        IDynamicStackHandler stackHandler = handler.getStacks();
        var activeStates = handler.getActiveStates();
        int slots = stackHandler.getSlots();
        for (int i = 0; i < slots; i++) {
            if (activeStates.size() > i && !activeStates.get(i)) continue;
            ItemStack stack = stackHandler.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            int level = stack.getEnchantmentLevel(enchantment);
            if (level > best) {
                best = level;
            }
        }
        return best;
    }

    public static void setItemInSlot(LivingEntity entity, String identifier, ItemStack stack) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(entity);

        if (optional.isEmpty()) return;

        ICuriosItemHandler inventory = optional.get();

        inventory.setEquippedCurio(identifier, 0, stack);
    }
}
