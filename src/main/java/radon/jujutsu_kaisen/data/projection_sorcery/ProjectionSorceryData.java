package radon.jujutsu_kaisen.data.projection_sorcery;


import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.JJKConstants;
import radon.jujutsu_kaisen.util.EntityUtil;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;

public class ProjectionSorceryData implements IProjectionSorceryData {
    private static final Identifier PROJECTION_SORCERY_MOVEMENT_SPEED_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "projection_sorcery/movement_speed");
    private static final Identifier PROJECTION_ATTACK_SPEED_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "projection_sorcery/attack_speed");
    private static final Identifier PROJECTION_STEP_HEIGHT_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "projection_sorcery/step_height");

    private final List<AbstractMap.SimpleEntry<Vec3, Float>> frames;
    private final LivingEntity owner;
    private int speedStacks;
    private int noMotionTime;
    private boolean modifiersApplied;

    public ProjectionSorceryData(LivingEntity owner) {
        this.owner = owner;

        this.frames = new ArrayList<>();
    }

    @Override
    public void tick() {
        if (!this.owner.level().isClientSide()) {
            if (this.speedStacks > 0) {
                EntityUtil.applyModifier(this.owner, Attributes.MOVEMENT_SPEED, PROJECTION_SORCERY_MOVEMENT_SPEED_MODIFIER, this.speedStacks * 2.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                EntityUtil.applyModifier(this.owner, Attributes.ATTACK_SPEED, PROJECTION_ATTACK_SPEED_MODIFIER, this.speedStacks, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                EntityUtil.applyModifier(this.owner, Attributes.STEP_HEIGHT, PROJECTION_STEP_HEIGHT_MODIFIER, 2.0F, AttributeModifier.Operation.ADD_VALUE);
                this.modifiersApplied = true;

                if (((radon.jujutsu_kaisen.entity.IWalkDistance) this.owner).jjk$walkDistanceThisTick() == 0.0F) {
                    this.noMotionTime++;
                } else if (this.noMotionTime == 1) {
                    this.noMotionTime = 0;
                }

                if (this.noMotionTime > 1) {
                    this.resetSpeedStacks();
                }
            } else if (this.modifiersApplied) {
                EntityUtil.removeModifier(this.owner, Attributes.MOVEMENT_SPEED, PROJECTION_SORCERY_MOVEMENT_SPEED_MODIFIER);
                EntityUtil.removeModifier(this.owner, Attributes.ATTACK_SPEED, PROJECTION_ATTACK_SPEED_MODIFIER);
                EntityUtil.removeModifier(this.owner, Attributes.STEP_HEIGHT, PROJECTION_STEP_HEIGHT_MODIFIER);
                this.modifiersApplied = false;
            }
        }
    }

    @Override
    public List<AbstractMap.SimpleEntry<Vec3, Float>> getFrames() {
        return this.frames;
    }

    @Override
    public void addFrame(Vec3 frame, float yaw) {
        this.frames.add(new AbstractMap.SimpleEntry<>(frame, yaw));
    }

    @Override
    public void removeFrame(AbstractMap.SimpleEntry<Vec3, Float> frame) {
        this.frames.remove(frame);
    }

    @Override
    public void resetFrames() {
        this.frames.clear();
    }

    @Override
    public int getSpeedStacks() {
        return this.speedStacks;
    }

    @Override
    public void addSpeedStack() {
        this.speedStacks = Math.min(JJKConstants.MAX_PROJECTION_SORCERY_STACKS, this.speedStacks + 1);
    }

    @Override
    public void resetSpeedStacks() {
        this.speedStacks = 0;
        this.noMotionTime = 0;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        return new CompoundTag();
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, @NotNull CompoundTag nbt) {

    }
}
