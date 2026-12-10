package radon.jujutsu_kaisen.client.gui.screen.radial;


import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class DisplayItem {
    protected final Minecraft minecraft;
    protected final RadialScreen screen;
    private final Runnable select;

    public DisplayItem(Minecraft minecraft, RadialScreen screen, Runnable select) {
        this.minecraft = minecraft;
        this.screen = screen;
        this.select = select;
    }

    public abstract void drawHover(GuiGraphicsExtractor graphics, int x, int y);

    public abstract void draw(GuiGraphicsExtractor graphics, int x, int y);

    public abstract void mouseClicked(int button);

    public abstract boolean isActive();

    public final void select() {
        this.select.run();
    }
}
