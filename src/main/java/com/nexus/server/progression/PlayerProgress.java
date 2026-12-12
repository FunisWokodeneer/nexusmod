package com.nexus.server.progression;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks player progression and achievements in Nexus Server.
 * Manages player levels, unlocked content, and playstyle bonuses.
 */
public class PlayerProgress {
	private final UUID playerId;
	private int experienceLevel = 0;
	private int totalExperience = 0;
	private final Map<String, Boolean> unlockedMilestones = new HashMap<>();
	private final Map<String, Integer> progressionStats = new HashMap<>();
	private String currentPlaystyle = null; // Explorer, Builder, Fighter, Collector

	public PlayerProgress(UUID playerId) {
		this.playerId = playerId;
	}

	public void addExperience(int amount) {
		this.totalExperience += amount;
		updateLevel();
	}

	private void updateLevel() {
		// Experience progression: 100 XP per level
		this.experienceLevel = this.totalExperience / 100;
	}

	public void unlockMilestone(String milestoneName) {
		this.unlockedMilestones.put(milestoneName, true);
	}

	public boolean isMilestoneUnlocked(String milestoneName) {
		return this.unlockedMilestones.getOrDefault(milestoneName, false);
	}

	public int getExperienceLevel() {
		return this.experienceLevel;
	}

	public int getTotalExperience() {
		return this.totalExperience;
	}

	public UUID getPlayerId() {
		return this.playerId;
	}

	public void incrementStat(String statName) {
		this.progressionStats.put(statName, this.progressionStats.getOrDefault(statName, 0) + 1);
	}

	public int getStat(String statName) {
		return this.progressionStats.getOrDefault(statName, 0);
	}

	public void setPlaystyle(String playstyle) {
		this.currentPlaystyle = playstyle;
	}

	public String getPlaystyle() {
		return this.currentPlaystyle;
	}
}
