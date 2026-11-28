package com.example.gunmod;

/** Параметры оружия. */
public record GunStats(float damage, int cooldownTicks, float spread, double range,
                       boolean automatic, float pitch) {
}
