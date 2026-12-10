package radon.jujutsu_kaisen.item.cursed_tool;


import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.AbilityStopEvent;
import radon.jujutsu_kaisen.ability.AbilityTriggerEvent;
import radon.jujutsu_kaisen.ability.IAttack;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;
import radon.jujutsu_kaisen.item.registry.JJKDataComponentTypes;
import radon.jujutsu_kaisen.util.CuriosUtil;

import java.util.ArrayList;
import java.util.List;

public class MimicryKatanaItem extends KatanaItem {
    public MimicryKatanaItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public boolean onDroppedByPlayer(@NotNull ItemStack item, @NotNull Player player) {
        return false;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack pStack, @NotNull ServerLevel pLevel, @NotNull Entity pEntity, @Nullable net.minecraft.world.entity.EquipmentSlot slot) {
        super.inventoryTick(pStack, pLevel, pEntity, slot);

        IJujutsuCapability cap = pEntity.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        IAbilityData data = cap.getAbilityData();

        if (!data.hasToggled(JJKAbilities.AUTHENTIC_MUTUAL_LOVE.get())) {
            pStack.shrink(1);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @NotNull TooltipContext pContext, TooltipDisplay display, @NotNull Consumer<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pContext, display, pTooltipComponents, pIsAdvanced);

        CursedTechnique technique = pStack.get(JJKDataComponentTypes.CURSED_TECHNIQUE);

        if (technique == null) return;

        pTooltipComponents.accept(Component.translatable(String.format("item.%s.mimicry_katana.technique", JujutsuKaisen.MOD_ID), technique.getName().copy().withStyle(ChatFormatting.DARK_PURPLE)));
    }

    @EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onAbilityTrigger(AbilityTriggerEvent.Post event) {
            LivingEntity owner = event.getEntity();

            Ability ability = event.getAbility();

            CursedTechnique technique = JJKCursedTechniques.getTechnique(ability);

            if (technique == null) return;

            if (ability.getActivationType(owner) == Ability.ActivationType.INSTANT || ability instanceof IAttack) {
                List<ItemStack> stacks = new ArrayList<>();
                stacks.add(owner.getItemInHand(InteractionHand.MAIN_HAND));
                stacks.addAll(CuriosUtil.findSlots(owner, owner.getMainArm() == HumanoidArm.RIGHT ? "right_hand" : "left_hand"));
                stacks.removeIf(ItemStack::isEmpty);

                for (ItemStack stack : stacks) {
                    if (!(stack.getItem() instanceof MimicryKatanaItem)) continue;

                    if (stack.get(JJKDataComponentTypes.CURSED_TECHNIQUE) == technique) {
                        stack.shrink(1);
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onAbilityStop(AbilityStopEvent event) {
            Ability ability = event.getAbility();

            CursedTechnique technique = JJKCursedTechniques.getTechnique(ability);

            if (technique == null) return;

            LivingEntity owner = event.getEntity();

            List<ItemStack> stacks = new ArrayList<>();
            stacks.add(owner.getItemInHand(InteractionHand.MAIN_HAND));
            stacks.addAll(CuriosUtil.findSlots(owner, owner.getMainArm() == HumanoidArm.RIGHT ? "right_hand" : "left_hand"));
            stacks.removeIf(ItemStack::isEmpty);

            for (ItemStack stack : stacks) {
                if (!(stack.getItem() instanceof MimicryKatanaItem)) continue;

                if (stack.get(JJKDataComponentTypes.CURSED_TECHNIQUE) == technique) {
                    stack.shrink(1);
                }
            }
        }
    }
}