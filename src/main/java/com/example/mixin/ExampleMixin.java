package com.example.mixin;

import com.example.AuthManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ExampleMixin {
	@Shadow
	public ServerPlayer player;

	// --- Движение ---
	@Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
	private void onMove(ServerboundMovePlayerPacket pkt, CallbackInfo ci) {
		block(ci);
	}

	// --- Чат ---
	@Inject(method = "handleChat", at = @At("HEAD"), cancellable = true)
	private void onChat(ServerboundChatPacket pkt, CallbackInfo ci) {
		block(ci);
	}

	// --- Команды: пропускаем только /login ---
	@Inject(method = "handleChatCommand", at = @At("HEAD"), cancellable = true)
	private void onCommand(ServerboundChatCommandPacket pkt, CallbackInfo ci) {
		if (!isLoggedIn()) {
			String cmd = pkt.command().trim().toLowerCase();
			if (!cmd.startsWith("login ") && !cmd.equals("login")) {
				player.sendSystemMessage(Component.literal("§cUse /login <password> to authenticate."), false);
				ci.cancel();
			}
		}
	}

	// --- Взаимодействие с блоками ---
	@Inject(method = "handleUseItemOn", at = @At("HEAD"), cancellable = true)
	private void onInteractBlock(ServerboundUseItemOnPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Использование предмета ---
	@Inject(method = "handleUseItem", at = @At("HEAD"), cancellable = true)
	private void onInteractItem(ServerboundUseItemPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Взаимодействие с сущностью ---
	@Inject(method = "handleInteract", at = @At("HEAD"), cancellable = true)
	private void onInteractEntity(ServerboundInteractPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Действия (копать, кидать предмет) ---
	@Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
	private void onAction(ServerboundPlayerActionPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Инвентарь ---
	@Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
	private void onClickSlot(ServerboundContainerClickPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Спринт/sneaking ---
	@Inject(method = "handleClientCommand", at = @At("HEAD"), cancellable = true)
	private void onClientCommand(ServerboundClientCommandPacket pkt, CallbackInfo ci) { block(ci); }

	// --- Хелперы ---
	private boolean isLoggedIn() {
		return AuthManager.isAuthed(player);
	}

	private void block(CallbackInfo ci) {
		if (!isLoggedIn()) {
			ci.cancel();
		}
	}
}