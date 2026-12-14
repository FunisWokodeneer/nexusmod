package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Text for the phone's "status bar" (time, money, notifications).
 */
public class PhoneStyle {
	/** Time zone shown on the phone clock. Change this if your group lives elsewhere. */
	private static final ZoneId ZONE = ZoneId.of("America/Los_Angeles");
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

	public static String time() {
		return ZonedDateTime.now(ZONE).format(TIME);
	}

	/** One line like "3:45 PM | $120" */
	public static String statusLine(ServerPlayer p) {
		return "§f" + time() + " §8│ §e$" + String.format("%.0f", PhoneService.balance(p));
	}

	/** Current notification (call state or unread texts), or an empty string. */
	public static String notification(ServerPlayer p) {
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(p.getUUID());
		if (c != null) {
			String other = PhoneData.get().nameOf(cm.other(c, p.getUUID()));
			if (c.active) return "§aOn a call with §f" + other;
			if (c.callee.equals(p.getUUID())) return "§e☎ Incoming call from §f" + other;
			return "§eCalling §f" + other + "§e...";
		}
		int unread = PhoneData.get().unread(p.getUUID());
		if (unread > 0) {
			return "§b✉ " + unread + " new text" + (unread == 1 ? "" : "s");
		}
		return "";
	}

	public static boolean hasIncomingCall(ServerPlayer p) {
		CallManager.Call c = CallManager.get().getCall(p.getUUID());
		return c != null && !c.active && c.callee.equals(p.getUUID());
	}
}
