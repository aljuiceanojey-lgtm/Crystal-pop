package com.crystalpop;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;

public final class CrystalTracker {
    private static BlockPos pendingPosition;
    private static Set<UUID> existingCrystals = Set.of();
    private static int ticksRemaining;

    private CrystalTracker() {
    }

    public static void prepare(BlockPos position) {
        Minecraft client = Minecraft.getInstance();

        if (client.level == null) {
            return;
        }

        pendingPosition = position.immutable();
        ticksRemaining = 40;

        Set<UUID> existing = new HashSet<>();

        for (EndCrystal crystal : client.level.getEntitiesOfClass(
                EndCrystal.class, searchBox(position))) {
            existing.add(crystal.getUUID());
        }

        existingCrystals = existing;
    }

    public static void cancel() {
        pendingPosition = null;
        existingCrystals = Set.of();
        ticksRemaining = 0;
    }

    public static void tick() {
        Minecraft client = Minecraft.getInstance();

        if (pendingPosition == null) {
            return;
        }

        if (client.level == null || client.player == null
                || client.gameMode == null || ticksRemaining-- <= 0) {
            cancel();
            return;
        }

        for (EndCrystal crystal : client.level.getEntitiesOfClass(
                EndCrystal.class, searchBox(pendingPosition))) {
            if (!existingCrystals.contains(crystal.getUUID())) {
                client.gameMode.attack(client.player, crystal);
                client.player.swing(InteractionHand.MAIN_HAND);
                cancel();
                return;
            }
        }
    }

    private static AABB searchBox(BlockPos position) {
        return new AABB(position).inflate(0.25);
    }
}
