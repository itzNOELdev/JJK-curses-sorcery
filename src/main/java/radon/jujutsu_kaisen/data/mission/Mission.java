package radon.jujutsu_kaisen.data.mission;


import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;

public class Mission {
    private final ResourceKey<Level> dimension;
    private final MissionType type;
    private final MissionGrade grade;
    private final BlockPos pos;
    private final Set<UUID> curses;
    private final HashSet<BlockPos> spawns;
    private int total;
    private boolean initialized;

    public Mission(ResourceKey<Level> dimension, MissionType type, MissionGrade grade, BlockPos pos) {
        this.dimension = dimension;
        this.type = type;
        this.grade = grade;
        this.pos = pos;
        this.curses = new HashSet<>();
        this.spawns = new HashSet<>();
    }

    public Mission(CompoundTag nbt) {
        this.dimension = ResourceKey.create(Registries.DIMENSION, Identifier.parse(nbt.getStringOr("dimension", "")));
        this.type = MissionType.values()[nbt.getIntOr("type", 0)];
        this.grade = MissionGrade.values()[nbt.getIntOr("grade", 0)];
        this.pos = nbt.read("pos", BlockPos.CODEC).orElseThrow();

        this.curses = new HashSet<>();

        for (Tag key : nbt.getListOrEmpty("curses")) {
            this.curses.add(UUIDUtil.uuidFromIntArray(key.asIntArray().orElseThrow()));
        }

        this.spawns = new HashSet<>();

        for (Tag key : nbt.getListOrEmpty("spawns")) {
            int[] data = ((IntArrayTag) key).getAsIntArray();
            this.spawns.add(new BlockPos(data[0], data[1], data[2]));
        }

        this.total = nbt.getIntOr("total", 0);
        this.initialized = nbt.getBooleanOr("initialized", false);
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    public MissionType getType() {
        return this.type;
    }

    public MissionGrade getGrade() {
        return this.grade;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Set<UUID> getCurses() {
        return this.curses;
    }

    public void addCurse(UUID identifier) {
        this.curses.add(identifier);

        this.total = Math.max(this.total, this.curses.size());
    }

    public Set<BlockPos> getSpawns() {
        return this.spawns;
    }

    public void addSpawn(BlockPos pos) {
        this.spawns.add(pos);
    }

    public int getTotal() {
        return this.total;
    }

    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("dimension", this.dimension.identifier().toString());
        nbt.putInt("type", this.type.ordinal());
        nbt.putInt("grade", this.grade.ordinal());
        nbt.store("pos", BlockPos.CODEC, this.pos);

        ListTag cursesTag = new ListTag();

        for (UUID identifier : this.curses) {
            cursesTag.add(new IntArrayTag(UUIDUtil.uuidToIntArray(identifier)));
        }
        nbt.put("curses", cursesTag);

        ListTag spawnsTag = new ListTag();

        for (BlockPos pos : this.spawns) {
            spawnsTag.add(BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).getOrThrow());
        }
        nbt.put("spawns", spawnsTag);

        nbt.putInt("total", this.total);
        nbt.putBoolean("initialized", this.initialized);

        return nbt;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Mission other)) {
            return false;
        }
        return this.pos.equals(other.pos);
    }

    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }
}
