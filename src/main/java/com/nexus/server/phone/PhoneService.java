package com.nexus.server.phone;

import com.nexus.server.economy.Business;
import com.nexus.server.economy.BusinessManager;
import com.nexus.server.economy.EconomySystem;
import com.nexus.server.infrastructure.EmergencyServices;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * All phone actions (texting, calling, 911, paying, location sharing).
 * Both the Java chat menu and the Bedrock forms call into this class,
 * so the rules are the same on every platform.
 */
public class PhoneService {
	private static final int MAX_TEXT_LENGTH = 200;

	// ---------- small helpers ----------

	public static MinecraftServer server(ServerPlayer p) {
		return p.level().getServer();
	}

	public static void tell(ServerPlayer p, String text) {
		p.sendSystemMessage(Component.literal(text));
	}

	public static void overlay(ServerPlayer p, String text) {
		p.sendSystemMessage(Component.literal(text), true);
	}

	public static void ping(ServerPlayer p, SoundEvent sound) {
		p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS, 1.0f, 1.0f);
	}

	public static boolean isAdmin(ServerPlayer p) {
		return p.createCommandSourceStack().permissions().hasPermission(Permissions.COMMANDS_ADMIN);
	}

	public static boolean canRespond911(ServerPlayer p) {
		return PhoneData.get().isOfficer(p.getUUID()) || isAdmin(p);
	}

	public static ServerPlayer online(MinecraftServer server, String name) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p.getName().getString().equalsIgnoreCase(name)) {
				return p;
			}
		}
		return null;
	}

	public static ServerPlayer online(MinecraftServer server, UUID id) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p.getUUID().equals(id)) {
				return p;
			}
		}
		return null;
	}

	public static String name(ServerPlayer p) {
		return p.getName().getString();
	}

	/** Names of everyone who has ever joined, except the asker (online players first). */
	public static List<String> contactNames(ServerPlayer asker) {
		List<String> all = PhoneData.get().knownNames();
		all.removeIf(n -> n.equalsIgnoreCase(name(asker)));
		MinecraftServer server = server(asker);
		all.sort((a, b) -> {
			boolean ao = online(server, a) != null;
			boolean bo = online(server, b) != null;
			if (ao != bo) return ao ? -1 : 1;
			return String.CASE_INSENSITIVE_ORDER.compare(a, b);
		});
		return all;
	}

	public static List<String> onlineNames(ServerPlayer asker) {
		List<String> names = new java.util.ArrayList<>();
		for (ServerPlayer p : server(asker).getPlayerList().getPlayers()) {
			if (p != asker) names.add(name(p));
		}
		names.sort(String.CASE_INSENSITIVE_ORDER);
		return names;
	}

	public static String shortId(UUID id) {
		return id.toString().substring(0, 8);
	}

	// ---------- texting ----------

	public static void sendText(ServerPlayer from, String toName, String body) {
		body = body == null ? "" : body.trim();
		if (body.isEmpty()) {
			tell(from, "§cType a message to send.");
			return;
		}
		if (body.length() > MAX_TEXT_LENGTH) {
			tell(from, "§cThat text is too long (max " + MAX_TEXT_LENGTH + " characters).");
			return;
		}

		PhoneData data = PhoneData.get();
		UUID to = data.findByName(toName);
		if (to == null) {
			tell(from, "§cNo player named " + toName + " has joined this server.");
			return;
		}
		if (to.equals(from.getUUID())) {
			tell(from, "§cYou can't text yourself.");
			return;
		}

		String fromName = name(from);
		data.addText(to, from.getUUID(), fromName, body);
		data.setLastTexter(to, from.getUUID());
		tell(from, "§aText sent to §f" + data.nameOf(to) + "§a.");

		ServerPlayer target = online(server(from), to);
		if (target != null) {
			tell(target, "§bText from §f" + fromName + "§b: §f" + body);
			overlay(target, "§bNew text from §f" + fromName);
			ping(target, SoundEvents.AMETHYST_BLOCK_CHIME);
		} else {
			tell(from, "§7(They're offline. They'll see it when they join.)");
		}
	}

	public static void reply(ServerPlayer from, String body) {
		UUID last = PhoneData.get().lastTexter(from.getUUID());
		if (last == null) {
			tell(from, "§cNobody has texted you since the server started.");
			return;
		}
		sendText(from, PhoneData.get().nameOf(last), body);
	}

	public static void notifyUnread(ServerPlayer p) {
		int n = PhoneData.get().unread(p.getUUID());
		if (n > 0) {
			tell(p, "§bYou have §f" + n + "§b unread text" + (n == 1 ? "" : "s") + ". Right-click your Nexus Phone or use /phone.");
		}
	}

	// ---------- calling ----------

	public static void call(ServerPlayer from, String toName) {
		CallManager cm = CallManager.get();
		if (cm.isBusy(from.getUUID())) {
			tell(from, "§cYou're already on a call. Use /hangup first.");
			return;
		}
		ServerPlayer to = online(server(from), toName);
		if (to == null) {
			tell(from, "§c" + toName + " isn't online. Try sending a text instead.");
			return;
		}
		if (to == from) {
			tell(from, "§cYou can't call yourself.");
			return;
		}
		if (cm.isBusy(to.getUUID())) {
			tell(from, "§e" + name(to) + " is busy right now.");
			return;
		}

		cm.startRinging(from.getUUID(), to.getUUID());
		tell(from, "§aCalling §f" + name(to) + "§a... (/hangup to cancel)");
		ping(to, SoundEvents.BELL_BLOCK);
		PhoneUI.incomingCall(to, name(from));
	}

	public static void answer(ServerPlayer me) {
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(me.getUUID());
		if (c == null || c.active || !c.callee.equals(me.getUUID())) {
			tell(me, "§cNobody is calling you right now.");
			return;
		}
		c.active = true;
		ServerPlayer caller = online(server(me), c.caller);
		tell(me, "§aConnected! Type /c <message> to talk. /hangup to end the call.");
		if (caller != null) {
			tell(caller, "§a" + name(me) + " answered. Type /c <message> to talk. /hangup to end the call.");
		}
	}

	public static void hangup(ServerPlayer me) {
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.end(me.getUUID());
		if (c == null) {
			tell(me, "§cYou're not on a call.");
			return;
		}
		boolean iAmCaller = c.caller.equals(me.getUUID());
		ServerPlayer other = online(server(me), cm.other(c, me.getUUID()));

		if (c.active) {
			tell(me, "§7Call ended.");
			if (other != null) tell(other, "§7" + name(me) + " hung up.");
		} else if (iAmCaller) {
			tell(me, "§7Call cancelled.");
			if (other != null) {
				tell(other, "§7Missed call from §f" + name(me) + "§7.");
				PhoneData.get().addText(other.getUUID(), me.getUUID(), name(me), "Missed call");
			}
		} else {
			tell(me, "§7Call declined.");
			if (other != null) tell(other, "§e" + name(me) + " declined your call.");
		}
	}

	public static void say(ServerPlayer me, String message) {
		CallManager cm = CallManager.get();
		CallManager.Call c = cm.getCall(me.getUUID());
		if (c == null || !c.active) {
			tell(me, "§cYou're not in an active call.");
			return;
		}
		String msg = message == null ? "" : message.trim();
		if (msg.isEmpty()) {
			return;
		}
		ServerPlayer other = online(server(me), cm.other(c, me.getUUID()));
		tell(me, "§d[Call] §fYou§d: §f" + msg);
		if (other != null) {
			tell(other, "§d[Call] §f" + name(me) + "§d: §f" + msg);
		}
	}

	// ---------- 911 ----------

	public static void call911(ServerPlayer p, String type, String description) {
		String t = (type == null || type.isBlank()) ? "EMERGENCY" : type.toUpperCase(Locale.ROOT);
		String d = (description == null || description.isBlank()) ? "No description given" : description.trim();

		EmergencyServices.EmergencyCall call = EmergencyServices.getInstance().call911(p, t, d);
		String id = shortId(call.getCallId());
		tell(p, "§c911 call filed §7(ID §f" + id + "§7). Stay safe and stay put if you can.");

		String msg = "§c[911] §f" + name(p) + " §7- §e" + t + "§7: §f" + d
			+ " §7at §f" + (int) call.getLocation().x + ", " + (int) call.getLocation().y + ", " + (int) call.getLocation().z
			+ " §7(/911 accept " + id + ")";

		int notified = 0;
		for (ServerPlayer other : server(p).getPlayerList().getPlayers()) {
			if (other != p && PhoneData.get().isOfficer(other.getUUID())) {
				tell(other, msg);
				ping(other, SoundEvents.BELL_BLOCK);
				notified++;
			}
		}
		if (notified > 0) {
			tell(p, "§a" + notified + " officer" + (notified == 1 ? " has" : "s have") + " been notified.");
			return;
		}

		int admins = 0;
		for (ServerPlayer other : server(p).getPlayerList().getPlayers()) {
			if (other != p && isAdmin(other)) {
				tell(other, msg + " §8(no officers online)");
				ping(other, SoundEvents.BELL_BLOCK);
				admins++;
			}
		}
		tell(p, admins > 0
			? "§eNo officers are on duty, so the admins were alerted."
			: "§eNo officers or admins are online right now. Your call stays open.");
	}

	public static List<EmergencyServices.EmergencyCall> pending911() {
		return EmergencyServices.getInstance().getPendingCalls();
	}

	private static EmergencyServices.EmergencyCall find911(String idPrefix) {
		String prefix = idPrefix == null ? "" : idPrefix.toLowerCase(Locale.ROOT);
		for (EmergencyServices.EmergencyCall c : pending911()) {
			if (c.getCallId().toString().startsWith(prefix)) {
				return c;
			}
		}
		return null;
	}

	public static void accept911(ServerPlayer officer, String idPrefix) {
		if (!canRespond911(officer)) {
			tell(officer, "§cOnly 911 officers and admins can respond to calls.");
			return;
		}
		EmergencyServices.EmergencyCall call = find911(idPrefix);
		if (call == null) {
			tell(officer, "§cNo open 911 call with that ID.");
			return;
		}
		UUID assigned = call.getAssignedOfficer();
		if (assigned != null && !assigned.equals(officer.getUUID())) {
			tell(officer, "§e" + PhoneData.get().nameOf(assigned) + " is already responding to that call.");
			return;
		}

		call.setAssignedOfficer(officer.getUUID());
		tell(officer, "§aYou're responding to §f" + call.getCallerName() + "§a at §f"
			+ (int) call.getLocation().x + ", " + (int) call.getLocation().y + ", " + (int) call.getLocation().z + "§a.");

		ServerPlayer caller = online(server(officer), call.getCaller());
		if (caller != null) {
			tell(caller, "§a911: Officer §f" + name(officer) + "§a is on the way.");
			CallManager cm = CallManager.get();
			if (!cm.isBusy(officer.getUUID()) && !cm.isBusy(caller.getUUID())) {
				cm.connect(officer.getUUID(), caller.getUUID());
				tell(officer, "§aPhone line open with §f" + name(caller) + "§a. Use /c <message>. /hangup to end.");
				tell(caller, "§aPhone line open with the officer. Use /c <message>. /hangup to end.");
			}
		}
	}

	public static void resolve911(ServerPlayer officer, String idPrefix) {
		if (!canRespond911(officer)) {
			tell(officer, "§cOnly 911 officers and admins can close calls.");
			return;
		}
		EmergencyServices.EmergencyCall call = find911(idPrefix);
		if (call == null) {
			tell(officer, "§cNo open 911 call with that ID.");
			return;
		}
		UUID assigned = call.getAssignedOfficer();
		if (assigned != null && !assigned.equals(officer.getUUID()) && !isAdmin(officer)) {
			tell(officer, "§cOnly the responding officer or an admin can close this call.");
			return;
		}

		EmergencyServices.getInstance().resolveCall(call.getCallId());
		tell(officer, "§aCall §f" + shortId(call.getCallId()) + "§a marked resolved.");
		ServerPlayer caller = online(server(officer), call.getCaller());
		if (caller != null) {
			tell(caller, "§a911: Your emergency was marked resolved.");
		}
	}

	public static void setOfficer(ServerPlayer admin, String playerName, boolean officer) {
		UUID id = PhoneData.get().findByName(playerName);
		if (id == null) {
			tell(admin, "§cNo player named " + playerName + " has joined this server.");
			return;
		}
		PhoneData.get().setOfficer(id, officer);
		tell(admin, "§a" + PhoneData.get().nameOf(id) + (officer ? " is now a 911 officer." : " is no longer a 911 officer."));
		ServerPlayer target = online(server(admin), id);
		if (target != null && target != admin) {
			tell(target, officer ? "§aYou are now a 911 officer. Use /911 pending." : "§eYou are no longer a 911 officer.");
		}
	}

	// ---------- money ----------

	public static void pay(ServerPlayer from, String toName, double amount) {
		if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
			tell(from, "§cAmount must be a positive number.");
			return;
		}
		ServerPlayer target = online(server(from), toName);
		if (target == null) {
			tell(from, "§cPlayer not found online: " + toName);
			return;
		}
		if (target == from) {
			tell(from, "§cYou can't pay yourself.");
			return;
		}
		if (!EconomySystem.getInstance().transfer(from.getUUID(), target.getUUID(), amount)) {
			tell(from, "§cInsufficient funds.");
			return;
		}
		tell(from, String.format("§aSent §e$%.0f §ato §f%s", amount, name(target)));
		tell(target, String.format("§aYou received §e$%.0f §afrom §f%s", amount, name(from)));
	}

	public static double balance(ServerPlayer p) {
		return EconomySystem.getInstance().getBalance(p.getUUID());
	}

	// ---------- GPS ----------

	public static String compass(ServerPlayer p) {
		String[] dirs = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};
		float yaw = ((p.getYRot() % 360f) + 360f) % 360f;
		return dirs[Math.round(yaw / 45f) % 8];
	}

	public static String coords(ServerPlayer p) {
		return p.blockPosition().getX() + ", " + p.blockPosition().getY() + ", " + p.blockPosition().getZ();
	}

	public static void shareLocation(ServerPlayer from, String toName) {
		sendText(from, toName, name(from) + "'s location: " + coords(from));
	}

	// ---------- business ----------

	public static void collectBusiness(ServerPlayer p) {
		List<Business> list = BusinessManager.getInstance().getPlayerBusinesses(p.getUUID());
		if (list.isEmpty()) {
			tell(p, "§7You don't own any businesses yet.");
			return;
		}
		double total = 0;
		for (Business b : list) {
			total += b.collectEarnings();
		}
		if (total > 0) {
			EconomySystem.getInstance().addFunds(p.getUUID(), total);
		}
		tell(p, String.format("§aCollected §e$%.0f §afrom your businesses.", total));
	}
}
