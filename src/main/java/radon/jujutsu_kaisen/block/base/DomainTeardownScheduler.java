package radon.jujutsu_kaisen.block.base;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.block.entity.VeilBlockEntity;

import java.util.*;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class DomainTeardownScheduler {
    private static final int MAX_RESTORES_PER_TICK = 16384;
    private static final Map<ResourceKey<Level>, Deque<PendingTeardown>> PENDING = new HashMap<>();

    public static void enqueue(ServerLevel level, UUID ownerId, LongArrayList positions) {
        if (positions.isEmpty()) return;

        long[] copy = positions.toLongArray();
        positions.clear();
        PENDING.computeIfAbsent(level.dimension(), ignored -> new ArrayDeque<>())
                .add(new PendingTeardown(level, ownerId, copy));
    }

    private static void restoreAt(ServerLevel level, UUID ownerId, BlockPos.MutableBlockPos mPos) {
        if (!level.isLoaded(mPos)) return;

        if (level.getBlockEntity(mPos) instanceof TemporaryBlockEntity be) {
            boolean owned = (be instanceof DomainBlockEntity dbe && ownerId.equals(dbe.getIdentifier()))
                    || (be instanceof VeilBlockEntity vbe && ownerId.equals(vbe.getParentUUID()));
            if (owned) {
                be.destroy();
            }
        }
    }

    private static void drain(Deque<PendingTeardown> queue, int budget) {
        int remaining = budget;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        while (remaining > 0 && !queue.isEmpty()) {
            PendingTeardown task = queue.peek();
            int len = task.positions.length;
            while (task.cursor < len && remaining > 0) {
                mPos.set(task.positions[task.cursor++]);
                restoreAt(task.level, task.ownerId, mPos);
                remaining--;
            }
            if (task.cursor >= len) {
                queue.poll();
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTickPost(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Deque<PendingTeardown> queue = PENDING.get(level.dimension());
        if (queue == null || queue.isEmpty()) return;

        drain(queue, MAX_RESTORES_PER_TICK);
        if (queue.isEmpty()) {
            PENDING.remove(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Deque<PendingTeardown> queue = PENDING.remove(level.dimension());
        if (queue != null && !queue.isEmpty()) {
            drain(queue, Integer.MAX_VALUE);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (Deque<PendingTeardown> queue : PENDING.values()) {
            if (!queue.isEmpty()) {
                drain(queue, Integer.MAX_VALUE);
            }
        }
        PENDING.clear();
    }

    private static final class PendingTeardown {
        final ServerLevel level;
        final UUID ownerId;
        final long[] positions;
        int cursor;

        PendingTeardown(ServerLevel level, UUID ownerId, long[] positions) {
            this.level = level;
            this.ownerId = ownerId;
            this.positions = positions;
        }
    }
}
