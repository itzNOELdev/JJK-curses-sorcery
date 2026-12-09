package radon.jujutsu_kaisen.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/** Damage stages used by JJK abilities and weapons that need to modify or cancel a hit. */
public abstract class JJKDamageEvent extends LivingEvent implements ICancellableEvent {
    private final DamageSource source;
    private float amount;

    private JJKDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.amount = amount;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getAmount() {
        return this.amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    /** Attempted hit, before vanilla invulnerability and shield checks. */
    public static final class Attack extends JJKDamageEvent {
        public Attack(LivingEntity entity, DamageSource source, float amount) {
            super(entity, source, amount);
        }
    }

    /** Damage after shields and the hurt cooldown, before armor and magic reductions. */
    public static final class BeforeArmor extends JJKDamageEvent {
        public BeforeArmor(LivingEntity entity, DamageSource source, float amount) {
            super(entity, source, amount);
        }
    }

    /** Damage after absorption has been spent, immediately before health is deducted. */
    public static final class BeforeHealth extends JJKDamageEvent {
        public BeforeHealth(LivingEntity entity, DamageSource source, float amount) {
            super(entity, source, amount);
        }
    }
}
