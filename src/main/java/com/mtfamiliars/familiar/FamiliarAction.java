package com.mtfamiliars.familiar;

/** Actions the client can request from the familiar inventory / control panel. */
public enum FamiliarAction {
    SUMMON(false),
    DISMISS(false),
    CALL_BACK(true),
    FOLLOW(true),
    STAY(true),
    NEUTRAL(true),
    DEFENSIVE(true),
    AGGRESSIVE(true),
    EXCHANGE(false),
    EXPERIENCE(false),
    RELEASE(false),
    STOP_EXPERIENCE(false);

    /** Whether the action may be sent without a familiar id to apply to every familiar on the field. */
    public final boolean bulk;

    FamiliarAction(boolean bulk) {
        this.bulk = bulk;
    }

    public static FamiliarAction byId(int id) {
        FamiliarAction[] v = values();
        return id >= 0 && id < v.length ? v[id] : STOP_EXPERIENCE;
    }
}
