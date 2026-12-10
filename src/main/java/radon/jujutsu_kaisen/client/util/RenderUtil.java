package radon.jujutsu_kaisen.client.util;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

public final class RenderUtil {
    private RenderUtil() {
    }

    public static void renderEntityInInventoryFollowsAngle(GuiGraphicsExtractor graphics, int x, int y, int scale,
                                                           float yOffset, float yaw, float pitch, LivingEntity entity) {
        int halfWidth = Math.max(12, (int) Math.ceil(entity.getBbWidth() * scale));
        int halfHeight = Math.max(12, (int) Math.ceil(entity.getBbHeight() * scale));
        InventoryScreen.renderEntityInInventoryFollowsAngle(graphics, x - halfWidth, y - halfHeight, x + halfWidth,
                y + halfHeight, scale, yOffset, yaw, pitch, entity);
    }
}
