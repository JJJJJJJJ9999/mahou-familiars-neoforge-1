package com.mtfamiliars.familiar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** One parchment in a player's familiar inventory (server side, persisted). */
public class FamiliarRecord {
    public final UUID id;
    public String entityType;
    public String name;
    /** Snapshot of the entity taken when it died while familiarised. Used to create the summon. */
    public CompoundTag entityData;

    public boolean onField;
    /** UUID of the currently summoned entity, if on the field. */
    @Nullable public UUID activeEntity;
    /** Snapshot of the summoned entity taken when its chunk unloaded, used by "call back". */
    @Nullable public CompoundTag stash;

    public MovementMode movement = MovementMode.FOLLOW;
    public AttackMode attack = AttackMode.DEFENSIVE;

    public FamiliarRecord(UUID id) {
        this.id = id;
    }

    public static FamiliarRecord fromDeath(Entity entity) {
        FamiliarRecord r = new FamiliarRecord(UUID.randomUUID());
        r.entityType = EntityType.getKey(entity.getType()).toString();
        r.name = entity.getDisplayName().getString();
        CompoundTag tag = snapshot(entity);
        // Fresh summon: strip combat / death state.
        for (String key : new String[]{"Health", "DeathTime", "HurtTime", "HurtByTimestamp", "Fire", "ActiveEffects",
                "active_effects", "Brain", "AngryAt", "AngerTime", "FallDistance", "Air"}) {
            tag.remove(key);
        }
        r.entityData = tag;
        return r;
    }

    /** Full entity snapshot that can be fed back into EntityType.create(tag, level). */
    public static CompoundTag snapshot(Entity entity) {
        CompoundTag tag = new CompoundTag();
        entity.saveWithoutId(tag);
        tag.putString("id", EntityType.getKey(entity.getType()).toString());
        tag.remove("UUID");
        tag.remove("Pos");
        tag.remove("Motion");
        tag.remove("Passengers");
        tag.remove("Leash");
        tag.remove("leash");
        return tag;
    }

    public FamiliarEntry toEntry() {
        return new FamiliarEntry(id, entityType, name, onField, movement.ordinal(), attack.ordinal());
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("Type", entityType);
        tag.putString("Name", name);
        tag.put("Data", entityData);
        tag.putBoolean("OnField", onField);
        if (activeEntity != null) tag.putUUID("Active", activeEntity);
        if (stash != null) tag.put("Stash", stash);
        tag.putInt("Movement", movement.ordinal());
        tag.putInt("Attack", attack.ordinal());
        return tag;
    }

    public static FamiliarRecord load(CompoundTag tag) {
        FamiliarRecord r = new FamiliarRecord(tag.getUUID("Id"));
        r.entityType = tag.getString("Type");
        r.name = tag.getString("Name");
        r.entityData = tag.getCompound("Data");
        r.onField = tag.getBoolean("OnField");
        r.activeEntity = tag.hasUUID("Active") ? tag.getUUID("Active") : null;
        r.stash = tag.contains("Stash") ? tag.getCompound("Stash") : null;
        r.movement = MovementMode.byId(tag.getInt("Movement"));
        r.attack = AttackMode.byId(tag.getInt("Attack"));
        return r;
    }
}
