package radon.jujutsu_kaisen.client.gui.overlay;


import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.IAttack;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.idle_transfiguration.IIdleTransfigurationData;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.imbuement.ImbuementHandler;
import radon.jujutsu_kaisen.util.CuriosUtil;

import java.util.ArrayList;
import java.util.List;

public class CursedEnergyOverlay {
    private static final float SCALE = 0.6F;
    public static Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/gui/overlay/energy_bar.png");
    public static GuiLayer OVERLAY = (pGuiGraphics, pPartialTick) -> {
        Minecraft mc = Minecraft.getInstance();

        if (mc.gui.hud.isHidden()) return;

        if (mc.player == null) return;

        IJujutsuCapability cap = mc.player.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData sorcererData = cap.getSorcererData();
        IAbilityData abilityData = cap.getAbilityData();
        IIdleTransfigurationData idleTransfigurationData = cap.getIdleTransfigurationData();

        pGuiGraphics.pose().pushMatrix();
        pGuiGraphics.pose().scale(SCALE, SCALE);

        List<Component> above = new ArrayList<>();

        if (!sorcererData.hasTrait(Trait.HEAVENLY_RESTRICTION_BODY)) {
            above.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.output_boost", JujutsuKaisen.MOD_ID), Math.round(sorcererData.getOutputBoost() * 100.0F)));
            above.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.output", JujutsuKaisen.MOD_ID), Math.round(sorcererData.getOutput() * 100)));
        }

        above.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.experience", JujutsuKaisen.MOD_ID), sorcererData.getExperience()));

        if (!sorcererData.hasTrait(Trait.HEAVENLY_RESTRICTION_BODY)) {
            if (sorcererData.hasActiveTechnique(JJKCursedTechniques.IDLE_TRANSFIGURATION.get())) {
                above.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.transfigured_souls", JujutsuKaisen.MOD_ID),
                        idleTransfigurationData.getTransfiguredSouls()));
            }
        }

        int aboveY = 26;

        for (Component line : above) {
            pGuiGraphics.text(mc.font, line, Math.round(20 * (1.0F / SCALE)), Math.round(aboveY * (1.0F / SCALE)), 0xFFFFFFFF);
            aboveY += mc.font.lineHeight - 1;
        }
        pGuiGraphics.pose().popMatrix();

        if (sorcererData.getEnergy() > 0.0F) {
            Vector3f color = sorcererData.isInZone() ? ParticleColors.BLACK_FLASH : ARGB.vector3fFromRGB24(sorcererData.getCursedEnergyColor());
            int tint = ARGB.colorFromVector3f(color);

            pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 20, aboveY, 0, 0, 93, 10, 93, 18, tint);

            float energyWidth = (sorcererData.getEnergy() / sorcererData.getMaxEnergy()) * 93.0F;
            pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 20, aboveY + 1, 0, 10, (int) energyWidth, 8, 93, 18, tint);
        }

        pGuiGraphics.pose().pushMatrix();
        pGuiGraphics.pose().scale(SCALE, SCALE);

        if (sorcererData.getEnergy() > 0.0F) {
            pGuiGraphics.text(mc.font, String.format("%.1f / %.1f", sorcererData.getEnergy(), sorcererData.getMaxEnergy()),
                    Math.round(23 * (1.0F / SCALE)), Math.round((aboveY + 3.0F) * (1.0F / SCALE)), 0xFFFFFFFF);
            aboveY += 4;
        }

        List<Component> below = new ArrayList<>();

        int burnout = sorcererData.getBurnout();

        if (burnout > 0) {
            below.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.burnout", JujutsuKaisen.MOD_ID), Math.round((float) burnout / 20)).withStyle(ChatFormatting.DARK_RED));
        }

        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(mc.player.getItemInHand(InteractionHand.MAIN_HAND));
        stacks.add(mc.player.getItemInHand(InteractionHand.OFF_HAND));
        stacks.addAll(CuriosUtil.findSlots(mc.player, "right_hand"));
        stacks.addAll(CuriosUtil.findSlots(mc.player, "left_hand"));

        stacks.removeIf(ItemStack::isEmpty);

        for (ItemStack stack : stacks) {
            for (Ability ability : ImbuementHandler.getFullImbuements(stack)) {
                int cooldown = abilityData.getRemainingCooldown(ability);

                if (cooldown > 0) {
                    below.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.cooldown", JujutsuKaisen.MOD_ID), ability.getName(), Math.round((float) cooldown / 20)));
                }
            }
        }

        for (Ability ability : abilityData.getToggled()) {
            if (!(ability instanceof IAttack)) continue;

            int cooldown = abilityData.getRemainingCooldown(ability);

            if (cooldown > 0) {
                below.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.cooldown", JujutsuKaisen.MOD_ID), ability.getName(), Math.round((float) cooldown / 20)));
            }
        }

        Ability channeled = abilityData.getChanneled();

        if (channeled instanceof IAttack) {
            int cooldown = abilityData.getRemainingCooldown(channeled);

            if (cooldown > 0) {
                below.add(Component.translatable(String.format("gui.%s.cursed_energy_overlay.cooldown", JujutsuKaisen.MOD_ID), channeled.getName(), Math.round((float) cooldown / 20)));
            }
        }

        int belowY = aboveY + mc.font.lineHeight;

        for (Component line : below) {
            pGuiGraphics.text(mc.font, line, Math.round(20 * (1.0F / SCALE)), Math.round(belowY * (1.0F / SCALE)), 0xFFFFFFFF);
            belowY += mc.font.lineHeight;
        }

        pGuiGraphics.pose().popMatrix();
    };
}
