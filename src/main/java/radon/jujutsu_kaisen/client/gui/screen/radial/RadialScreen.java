package radon.jujutsu_kaisen.client.gui.screen.radial;


import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;
import radon.jujutsu_kaisen.util.HelperMethods;

import java.util.ArrayList;
import java.util.List;

public abstract class RadialScreen extends Screen {
    protected static final int RADIUS_IN = 50;
    protected static final int RADIUS_OUT = RADIUS_IN * 2;

    protected static final int MAX_ITEMS = 12;
    protected static int page;
    private final List<List<? extends DisplayItem>> pages = new ArrayList<>();
    private int hovered = -1;
    private int hover;

    public RadialScreen() {
        super(Component.nullToEmpty(null));
    }

    @Override
    public void onClose() {
        super.onClose();

        if (this.hovered == -1) return;

        List<? extends DisplayItem> items = this.pages.get(page);

        if (this.hovered >= items.size()) return;

        DisplayItem item = items.get(this.hovered);
        item.select();
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        super.init();

        this.pages.clear();

        List<? extends DisplayItem> items = this.getItems();

        int count = items.size() / MAX_ITEMS;

        for (int i = 0; i < count; i++) {
            int index = i * MAX_ITEMS;
            this.pages.add(items.subList(index, index + MAX_ITEMS));
        }

        int remainder = items.size() % MAX_ITEMS;

        if (remainder > 0) {
            int index = count * MAX_ITEMS;
            this.pages.add(items.subList(index, index + remainder));
        }
        if (page >= this.pages.size()) {
            page = 0;
        }
        if (this.pages.isEmpty()) {
            this.onClose();
        }
    }

    public List<? extends DisplayItem> getCurrent() {
        return this.pages.isEmpty() ? List.of() : this.pages.get(page);
    }

    protected abstract List<? extends DisplayItem> getItems();

    private record Sector(Matrix3x2f pose, float centerX, float centerY, float start, float end, int color,
                          @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
            implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public void buildVertices(VertexConsumer vertices) {
            float angle = end - start;
            int sections = Math.max(1, Mth.ceil(angle / (2.5F / 360.0F)));
            float step = angle / sections;

            for (int i = 0; i < sections; i++) {
                float first = start + i * step;
                float second = start + (i + 1) * step;
                appendVertex(vertices, first, RADIUS_OUT);
                appendVertex(vertices, first, RADIUS_IN);
                appendVertex(vertices, second, RADIUS_IN);
                appendVertex(vertices, second, RADIUS_OUT);
            }
        }

        private void appendVertex(VertexConsumer vertices, float angle, float radius) {
            float x = centerX + radius * (float) Math.cos(angle);
            float y = centerY + radius * (float) Math.sin(angle);
            vertices.addVertexWith2DPose(pose, x, y).setColor(color);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double pMouseX = event.x();
        double pMouseY = event.y();
        int pButton = event.button();
        this.hovered = this.getHoveredSlot(pMouseX, pMouseY);
        if (this.hovered >= 0 && this.hovered < this.getCurrent().size()) {
            DisplayItem item = this.getCurrent().get(this.hovered);
            item.mouseClicked(pButton);
        }
        return super.mouseClicked(event, doubleClick);
    }

    protected boolean isActive(DisplayItem item) {
        return item.isActive();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks) {
        super.extractRenderState(pGuiGraphics, pMouseX, pMouseY, pPartialTicks);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        this.hovered = this.getHoveredSlot(pMouseX, pMouseY);

        Matrix3x2f pose = new Matrix3x2f(pGuiGraphics.pose());
        ScreenRectangle scissor = pGuiGraphics.peekScissorStack();
        ScreenRectangle bounds = new ScreenRectangle(centerX - RADIUS_OUT, centerY - RADIUS_OUT,
                2 * RADIUS_OUT, 2 * RADIUS_OUT).transformMaxBounds(pose);
        if (scissor != null) {
            bounds = bounds.intersection(scissor);
        }

        for (int i = 0; i < this.getCurrent().size(); i++) {
            float start = this.getAngleFor(i - 0.5F);
            float end = this.getAngleFor(i + 0.5F);

            DisplayItem item = this.getCurrent().get(i);
            int white = HelperMethods.toRGB24(255, 255, 255, 150);
            int black = HelperMethods.toRGB24(0, 0, 0, 150);

            int color;

            if (this.isActive(item)) {
                color = this.hovered == i ? black : white;
            } else {
                color = this.hovered == i ? white : black;
            }
            pGuiGraphics.submitGuiElementRenderState(
                    new Sector(pose, centerX, centerY, start, end, color, scissor, bounds));
        }

        if (this.pages.size() > 1) {
            if (this.pages.size() - 1 > page) {
                String symbol = ">";

                int x = centerX + RADIUS_OUT + 20;
                int y = centerY - this.font.lineHeight;

                pGuiGraphics.centeredText(this.font, symbol, x, y, 0xFFFFFFFF);
            }
            if (page > 0) {
                String symbol = "<";

                int x = centerX - RADIUS_OUT - 20;
                int y = centerY - this.font.lineHeight;

                pGuiGraphics.centeredText(this.font, symbol, x, y, 0xFFFFFFFF);
            }
        }

        float radius = (RADIUS_IN + RADIUS_OUT) / 2.0F;

        for (int i = 0; i < this.getCurrent().size(); i++) {
            float start = this.getAngleFor(i - 0.5F);
            float end = this.getAngleFor(i + 0.5F);
            float middle = (start + end) / 2.0F;
            int posX = (int) (centerX + radius * (float) Math.cos(middle));
            int posY = (int) (centerY + radius * (float) Math.sin(middle));

            DisplayItem item = this.getCurrent().get(i);

            if (this.hovered == i) {
                int x = this.width / 2;
                int y = this.height / 2 - this.font.lineHeight / 2;
                item.drawHover(pGuiGraphics, x, y);
            }
            item.draw(pGuiGraphics, posX, posY);
        }
    }

    @Override
    public void mouseMoved(double pMouseX, double pMouseY) {
        super.mouseMoved(pMouseX, pMouseY);

        this.hovered = this.getHoveredSlot(pMouseX, pMouseY);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        double mousePos = Math.hypot(pMouseX - centerX, pMouseY - centerY);

        if (!this.getCurrent().isEmpty()) {
            if (mousePos < RADIUS_OUT) return;

            if (this.pages.size() > 1) {
                if (this.pages.size() - 1 > page) {
                    if (pMouseX > (double) this.width / 2 && pMouseX < this.width && pMouseY > 0 && pMouseY < this.height) {
                        if (++this.hover == 20) {
                            page++;
                        }
                        if (this.hover == 3 * 20) {
                            this.hover = 0;
                        }
                        return;
                    }
                }
                if (page > 0) {
                    if (pMouseX > 0 && pMouseX < (double) this.width / 2 && pMouseY > 0 && pMouseY < this.height) {
                        if (++this.hover == 20) {
                            page--;
                        }
                        if (this.hover == 3 * 20) {
                            this.hover = 0;
                        }
                        return;
                    }
                }
                if (this.hover > 0) this.hover = 0;
            }
        }
    }

    private int getHoveredSlot(double mouseX, double mouseY) {
        double x = mouseX - this.width / 2;
        double y = mouseY - this.height / 2;
        double radius = Math.hypot(x, y);
        if (radius < RADIUS_IN || radius >= RADIUS_OUT || this.pages.isEmpty()) return -1;

        double angle = Math.atan2(y, x);
        float start = this.getAngleFor(-0.5F);
        if (angle < start) angle += Mth.TWO_PI;
        if (angle < start) angle += Mth.TWO_PI;

        for (int i = 0; i < this.getCurrent().size(); i++) {
            if (angle < this.getAngleFor(i + 0.5F)) return i;
        }
        return -1;
    }

    private float getAngleFor(double i) {
        if (this.getCurrent().isEmpty()) {
            return 0;
        }
        return (float) (((i / this.getCurrent().size()) + 0.25D) * Mth.TWO_PI + Math.PI);
    }
}
