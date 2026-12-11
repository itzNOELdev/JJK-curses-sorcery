package radon.jujutsu_kaisen.client.gui.overlay;


import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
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

public class CursedEnergyOverlay {
    private static final float SCALE = 0.6F;
    private static final float INV_SCALE = 1.0F / SCALE;
    private static final String KEY_OUTPUT_BOOST = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.output_boost";
    private static final String KEY_OUTPUT = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.output";
    private static final String KEY_EXPERIENCE = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.experience";
    private static final String KEY_TRANSFIGURED_SOULS = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.transfigured_souls";
    private static final String KEY_BURNOUT = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.burnout";
    private static final String KEY_COOLDOWN = "gui." + JujutsuKaisen.MOD_ID + ".cursed_energy_overlay.cooldown";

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

        int textX = Math.round(20 * INV_SCALE);
        int aboveY = 26;
        int lineStep = mc.font.lineHeight - 1;
        boolean hrBody = sorcererData.hasTrait(Trait.HEAVENLY_RESTRICTION_BODY);

        if (!hrBody) {
            pGuiGraphics.text(mc.font, Component.translatable(KEY_OUTPUT_BOOST, Math.round(sorcererData.getOutputBoost() * 100.0F)),
                    textX, Math.round(aboveY * INV_SCALE), 0xFFFFFFFF);
            aboveY += lineStep;
            pGuiGraphics.text(mc.font, Component.translatable(KEY_OUTPUT, Math.round(sorcererData.getOutput() * 100)),
                    textX, Math.round(aboveY * INV_SCALE), 0xFFFFFFFF);
            aboveY += lineStep;
        }

        pGuiGraphics.text(mc.font, Component.translatable(KEY_EXPERIENCE, sorcererData.getExperience()),
                textX, Math.round(aboveY * INV_SCALE), 0xFFFFFFFF);
        aboveY += lineStep;

        if (!hrBody && sorcererData.hasActiveTechnique(JJKCursedTechniques.IDLE_TRANSFIGURATION.get())) {
            pGuiGraphics.text(mc.font, Component.translatable(KEY_TRANSFIGURED_SOULS,
                    idleTransfigurationData.getTransfiguredSouls()), textX, Math.round(aboveY * INV_SCALE), 0xFFFFFFFF);
            aboveY += lineStep;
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
                    Math.round(23 * INV_SCALE), Math.round((aboveY + 3.0F) * INV_SCALE), 0xFFFFFFFF);
            aboveY += 4;
        }

        final int[] belowY = {aboveY + mc.font.lineHeight};

        int burnout = sorcererData.getBurnout();

        if (burnout > 0) {
            pGuiGraphics.text(mc.font, Component.translatable(KEY_BURNOUT, Math.round((float) burnout / 20))
                    .withStyle(ChatFormatting.DARK_RED), textX, Math.round(belowY[0] * INV_SCALE), 0xFFFFFFFF);
            belowY[0] += mc.font.lineHeight;
        }

        ItemStack mainHand = mc.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!mainHand.isEmpty()) {
            belowY[0] = drawImbuementCooldowns(mc, pGuiGraphics, mainHand, abilityData, textX, belowY[0]);
        }
        ItemStack offHand = mc.player.getItemInHand(InteractionHand.OFF_HAND);
        if (!offHand.isEmpty()) {
            belowY[0] = drawImbuementCooldowns(mc, pGuiGraphics, offHand, abilityData, textX, belowY[0]);
        }
        CuriosUtil.forEachHandSlot(mc.player, stack ->
                belowY[0] = drawImbuementCooldowns(mc, pGuiGraphics, stack, abilityData, textX, belowY[0]));

        for (Ability ability : abilityData.getToggled()) {
            if (!(ability instanceof IAttack)) continue;

            int cooldown = abilityData.getRemainingCooldown(ability);

            if (cooldown > 0) {
                pGuiGraphics.text(mc.font, Component.translatable(KEY_COOLDOWN, ability.getName(), Math.round((float) cooldown / 20)),
                        textX, Math.round(belowY[0] * INV_SCALE), 0xFFFFFFFF);
                belowY[0] += mc.font.lineHeight;
            }
        }

        Ability channeled = abilityData.getChanneled();

        if (channeled instanceof IAttack) {
            int cooldown = abilityData.getRemainingCooldown(channeled);

            if (cooldown > 0) {
                pGuiGraphics.text(mc.font, Component.translatable(KEY_COOLDOWN, channeled.getName(), Math.round((float) cooldown / 20)),
                        textX, Math.round(belowY[0] * INV_SCALE), 0xFFFFFFFF);
            }
        }

        pGuiGraphics.pose().popMatrix();
    };

    private static int drawImbuementCooldowns(Minecraft mc, GuiGraphicsExtractor graphics, ItemStack stack,
                                              IAbilityData abilityData, int textX, int belowY) {
        for (Ability ability : ImbuementHandler.getFullImbuements(stack)) {
            int cooldown = abilityData.getRemainingCooldown(ability);

            if (cooldown > 0) {
                graphics.text(mc.font, Component.translatable(KEY_COOLDOWN, ability.getName(), Math.round((float) cooldown / 20)),
                        textX, Math.round(belowY * INV_SCALE), 0xFFFFFFFF);
                belowY += mc.font.lineHeight;
            }
        }
        return belowY;
    }
}
