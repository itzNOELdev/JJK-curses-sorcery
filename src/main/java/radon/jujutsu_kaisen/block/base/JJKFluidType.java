package radon.jujutsu_kaisen.block.base;

import net.neoforged.neoforge.fluids.FluidType;

public class JJKFluidType extends FluidType {
    private final int tintColor;

    public JJKFluidType(int tintColor, Properties properties) {
        super(properties);
        this.tintColor = tintColor;
    }

    public int getTintColor() {
        return this.tintColor;
    }
}
