package io.github.rollylindenshnizzer.nexuscore.api.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class NexusTemporaryEntity extends Entity {
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(NexusTemporaryEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> END = SynchedEntityData.defineId(NexusTemporaryEntity.class, EntityDataSerializers.LONG);

    protected NexusTemporaryEntity(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START, 0L);
        builder.define(END, 0L);
    }

    public final void initialize(Vec3 position, int durationTicks) {
        setPos(position.x, position.y, position.z);
        entityData.set(START, level().getGameTime());
        entityData.set(END, level().getGameTime() + Math.max(1, durationTicks));
    }

    public final long startTick() {
        return entityData.get(START);
    }

    public final long endTick() {
        return entityData.get(END);
    }

    public final boolean expired() {
        return level().getGameTime() >= endTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (expired() || !valid())) {
            onExpiration();
            discard();
        }
    }

    protected boolean valid() {
        return true;
    }

    protected void onExpiration() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(START, tag.getLong("Start"));
        entityData.set(END, tag.getLong("End"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("Start", startTick());
        tag.putLong("End", endTick());
    }
}
