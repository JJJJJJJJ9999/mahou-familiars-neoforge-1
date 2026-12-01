package com.mtfamiliars.compat;

import com.mtfamiliars.MahouFamiliars;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Reads a player's maximum mahou from Mahou Tsukai.
 * <p>
 * Mahou Tsukai has no published API jar, so this looks the accessor up by reflection
 * ({@code stepsword.mahoutsukai.util.Utils#getPlayerMahou(Player).getMaxMana()}) instead of linking against it.
 * If the lookup fails (e.g. Mahou Tsukai renamed something), 0 is returned and players simply keep the base slot count.
 */
public final class MahouCompat {
    private static final String[] UTIL_CLASSES = {
            "stepsword.mahoutsukai.util.Utils",
    };

    private static boolean initialised;
    private static boolean available;
    private static boolean warned;
    private static Method getter;
    private static Method maxMana;

    private MahouCompat() {}

    public static int getMaxMahou(Player player) {
        if (!initialised) init();
        if (!available) return 0;
        try {
            Object mahou = getter.invoke(null, player);
            if (mahou == null) return 0;
            Object value = maxMana.invoke(mahou);
            return value instanceof Number n ? n.intValue() : 0;
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                MahouFamiliars.LOGGER.warn("Could not read Mahou Tsukai max mahou; familiar slots will not scale", t);
            }
            return 0;
        }
    }

    private static void init() {
        initialised = true;
        for (String name : UTIL_CLASSES) {
            try {
                Class<?> cls = Class.forName(name);
                Method best = null;
                Method bestMax = null;
                for (Method m : cls.getMethods()) {
                    if (!Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 1) continue;
                    if (!m.getParameterTypes()[0].isAssignableFrom(Player.class)) continue;
                    if (!m.getName().toLowerCase().contains("mahou")) continue;
                    Method mm;
                    try {
                        mm = m.getReturnType().getMethod("getMaxMana");
                    } catch (NoSuchMethodException e) {
                        continue;
                    }
                    if (best == null || m.getName().equals("getPlayerMahou")) {
                        best = m;
                        bestMax = mm;
                    }
                }
                if (best != null) {
                    getter = best;
                    maxMana = bestMax;
                    available = true;
                    MahouFamiliars.LOGGER.info("Hooked Mahou Tsukai mahou via {}#{}", name, best.getName());
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        MahouFamiliars.LOGGER.warn("Mahou Tsukai mahou accessor not found; familiar slots will stay at the base amount");
    }
}
