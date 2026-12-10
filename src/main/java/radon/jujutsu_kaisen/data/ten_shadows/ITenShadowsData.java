package radon.jujutsu_kaisen.data.ten_shadows;


import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import radon.jujutsu_kaisen.data.AttachmentData;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ITenShadowsData extends AttachmentData {
    void tick();

    boolean hasTamed(EntityType<?> entity);

    void tame(EntityType<?> entity);

    Set<Identifier> getTamed();

    void setTamed(Set<Identifier> tamed);

    boolean isDead(EntityType<?> entity);

    Set<Identifier> getDead();

    void setDead(Set<Identifier> dead);

    void kill(EntityType<?> entity);

    void revive(boolean full);

    Map<Adaptation, Integer> getAdapted();

    void addAdapted(Map<Adaptation, Integer> adaptations);

    Map<Adaptation, Integer> getAdapting();

    void addAdapting(Map<Adaptation, Integer> adapting);

    void addShadowInventory(ItemStack stack);

    ItemStack getShadowInventory(int index);

    List<ItemStack> getShadowInventory();

    void removeShadowInventory(int index);

    float getAdaptationProgress(DamageSource source);

    float getAdaptationProgress(Adaptation adaptation);

    Adaptation.Type getAdaptationType(DamageSource source);

    Adaptation.Type getAdaptationType(Adaptation adaptation);

    int getAdaptation(Ability ability);

    boolean isAdaptedTo(DamageSource source);

    boolean isAdaptedTo(Ability ability);

    boolean isAdaptedTo(CursedTechnique technique);

    void tryAdapt(DamageSource source);

    void tryAdapt(Ability ability);
}
