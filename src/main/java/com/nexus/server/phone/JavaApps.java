package com.nexus.server.phone;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

/** Messages and GPS screens for Java players (clickable chat). */
class JavaApps {

	private static MutableComponent run(String label, String command) {
		return Component.literal("[" + label + "] ")
			.withStyle(s -> s.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent.RunCommand(command)));
	}

	private static MutableComponent type(String label, String command) {
		return Component.literal("[" + label + "] ")
			.withStyle(s -> s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand(command)));
	}

	static void chats(ServerPlayer p) {
		PhoneData data = PhoneData.get();
		PhoneService.tell(p, "\u00a7b===== Messages =====");
		List<PhoneData.Chat> chats = data.chats(p.getUUID());
		if (chats.isEmpty()) PhoneService.tell(p, "\u00a77No messages yet.");
		for (int i = 0; i < Math.min(10, chats.size()); i++) {
			PhoneData.Chat c = chats.get(i);
			String name = data.nameOf(c.peer);
			String preview = (c.last.outgoing ? "You: " : "") + c.last.body;
			if (preview.length() > 30) preview = preview.substring(0, 30) + "...";
			p.sendSystemMessage(run(name + (c.unread > 0 ? " (" + c.unread + ")" : ""), "messages " + name)
				.append(Component.literal("\u00a77" + preview + " \u00a78" + PhoneData.when(c.last.time))));
		}
		p.sendSystemMessage(type("New message", "text ").append(run("Back", "phone")));
	}

	static void thread(ServerPlayer p, UUID peer) {
		PhoneData data = PhoneData.get();
		String other = data.nameOf(peer);
		List<PhoneData.TextMessage> thread = data.thread(p.getUUID(), peer);
		PhoneService.tell(p, "\u00a7b===== " + other + " =====");
		for (int i = Math.max(0, thread.size() - 12); i < thread.size(); i++) {
			PhoneData.TextMessage m = thread.get(i);
			PhoneService.tell(p, "\u00a78" + PhoneData.when(m.time) + " " + (m.outgoing ? "\u00a7bYou" : "\u00a7e" + m.fromName) + "\u00a77: \u00a7f" + m.body);
		}
		if (!thread.isEmpty() && thread.get(thread.size() - 1).outgoing) {
			boolean online = PhoneService.online(PhoneService.server(p), peer) != null;
			PhoneService.tell(p, "\u00a78" + (data.peerHasRead(p.getUUID(), peer) ? "Read" : online ? "Delivered" : "Sent"));
		}
		data.markRead(p.getUUID(), peer);
		MutableComponent buttons = type("Reply", "text " + other + " ").append(run("Call", "call " + other))
			.append(run("Send my location", "phone share " + other));
		if (GpsService.pinFrom(p, peer) != null) buttons.append(run("Directions", "gps pin " + other));
		p.sendSystemMessage(buttons.append(run("Back", "messages")));
	}

	static void gps(ServerPlayer p) {
		PhoneService.tell(p, "\u00a7b===== GPS =====");
		PhoneService.tell(p, "\u00a7eYou are at \u00a7f" + PhoneService.coords(p) + " \u00a77facing \u00a7f" + PhoneService.compass(p));
		List<GpsService.Dest> list = GpsService.destinations(p);
		for (GpsService.Dest d : list) {
			String command;
			if (d.follow != null) command = "gps to " + PhoneData.get().nameOf(d.follow);
			else if (d.label.endsWith("'s pin")) command = "gps pin " + d.label.substring(0, d.label.length() - 6);
			else command = "gps place " + d.label;
			p.sendSystemMessage(run("Go to " + d.label, command));
		}
		if (list.isEmpty()) PhoneService.tell(p, "\u00a77Save a spot or get a location from a friend to see it here.");
		MutableComponent buttons = type("Coordinates", "gps coords ").append(type("Save this spot", "gps save "))
			.append(type("Share live", "gps live ")).append(run("Stop sharing", "gps unshare"));
		if (GpsService.isNavigating(p)) buttons.append(run("Stop navigation", "gps stop"));
		p.sendSystemMessage(buttons.append(run("Back", "phone")));
	}
}
