package com.nexus.server.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;

/**
 * Utility methods for Nexus Server.
 * Provides formatting, logging, and common operations.
 */
public class NexusUtils {

	/**
	 * Create a formatted server message with Nexus branding
	 */
	public static MutableComponent createServerMessage(String message) {
		return Component.literal("🌟 ").append(
			Component.literal("[Nexus] ").withStyle(ChatFormatting.LIGHT_PURPLE)
		).append(
			Component.literal(message).withStyle(ChatFormatting.WHITE)
		);
	}

	/**
	 * Create a success message
	 */
	public static MutableComponent createSuccessMessage(String message) {
		return Component.literal("✅ ").withStyle(ChatFormatting.GREEN)
			.append(Component.literal(message).withStyle(ChatFormatting.WHITE));
	}

	/**
	 * Create an error message
	 */
	public static MutableComponent createErrorMessage(String message) {
		return Component.literal("❌ ").withStyle(ChatFormatting.RED)
			.append(Component.literal(message).withStyle(ChatFormatting.WHITE));
	}

	/**
	 * Create an info message
	 */
	public static MutableComponent createInfoMessage(String message) {
		return Component.literal("ℹ️ ").withStyle(ChatFormatting.AQUA)
			.append(Component.literal(message).withStyle(ChatFormatting.WHITE));
	}

	/**
	 * Create a fun event announcement
	 */
	public static MutableComponent createEventAnnouncement(String eventName, String description) {
		return Component.literal("🎪 ").withStyle(ChatFormatting.GOLD)
			.append(Component.literal(eventName + ": ").withStyle(ChatFormatting.YELLOW))
			.append(Component.literal(description).withStyle(ChatFormatting.WHITE));
	}

	/**
	 * Create a progress bar display
	 */
	public static String createProgressBar(int current, int max, int barLength) {
		int filled = (int) ((double) current / max * barLength);
		int empty = barLength - filled;

		StringBuilder bar = new StringBuilder("[");
		for (int i = 0; i < filled; i++) {
			bar.append("█");
		}
		for (int i = 0; i < empty; i++) {
			bar.append("░");
		}
		bar.append("]");

		return bar.toString();
	}

	/**
	 * Calculate time remaining in a human-readable format
	 */
	public static String formatTime(int ticks) {
		// 1 Minecraft day = 20 minutes = 24000 ticks
		int days = ticks / 24000;
		int hours = (ticks % 24000) / 1000;
		int minutes = (ticks % 1000) / 50;

		if (days > 0) {
			return days + "d " + hours + "h";
		} else if (hours > 0) {
			return hours + "h " + minutes + "m";
		} else {
			return minutes + "m";
		}
	}

	/**
	 * Parse player input for command arguments
	 */
	public static String[] parseArguments(String input) {
		return input.trim().split("\\s+");
	}

	/**
	 * Check if a string is a valid integer
	 */
	public static boolean isValidInteger(String str) {
		try {
			Integer.parseInt(str);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
