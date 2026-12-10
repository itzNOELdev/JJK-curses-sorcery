package radon.jujutsu_kaisen.data.chant;


import radon.jujutsu_kaisen.data.AttachmentData;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.ability.Ability;

import java.util.LinkedHashSet;
import java.util.Set;

public interface IChantData extends AttachmentData {
    void tick();

    void addChant(Ability ability, String chant);

    void addChants(Ability ability, LinkedHashSet<String> chants);

    void removeChant(Ability ability, String chant);

    boolean hasChant(Ability ability, String chant);

    boolean hasChants(Ability ability);

    boolean isChantsAvailable(Set<String> chants);

    @Nullable Ability getAbility(String chant);

    @Nullable Ability getAbility(Set<String> chants);

    Set<String> getFirstChants();

    Set<String> getFirstChants(Ability ability);
}
