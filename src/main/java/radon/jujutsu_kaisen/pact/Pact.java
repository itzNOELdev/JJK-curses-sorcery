package radon.jujutsu_kaisen.pact;


import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Pact {
    public Component getName() {
        Identifier key = JJKPacts.getKey(this);
        return Component.translatable(String.format("pact.%s.%s", key.getNamespace(), key.getPath()));
    }

    public Component getDescription() {
        Identifier key = JJKPacts.getKey(this);
        return Component.translatable(String.format("pact.%s.%s.description", key.getNamespace(), key.getPath()));
    }
}
