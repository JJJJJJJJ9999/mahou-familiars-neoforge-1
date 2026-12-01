package com.mtfamiliars.client;

import com.mtfamiliars.familiar.FamiliarEntry;

import java.util.List;

/** Client-side packet handling (only ever called on the physical client). */
public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void sync(int capacity, int pending, List<FamiliarEntry> entries) {
        ClientFamiliarData.update(capacity, pending, entries);
    }

    public static void possess(int entityId) {
        if (entityId < 0) ClientPossession.stopLocal();
        else ClientPossession.start(entityId);
    }
}
