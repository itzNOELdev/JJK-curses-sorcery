package radon.jujutsu_kaisen.item.veil;


import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import radon.jujutsu_kaisen.block.entity.JJKBlockEntities;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.veil.modifier.Modifier;
import radon.jujutsu_kaisen.item.veil.modifier.ModifierUtils;

import java.util.ArrayList;
import java.util.List;

public class VeilRodItem extends BlockItem {
    public VeilRodItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }

    public static List<Modifier> getModifiers(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (data == null) return List.of();

        return ModifierUtils.getModifiers(data.copyTagWithoutId());
    }

    public static void setModifier(ItemStack stack, int index, Modifier modifier) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag nbt = data == null ? new CompoundTag() : data.copyTagWithoutId();
        ModifierUtils.setModifier(nbt, index, modifier);
        stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(JJKBlockEntities.VEIL_ROD.get(), nbt));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @NotNull TooltipContext pContext, TooltipDisplay display, @NotNull Consumer<Component> pTooltip, @NotNull TooltipFlag pFlag) {
        super.appendHoverText(pStack, pContext, display, pTooltip, pFlag);

        List<Component> modifiers = new ArrayList<>();
        modifiers.add(CommonComponents.EMPTY);
        modifiers.add(Component.translatable(String.format("item.%s.veil_rod_item.modifiers", JujutsuKaisen.MOD_ID)).withStyle(ChatFormatting.DARK_BLUE));

        boolean success = false;

        for (Modifier modifier : getModifiers(pStack)) {
            if (modifier.getType() == Modifier.Type.NONE) continue;
            modifiers.add(CommonComponents.space().append(modifier.getComponent()));
            success = true;
        }

        if (success) {
            modifiers.forEach(pTooltip);
        }
    }
}
