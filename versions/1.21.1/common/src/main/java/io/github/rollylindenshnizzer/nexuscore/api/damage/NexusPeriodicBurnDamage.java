package io.github.rollylindenshnizzer.nexuscore.api.damage;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Objects;

public final class NexusPeriodicBurnDamage {
    @FunctionalInterface
    public interface Modifier {
        float modify(Entity entity, DamageSource source, float amount);
    }

    @FunctionalInterface
    public interface ExtinguishListener {
        void extinguished(Entity entity);
    }

    private record Entry(ResourceLocation owner, Modifier modifier, AtomicBoolean warned) {
    }

    private record Observer(ResourceLocation owner, ExtinguishListener listener, AtomicBoolean warned) {
    }

    private static final CopyOnWriteArrayList<Entry> MODIFIERS = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<Observer> OBSERVERS = new CopyOnWriteArrayList<>();

    private NexusPeriodicBurnDamage() {
    }

    public static synchronized void register(ResourceLocation owner, Modifier modifier) {
        Objects.requireNonNull(owner);
        Objects.requireNonNull(modifier);
        MODIFIERS.removeIf(entry -> entry.owner().equals(owner));
        MODIFIERS.add(new Entry(owner, modifier, new AtomicBoolean()));
        MODIFIERS.sort(java.util.Comparator.comparing(entry -> entry.owner().toString()));
    }

    public static synchronized void registerExtinguish(ResourceLocation owner, ExtinguishListener listener) {
        Objects.requireNonNull(owner);
        Objects.requireNonNull(listener);
        OBSERVERS.removeIf(entry -> entry.owner().equals(owner));
        OBSERVERS.add(new Observer(owner, listener, new AtomicBoolean()));
        OBSERVERS.sort(java.util.Comparator.comparing(entry -> entry.owner().toString()));
    }

    public static synchronized void unregister(ResourceLocation owner) {
        MODIFIERS.removeIf(entry -> entry.owner().equals(owner));
        OBSERVERS.removeIf(entry -> entry.owner().equals(owner));
    }

    public static float adjust(Entity entity, DamageSource source, float original) {
        if (MODIFIERS.isEmpty() || !(entity.level() instanceof ServerLevel) || !source.is(DamageTypes.ON_FIRE) || !Float.isFinite(original) || original < 0)
            return original;
        float amount = original;
        for (Entry entry : MODIFIERS) {
            try {
                float next = entry.modifier().modify(entity, source, amount);
                if (!Float.isFinite(next) || next < 0)
                    throw new IllegalArgumentException("Invalid periodic burn amount");
                amount = next;
            } catch (RuntimeException exception) {
                if (entry.warned().compareAndSet(false, true))
                    LoggerFactory.getLogger(NexusPeriodicBurnDamage.class).warn("Periodic burn modifier failed: {}", entry.owner(), exception);
            }
        }
        return amount;
    }

    public static void fireTicksChanged(Entity entity, int oldTicks, int newTicks) {
        if (OBSERVERS.isEmpty() || oldTicks <= 0 || newTicks > 0 || !(entity.level() instanceof ServerLevel)) return;
        for (Observer observer : OBSERVERS) {
            try {
                observer.listener().extinguished(entity);
            } catch (RuntimeException exception) {
                if (observer.warned().compareAndSet(false, true))
                    LoggerFactory.getLogger(NexusPeriodicBurnDamage.class).warn("Fire state listener failed: {}", observer.owner(), exception);
            }
        }
    }
}
