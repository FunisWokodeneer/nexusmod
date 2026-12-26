package com.nexus.server.phone;

import com.nexus.server.NexusServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * Opens phone screens. Everyone gets the same dialog screens (DialogUI); the
 * older Bedrock forms and Java chat menu are only used if a dialog fails.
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

	/** Runs the old Bedrock screen, falling back to the chat menu if the form fails. */
	private static void fallback(ServerPlayer p, Runnable bedrock, Runnable java) {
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
		if (DialogUI.open(p, "home")) return;
		fallback(p, () -> BedrockPhoneUI.openHome(p), () -> JavaPhoneUI.openHome(p));
	}

	public static void openApp(ServerPlayer p, String appId) {
		if (appId.equalsIgnoreCase("trains") && TransitUI.show(p)) return;
		if (DialogUI.open(p, appId)) return;
		if (appId.equalsIgnoreCase("messages")) {
			fallback(p, () -> BedrockApps.chats(p), () -> JavaApps.chats(p));
		} else if (appId.equalsIgnoreCase("gps")) {
			fallback(p, () -> BedrockApps.gps(p), () -> JavaApps.gps(p));
		} else {
			fallback(p, () -> BedrockPhoneUI.openApp(p, appId), () -> JavaPhoneUI.openApp(p, appId));
		}
	}

	public static void openThread(ServerPlayer p, String name) {
		UUID peer = PhoneData.get().findByName(name);
		if (peer == null || peer.equals(p.getUUID())) {
			PhoneService.tell(p, "\u00a7cNo conversation with " + name + ".");
			return;
		}
		if (DialogUI.thread(p, peer)) return;
		fallback(p, () -> BedrockApps.thread(p, peer), () -> JavaApps.thread(p, peer));
	}

	public static void incomingCall(ServerPlayer callee, String callerName) {
		if (DialogUI.incomingCall(callee, callerName)) return;
		fallback(callee, () -> BedrockPhoneUI.incomingCall(callee, callerName),
			() -> JavaPhoneUI.incomingCall(callee, callerName));
	}
}
