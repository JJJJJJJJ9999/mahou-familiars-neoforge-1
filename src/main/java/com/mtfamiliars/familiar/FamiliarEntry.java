package com.mtfamiliars.familiar;

import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

/** Client-facing summary of one parchment in the familiar inventory. */
public record FamiliarEntry(UUID id, String entityType, String name, boolean onField, int movement, int attack) {

    public MovementMode movementMode() {
        return MovementMode.byId(movement);
    }

    public AttackMode attackMode() {
        return AttackMode.byId(attack);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(id);
        buf.writeUtf(entityType);
        buf.writeUtf(name);
        buf.writeBoolean(onField);
        buf.writeVarInt(movement);
        buf.writeVarInt(attack);
    }

    public static FamiliarEntry read(FriendlyByteBuf buf) {
        return new FamiliarEntry(buf.readUUID(), buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt());
    }
}
