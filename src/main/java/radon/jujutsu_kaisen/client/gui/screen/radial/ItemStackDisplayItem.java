package radon.jujutsu_kaisen.client.gui.screen.radial;


import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class ItemStackDisplayItem extends DisplayItem {
    private final ItemStack stack;

    public ItemStackDisplayItem(Minecraft minecraft, RadialScreen screen, Runnable select, ItemStack stack) {
        super(minecraft, screen, select);

        this.stack = stack;
    }

    public ItemStack getStack() {
        return this.stack;
    }

    @Override
    public void drawHover(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.centeredText(this.minecraft.font, this.stack.getHoverName(), x, y, 0xFFFFFFFF);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(-8.0F, -8.0F);
        graphics.fakeItem(this.stack, x, y);
        graphics.itemDecorations(this.minecraft.font, this.stack, x, y);
        graphics.pose().popMatrix();
    }

    @Override
    public void mouseClicked(int button) {

    }

    @Override
    public boolean isActive() {
        return false;
    }
}
