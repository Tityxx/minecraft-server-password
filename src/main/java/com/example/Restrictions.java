package com.example;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Restrictions {

    public static void register() {

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<ServerPlayer> playersToKick = new ArrayList<ServerPlayer>();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!AuthManager.isAuthed(player)) {
                    player.setDeltaMovement(Vec3.ZERO);

                    if (AuthManager.shouldKickTimeout(player)) {
                        playersToKick.add(player);
                    }
                }
            }
            for (ServerPlayer player : playersToKick) {
                player.connection.disconnect(Component.literal("Login timeout"));
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) ->
                AuthManager.isAuthed((ServerPlayer) player)
                        ? InteractionResult.PASS
                        : InteractionResult.FAIL
        );
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
                AuthManager.isAuthed((ServerPlayer) player)
                        ? InteractionResult.PASS
                        : InteractionResult.FAIL
        );
        UseItemCallback.EVENT.register((player, level, hand) ->
                AuthManager.isAuthed((ServerPlayer) player)
                        ? InteractionResult.PASS
                        : InteractionResult.FAIL
        );
    }
}