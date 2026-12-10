package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class JJKSelectionList<T, E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {
    protected final PactListWidget.IBuilder<T, E> builder;
    protected final PactListWidget.ICallback<E> callback;

    private final int x0;
    private final int y0;
    private final int x1;
    private final int y1;

    public JJKSelectionList(PactListWidget.IBuilder<T, E> builder, PactListWidget.ICallback<E> callback, Minecraft minecraft, int width, int height, int x, int y) {
        super(minecraft, width, height, y, minecraft.font.lineHeight * 2 - 2);

        this.x0 = x;
        this.y0 = y;
        this.x1 = this.x0 + width;
        this.y1 = this.y0 + height;

        this.builder = builder;
        this.refreshList();

        this.callback = callback;
    }

    @Override
    protected void extractListBackground(@NotNull GuiGraphicsExtractor pGuiGraphics) {

    }

    @Override
    public int getX() {
        return this.x0;
    }

    @Nullable
    public E getMouseOver(double pMouseX, double pMouseY) {
        return this.isMouseOver(pMouseX, pMouseY) ? this.getEntryAtPosition(pMouseX, pMouseY) : null;
    }

    public void refreshList() {
        this.clearEntries();
    }

    @Override
    protected void extractSelection(GuiGraphicsExtractor graphics, E entry, int outlineColor) {
        graphics.outline(entry.getX() - 2, entry.getY() - 2, entry.getWidth(), entry.getHeight() - 1, -1);
    }

    @Override
    protected void extractListSeparators(@NotNull GuiGraphicsExtractor pGuiGraphics) {

    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.outline(this.x0, this.y0, this.width, this.height, -16777216);
        pGuiGraphics.fill(this.x0, this.y0, this.x1, this.y1, -1072689136);

        super.extractWidgetRenderState(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
    }

    @Override
    protected int scrollBarX() {
        return this.x1;
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    public interface IBuilder<T, E extends ObjectSelectionList.Entry<E>> {
        void build(Consumer<E> consumer, Function<T, E> result);
    }

    public interface ICallback<E extends ObjectSelectionList.Entry<E>> {
        void setSelected(E entry);
    }
}
