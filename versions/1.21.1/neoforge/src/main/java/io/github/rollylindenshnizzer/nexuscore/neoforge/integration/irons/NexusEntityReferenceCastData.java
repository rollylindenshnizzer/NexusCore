package io.github.rollylindenshnizzer.nexuscore.neoforge.integration.irons;

import io.github.rollylindenshnizzer.nexuscore.api.world.NexusEntityReference;
import io.redspace.ironsspellbooks.api.spells.ICastDataSerializable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public final class NexusEntityReferenceCastData implements ICastDataSerializable {
    private NexusEntityReference reference = NexusEntityReference.empty();

    public NexusEntityReferenceCastData() {
    }

    public NexusEntityReferenceCastData(ResourceLocation dimension, UUID entityId) {
        this.reference = new NexusEntityReference(dimension, entityId);
    }

    public ResourceLocation dimension() {
        return reference.dimension();
    }

    public UUID entityId() {
        return reference.entityId();
    }

    @Override
    public void reset() {
    }

    @Override
    public void writeToBuffer(FriendlyByteBuf buffer) {
        reference.write(buffer);
    }

    @Override
    public void readFromBuffer(FriendlyByteBuf buffer) {
        reference = NexusEntityReference.read(buffer);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        var tag = new CompoundTag();
        tag.putString("Dimension", dimension().toString());
        tag.putUUID("Entity", entityId());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        reference = new NexusEntityReference(ResourceLocation.parse(tag.getString("Dimension")), tag.getUUID("Entity"));
    }
}
