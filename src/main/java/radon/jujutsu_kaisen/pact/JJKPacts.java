package radon.jujutsu_kaisen.pact;


import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryBuilder;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class JJKPacts {
    public static ResourceKey<Registry<Pact>> PACT_KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "pact"));
    public static Registry<Pact> PACT_REGISTRY = new RegistryBuilder<>(PACT_KEY).sync(true).create();
    public static DeferredRegister<Pact> PACTS = DeferredRegister.create(PACT_REGISTRY, JujutsuKaisen.MOD_ID);

    public static DeferredHolder<Pact, Pact> INVULNERABILITY = PACTS.register("invulnerability", Invulnerability::new);

    public static Identifier getKey(Pact ability) {
        return PACT_REGISTRY.getKey(ability);
    }

    public static Pact getValue(Identifier key) {
        return PACT_REGISTRY.getValue(key);
    }
}
