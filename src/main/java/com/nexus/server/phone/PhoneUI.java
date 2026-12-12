package com.nexus.server.phone;

import com.nexus.server.NexusServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * Chooses the right phone screen for each player:
 * Bedrock players (through Geyser) get touch-friendly forms,
 * Java players get a clickable chat menu.
 */
public class PhoneUI {
	private static Boolean geyserPresent;

	private static boolean geyserAvailable() {
		if (geyserPresent == null) {
			try {
				Class.forName("org.geysermc.geyser.api.GeyserApi");
				geyserPresent = true;
			} catch (Throwable t) {
				geyserPresent = false;
			}
		}
		return geyserPresent;
	}

	public static boolean isBedrock(ServerPlayer p) {
		UUID id = p.getUUID();
		if (!geyserAvailable()) {
			return false;
		}
		try {
			return BedrockPhoneUI.isBedrockPlayer(id);
		} catch (Throwable t) {
			return false;
		}
	}

	public static void open(ServerPlayer p) {
		if (isBedrock(p)) {
			try {
				BedrockPhoneUI.openHome(p);
				return;
			} catch (Throwable t) {
				NexusServer.LOGGER.warn("Bedrock phone form failed, using chat menu instead", t);
			}
		}
		JavaPhoneUI.openHome(p);
	}

	public static void openApp(ServerPlayer p, String appId) {
		if (isBedrock(p)) {
			try {
				BedrockPhoneUI.openApp(p, appId);
				return;
			} catch (Throwable t) {
				NexusServer.LOGGER.warn("Bedrock phone form failed, using chat menu instead", t);
			}
		}
		JavaPhoneUI.openApp(p, appId);
	}

	public static void incomingCall(ServerPlayer callee, String callerName) {
		if (isBedrock(callee)) {
			try {
				BedrockPhoneUI.incomingCall(callee, callerName);
				return;
			} catch (Throwable t) {
				NexusServer.LOGGER.warn("Bedrock call form failed, using chat instead", t);
			}
		}
		JavaPhoneUI.incomingCall(callee, callerName);
	}
}
