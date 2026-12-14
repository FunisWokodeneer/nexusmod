package com.nexus.server.phone;

import com.nexus.server.economy.Business;
import com.nexus.server.economy.BusinessManager;
import com.nexus.server.infrastructure.EmergencyServices;
import com.nexus.server.trains.PassengerTrain;
import com.nexus.server.trains.Train;
import com.nexus.server.trains.TrainSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

/**
 * Phone screens for Java players: a chat menu with clickable buttons.
 */
public class JavaPhoneUI {

	private static MutableComponent btn(String label, String command, ChatFormatting color) {
		return Component.literal("[" + label + "]")
			.withStyle(s -> s.withColor(color).withClickEvent(new ClickEvent.RunCommand(command)));
	}

	private static MutableComponent btn(String label, String command) {
		return btn(label, command, ChatFormatting.AQUA);
	}

	private static MutableComponent suggest(String label, String command) {
		return Component.literal("[" + label + "]")
			.withStyle(s -> s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand(command)));
	}

	private static void row(ServerPlayer p, MutableComponent... parts) {
		MutableComponent line = Component.empty();
		for (MutableComponent part : parts) {
			line.append(part).append(Component.literal(" "));
		}
		p.sendSystemMessage(line);
	}

	/** A row of buttons inside the phone's frame. */
	private static void boxRow(ServerPlayer p, MutableComponent... parts) {
		MutableComponent line = Component.literal("§8║ ");
		for (MutableComponent part : parts) {
			line.append(part).append(Component.literal(" "));
		}
		p.sendSystemMessage(line);
	}

	private static void header(ServerPlayer p, String title) {
		PhoneService.tell(p, "§b===== " + title + " =====");
	}

	public static void openHome(ServerPlayer p) {
		int unread = PhoneData.get().unread(p.getUUID());
		String note = PhoneStyle.notification(p);

		PhoneService.tell(p, "§8╔═══════════════════════╗");
		PhoneService.tell(p, "§8║ " + PhoneStyle.statusLine(p));
		if (!note.isEmpty()) {
			PhoneService.tell(p, "§8║ " + note);
		}
		PhoneService.tell(p, "§8╠═══════════════════════╣");
		boxRow(p, btn("Phone" + (PhoneStyle.hasIncomingCall(p) ? " (!)" : ""), "phone app calls"),
			btn("Messages" + (unread > 0 ? " (" + unread + ")" : ""), "phone app messages"),
			btn("Contacts", "phone app contacts"));
		boxRow(p, btn("Banking", "phone app banking"), btn("GPS", "phone app gps"), btn("Trains", "phone app trains"));
		boxRow(p, btn("Business", "phone app business"), btn("911", "phone app 911", ChatFormatting.RED));
		PhoneService.tell(p, "§8╚═══════════════════════╝");
	}

	public static void openApp(ServerPlayer p, String appId) {
		switch (appId.toLowerCase()) {
			case "messages" -> messages(p);
			case "calls" -> calls(p);
			case "contacts" -> contacts(p);
			case "911" -> emergency(p);
			case "banking" -> banking(p);
			case "gps" -> gps(p);
			case "trains" -> trains(p);
			case "business" -> business(p);
			default -> openHome(p);
		}
	}

	private static void messages(ServerPlayer p) {
		header(p, "Messages");
		List<PhoneData.TextMessage> inbox = PhoneData.get().inboxOf(p.getUUID());
		if (inbox.isEmpty()) {
			PhoneService.tell(p, "§7No messages yet.");
		}
		for (int i = Math.max(0, inbox.size() - 8); i < inbox.size(); i++) {
			PhoneData.TextMessage m = inbox.get(i);
			PhoneService.tell(p, (m.read ? "§7" : "§e* ") + "§f" + m.fromName + "§7: §f" + m.body);
		}
		PhoneData.get().markAllRead(p.getUUID());
		row(p, suggest("New text", "text "), suggest("Reply", "reply "), btn("Back", "phone"));
	}

	private static void calls(ServerPlayer p) {
		header(p, "Phone");
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(p.getUUID());
		if (c == null) {
			PhoneService.tell(p, "§7No active call.");
			row(p, suggest("Call someone", "call "), btn("Contacts", "phone app contacts"), btn("Back", "phone"));
			return;
		}
		String other = PhoneData.get().nameOf(cm.other(c, p.getUUID()));
		if (c.active) {
			PhoneService.tell(p, "§aOn a call with §f" + other);
			row(p, suggest("Say something", "c "), btn("Hang up", "hangup"));
		} else if (c.callee.equals(p.getUUID())) {
			PhoneService.tell(p, "§eIncoming call from §f" + other);
			row(p, btn("Answer", "answer"), btn("Decline", "hangup"));
		} else {
			PhoneService.tell(p, "§eCalling §f" + other + "§e...");
			row(p, btn("Cancel", "hangup"));
		}
	}

	public static void incomingCall(ServerPlayer callee, String callerName) {
		PhoneService.tell(callee, "§e☎ Incoming call from §f" + callerName);
		row(callee, btn("Answer", "answer"), btn("Decline", "hangup"));
	}

	private static void contacts(ServerPlayer p) {
		header(p, "Contacts");
		MinecraftServer server = PhoneService.server(p);
		List<String> names = PhoneService.contactNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "§7Nobody else has joined yet.");
		}
		int shown = 0;
		for (String n : names) {
			if (shown++ >= 25) {
				PhoneService.tell(p, "§7...and " + (names.size() - 25) + " more. Use /text <name> or /call <name>.");
				break;
			}
			boolean on = PhoneService.online(server, n) != null;
			row(p, Component.literal((on ? "§a" : "§8") + n + " "), suggest("Text", "text " + n + " "), btn("Call", "call " + n));
		}
		row(p, btn("Back", "phone"));
	}

	private static void emergency(ServerPlayer p) {
		header(p, "911 Emergency");
		PhoneService.tell(p, "§cWhat's the emergency?");
		row(p, btn("Fire", "911 call FIRE"), btn("Medical", "911 call MEDICAL"), btn("Police", "911 call POLICE"));
		row(p, btn("Accident", "911 call ACCIDENT"), btn("Theft", "911 call THEFT"), btn("Other", "911 call OTHER"));
		if (PhoneService.canRespond911(p)) {
			row(p, btn("Pending calls", "911 pending"));
		}
		row(p, btn("Back", "phone"));
	}

	public static void showPending911(ServerPlayer p) {
		header(p, "Open 911 Calls");
		List<EmergencyServices.EmergencyCall> list = PhoneService.pending911();
		if (list.isEmpty()) {
			PhoneService.tell(p, "§7No open emergency calls.");
		}
		for (EmergencyServices.EmergencyCall c : list) {
			String id = PhoneService.shortId(c.getCallId());
			String who = c.getAssignedOfficer() == null ? "§cunassigned" : "§a" + PhoneData.get().nameOf(c.getAssignedOfficer());
			PhoneService.tell(p, "§f" + id + " §e" + c.getEmergencyType() + " §7by §f" + c.getCallerName()
				+ " §7at §f" + (int) c.getLocation().x + ", " + (int) c.getLocation().y + ", " + (int) c.getLocation().z + " §7- " + who);
			if (PhoneService.canRespond911(p)) {
				row(p, btn("Accept " + id, "911 accept " + id), btn("Resolve " + id, "911 resolve " + id));
			}
		}
	}

	private static void banking(ServerPlayer p) {
		header(p, "Banking");
		PhoneService.tell(p, String.format("§eBalance: §f$%.0f", PhoneService.balance(p)));
		row(p, suggest("Send money", "economy pay "), btn("Back", "phone"));
	}

	private static void gps(ServerPlayer p) {
		header(p, "GPS");
		PhoneService.tell(p, "§eYou are at §f" + PhoneService.coords(p) + " §7facing §f" + PhoneService.compass(p));
		row(p, suggest("Share my location", "phone share "), btn("Back", "phone"));
	}

	private static void trains(ServerPlayer p) {
		header(p, "Trains");
		boolean any = false;
		for (Train t : TrainSystem.getInstance().getActiveTroys()) {
			any = true;
			UUID id = t.getUUID();
			MutableComponent line = Component.literal("§f" + t.getTrainType().getDisplayName() + " §7(" + PhoneService.shortId(id) + ") ");
			if (t instanceof PassengerTrain) {
				line.append(btn("Ride", "nexus train ride " + id));
			}
			p.sendSystemMessage(line);
		}
		if (!any) {
			PhoneService.tell(p, "§7No trains are running right now.");
		}
		row(p, btn("Back", "phone"));
	}

	private static void business(ServerPlayer p) {
		header(p, "Business");
		List<Business> list = BusinessManager.getInstance().getPlayerBusinesses(p.getUUID());
		if (list.isEmpty()) {
			PhoneService.tell(p, "§7You don't own any businesses yet.");
		}
		for (Business b : list) {
			PhoneService.tell(p, String.format("§f%s §7- §e$%.0f §7today", b.getBusinessName(), b.getDailyRevenue()));
		}
		if (!list.isEmpty()) {
			row(p, btn("Collect earnings", "phone collect"));
		}
		row(p, btn("Back", "phone"));
	}
}
