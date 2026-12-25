package com.nexus.server.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.nexus.server.NexusServer;
import com.nexus.server.economy.Business;
import com.nexus.server.economy.BusinessManager;
import com.nexus.server.government.Government;
import com.nexus.server.infrastructure.EmergencyServices;
import com.nexus.server.trains.PassengerTrain;
import com.nexus.server.trains.Train;
import com.nexus.server.trains.TrainSystem;
import net.minecraft.core.Holder;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.List;
import java.util.UUID;

/**
 * The shared interface: vanilla dialog screens, the same for Java and Bedrock
 * (Geyser turns them into forms). Buttons run the normal commands, so every
 * permission check stays in the commands.
 */
class DialogUI {

	/** One screen: text, input fields and buttons. */
	private static final class Screen {
		private final String title;
		private final JsonArray body = new JsonArray();
		private final JsonArray inputs = new JsonArray();
		private final JsonArray buttons = new JsonArray();

		Screen(String title) {
			this.title = title;
		}

		Screen text(String line) {
			JsonObject o = new JsonObject();
			o.addProperty("type", "minecraft:plain_message");
			o.addProperty("contents", line);
			body.add(o);
			return this;
		}

		Screen field(String key, String label) {
			JsonObject o = new JsonObject();
			o.addProperty("type", "minecraft:text");
			o.addProperty("key", key);
			o.addProperty("label", label);
			o.addProperty("max_length", 120);
			inputs.add(o);
			return this;
		}

		/** A player picker. Returns false if there is nobody to pick. */
		boolean picker(ServerPlayer p) {
			List<String> names = PhoneService.contactNames(p);
			if (names.isEmpty()) {
				text("Nobody else has joined yet.");
				return false;
			}
			JsonArray options = new JsonArray();
			for (String name : names) {
				JsonObject option = new JsonObject();
				option.addProperty("id", name);
				option.addProperty("display", name);
				options.add(option);
			}
			JsonObject o = new JsonObject();
			o.addProperty("type", "minecraft:single_option");
			o.addProperty("key", "player");
			o.addProperty("label", "Player");
			o.add("options", options);
			inputs.add(o);
			return true;
		}

		/** A button. A command containing $(key) is filled in from the fields. */
		Screen button(String label, String command) {
			JsonObject action = new JsonObject();
			if (command.contains("$(")) {
				action.addProperty("type", "minecraft:dynamic/run_command");
				action.addProperty("template", command);
			} else {
				action.addProperty("type", "minecraft:run_command");
				action.addProperty("command", "/" + command);
			}
			JsonObject o = new JsonObject();
			o.addProperty("label", label);
			o.add("action", action);
			buttons.add(o);
			return this;
		}

		boolean show(ServerPlayer p) {
			JsonObject exit = new JsonObject();
			exit.addProperty("label", "Close");
			JsonObject o = new JsonObject();
			o.addProperty("type", "minecraft:multi_action");
			o.addProperty("title", title);
			o.addProperty("pause", false);
			if (body.size() > 0) o.add("body", body);
			if (inputs.size() > 0) o.add("inputs", inputs);
			o.add("actions", buttons);
			o.addProperty("columns", 2);
			o.add("exit_action", exit);
			Dialog dialog = Dialog.DIRECT_CODEC.parse(JsonOps.INSTANCE, o)
				.resultOrPartial(error -> NexusServer.LOGGER.warn("Could not build screen {}: {}", title, error))
				.orElse(null);
			if (dialog == null) {
				return false;
			}
			p.openDialog(Holder.direct(dialog));
			return true;
		}
	}

	/** Shows the screen for an app. Returns false if there is none, or it failed. */
	static boolean open(ServerPlayer p, String app) {
		Screen s = switch (app.toLowerCase()) {
			case "home" -> home(p);
			case "calls" -> calls(p);
			case "contacts" -> contacts(p);
			case "messages" -> chats(p);
			case "banking" -> banking(p);
			case "gps" -> gps(p);
			case "trains" -> trains();
			case "business" -> business(p);
			case "911" -> emergency(p);
			case "911pending" -> pending(p);
			case "government" -> government(p);
			case "jobs" -> jobs(p);
			case "donate" -> new Screen("Donate").field("amount", "Amount ($)")
				.button("Donate", "gov donate $(amount)").button("Back", "phone app government");
			case "govpay" -> govPay(p);
			case "govpost" -> new Screen("Post a job").field("amount", "Pay ($)").field("description", "What needs doing")
				.button("Post", "gov job post $(amount) $(description)").button("Back", "phone app government");
			case "govstaff" -> staff(p);
			default -> null;
		};
		return s != null && s.show(p);
	}

	private static Screen home(ServerPlayer p) {
		int unread = PhoneData.get().unread(p.getUUID());
		return new Screen("Nexus Phone")
			.text(PhoneStyle.statusLine(p))
			.button(PhoneStyle.hasIncomingCall(p) ? "Phone (!)" : "Phone", "phone app calls")
			.button(unread > 0 ? "Messages (" + unread + ")" : "Messages", "phone app messages")
			.button("Contacts", "phone app contacts")
			.button("Banking", "phone app banking")
			.button("GPS", "phone app gps")
			.button("Trains", "phone app trains")
			.button("Business", "phone app business")
			.button("Government", "phone app government")
			.button("911", "phone app 911");
	}

	private static Screen calls(ServerPlayer p) {
		Screen s = new Screen("Phone");
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(p.getUUID());
		if (c == null) {
			if (s.picker(p)) s.button("Call", "call $(player)");
		} else {
			String other = PhoneData.get().nameOf(cm.other(c, p.getUUID()));
			if (c.active) {
				s.text("On a call with " + other).field("message", "Say")
					.button("Send", "c $(message)").button("Hang up", "hangup");
			} else if (c.callee.equals(p.getUUID())) {
				s.text("Incoming call from " + other).button("Answer", "answer").button("Decline", "hangup");
			} else {
				s.text("Calling " + other + "...").button("Cancel", "hangup");
			}
		}
		return s.button("Back", "phone");
	}

	static boolean incomingCall(ServerPlayer p, String caller) {
		return new Screen("Incoming call").text(caller + " is calling you")
			.button("Answer", "answer").button("Decline", "hangup").show(p);
	}

	private static Screen contacts(ServerPlayer p) {
		Screen s = new Screen("Contacts");
		if (s.picker(p)) {
			s.button("Messages", "messages $(player)").button("Call", "call $(player)")
				.button("Send my location", "phone share $(player)").button("Share live location", "gps live $(player)");
		}
		return s.button("Back", "phone");
	}

	private static Screen chats(ServerPlayer p) {
		Screen s = new Screen("Messages");
		PhoneData data = PhoneData.get();
		List<PhoneData.Chat> chats = data.chats(p.getUUID());
		if (chats.isEmpty()) s.text("No messages yet.");
		for (int i = 0; i < Math.min(10, chats.size()); i++) {
			PhoneData.Chat c = chats.get(i);
			String name = data.nameOf(c.peer);
			s.button(c.unread > 0 ? name + " (" + c.unread + ")" : name, "messages " + name);
		}
		return s.button("New message", "phone app contacts").button("Back", "phone");
	}

	static boolean thread(ServerPlayer p, UUID peer) {
		PhoneData data = PhoneData.get();
		String other = data.nameOf(peer);
		List<PhoneData.TextMessage> thread = data.thread(p.getUUID(), peer);
		Screen s = new Screen(other);
		for (int i = Math.max(0, thread.size() - 12); i < thread.size(); i++) {
			PhoneData.TextMessage m = thread.get(i);
			s.text(PhoneData.when(m.time) + " " + (m.outgoing ? "You" : m.fromName) + ": " + m.body);
		}
		if (!thread.isEmpty() && thread.get(thread.size() - 1).outgoing) {
			boolean online = PhoneService.online(PhoneService.server(p), peer) != null;
			s.text(data.peerHasRead(p.getUUID(), peer) ? "Read" : online ? "Delivered" : "Sent");
		}
		s.field("message", "Message").button("Send", "text " + other + " $(message)")
			.button("Call", "call " + other).button("Send my location", "phone share " + other);
		if (GpsService.pinFrom(p, peer) != null) s.button("Directions", "gps pin " + other);
		s.button("Back", "phone app messages");
		if (!s.show(p)) {
			return false;
		}
		data.markRead(p.getUUID(), peer);
		return true;
	}

	private static Screen banking(ServerPlayer p) {
		Screen s = new Screen("Banking").text(String.format("Balance: $%.0f", PhoneService.balance(p)));
		if (s.picker(p)) {
			s.field("amount", "Amount ($)").button("Send money", "economy pay $(player) $(amount)");
		}
		return s.button("Back", "phone");
	}

	private static Screen gps(ServerPlayer p) {
		Screen s = new Screen("GPS").text("You are at " + PhoneService.coords(p) + " facing " + PhoneService.compass(p));
		for (GpsService.Dest d : GpsService.destinations(p)) {
			String command;
			if (d.follow != null) command = "gps to " + PhoneData.get().nameOf(d.follow);
			else if (d.label.endsWith("'s pin")) command = "gps pin " + d.label.substring(0, d.label.length() - 6);
			else command = "gps place " + d.label;
			s.button("Go to " + d.label, command);
		}
		s.field("place", "Name or coordinates").button("Go to coordinates", "gps coords $(place)")
			.button("Save this spot", "gps save $(place)").button("Stop sharing", "gps unshare");
		if (GpsService.isNavigating(p)) s.button("Stop navigation", "gps stop");
		return s.button("Back", "phone");
	}

	private static Screen trains() {
		Screen s = new Screen("Trains");
		boolean any = false;
		for (Train t : TrainSystem.getInstance().getActiveTroys()) {
			any = true;
			String name = t.getTrainType().getDisplayName() + " (" + PhoneService.shortId(t.getUUID()) + ")";
			if (t instanceof PassengerTrain) s.button("Ride " + name, "nexus train ride " + t.getUUID());
			else s.text(name);
		}
		if (!any) s.text("No trains are running right now.");
		return s.button("Back", "phone");
	}

	private static Screen business(ServerPlayer p) {
		Screen s = new Screen("Business");
		List<Business> list = BusinessManager.getInstance().getPlayerBusinesses(p.getUUID());
		if (list.isEmpty()) s.text("You don't own any businesses yet.");
		for (Business b : list) {
			s.text(String.format("%s - $%.0f today", b.getBusinessName(), b.getDailyRevenue()));
		}
		if (!list.isEmpty()) s.button("Collect earnings", "phone collect");
		return s.button("Back", "phone");
	}

	private static Screen emergency(ServerPlayer p) {
		Screen s = new Screen("911 Emergency").text("What's the emergency?");
		for (String type : new String[] {"Fire", "Medical", "Police", "Accident", "Theft", "Other"}) {
			s.button(type, "911 call " + type.toUpperCase());
		}
		if (PhoneService.canRespond911(p)) s.button("Pending calls", "phone app 911pending");
		return s.button("Back", "phone");
	}

	private static Screen pending(ServerPlayer p) {
		if (!PhoneService.canRespond911(p)) {
			return emergency(p);
		}
		Screen s = new Screen("Open 911 calls");
		List<EmergencyServices.EmergencyCall> list = PhoneService.pending911();
		if (list.isEmpty()) s.text("No open emergency calls.");
		for (EmergencyServices.EmergencyCall c : list) {
			String id = PhoneService.shortId(c.getCallId());
			s.text(id + " " + c.getEmergencyType() + " by " + c.getCallerName() + " at " + (int) c.getLocation().x
				+ ", " + (int) c.getLocation().y + ", " + (int) c.getLocation().z);
			s.button("Accept " + id, "911 accept " + id).button("Resolve " + id, "911 resolve " + id);
		}
		return s.button("Back", "phone app 911");
	}

	private static boolean admin(ServerPlayer p) {
		return p.createCommandSourceStack().permissions().hasPermission(Permissions.COMMANDS_ADMIN);
	}

	private static String nameOf(String id) {
		return id == null ? "nobody" : PhoneData.get().nameOf(UUID.fromString(id));
	}

	private static Screen government(ServerPlayer p) {
		Government.State g = Government.state();
		Screen s = new Screen("Government")
			.text("Leader: " + nameOf(g.leader))
			.text("Treasury: $" + g.treasury)
			.button("Jobs", "phone app jobs")
			.button("Donate", "phone app donate");
		if (Government.isOfficial(p.getUUID())) {
			s.button("Pay someone", "phone app govpay").button("Post a job", "phone app govpost");
		}
		if (admin(p) || Government.isLeader(p.getUUID())) s.button("Staff", "phone app govstaff");
		if (admin(p)) s.button("Log", "gov log");
		return s.button("Back", "phone");
	}

	private static Screen jobs(ServerPlayer p) {
		Screen s = new Screen("Government jobs");
		String me = p.getUUID().toString();
		boolean official = Government.isOfficial(p.getUUID());
		if (Government.state().jobs.isEmpty()) s.text("No government jobs right now.");
		for (Government.Job j : Government.state().jobs) {
			String status = j.worker == null ? "open" : (j.done ? "finished by " : "taken by ") + nameOf(j.worker);
			s.text("#" + j.id + " $" + j.pay + " " + j.description + " (" + status + ")");
			if (j.worker == null) s.button("Take #" + j.id, "gov job take " + j.id);
			else if (me.equals(j.worker) && !j.done) s.button("Finished #" + j.id, "gov job done " + j.id);
			else if (official && j.done && !me.equals(j.worker)) s.button("Approve #" + j.id, "gov job approve " + j.id);
			if (official) s.button("Cancel #" + j.id, "gov job cancel " + j.id);
		}
		return s.button("Back", "phone app government");
	}

	private static Screen govPay(ServerPlayer p) {
		Screen s = new Screen("Pay from treasury").text("Treasury: $" + Government.state().treasury);
		if (s.picker(p)) {
			s.field("amount", "Amount ($)").field("reason", "Reason")
				.button("Pay", "gov pay $(player) $(amount) $(reason)");
		}
		return s.button("Back", "phone app government");
	}

	private static Screen staff(ServerPlayer p) {
		Screen s = new Screen("Government staff");
		for (String id : Government.state().officials) {
			s.text("Official: " + nameOf(id));
		}
		if (s.picker(p)) {
			s.button("Add official", "gov official add $(player)").button("Remove official", "gov official remove $(player)");
			if (admin(p)) s.button("Make leader", "gov leader $(player)");
		}
		if (admin(p)) s.button("Make me leader", "gov leader " + p.getName().getString());
		return s.button("Back", "phone app government");
	}
}
