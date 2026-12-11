package radon.jujutsu_kaisen.ability.shrine;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.ability.DomainExpansion;
import radon.jujutsu_kaisen.ability.IOpenDomain;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.data.registry.JJKAttachmentTypes;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;
import radon.jujutsu_kaisen.entity.domain.MalevolentShrineEntity;
import radon.jujutsu_kaisen.tags.JJKBlockTags;

public class MalevolentShrine extends DomainExpansion implements IOpenDomain {
    public static final int DELAY = 2 * 20;

    @Override
    public void onHitLiving(DomainExpansionEntity domain, LivingEntity owner, LivingEntity entity, boolean instant) {
        super.onHitLiving(domain, owner, entity, instant);

        long time = entity.level().getGameTime();

        if (time >= entity.getData(JJKAttachmentTypes.CLEAVED) && (instant || domain.getTime() >= DELAY)) {
            Cleave cleave = JJKAbilities.CLEAVE.get();
            cleave.performEntity(owner, entity, domain, instant);

            entity.setData(JJKAttachmentTypes.CLEAVED, time + Cleave.DURATION + 1);
        }
    }

    @Override
    public int getNonLivingBlockInterval(DomainExpansionEntity domain, LivingEntity owner) {
        return 5 * 20;
    }

    @Override
    public void onHitNonLiving(DomainExpansionEntity domain, LivingEntity owner, BlockPos pos, boolean force, boolean instant) {
        if ((domain.getTime() + pos.asLong()) % (5 * 20) != 0) return;

        if (!force && !domain.level().getBlockState(pos).is(JJKBlocks.DOMAIN)) return;

        Dismantle dismantle = JJKAbilities.DISMANTLE.get();
        dismantle.performBlock(owner, domain, pos, false);
    }

    @Override
    protected DomainExpansionEntity summon(LivingEntity owner) {
        MalevolentShrineEntity domain = new MalevolentShrineEntity(owner, this, this.getDiameter(), this.getHeight());
        owner.level().addFreshEntity(domain);
        return domain;
    }

    @Override
    public int getDiameter() {
        return 64;
    }

    @Override
    public int getHeight() {
        return 32;
    }
}
