package radon.jujutsu_kaisen.ability;


import net.minecraft.resources.Identifier;

public class DisplayInfo {
    private final Identifier icon;
    private final float x;
    private final float y;

    public DisplayInfo(Identifier icon, float x, float y) {
        this.icon = icon;
        this.x = x;
        this.y = y;
    }

    public Identifier getIcon() {
        return this.icon;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }
}