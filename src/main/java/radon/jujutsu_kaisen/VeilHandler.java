package radon.jujutsu_kaisen;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.entity.IBarrier;
import radon.jujutsu_kaisen.entity.IDomain;
import radon.jujutsu_kaisen.entity.IVeil;
import radon.jujutsu_kaisen.entity.domain.ClosedDomainExpansionEntity;
import radon.jujutsu_kaisen.entity.domain.OpenDomainExpansionEntity;

import javax.annotation.Nullable;
import java.util.*;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class VeilHandler {
    private static final Map<ResourceKey<Level>, List<UUID>> barrierLists = new HashMap<>();
    private static final Map<ResourceKey<Level>, Set<UUID>> barriers = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<UUID, IBarrier>> cache = new HashMap<>();

    public record BarrierSnapshot(IBarrier barrier, AABB bounds, float strength) {}

    public static void barrier(ResourceKey<Level> dimension, UUID identifier) {
        if (barriers.computeIfAbsent(dimension, ignored -> new HashSet<>()).add(identifier)) {
            barrierLists.computeIfAbsent(dimension, ignored -> new ArrayList<>()).add(identifier);
        }
    }

    @Nullable
    private static IBarrier get(ServerLevel level, UUID identifier) {
        ResourceKey<Level> dimension = level.dimension();

        Map<UUID, IBarrier> slot = cache.computeIfAbsent(dimension, k -> new HashMap<>());

        IBarrier cached = slot.get(identifier);

        if (cached instanceof Entity entity && entity.isAlive()) {
            return cached;
        }

        Entity entity = level.getEntity(identifier);

        if (entity instanceof IBarrier barrier) {
            slot.put(identifier, barrier);
            return barrier;
        }

        slot.remove(identifier);
        return null;
    }

    public static Set<IDomain> getDomains(ServerLevel level, BlockPos target) {
        Set<IDomain> result = new HashSet<>();

        for (IBarrier barrier : getBarriers(level, target)) {
            if (!(barrier instanceof IDomain domain)) continue;

            result.add(domain);
        }
        return result;
    }

    public static Set<IDomain> getDomains(ServerLevel level, AABB bounds) {
        Set<IDomain> result = new HashSet<>();

        for (IBarrier barrier : getBarriers(level, bounds)) {
            if (!(barrier instanceof IDomain domain)) continue;

            result.add(domain);
        }
        return result;
    }

    public static Set<IBarrier> getBarriers(ServerLevel level, BlockPos target) {
        Set<IBarrier> result = new HashSet<>();

        List<UUID> list = barrierLists.get(level.dimension());
        if (list == null || list.isEmpty()) return result;

        for (int i = 0, size = list.size(); i < size; i++) {
            IBarrier barrier = get(level, list.get(i));

            if (barrier == null || !barrier.isInsideBarrier(target)) continue;

            result.add(barrier);
        }
        return result;
    }

    public static Set<IBarrier> getBarriers(ServerLevel level, AABB bounds) {
        Set<IBarrier> result = new HashSet<>();

        List<UUID> list = barrierLists.get(level.dimension());
        if (list == null || list.isEmpty()) return result;

        for (int i = 0, size = list.size(); i < size; i++) {
            IBarrier barrier = get(level, list.get(i));
            if (barrier == null || !bounds.intersects(barrier.getBounds())) continue;
            result.add(barrier);
        }
        return result;
    }

    public static List<BarrierSnapshot> getIntersectingSnapshots(ServerLevel level, AABB bounds) {
        List<UUID> list = barrierLists.get(level.dimension());
        if (list == null || list.isEmpty()) return List.of();

        List<BarrierSnapshot> result = new ArrayList<>(list.size());
        for (int i = 0, size = list.size(); i < size; i++) {
            IBarrier barrier = get(level, list.get(i));
            if (barrier == null) continue;
            AABB barrierBounds = barrier.getBounds();
            if (!bounds.intersects(barrierBounds)) continue;
            result.add(new BarrierSnapshot(barrier, barrierBounds, barrier.getStrength()));
        }
        return result;
    }

    public static boolean canSpawn(ServerLevel level, Mob mob, double x, double y, double z) {
        BlockPos target = BlockPos.containing(x, y, z);
        IBarrier owner = getOwner(level, target);

        if (owner instanceof IVeil veil) return veil.isAllowed(mob);

        return true;
    }

    public static boolean canDamage(Entity attacker, LivingEntity victim, ServerLevel level, double x, double y, double z) {
        BlockPos target = BlockPos.containing(x, y, z);
        IBarrier owner = getOwner(level, target);

        if (owner instanceof IVeil veil && veil.isAllowed(attacker) && veil.isAllowed(victim))
            return veil.canDamage(victim);

        return true;
    }

    public static boolean canDestroy(@Nullable Entity entity, ServerLevel level, double x, double y, double z) {
        BlockPos target = BlockPos.containing(x, y, z);

        if (level.getBlockState(target).is(JJKBlocks.VEIL_ROD)) return true;

        IBarrier owner = getOwner(level, target);

        if (owner instanceof IVeil veil) return veil.canDestroy(entity, target);
        return true;
    }

    @Nullable
    public static IBarrier getOwner(List<BarrierSnapshot> intersecting, BlockPos target) {
        IBarrier strongest = null;
        float strongestStrength = 0.0F;
        boolean hasStrength = false;
        boolean tie = false;

        double cx = target.getX() + 0.5D;
        double cy = target.getY() + 0.5D;
        double cz = target.getZ() + 0.5D;

        for (int i = 0, size = intersecting.size(); i < size; i++) {
            BarrierSnapshot currentSnap = intersecting.get(i);
            AABB bounds = currentSnap.bounds();

            if (cx < bounds.minX || cx >= bounds.maxX || cy < bounds.minY || cy >= bounds.maxY || cz < bounds.minZ || cz >= bounds.maxZ) {
                continue;
            }

            IBarrier current = currentSnap.barrier();
            if (!current.isBarrierOrInside(target)) continue;

            if (strongest == null) {
                strongest = current;
                strongestStrength = currentSnap.strength();
                hasStrength = true;
                continue;
            }

            if (strongest instanceof OpenDomainExpansionEntity && current instanceof ClosedDomainExpansionEntity closed) {
                if (closed.isBarrier(target)) continue;
            } else if (strongest instanceof ClosedDomainExpansionEntity closed && current instanceof OpenDomainExpansionEntity open) {
                if (closed.isBarrier(target) && open.isInsideBarrier(target)) {
                    strongest = current;
                    strongestStrength = currentSnap.strength();
                    hasStrength = true;
                    tie = false;
                    continue;
                }
            }

            float strengthA = currentSnap.strength();
            float strengthB = hasStrength ? strongestStrength : (strongestStrength = strongest.getStrength());
            hasStrength = true;

            if (strengthA > strengthB) {
                strongest = current;
                strongestStrength = strengthA;
                tie = false;
            } else if (strengthA == strengthB) {
                tie = true;
            }
        }

        return tie ? null : strongest;
    }

    @Nullable
    private static IBarrier getOwner(ServerLevel level, BlockPos target) {
        List<UUID> list = barrierLists.get(level.dimension());
        if (list == null || list.isEmpty()) return null;

        IBarrier strongest = null;
        float strongestStrength = Float.NaN;
        boolean tie = false;

        double cx = target.getX() + 0.5D;
        double cy = target.getY() + 0.5D;
        double cz = target.getZ() + 0.5D;

        for (int i = 0, size = list.size(); i < size; i++) {
            IBarrier current = get(level, list.get(i));

            if (current == null) continue;

            AABB bounds = current.getBounds();

            if (cx < bounds.minX || cx >= bounds.maxX || cy < bounds.minY || cy >= bounds.maxY || cz < bounds.minZ || cz >= bounds.maxZ) {
                continue;
            }

            if (!current.isBarrierOrInside(target)) continue;

            if (strongest == null) {
                strongest = current;
                continue;
            }

            if (strongest instanceof OpenDomainExpansionEntity && current instanceof ClosedDomainExpansionEntity closed) {
                if (closed.isBarrier(target)) continue;
            } else if (strongest instanceof ClosedDomainExpansionEntity closed && current instanceof OpenDomainExpansionEntity open) {
                if (closed.isBarrier(target) && open.isInsideBarrier(target)) {
                    strongest = current;
                    strongestStrength = Float.NaN;
                    tie = false;
                    continue;
                }
            }

            float strengthA = current.getStrength();
            if (Float.isNaN(strongestStrength)) {
                strongestStrength = strongest.getStrength();
            }

            if (strengthA > strongestStrength) {
                strongest = current;
                strongestStrength = strengthA;
                tie = false;
            } else if (strengthA == strongestStrength) {
                tie = true;
            }
        }

        return tie ? null : strongest;
    }

    public static boolean isOwnedBy(ServerLevel level, BlockPos target, IBarrier barrier) {
        return getOwner(level, target) == barrier;
    }

    public static boolean isOwnedNonDomain(ServerLevel level, BlockPos target) {
        return !(getOwner(level, target) instanceof IDomain);
    }

    public static boolean isInsideBarrier(ServerLevel level, BlockPos target) {
        return getOwner(level, target) != null;
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        Level level = event.getLevel();
        Entity entity = event.getEntity();

        if (barriers.containsKey(level.dimension())) {
            Set<UUID> identifiers = barriers.get(level.dimension());

            if (!identifiers.remove(entity.getUUID())) return;

            List<UUID> list = barrierLists.get(level.dimension());
            if (list != null) {
                list.remove(entity.getUUID());
            }

            if (identifiers.isEmpty()) {
                barriers.remove(level.dimension());
                barrierLists.remove(level.dimension());
                cache.remove(level.dimension());
            } else {
                Map<UUID, IBarrier> levelCache = cache.get(level.dimension());
                if (levelCache != null) {
                    levelCache.remove(entity.getUUID());
                    if (levelCache.isEmpty()) cache.remove(level.dimension());
                }
            }
        }
    }
}
