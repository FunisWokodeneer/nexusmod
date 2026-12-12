package com.nexus.server.features;

import java.util.ArrayList;
import java.util.List;

/**
 * Community Events System - Fun, engaging events that bring everyone together.
 * Events can be competitions, challenges, or surprises.
 */
public class CommunityEvents {
	public enum EventType {
		TREASURE_HUNT("🗺️ Treasure Hunt", "Find hidden treasures scattered around the server"),
		BUILD_COMPETITION("🏗️ Build Battle", "Compete to build the best structure"),
		PVP_TOURNAMENT("⚔️ PvP Tournament", "Test your combat skills against friends"),
		MYSTERY_EVENT("❓ Mystery Event", "Something surprising is happening!"),
		SCAVENGER_HUNT("🔍 Scavenger Hunt", "Find specific items and bring them back"),
		SPEEDRUN_CHALLENGE("🏃 Speedrun Challenge", "Complete objectives as fast as possible");

		private final String displayName;
		private final String description;

		EventType(String displayName, String description) {
			this.displayName = displayName;
			this.description = description;
		}

		public String getDisplayName() {
			return this.displayName;
		}

		public String getDescription() {
			return this.description;
		}
	}

	public static class Event {
		public final String id;
		public final EventType type;
		public final String title;
		public final String description;
		public final int durationMinutes;
		public final List<String> rewards;

		public Event(String id, EventType type, String title, String description, int durationMinutes) {
			this.id = id;
			this.type = type;
			this.title = title;
			this.description = description;
			this.durationMinutes = durationMinutes;
			this.rewards = new ArrayList<>();
		}

		public void addReward(String reward) {
			this.rewards.add(reward);
		}
	}

	private static final List<Event> upcomingEvents = new ArrayList<>();
	private static Event currentEvent = null;

	public static Event createEvent(String id, EventType type, String title, String description, int durationMinutes) {
		Event event = new Event(id, type, title, description, durationMinutes);
		upcomingEvents.add(event);
		return event;
	}

	public static void startEvent(Event event) {
		currentEvent = event;
	}

	public static Event getCurrentEvent() {
		return currentEvent;
	}

	public static void endEvent() {
		currentEvent = null;
	}

	public static List<Event> getUpcomingEvents() {
		return new ArrayList<>(upcomingEvents);
	}

	public static boolean isEventActive() {
		return currentEvent != null;
	}
}
