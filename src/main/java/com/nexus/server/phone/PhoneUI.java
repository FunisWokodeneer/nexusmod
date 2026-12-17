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

	/** Runs the Bedrock screen, falling back to the chat menu if the form fails. */
	private static void show(ServerPlayer p, Runnable bedrock, Runnable java) {
		if (isBedrock(p)) {
			try {
				bedrock.run();
				return;
			} catch (Throwable t) {
				NexusServer.LOGGER.warn("Bedrock phone form failed, using chat menu instead", t);
			}
		}
		java.run();
	}

	public static void open(ServerPlayer p) {
		show(p, () -> BedrockPhoneUI.openHome(p), () -> JavaPhoneUI.openHome(p));
	}

	public static void openApp(ServerPlayer p, String appId) {
		if (appId.equalsIgnoreCase("messages")) {
			show(p, () -> BedrockApps.chats(p), () -> JavaApps.chats(p));
		} else if (appId.equalsIgnoreCase("gps")) {
			show(p, () -> BedrockApps.gps(p), () -> JavaApps.gps(p));
		} else {
			show(p, () -> BedrockPhoneUI.openApp(p, appId), () -> JavaPhoneUI.openApp(p, appId));
		}
	}

	public static void openThread(ServerPlayer p, String name) {
		UUID peer = PhoneData.get().findByName(name);
		if (peer == null || peer.equals(p.getUUID())) {
			PhoneService.tell(p, "\u00a7cNo conversation with " + name + ".");
			return;
		}
		show(p, () -> BedrockApps.thread(p, peer), () -> JavaApps.thread(p, peer));
	}

	public static void incomingCall(ServerPlayer callee, String callerName) {
		show(callee, () -> BedrockPhoneUI.incomingCall(callee, callerName),
			() -> JavaPhoneUI.incomingCall(callee, callerName));
	}
}
