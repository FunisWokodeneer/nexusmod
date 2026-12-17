package com.nexus.server.phone;

import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.geyser.api.GeyserApi;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Messages and GPS screens for Bedrock players. Only used when Geyser is installed. */
class BedrockApps {

	private static void send(ServerPlayer p, SimpleForm.Builder form) {
		GeyserApi.api().sendForm(p.getUUID(), form);
	}

	private static void send(ServerPlayer p, CustomForm.Builder form) {
		GeyserApi.api().sendForm(p.getUUID(), form);
	}

	private static void later(ServerPlayer p, Runnable r) {
		PhoneService.server(p).execute(r);
	}

	/** A list of buttons; each runs its action on the server thread. */
	private static void menu(ServerPlayer p, String title, String content, List<String> labels, List<Runnable> actions) {
		SimpleForm.Builder form = SimpleForm.builder().title(title).content(content);
		for (String label : labels) {
			form.button(label);
		}
		form.validResultHandler(r -> {
			int i = r.clickedButtonId();
			if (i >= 0 && i < actions.size()) later(p, actions.get(i));
		});
		send(p, form);
	}

	// ---------- messages ----------

	static void chats(ServerPlayer p) {
		PhoneData data = PhoneData.get();
		List<String> labels = new ArrayList<>();
		List<Runnable> actions = new ArrayList<>();
		labels.add("New message");
		actions.add(() -> newMessage(p));
		for (PhoneData.Chat c : data.chats(p.getUUID())) {
			String preview = (c.last.outgoing ? "You: " : "") + c.last.body;
			if (preview.length() > 28) preview = preview.substring(0, 28) + "...";
			labels.add(data.nameOf(c.peer) + (c.unread > 0 ? " (" + c.unread + " new)" : "") + "\n" + preview);
			actions.add(() -> thread(p, c.peer));
		}
		labels.add("Back");
		actions.add(() -> PhoneUI.open(p));
		menu(p, "Messages", "", labels, actions);
	}

	static void thread(ServerPlayer p, UUID peer) {
		PhoneData data = PhoneData.get();
		String other = data.nameOf(peer);
		List<PhoneData.TextMessage> thread = data.thread(p.getUUID(), peer);
		StringBuilder sb = new StringBuilder();
		for (int i = Math.max(0, thread.size() - 15); i < thread.size(); i++) {
			PhoneData.TextMessage m = thread.get(i);
			sb.append(m.outgoing ? "\u00a7bYou" : "\u00a7e" + m.fromName).append(" \u00a77").append(PhoneData.when(m.time))
				.append("\n\u00a7r").append(m.body).append("\n\n");
		}
		if (!thread.isEmpty() && thread.get(thread.size() - 1).outgoing) {
			boolean online = PhoneService.online(PhoneService.server(p), peer) != null;
			sb.append("\u00a77").append(data.peerHasRead(p.getUUID(), peer) ? "Read" : online ? "Delivered" : "Sent");
		}
		data.markRead(p.getUUID(), peer);

		List<String> labels = new ArrayList<>(List.of("Reply", "Call", "Send my location"));
		List<Runnable> actions = new ArrayList<>();
		actions.add(() -> compose(p, other));
		actions.add(() -> PhoneService.call(p, other));
		actions.add(() -> {
			PhoneService.shareLocation(p, other);
			thread(p, peer);
		});
		GpsService.Dest pin = GpsService.pinFrom(p, peer);
		if (pin != null) {
			labels.add("Directions to their pin");
			actions.add(() -> GpsService.navigate(p, pin));
		}
		labels.add("Back");
		actions.add(() -> chats(p));
		menu(p, other, sb.length() == 0 ? "No messages yet." : sb.toString(), labels, actions);
	}

	private static void compose(ServerPlayer p, String other) {
		send(p, CustomForm.builder().title(other)
			.input("Message", "Text message")
			.validResultHandler(r -> {
				String msg = r.asInput(0);
				later(p, () -> {
					PhoneService.sendText(p, other, msg);
					UUID id = PhoneData.get().findByName(other);
					if (id != null && !id.equals(p.getUUID())) thread(p, id);
				});
			}));
	}

	private static void newMessage(ServerPlayer p) {
		List<String> names = PhoneService.contactNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "\u00a77Nobody else has joined yet.");
			return;
		}
		send(p, CustomForm.builder().title("New message")
			.dropdown("To", names.toArray(new String[0]))
			.validResultHandler(r -> {
				int i = r.asDropdown(0);
				later(p, () -> thread(p, PhoneData.get().findByName(names.get(i))));
			}));
	}

	// ---------- GPS ----------

	static void gps(ServerPlayer p) {
		List<String> labels = new ArrayList<>();
		List<Runnable> actions = new ArrayList<>();
		if (GpsService.isNavigating(p)) {
			labels.add("\u00a7cStop navigation");
			actions.add(() -> GpsService.stop(p));
		}
		for (GpsService.Dest d : GpsService.destinations(p)) {
			labels.add("Go to " + d.label);
			actions.add(() -> GpsService.navigate(p, d));
		}
		labels.add("Enter coordinates");
		actions.add(() -> coordsForm(p));
		labels.add("Save this spot");
		actions.add(() -> saveForm(p));
		labels.add("Share live location");
		actions.add(() -> liveForm(p));
		labels.add("Stop sharing");
		actions.add(() -> GpsService.unshare(p));
		labels.add("Back");
		actions.add(() -> PhoneUI.open(p));
		menu(p, "GPS", "You are at " + PhoneService.coords(p) + "\nFacing " + PhoneService.compass(p), labels, actions);
	}

	private static void coordsForm(ServerPlayer p) {
		send(p, CustomForm.builder().title("Enter coordinates")
			.input("X", "for example 120")
			.input("Z", "for example -340")
			.validResultHandler(r -> {
				String x = r.asInput(0);
				String z = r.asInput(1);
				later(p, () -> {
					try {
						GpsService.toCoords(p, Integer.parseInt(x.trim()), Integer.parseInt(z.trim()));
					} catch (RuntimeException e) {
						PhoneService.tell(p, "\u00a7cThose aren't whole numbers.");
					}
				});
			}));
	}

	private static void saveForm(ServerPlayer p) {
		send(p, CustomForm.builder().title("Save this spot")
			.input("Name", "home")
			.validResultHandler(r -> {
				String name = r.asInput(0);
				later(p, () -> GpsService.save(p, name));
			}));
	}

	private static void liveForm(ServerPlayer p) {
		List<String> names = PhoneService.onlineNames(p);
		if (names.isEmpty()) {
			PhoneService.tell(p, "\u00a77Nobody else is online.");
			return;
		}
		send(p, CustomForm.builder().title("Share live location")
			.dropdown("With (15 minutes)", names.toArray(new String[0]))
			.validResultHandler(r -> {
				int i = r.asDropdown(0);
				later(p, () -> GpsService.shareLive(p, names.get(i)));
			}));
	}
}
