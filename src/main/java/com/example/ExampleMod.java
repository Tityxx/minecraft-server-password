package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class ExampleMod implements ModInitializer {

	@Override
	public void onInitialize() {

		System.out.println("[serverpassword]: Initializing...");
		AuthConfig.load();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				AuthManager.onJoin(handler.getPlayer())
		);

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				AuthManager.onDisconnect(handler.getPlayer())
		);

		LoginCommand.register();
		Restrictions.register();

		System.out.println("[serverpassword]: Initializing completed");
	}
}