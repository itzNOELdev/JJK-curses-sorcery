package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class VerticalSlider extends ScrollableSlider {
    public VerticalSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString) {
        super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, stepSize, precision, drawString);
    }

    public VerticalSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, boolean drawString) {
        this(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, 1.0D, 0, drawString);
    }

    @Override
    protected void setValueFromMouse(double mouseX, double mouseY) {
        this.setSliderValue((Math.abs(mouseY) - (this.getY() + 4)) / (this.height - 8));
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int tint = ARGB.white(this.alpha);
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.getSprite(), this.getX(), this.getY(), this.getWidth(), this.getHeight(), tint);
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.getHandleSprite(), this.getX(),
                this.getY() + (int) (this.value * (this.height - 8)), this.getWidth(), 8, tint);
        int labelColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        this.extractScrollingStringOverContents(guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE),
                this.getMessage().copy().withColor(labelColor), 2);
        this.handleCursor(guiGraphics);
    }
}
