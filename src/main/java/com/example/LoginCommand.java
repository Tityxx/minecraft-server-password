package com.example;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.*;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static com.mojang.brigadier.arguments.StringArgumentType.word;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class LoginCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) ->
                dispatcher.register(
                        literal("login")
                                .requires(source ->
                                        !(source.getEntity() instanceof ServerPlayer player)
                                                || !AuthManager.isAuthed(player)
                                )
                                .then(argument("password", word())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayer();
                                            String input = getString(ctx, "password");

                                            //String hash = DigestUtils.md5Hex(input);

                                            if (!input.equals(AuthConfig.PASSWORD)) {
                                                AuthManager.fail(player);

                                                if (AuthManager.shouldKickAttempts(player)) {
                                                    player.connection.disconnect(Component.literal("To many attempts"));
                                                } else {
                                                    //player.sendSystemMessage(, false);
                                                }
                                                return 0;
                                            }

                                            AuthManager.success(player);

                                            /*player.sendMessage(
                                                    Text.literal("Авторизация успешна"), false
                                            );*/
                                            return 1;
                                        })
                                )
                ));
    }
}