package radon.jujutsu_kaisen.block.base;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.block.entity.VeilBlockEntity;

import javax.annotation.Nullable;
import java.util.*;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class DomainTeardownScheduler {
    private static final int MAX_RESTORES_PER_TICK = 16384;
    private static final Map<ResourceKey<Level>, Deque<PendingTeardown>> PENDING = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, List<DeferredAirRestore>>> UNLOADED_AIR = new HashMap<>();

    public static void enqueue(ServerLevel level, UUID ownerId, LongArrayList positions) {
        enqueueDomain(level, ownerId, positions, null, null, null);
    }

    public static void enqueueDomain(ServerLevel level, UUID ownerId, @Nullable LongArrayList bePositions,
                                     @Nullable LongArrayList airPositions,
                                     @Nullable Long2ObjectOpenHashMap<BlockState> airStates,
                                     @Nullable Long2ObjectOpenHashMap<CompoundTag> airSaved) {
        boolean hasBe = bePositions != null && !bePositions.isEmpty();
        boolean hasAir = airPositions != null && !airPositions.isEmpty();
        if (!hasBe && !hasAir) return;

        long[] beCopy = hasBe ? bePositions.toLongArray() : new long[0];
        if (bePositions != null) bePositions.clear();

        long[] airCopy = hasAir ? airPositions.toLongArray() : new long[0];
        if (airPositions != null) airPositions.clear();

        Long2ObjectOpenHashMap<BlockState> stateCopy = airStates != null && !airStates.isEmpty()
                ? new Long2ObjectOpenHashMap<>(airStates) : null;
        if (airStates != null) airStates.clear();

        Long2ObjectOpenHashMap<CompoundTag> savedCopy = airSaved != null && !airSaved.isEmpty()
                ? new Long2ObjectOpenHashMap<>(airSaved) : null;
        if (airSaved != null) airSaved.clear();

        PENDING.computeIfAbsent(level.dimension(), ignored -> new ArrayDeque<>())
                .add(new PendingTeardown(level, ownerId, beCopy, airCopy, stateCopy, savedCopy));
    }

    private static void restoreBlockEntityAt(ServerLevel level, UUID ownerId, BlockPos.MutableBlockPos mPos) {
        if (!level.isLoaded(mPos)) return;

        if (level.getBlockEntity(mPos) instanceof TemporaryBlockEntity be) {
            boolean owned = (be instanceof DomainBlockEntity dbe && ownerId.equals(dbe.getIdentifier()))
                    || (be instanceof VeilBlockEntity vbe && ownerId.equals(vbe.getParentUUID()));
            if (owned) {
                be.destroy();
            }
        }
    }

    private static void restoreAirAt(ServerLevel level, long posLong, @Nullable BlockState original, @Nullable CompoundTag saved,
                                     BlockPos.MutableBlockPos mPos, boolean deferIfUnloaded) {
        mPos.set(posLong);
        if (!level.isLoaded(mPos)) {
            if (deferIfUnloaded) {
                long chunkKey = ChunkPos.pack(mPos.getX() >> 4, mPos.getZ() >> 4);
                UNLOADED_AIR.computeIfAbsent(level.dimension(), ignored -> new HashMap<>())
                        .computeIfAbsent(chunkKey, ignored -> new ArrayList<>())
                        .add(new DeferredAirRestore(posLong, original, saved));
            }
            return;
        }

        if (!level.getBlockState(mPos).is(JJKBlocks.DOMAIN_AIR.get())) return;

        applyAirRestore(level, mPos, original, saved);
    }

    private static void applyAirRestore(ServerLevel level, BlockPos pos, @Nullable BlockState original, @Nullable CompoundTag saved) {
        if (original == null || original.isAir()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
            return;
        }
        level.setBlock(pos, original, Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
        if (saved != null) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
                be.setChanged();
            }
        }
    }

    private static void drain(Deque<PendingTeardown> queue, int budget, boolean deferUnloaded) {
        int remaining = budget;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        while (remaining > 0 && !queue.isEmpty()) {
            PendingTeardown task = queue.peek();

            int beLen = task.bePositions.length;
            while (task.beCursor < beLen && remaining > 0) {
                mPos.set(task.bePositions[task.beCursor++]);
                restoreBlockEntityAt(task.level, task.ownerId, mPos);
                remaining--;
            }

            int airLen = task.airPositions.length;
            while (task.airCursor < airLen && remaining > 0) {
                long posLong = task.airPositions[task.airCursor++];
                BlockState original = task.airStates != null ? task.airStates.get(posLong) : null;
                CompoundTag saved = task.airSaved != null ? task.airSaved.get(posLong) : null;
                restoreAirAt(task.level, posLong, original, saved, mPos, deferUnloaded);
                remaining--;
            }

            if (task.beCursor >= beLen && task.airCursor >= airLen) {
                queue.poll();
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTickPost(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Deque<PendingTeardown> queue = PENDING.get(level.dimension());
        if (queue == null || queue.isEmpty()) return;

        drain(queue, MAX_RESTORES_PER_TICK, true);
        if (queue.isEmpty()) {
            PENDING.remove(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Map<Long, List<DeferredAirRestore>> byChunk = UNLOADED_AIR.get(level.dimension());
        if (byChunk == null || byChunk.isEmpty()) return;

        List<DeferredAirRestore> list = byChunk.remove(event.getChunk().getPos().pack());
        if (list == null || list.isEmpty()) return;

        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        for (int i = 0, size = list.size(); i < size; i++) {
            DeferredAirRestore entry = list.get(i);
            mPos.set(entry.posLong);
            if (level.getBlockState(mPos).is(JJKBlocks.DOMAIN_AIR.get())) {
                applyAirRestore(level, mPos, entry.original, entry.saved);
            }
        }
        if (byChunk.isEmpty()) {
            UNLOADED_AIR.remove(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Deque<PendingTeardown> queue = PENDING.remove(level.dimension());
        if (queue != null && !queue.isEmpty()) {
            drain(queue, Integer.MAX_VALUE, false);
        }
        UNLOADED_AIR.remove(level.dimension());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (Deque<PendingTeardown> queue : PENDING.values()) {
            if (!queue.isEmpty()) {
                drain(queue, Integer.MAX_VALUE, false);
            }
        }
        PENDING.clear();
        UNLOADED_AIR.clear();
    }

    private record DeferredAirRestore(long posLong, @Nullable BlockState original, @Nullable CompoundTag saved) {}

    private static final class PendingTeardown {
        final ServerLevel level;
        final UUID ownerId;
        final long[] bePositions;
        final long[] airPositions;
        @Nullable
        final Long2ObjectOpenHashMap<BlockState> airStates;
        @Nullable
        final Long2ObjectOpenHashMap<CompoundTag> airSaved;
        int beCursor;
        int airCursor;

        PendingTeardown(ServerLevel level, UUID ownerId, long[] bePositions, long[] airPositions,
                        @Nullable Long2ObjectOpenHashMap<BlockState> airStates,
                        @Nullable Long2ObjectOpenHashMap<CompoundTag> airSaved) {
            this.level = level;
            this.ownerId = ownerId;
            this.bePositions = bePositions;
            this.airPositions = airPositions;
            this.airStates = airStates;
            this.airSaved = airSaved;
        }
    }
}
