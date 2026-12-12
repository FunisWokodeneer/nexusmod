package com.nexus.server.phone;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks phone calls between players (ringing and active).
 * A player can only be in one call at a time.
 */
public class CallManager {
	private static final CallManager INSTANCE = new CallManager();

	/** 30 seconds of ringing before a call is missed */
	public static final int RING_TIMEOUT_TICKS = 20 * 30;

	public static CallManager get() {
		return INSTANCE;
	}

	public static class Call {
		public final UUID caller;
		public final UUID callee;
		public boolean active;
		public int ringTicks;

		Call(UUID caller, UUID callee, boolean active) {
			this.caller = caller;
			this.callee = callee;
			this.active = active;
		}
	}

	private final Map<UUID, Call> calls = new HashMap<>();

	public boolean isBusy(UUID id) {
		return calls.containsKey(id);
	}

	public Call getCall(UUID id) {
		return calls.get(id);
	}

	public UUID other(Call call, UUID me) {
		return call.caller.equals(me) ? call.callee : call.caller;
	}

	public void startRinging(UUID caller, UUID callee) {
		Call c = new Call(caller, callee, false);
		calls.put(caller, c);
		calls.put(callee, c);
	}

	/** Connect two players straight away (used when an officer accepts a 911 call). */
	public void connect(UUID a, UUID b) {
		Call c = new Call(a, b, true);
		calls.put(a, c);
		calls.put(b, c);
	}

	/** Ends the call this player is in and returns it (or null). */
	public Call end(UUID id) {
		Call c = calls.get(id);
		if (c != null) {
			calls.remove(c.caller);
			calls.remove(c.callee);
		}
		return c;
	}

	/** Called every server tick: rings phones and times out unanswered calls. */
	public void tick(MinecraftServer server) {
		if (calls.isEmpty()) {
			return;
		}
		for (Call c : new HashSet<>(calls.values())) {
			if (c.active) {
				continue;
			}
			c.ringTicks++;

			ServerPlayer caller = PhoneService.online(server, c.caller);
			ServerPlayer callee = PhoneService.online(server, c.callee);

			if (caller == null || callee == null) {
				end(c.caller);
				if (caller != null) PhoneService.tell(caller, "§cThe call dropped.");
				if (callee != null) PhoneService.tell(callee, "§cThe call dropped.");
				continue;
			}

			if (c.ringTicks >= RING_TIMEOUT_TICKS) {
				end(c.caller);
				String callerName = caller.getName().getString();
				PhoneData.get().addText(c.callee, c.caller, callerName, "Missed call");
				PhoneService.tell(caller, "§7No answer from §f" + callee.getName().getString() + "§7.");
				PhoneService.tell(callee, "§7Missed call from §f" + callerName + "§7.");
			} else if (c.ringTicks % 60 == 0) {
				PhoneService.ping(callee, SoundEvents.BELL_BLOCK);
				PhoneService.overlay(callee, "§eIncoming call from §f" + caller.getName().getString() + " §7(/answer)");
			}
		}
	}

	/** Called when a player leaves the server. */
	public void handleDisconnect(UUID id, MinecraftServer server) {
		Call c = end(id);
		if (c == null) {
			return;
		}
		ServerPlayer other = PhoneService.online(server, other(c, id));
		if (other != null) {
			PhoneService.tell(other, "§e" + PhoneData.get().nameOf(id) + " disconnected. The call ended.");
		}
	}
}
