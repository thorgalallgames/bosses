package dev.bossesexpeditions.config;

import javax.annotation.Nullable;

/** Décalage de téléportation configurable : "auto" ou "dx dy dz yaw". */
public record SpawnOffset(double dx, double dy, double dz, float yaw) {

    public static boolean isValid(String s) {
        return s.trim().equalsIgnoreCase("auto") || parse(s) != null;
    }

    /** @return null si la valeur est "auto" ou invalide */
    @Nullable
    public static SpawnOffset parse(String s) {
        String[] p = s.trim().split("\\s+");
        if (p.length != 4) return null;
        try {
            return new SpawnOffset(Double.parseDouble(p[0]), Double.parseDouble(p[1]),
                    Double.parseDouble(p[2]), Float.parseFloat(p[3]));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
