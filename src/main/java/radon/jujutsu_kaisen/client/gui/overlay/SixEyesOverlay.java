package radon.jujutsu_kaisen.client.gui.overlay;


import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.util.RotationUtil;
import radon.jujutsu_kaisen.util.SorcererUtil;

import java.util.ArrayList;
import java.util.List;

public class SixEyesOverlay {
    private static final String KEY_TECHNIQUES = "gui." + JujutsuKaisen.MOD_ID + ".six_eyes_overlay.cursed_techniques";
    private static final String KEY_GRADE = "gui." + JujutsuKaisen.MOD_ID + ".six_eyes_overlay.grade";
    private static final String KEY_EXPERIENCE = "gui." + JujutsuKaisen.MOD_ID + ".six_eyes_overlay.experience";
    private static final List<Component> LINES = new ArrayList<>(3);

    public static GuiLayer OVERLAY = (pGuiGraphics, pPartialTick) -> {
        Minecraft mc = Minecraft.getInstance();

        if (mc.gui.hud.isHidden()) return;

        if (mc.level == null || mc.player == null) return;

        IJujutsuCapability cap = mc.player.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData data = cap.getSorcererData();

        if (!data.hasTrait(Trait.SIX_EYES)) return;

        if (!(RotationUtil.getLookAtHit(mc.player, 64.0D) instanceof EntityHitResult hit)) return;

        if (!(hit.getEntity() instanceof LivingEntity target)) return;

        ClientVisualHandler.ClientData client = ClientVisualHandler.get(target);

        if (client == null) return;

        if (client.traits.contains(Trait.HEAVENLY_RESTRICTION_BODY)) return;

        LINES.clear();

        if (!client.techniques.isEmpty()) {
            String joined;
            if (client.techniques.size() == 1) {
                joined = client.techniques.iterator().next().getName().getString();
            } else {
                StringBuilder sb = new StringBuilder();
                for (CursedTechnique technique : client.techniques) {
                    if (!sb.isEmpty()) sb.append(", ");
                    sb.append(technique.getName().getString());
                }
                joined = sb.toString();
            }
            LINES.add(Component.translatable(KEY_TECHNIQUES, joined));
        }

        LINES.add(Component.translatable(KEY_GRADE, SorcererUtil.getGrade(client.experience).getName()));
        LINES.add(Component.translatable(KEY_EXPERIENCE, client.experience));

        int offset = 0;

        for (int i = 0, size = LINES.size(); i < size; i++) {
            int w = mc.font.width(LINES.get(i));
            if (w > offset) {
                offset = w;
            }
        }

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        int x = (width - offset) / 2;
        int y = (height - ((LINES.size() - 1) * mc.font.lineHeight + 8)) / 2;

        for (int i = 0, size = LINES.size(); i < size; i++) {
            pGuiGraphics.text(mc.font, LINES.get(i), x, y, 53503);
            y += mc.font.lineHeight;
        }
    };
}
