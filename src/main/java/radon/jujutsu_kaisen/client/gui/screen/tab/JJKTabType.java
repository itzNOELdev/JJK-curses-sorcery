package radon.jujutsu_kaisen.client.gui.screen.tab;


import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public enum JJKTabType {
    ABOVE(28, 32, 8),
    BELOW(28, 32, 8),
    LEFT(32, 28, 5),
    RIGHT(32, 28, 5);

    public static final int MAX_TABS = java.util.Arrays.stream(values()).mapToInt(e -> e.max).sum();
    private static final Identifier[] SELECTED = {
            Identifier.parse("advancements/tab_above_left_selected"),
            Identifier.parse("advancements/tab_above_middle_selected"),
            Identifier.parse("advancements/tab_above_right_selected")
    };
    private static final Identifier[] UNSELECTED = {
            Identifier.parse("advancements/tab_above_left"),
            Identifier.parse("advancements/tab_above_middle"),
            Identifier.parse("advancements/tab_above_right")
    };
    private final int width;
    private final int height;
    private final int max;

    JJKTabType(int pWidth, int pHeight, int pMax) {
        this.width = pWidth;
        this.height = pHeight;
        this.max = pMax;
    }

    public int getMax() {
        return this.max;
    }

    public void draw(GuiGraphicsExtractor pGuiGraphics, int pOffsetX, int pOffsetY, boolean pIsSelected, int pIndex) {
        Identifier[] sprites = pIsSelected ? SELECTED : UNSELECTED;

        Identifier sprite;

        if (pIndex == 0) {
            sprite = sprites[0];
        } else if (pIndex == this.max - 1) {
            sprite = sprites[2];
        } else {
            sprite = sprites[1];
        }
        pGuiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, pOffsetX + this.getX(pIndex), pOffsetY + this.getY(pIndex), this.width, this.height);
    }

    public void drawIcon(GuiGraphicsExtractor pGuiGraphics, int pOffsetX, int pOffsetY, int pIndex, ItemStack pStack) {
        int i = pOffsetX + this.getX(pIndex);
        int j = pOffsetY + this.getY(pIndex);

        switch (this) {
            case ABOVE -> {
                i += 6;
                j += 9;
            }
            case BELOW -> {
                i += 6;
                j += 6;
            }
            case LEFT -> {
                i += 10;
                j += 5;
            }
            case RIGHT -> {
                i += 6;
                j += 5;
            }
        }
        pGuiGraphics.fakeItem(pStack, i, j);
    }

    public int getX(int pIndex) {
        return switch (this) {
            case ABOVE, BELOW -> (this.width + 4) * pIndex;
            case LEFT -> -this.width + 4;
            case RIGHT -> 248;
        };
    }

    public int getY(int pIndex) {
        return switch (this) {
            case ABOVE -> -this.height + 4;
            case BELOW -> 136;
            case LEFT, RIGHT -> this.height * pIndex;
        };
    }

    public boolean isMouseOver(int pOffsetX, int pOffsetY, int pIndex, double pMouseX, double pMouseY) {
        int i = pOffsetX + this.getX(pIndex);
        int j = pOffsetY + this.getY(pIndex);
        return pMouseX > (double) i && pMouseX < (double) (i + this.width) && pMouseY > (double) j && pMouseY < (double) (j + this.height);
    }
}
