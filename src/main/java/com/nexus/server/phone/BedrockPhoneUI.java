package com.nexus.server.phone;

import com.nexus.server.economy.Business;
import com.nexus.server.economy.BusinessManager;
import com.nexus.server.infrastructure.EmergencyServices;
import com.nexus.server.trains.Train;
import com.nexus.server.trains.TrainSystem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;
import org.geysermc.geyser.api.GeyserApi;

import java.util.List;
import java.util.UUID;

/**
 * Phone screens for Bedrock players, shown as touch-friendly forms through the Geyser API.
 * This class is only ever used when Geyser is installed (see PhoneUI).
 */
public class BedrockPhoneUI {

	private static final String[] EMERGENCY_TYPES = {"FIRE", "MEDICAL", "POLICE", "ACCIDENT", "THEFT", "OTHER"};

	public static boolean isBedrockPlayer(UUID id) {
		GeyserApi api = GeyserApi.api();
		return api != null && api.isBedrockPlayer(id);
	}

	private static void send(ServerPlayer p, SimpleForm.Builder form) {
		GeyserApi.api().sendForm(p.getUUID(), form);
	}

	private static void send(ServerPlayer p, CustomForm.Builder form) {
		GeyserApi.api().sendForm(p.getUUID(), form);
	}

	/** Form results arrive on a network thread; hop back to the server thread. */
	private static void later(ServerPlayer p, Runnable r) {
		PhoneService.server(p).execute(r);
	}

	private static void info(ServerPlayer p, String title, String content) {
		send(p, SimpleForm.builder().title(title).content(content).button("Back")
			.validResultHandler(r -> later(p, () -> openHome(p))));
	}

	// ---------- home ----------

	public static void openHome(ServerPlayer p) {
		int unread = PhoneData.get().unread(p.getUUID());
		String note = PhoneStyle.notification(p);

		// Order like a real phone: calls and texts first, emergency last
		String[] ids = {"calls", "messages", "contacts", "banking", "gps", "trains", "business", "911"};
		String[] labels = {
			"Phone" + (PhoneStyle.hasIncomingCall(p) ? " (incoming call!)" : ""),
			"Messages" + (unread > 0 ? " (" + unread + " new)" : ""),
			"Contacts", "Banking", "GPS", "Trains", "Business", "§c§l911 Emergency"};
		String[] icons = {
			"textures/items/clock_item", "textures/items/book_writable", "textures/items/name_tag",
			"textures/items/emerald", "textures/items/compass_item", "textures/items/minecart_normal",
			"textures/items/gold_ingot", "textures/items/redstone_dust"};

		String content = PhoneStyle.statusLine(p) + (note.isEmpty() ? "" : "\n" + note);

		SimpleForm.Builder form = SimpleForm.builder().title("Nexus Phone").content(content);
		for (int i = 0; i < labels.length; i++) {
			form.button(labels[i], FormImage.Type.PATH, icons[i]);
		}
		form.validResultHandler(r -> {
			int i = r.clickedButtonId();
			if (i >= 0 && i < ids.length) {
				later(p, () -> openApp(p, ids[i]));
			}
		});
		send(p, form);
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

	// ---------- messages ----------

	private static void messages(ServerPlayer p) {
		List<PhoneData.TextMessage> inbox = PhoneData.get().inboxOf(p.getUUID());
		StringBuilder sb = new StringBuilder();
		if (inbox.isEmpty()) {
			sb.append("No messages yet.");
		}
		for (int i = Math.max(0, inbox.size() - 8); i < inbox.size(); i++) {
			PhoneData.TextMessage m = inbox.get(i);
			sb.append(m.read ? "" : "* ").append(m.fromName).append(": ").append(m.body).append("\n");
		}
		PhoneData.get().markAllRead(p.getUUID());

		send(p, SimpleForm.builder().title("Messages").content(sb.toString())
			.button("New text").button("Reply to last").button("Back")
			.validResultHandler(r -> {
				int i = r.clickedButtonId();
				later(p, () -> {
					if (i == 0) textForm(p, null);
					else if (i == 1) replyForm(p);
					else openHome(p);
				});
			}));
	}

	private static void textForm(ServerPlayer p, String preselect) {
		List<String> names = PhoneService.contactNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "§7Nobody else has joined yet.");
			return;
		}
		int def = Math.max(0, names.indexOf(preselect));
		send(p, CustomForm.builder().title("New text")
			.dropdown("To", def, names.toArray(new String[0]))
			.input("Message", "Type your text here")
			.validResultHandler(r -> {
				int idx = r.asDropdown(0);
				String msg = r.asInput(1);
				later(p, () -> PhoneService.sendText(p, names.get(idx), msg));
			}));
	}

	private static void replyForm(ServerPlayer p) {
		send(p, CustomForm.builder().title("Reply")
			.input("Message", "Type your reply here")
			.validResultHandler(r -> {
				String msg = r.asInput(0);
				later(p, () -> PhoneService.reply(p, msg));
			}));
	}

	// ---------- calls ----------

	private static void calls(ServerPlayer p) {
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(p.getUUID());

		if (c == null) {
			send(p, SimpleForm.builder().title("Phone").content("No active call.")
				.button("Call a player").button("Back")
				.validResultHandler(r -> later(p, () -> {
					if (r.clickedButtonId() == 0) callForm(p);
					else openHome(p);
				})));
			return;
		}

		String other = PhoneData.get().nameOf(cm.other(c, p.getUUID()));
		if (c.active) {
			send(p, SimpleForm.builder().title("On a call").content("Connected with " + other)
				.button("Say something").button("Hang up").button("Back")
				.validResultHandler(r -> later(p, () -> {
					int i = r.clickedButtonId();
					if (i == 0) sayForm(p);
					else if (i == 1) PhoneService.hangup(p);
					else openHome(p);
				})));
		} else if (c.callee.equals(p.getUUID())) {
			incomingCall(p, other);
		} else {
			send(p, SimpleForm.builder().title("Calling...").content("Calling " + other + "...")
				.button("Cancel call").button("Back")
				.validResultHandler(r -> later(p, () -> {
					if (r.clickedButtonId() == 0) PhoneService.hangup(p);
					else openHome(p);
				})));
		}
	}

	public static void incomingCall(ServerPlayer callee, String callerName) {
		send(callee, SimpleForm.builder().title("Incoming call").content(callerName + " is calling you")
			.button("Answer").button("Decline")
			.validResultHandler(r -> later(callee, () -> {
				if (r.clickedButtonId() == 0) PhoneService.answer(callee);
				else PhoneService.hangup(callee);
			})));
	}

	private static void callForm(ServerPlayer p) {
		List<String> names = PhoneService.onlineNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "§7Nobody else is online to call.");
			return;
		}
		send(p, CustomForm.builder().title("Call a player")
			.dropdown("Who do you want to call?", names.toArray(new String[0]))
			.validResultHandler(r -> {
				int idx = r.asDropdown(0);
				later(p, () -> PhoneService.call(p, names.get(idx)));
			}));
	}

	private static void sayForm(ServerPlayer p) {
		send(p, CustomForm.builder().title("Say something")
			.input("Message", "What do you want to say?")
			.validResultHandler(r -> {
				String msg = r.asInput(0);
				later(p, () -> PhoneService.say(p, msg));
			}));
	}

	// ---------- contacts ----------

	private static void contacts(ServerPlayer p) {
		MinecraftServer server = PhoneService.server(p);
		List<String> names = PhoneService.contactNames(p);
		int shown = Math.min(names.size(), 40);

		SimpleForm.Builder form = SimpleForm.builder().title("Contacts")
			.content(names.isEmpty() ? "Nobody else has joined yet." : "Tap a contact");
		for (int i = 0; i < shown; i++) {
			String n = names.get(i);
			form.button(n + (PhoneService.online(server, n) != null ? " (online)" : ""));
		}
		form.button("Back");
		form.validResultHandler(r -> {
			int i = r.clickedButtonId();
			later(p, () -> {
				if (i < shown) contactActions(p, names.get(i));
				else openHome(p);
			});
		});
		send(p, form);
	}

	private static void contactActions(ServerPlayer p, String name) {
		send(p, SimpleForm.builder().title(name).content("What do you want to do?")
			.button("Send text").button("Call").button("Share my location").button("Back")
			.validResultHandler(r -> later(p, () -> {
				int i = r.clickedButtonId();
				if (i == 0) textForm(p, name);
				else if (i == 1) PhoneService.call(p, name);
				else if (i == 2) PhoneService.shareLocation(p, name);
				else contacts(p);
			})));
	}

	// ---------- 911 ----------

	private static void emergency(ServerPlayer p) {
		boolean responder = PhoneService.canRespond911(p);
		SimpleForm.Builder form = SimpleForm.builder().title("911 Emergency")
			.content("Report an emergency and officers will be alerted.")
			.button("Report an emergency");
		if (responder) {
			form.button("Open calls (officers)");
		}
		form.button("Back");
		form.validResultHandler(r -> {
			int i = r.clickedButtonId();
			later(p, () -> {
				if (i == 0) reportForm(p);
				else if (responder && i == 1) pendingForm(p);
				else openHome(p);
			});
		});
		send(p, form);
	}

	private static void reportForm(ServerPlayer p) {
		send(p, CustomForm.builder().title("Report an emergency")
			.dropdown("What kind of emergency?", EMERGENCY_TYPES)
			.input("What's happening?", "Short description")
			.validResultHandler(r -> {
				int idx = r.asDropdown(0);
				String desc = r.asInput(1);
				later(p, () -> PhoneService.call911(p, EMERGENCY_TYPES[idx], desc));
			}));
	}

	private static void pendingForm(ServerPlayer p) {
		List<EmergencyServices.EmergencyCall> list = PhoneService.pending911();
		if (list.isEmpty()) {
			info(p, "Open 911 calls", "No open emergency calls.");
			return;
		}
		SimpleForm.Builder form = SimpleForm.builder().title("Open 911 calls").content("Tap a call for details");
		for (EmergencyServices.EmergencyCall c : list) {
			form.button(PhoneService.shortId(c.getCallId()) + " " + c.getEmergencyType() + " - " + c.getCallerName());
		}
		form.button("Back");
		form.validResultHandler(r -> {
			int i = r.clickedButtonId();
			later(p, () -> {
				if (i < list.size()) callDetail(p, list.get(i));
				else emergency(p);
			});
		});
		send(p, form);
	}

	private static void callDetail(ServerPlayer p, EmergencyServices.EmergencyCall c) {
		String id = PhoneService.shortId(c.getCallId());
		String who = c.getAssignedOfficer() == null ? "nobody yet" : PhoneData.get().nameOf(c.getAssignedOfficer());
		String content = c.getEmergencyType() + " from " + c.getCallerName() + "\n" + c.getDescription()
			+ "\nLocation: " + (int) c.getLocation().x + ", " + (int) c.getLocation().y + ", " + (int) c.getLocation().z
			+ "\nResponding: " + who;
		send(p, SimpleForm.builder().title("911 call " + id).content(content)
			.button("Accept and open phone line").button("Mark resolved").button("Back")
			.validResultHandler(r -> later(p, () -> {
				int i = r.clickedButtonId();
				if (i == 0) PhoneService.accept911(p, id);
				else if (i == 1) PhoneService.resolve911(p, id);
				else pendingForm(p);
			})));
	}

	// ---------- banking ----------

	private static void banking(ServerPlayer p) {
		send(p, SimpleForm.builder().title("Banking")
			.content(String.format("Balance: $%.0f", PhoneService.balance(p)))
			.button("Send money").button("Back")
			.validResultHandler(r -> later(p, () -> {
				if (r.clickedButtonId() == 0) payForm(p);
				else openHome(p);
			})));
	}

	private static void payForm(ServerPlayer p) {
		List<String> names = PhoneService.onlineNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "§7Nobody else is online to pay.");
			return;
		}
		send(p, CustomForm.builder().title("Send money")
			.dropdown("Pay who?", names.toArray(new String[0]))
			.input("Amount", "For example 25")
			.validResultHandler(r -> {
				int idx = r.asDropdown(0);
				String amountText = r.asInput(1);
				later(p, () -> {
					try {
						PhoneService.pay(p, names.get(idx), Double.parseDouble(amountText.trim()));
					} catch (RuntimeException e) {
						PhoneService.tell(p, "§cThat isn't a valid amount.");
					}
				});
			}));
	}

	// ---------- GPS ----------

	private static void gps(ServerPlayer p) {
		send(p, SimpleForm.builder().title("GPS")
			.content("You are at " + PhoneService.coords(p) + "\nFacing " + PhoneService.compass(p))
			.button("Share my location").button("Back")
			.validResultHandler(r -> later(p, () -> {
				if (r.clickedButtonId() == 0) shareForm(p);
				else openHome(p);
			})));
	}

	private static void shareForm(ServerPlayer p) {
		List<String> names = PhoneService.contactNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "§7Nobody else has joined yet.");
			return;
		}
		send(p, CustomForm.builder().title("Share my location")
			.dropdown("Send to", names.toArray(new String[0]))
			.validResultHandler(r -> {
				int idx = r.asDropdown(0);
				later(p, () -> PhoneService.shareLocation(p, names.get(idx)));
			}));
	}

	// ---------- trains & business ----------

	private static void trains(ServerPlayer p) {
		StringBuilder sb = new StringBuilder();
		for (Train t : TrainSystem.getInstance().getActiveTroys()) {
			sb.append(t.getTrainType().getDisplayName()).append(" (").append(PhoneService.shortId(t.getUUID())).append(")\n");
		}
		if (sb.length() == 0) {
			sb.append("No trains are running right now.");
		}
		info(p, "Trains", sb.toString());
	}

	private static void business(ServerPlayer p) {
		List<Business> list = BusinessManager.getInstance().getPlayerBusinesses(p.getUUID());
		StringBuilder sb = new StringBuilder();
		if (list.isEmpty()) {
			sb.append("You don't own any businesses yet.");
		}
		for (Business b : list) {
			sb.append(String.format("%s - $%.0f today%n", b.getBusinessName(), b.getDailyRevenue()));
		}
		SimpleForm.Builder form = SimpleForm.builder().title("Business").content(sb.toString());
		if (!list.isEmpty()) {
			form.button("Collect earnings");
		}
		form.button("Back");
		form.validResultHandler(r -> later(p, () -> {
			if (!list.isEmpty() && r.clickedButtonId() == 0) PhoneService.collectBusiness(p);
			else openHome(p);
		}));
		send(p, form);
	}
}
