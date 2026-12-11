package radon.jujutsu_kaisen;


import net.minecraft.world.level.gamerules.GameRules;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.network.packet.s2c.CameraShakeS2CPacket;
import radon.jujutsu_kaisen.util.HelperMethods;
import radon.jujutsu_kaisen.util.ParticleUtil;
import radon.jujutsu_kaisen.util.EntityUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class ExplosionHandler {
    private static final List<ExplosionData> explosions = new ArrayList<>();
    private static final List<ExplosionData> pendingSpawns = new ArrayList<>();

    private static void addBlockDrops(ObjectArrayList<Pair<ItemStack, BlockPos>> pDropPositionArray, ItemStack pStack, BlockPos pPos) {
        int i = pDropPositionArray.size();

        for (int j = 0; j < i; ++j) {
            Pair<ItemStack, BlockPos> pair = pDropPositionArray.get(j);
            ItemStack stack = pair.getFirst();

            if (ItemEntity.areMergable(stack, pStack)) {
                ItemStack merged = ItemEntity.merge(stack, pStack, 16);
                pDropPositionArray.set(j, Pair.of(merged, pair.getSecond()));

                if (pStack.isEmpty()) {
                    return;
                }
            }
        }
        pDropPositionArray.add(Pair.of(pStack, pPos));
    }

    @SubscribeEvent
    public static void onLevelTickPre(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        synchronized (pendingSpawns) {
            if (!pendingSpawns.isEmpty()) {
                explosions.addAll(pendingSpawns);
                pendingSpawns.clear();
            }
        }

        if (explosions.isEmpty()) return;

        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        Iterator<ExplosionData> iter = explosions.iterator();

        while (iter.hasNext()) {
            ExplosionData explosion = iter.next();
            if (level.dimension() != explosion.dimension) continue;

            ServerExplosion current = new ServerExplosion(level, explosion.instigator, explosion.source, explosion.calculator, explosion.position,
                    explosion.radius, explosion.fire, Explosion.BlockInteraction.DESTROY);

            float diameter = explosion.radius * 2.0F;

            if (explosion.age == 0) {
                level.playSound(null, explosion.position.x, explosion.position.y, explosion.position.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, diameter, 1.0F);

                AABB bounds = new AABB(explosion.position.x - diameter,
                        explosion.position.y - diameter,
                        explosion.position.z - diameter,
                        explosion.position.x + diameter,
                        explosion.position.y + diameter,
                        explosion.position.z + diameter);

                for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, bounds)) {
                    PacketDistributor.sendToPlayer(player, new CameraShakeS2CPacket(1.0F, 5.0F, explosion.duration));
                }

                List<Entity> entities = level.getEntities(explosion.instigator, new AABB(Mth.floor(explosion.position.x - diameter - 1.0F),
                        Mth.floor(explosion.position.y - diameter - 1.0F),
                        Mth.floor(explosion.position.z - diameter - 1.0F),
                        Mth.floor(explosion.position.x + diameter + 1.0F),
                        Mth.floor(explosion.position.y + diameter + 1.0F),
                        Mth.floor(explosion.position.z + diameter + 1.0F)));
                EventHooks.onExplosionDetonate(level, current, entities, new ArrayList<>());

                for (Entity entity : entities) {
                    if (!(explosion.source instanceof JJKDamageSources.JujutsuDamageSource) && entity == explosion.instigator)
                        continue;

                    if (entity.ignoreExplosion(current)) continue;

                    double d11 = Math.sqrt(entity.distanceToSqr(explosion.position)) / (double) diameter;

                    if (d11 > 1.0D) continue;

                    double d5 = entity.getX() - explosion.position.x;
                    double d7 = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - explosion.position.y;
                    double d9 = entity.getZ() - explosion.position.z;
                    double d13 = Math.sqrt(d5 * d5 + d7 * d7 + d9 * d9);

                    if (d13 == 0.0D) continue;

                    d5 /= d13;
                    d7 /= d13;
                    d9 /= d13;

                    if (explosion.calculator.shouldDamageEntity(current, entity)) {
                        float amount = explosion.calculator.getEntityDamageAmount(current, entity, ServerExplosion.getSeenPercent(current.center(), entity));
                        EntityUtil.hurt(entity, explosion.source, amount * explosion.output);
                    }

                    double d10;

                    if (entity instanceof LivingEntity living) {
                        d10 = d11 * (1.0 - living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
                    } else {
                        d10 = d11;
                    }

                    d5 *= d10;
                    d7 *= d10;
                    d9 *= d10;
                    Vec3 vec31 = new Vec3(d5, d7, d9);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(vec31));
                }
            }

            if (explosion.instigator instanceof Player || level.getGameRules().get(GameRules.MOB_GRIEFING)) {
                ObjectArrayList<Pair<ItemStack, BlockPos>> drops = new ObjectArrayList<>();

                float radius = Math.min(explosion.radius, explosion.radius * (0.5F + ((float) explosion.age / explosion.duration)));
                double radiusSq = radius * radius;
                double prevInnerSq = explosion.prevRadius > 0.0F ? Math.pow(Math.max(0.0F, explosion.prevRadius - 1.5F), 2) : -1.0D;

                int minX = Mth.floor(explosion.position.x - radius - 1.0F);
                int maxX = Mth.floor(explosion.position.x + radius + 1.0F);
                int minY = Mth.floor(explosion.position.y - radius - 1.0F);
                int maxY = Mth.floor(explosion.position.y + radius + 1.0F);
                int minZ = Mth.floor(explosion.position.z - radius - 1.0F);
                int maxZ = Mth.floor(explosion.position.z + radius + 1.0F);

                for (int x = minX; x <= maxX; x++) {
                    double dx = x - explosion.position.x;
                    double dxSq = dx * dx;
                    if (dxSq > radiusSq) continue;
                    for (int y = minY; y <= maxY; y++) {
                        double dy = y - explosion.position.y;
                        double dxySq = dxSq + dy * dy;
                        if (dxySq > radiusSq) continue;
                        for (int z = minZ; z <= maxZ; z++) {
                            double dz = z - explosion.position.z;
                            double distSq = dxySq + dz * dz;

                            if (distSq <= radiusSq && distSq >= prevInnerSq) {
                                mPos.set(x, y, z);

                                BlockState block = level.getBlockState(mPos);
                                if (block.isAir()) continue;

                                if (!VeilHandler.canDestroy(explosion.instigator, level, x + 0.5D, y + 0.5D, z + 0.5D)) {
                                    continue;
                                }

                                FluidState fluid = block.getFluidState();

                                float f = explosion.radius * 2.0F * (0.7F + HelperMethods.RANDOM.nextFloat() * 0.6F) * explosion.output;

                                Optional<Float> optional = explosion.calculator.getBlockExplosionResistance(current, level, mPos, block, fluid);

                                if (optional.isPresent()) {
                                    f -= (optional.get() + 0.3F) * 0.3F;
                                }

                                if (f > 0.0F && explosion.calculator.shouldBlockExplode(current, level, mPos, block, f)) {
                                    BlockPos imm = mPos.immutable();

                                    if (block.canDropFromExplosion(level, imm, current)) {
                                        BlockEntity be = block.hasBlockEntity() ? level.getBlockEntity(imm) : null;

                                        LootParams.Builder params = (new LootParams.Builder(level))
                                                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(imm))
                                                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                                                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, be)
                                                .withOptionalParameter(LootContextParams.THIS_ENTITY, explosion.instigator)
                                                .withParameter(LootContextParams.EXPLOSION_RADIUS, explosion.radius);
                                        block.spawnAfterBreak(level, imm, ItemStack.EMPTY, explosion.instigator instanceof Player);
                                        block.getDrops(params).forEach(stack -> addBlockDrops(drops, stack, imm));
                                    }
                                    block.onBlockExploded(level, imm, current);

                                    if (HelperMethods.RANDOM.nextInt(10) == 0) {
                                        ParticleUtil.sendParticles(level, ParticleTypes.EXPLOSION, true, x, y, z,
                                                0.0D, 0.0D, 0.0D);
                                    }

                                    if (explosion.fire) {
                                        if (HelperMethods.RANDOM.nextInt(3) == 0 && level.getBlockState(imm).isAir() &&
                                                level.getBlockState(imm.below()).isSolidRender()) {
                                            level.setBlockAndUpdate(imm, BaseFireBlock.getState(level, imm));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                explosion.prevRadius = radius;

                for (Pair<ItemStack, BlockPos> pair : drops) {
                    Block.popResource(level, pair.getSecond(), pair.getFirst());
                }
            }
            explosion.age++;

            if (explosion.age >= explosion.duration) {
                iter.remove();
            }
        }
    }

    public static void spawn(ResourceKey<Level> dimension, Vec3 position, float radius, int duration, float output, @Nullable LivingEntity instigator, DamageSource source, boolean causesFire) {
        synchronized (pendingSpawns) {
            pendingSpawns.add(new ExplosionData(dimension, position, radius, duration, output, instigator, source, causesFire));
        }
    }

    private static class ExplosionData {
        private final ExplosionDamageCalculator calculator;
        private final ResourceKey<Level> dimension;
        private final Vec3 position;
        private final float radius;
        private final int duration;
        private final float output;
        private final @Nullable LivingEntity instigator;
        private final DamageSource source;
        private final boolean fire;
        private int age;
        private float prevRadius = -1.0F;

        public ExplosionData(ResourceKey<Level> dimension, Vec3 position, float radius, int duration, float output, @Nullable LivingEntity instigator, DamageSource source, boolean fire) {
            this.calculator = instigator == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(instigator);
            this.dimension = dimension;
            this.position = position;
            this.radius = radius;
            this.duration = duration;
            this.output = output;
            this.instigator = instigator;
            this.source = source;
            this.fire = fire;
        }
    }
}