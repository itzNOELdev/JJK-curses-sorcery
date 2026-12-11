package radon.jujutsu_kaisen.client.visual;


import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.visual.base.IVisual;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.JujutsuType;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.network.packet.c2s.RequestVisualDataC2SPacket;

import java.util.*;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public class ClientVisualHandler {
    private static final Map<UUID, ClientData> synced = new HashMap<>();

    public static void receive(UUID identifier, ClientData incoming) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) return;

        ClientData existing = synced.get(identifier);
        if (existing == null) {
            synced.put(identifier, incoming);
            return;
        }
        existing.copyFrom(incoming);
    }

    @Nullable
    public static ClientVisualHandler.ClientData get(UUID identifier) {
        return synced.get(identifier);
    }

    @Nullable
    public static ClientVisualHandler.ClientData get(Entity entity) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) return null;

        if (synced.containsKey(entity.getUUID())) {
            return synced.get(entity.getUUID());
        } else if (entity == mc.player) {
            IJujutsuCapability cap = mc.player.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return null;

            ISorcererData sorcererData = cap.getSorcererData();
            IAbilityData abilityData = cap.getAbilityData();

            ClientData client = new ClientData(abilityData.getToggled(), abilityData.getChanneled(), sorcererData.getTraits(), sorcererData.getActiveTechniques(),
                    sorcererData.getType(), sorcererData.getExperience(), sorcererData.getCursedEnergyColor());

            synced.put(mc.player.getUUID(), client);

            return client;
        }
        return null;
    }

    @SubscribeEvent
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        if (!entity.level().isClientSide()) return;

        ClientData client = get(entity);

        if (client == null) return;

        for (IVisual visual : JJKVisuals.VISUALS) {
            if (!visual.isValid(entity, client)) continue;
            visual.tick(entity, client);
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        synced.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.getConnection() == null) return;

        Entity entity = event.getEntity();

        if (entity == mc.player) return;

        IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ClientPacketDistributor.sendToServer(new RequestVisualDataC2SPacket(entity.getUUID()));
    }

    public static class ClientData {
        private static final StreamCodec<RegistryFriendlyByteBuf, Ability> ABILITY_CODEC =
                ByteBufCodecs.registry(JJKAbilities.ABILITY_KEY);
        private static final StreamCodec<RegistryFriendlyByteBuf, CursedTechnique> TECHNIQUE_CODEC =
                ByteBufCodecs.registry(JJKCursedTechniques.CURSED_TECHNIQUE_KEY);

        public static final StreamCodec<RegistryFriendlyByteBuf, ClientData> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public ClientData decode(RegistryFriendlyByteBuf buf) {
                int toggledCount = buf.readVarInt();
                Set<Ability> toggled = toggledCount == 0 ? new HashSet<>() : new HashSet<>(toggledCount);
                for (int i = 0; i < toggledCount; i++) {
                    toggled.add(ABILITY_CODEC.decode(buf));
                }

                Ability channeled = buf.readBoolean() ? ABILITY_CODEC.decode(buf) : null;

                int traitMask = buf.readVarInt();
                EnumSet<Trait> traits = EnumSet.noneOf(Trait.class);
                Trait[] allTraits = Trait.values();
                for (int i = 0; i < allTraits.length; i++) {
                    if ((traitMask & (1 << i)) != 0) {
                        traits.add(allTraits[i]);
                    }
                }

                int techCount = buf.readVarInt();
                Set<CursedTechnique> techniques = techCount == 0 ? new HashSet<>() : new HashSet<>(techCount);
                for (int i = 0; i < techCount; i++) {
                    techniques.add(TECHNIQUE_CODEC.decode(buf));
                }

                JujutsuType type = buf.readEnum(JujutsuType.class);
                float experience = buf.readFloat();
                int cursedEnergyColor = buf.readInt();

                return new ClientData(toggled, channeled, traits, techniques, type, experience, cursedEnergyColor);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ClientData data) {
                buf.writeVarInt(data.toggled.size());
                for (Ability ability : data.toggled) {
                    ABILITY_CODEC.encode(buf, ability);
                }

                if (data.channeled != null) {
                    buf.writeBoolean(true);
                    ABILITY_CODEC.encode(buf, data.channeled);
                } else {
                    buf.writeBoolean(false);
                }

                int traitMask = 0;
                for (Trait trait : data.traits) {
                    traitMask |= (1 << trait.ordinal());
                }
                buf.writeVarInt(traitMask);

                buf.writeVarInt(data.techniques.size());
                for (CursedTechnique technique : data.techniques) {
                    TECHNIQUE_CODEC.encode(buf, technique);
                }

                buf.writeEnum(data.type);
                buf.writeFloat(data.experience);
                buf.writeInt(data.cursedEnergyColor);
            }
        };

        public Set<Ability> toggled;
        @Nullable
        public Ability channeled;
        public Set<Trait> traits;
        public Set<CursedTechnique> techniques;
        public JujutsuType type;
        public float experience;
        public int cursedEnergyColor;

        public int mouth;

        public ClientData(Set<Ability> toggled, @Nullable Ability channeled, Set<Trait> traits, Set<CursedTechnique> techniques, JujutsuType type, float experience, int cursedEnergyColor) {
            this.toggled = toggled;
            this.channeled = channeled;
            this.traits = traits;
            this.techniques = techniques;
            this.type = type;
            this.experience = experience;
            this.cursedEnergyColor = cursedEnergyColor;
        }

        public static ClientData snapshot(Set<Ability> toggled, @Nullable Ability channeled, Set<Trait> traits,
                                          Set<CursedTechnique> techniques, JujutsuType type, float experience, int cursedEnergyColor) {
            Set<Ability> toggledCopy = toggled.isEmpty() ? Set.of() : new HashSet<>(toggled);
            Set<Trait> traitsCopy = traits.isEmpty() ? EnumSet.noneOf(Trait.class) : EnumSet.copyOf(traits);
            Set<CursedTechnique> techniquesCopy = techniques.isEmpty() ? Set.of() : new HashSet<>(techniques);
            return new ClientData(toggledCopy, channeled, traitsCopy, techniquesCopy, type, experience, cursedEnergyColor);
        }

        public void copyFrom(ClientData other) {
            this.toggled.clear();
            this.toggled.addAll(other.toggled);
            this.channeled = other.channeled;
            this.traits.clear();
            this.traits.addAll(other.traits);
            this.techniques.clear();
            this.techniques.addAll(other.techniques);
            this.type = other.type;
            this.experience = other.experience;
            this.cursedEnergyColor = other.cursedEnergyColor;
        }
    }
}
