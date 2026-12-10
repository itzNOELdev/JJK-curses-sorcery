package radon.jujutsu_kaisen.client.gui.screen;


import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import radon.jujutsu_kaisen.menu.AltarMenu;

public class AltarScreen extends ItemCombinerScreen<AltarMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/gui/container/altar.png");

    public AltarScreen(AltarMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle, TEXTURE);
    }

    private void renderPlaceholderSlot(GuiGraphicsExtractor graphics, Slot slot) {
        int i = slot.x;
        int j = slot.y;
        String s = null;

        graphics.pose().pushMatrix();
        graphics.nextStratum();

        if (this.minecraft != null && this.minecraft.player != null) {
            graphics.fakeItem(JJKItems.VEIL_ROD.get().getDefaultInstance(), i, j);
            graphics.itemDecorations(this.font, JJKItems.VEIL_ROD.get().getDefaultInstance(), i, j, s);
        }

        graphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.extractRenderState(pGuiGraphics, pMouseX, pMouseY, pPartialTick);

        Slot slot = this.menu.slots.get(4);

        if (!slot.hasItem()) {
            int i = this.leftPos;
            int j = this.topPos;

            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate((float) i, (float) j);

            this.renderPlaceholderSlot(pGuiGraphics, slot);

            pGuiGraphics.pose().popMatrix();
        }
    }

    @Override
    protected void extractErrorIcon(@NotNull GuiGraphicsExtractor pGuiGraphics, int pX, int pY) {

    }

    @Override
    public void resize(int pWidth, int pHeight) {
        this.init(pWidth, pHeight);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.closeContainer();
            }
        }
        return super.keyPressed(event);
    }
}