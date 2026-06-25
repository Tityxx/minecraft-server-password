package com.example;

import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.minecraft.server.commands.EffectCommands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.*;

public class AuthManager {

    private static final Map<UUID, Integer> attempts = new HashMap<>();
    private static final Map<UUID, Long> joinTime = new HashMap<>();
    private static final Set<UUID> authed = new HashSet<>();

    public static void onJoin(ServerPlayer player) {
        UUID id = player.getUUID();
        attempts.put(id, 0);
        joinTime.put(id, System.currentTimeMillis());
        authed.remove(id);

        player.addEffect(new MobEffectInstance(
                MobEffects.BLINDNESS,
                Integer.MAX_VALUE,  // длительность в тиках (Integer.MAX_VALUE = навсегда)
                0,                  // уровень эффекта (0 = I)
                false,              // ambient (частицы менее заметны)
                false               // showParticles
        ));

        var players = player.level().getServer().getPlayerList();
        if (players.isOp(player.nameAndId())) {
            players.deop(player.nameAndId());
            System.out.println("[serverpassword]: Player " + player.getName().getString() + " is op. Deoping him");
        }

        System.out.println("[serverpassword]: Player " + player.getName().getString() + " joined");
    }

    public static void onDisconnect(ServerPlayer player) {
        authed.remove(player.getUUID());
        attempts.remove(player.getUUID());
        joinTime.remove(player.getUUID());
        System.out.println("[serverpassword]: Player " + player.getName().getString() + " disconnected");
    }

    public static boolean isAuthed(ServerPlayer player) {
        return authed.contains(player.getUUID());
    }

    public static void success(ServerPlayer player) {
        authed.add(player.getUUID());
        attempts.remove(player.getUUID());
        joinTime.remove(player.getUUID());
        player.removeEffect(MobEffects.BLINDNESS);

        if (AuthConfig.ADMINS.contains(player.getName().getString())) {
            player.level().getServer().getPlayerList().op(player.nameAndId());
            System.out.println("[serverpassword]: Player " + player.getName().getString() + " was op. Oping him");
        }

        System.out.println("[serverpassword]: Player " + player.getName().getString() + " auth successed");
    }

    public static void fail(ServerPlayer player) {
        attempts.merge(player.getUUID(), 1, Integer::sum);
        System.out.println("[serverpassword]: Player " + player.getName().getString() + " auth failed");
    }

    public static boolean shouldKickAttempts(ServerPlayer player) {
        return attempts.get(player.getUUID()) >= AuthConfig.MAX_ATTEMPTS;
    }

    public static boolean shouldKickTimeout(ServerPlayer player) {
        long joined = joinTime.get(player.getUUID());
        return (System.currentTimeMillis() - joined) / 1000 > AuthConfig.TIMEOUT_SECONDS;
    }
}