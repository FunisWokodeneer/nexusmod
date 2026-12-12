package com.nexus.server.features;

import java.util.ArrayList;
import java.util.List;

/**
 * Community Goals System - Shared objectives that drive collective gameplay.
 * When the community completes goals, all players receive rewards and unlock new content.
 */
public class CommunityGoals {
	public static class Goal {
		public final String id;
		public final String name;
		public final String emoji;
		public final String description;
		public final int targetProgress;
		private int currentProgress = 0;
		private boolean completed = false;
		private final List<String> rewards = new ArrayList<>();

		public Goal(String id, String name, String emoji, String description, int targetProgress) {
			this.id = id;
			this.name = name;
			this.emoji = emoji;
			this.description = description;
			this.targetProgress = targetProgress;
		}

		public void addReward(String reward) {
			this.rewards.add(reward);
		}

		public void incrementProgress(int amount) {
			this.currentProgress += amount;
			if (this.currentProgress >= this.targetProgress) {
				this.completed = true;
			}
		}

		public boolean isCompleted() {
			return this.completed;
		}

		public int getProgress() {
			return this.currentProgress;
		}

		public double getCompletionPercentage() {
			return (double) this.currentProgress / this.targetProgress * 100.0;
		}

		public List<String> getRewards() {
			return new ArrayList<>(this.rewards);
		}

		public String getProgressBar() {
			int barLength = 20;
			int filled = (int) (getCompletionPercentage() / 100.0 * barLength);
			StringBuilder bar = new StringBuilder("[");
			for (int i = 0; i < filled; i++) bar.append("█");
			for (int i = filled; i < barLength; i++) bar.append("░");
			bar.append("]");
			return bar.toString();
		}
	}

	private static final List<Goal> activeGoals = new ArrayList<>();

	static {
		// Add some fun default goals
		Goal goal1 = new Goal("build_city", "Build the Community City", "🏙️", 
			"Collectively build 5000 blocks in the city zone", 5000);
		goal1.addReward("Special building material pack");
		goal1.addReward("Builder's title unlock");
		activeGoals.add(goal1);

		Goal goal2 = new Goal("explore_world", "Explore the Vast World", "🗺️", 
			"Discover 20 different biomes", 20);
		goal2.addReward("Explorer's compass");
		goal2.addReward("Fast travel unlock");
		activeGoals.add(goal2);

		Goal goal3 = new Goal("defeat_mobs", "Conquer the Mobs", "⚔️", 
			"Defeat 500 mobs collectively", 500);
		goal3.addReward("Warrior title");
		goal3.addReward("Special armor");
		activeGoals.add(goal3);
	}

	public static Goal createGoal(String id, String name, String emoji, String description, int targetProgress) {
		Goal goal = new Goal(id, name, emoji, description, targetProgress);
		activeGoals.add(goal);
		return goal;
	}

	public static Goal getGoal(String id) {
		return activeGoals.stream()
			.filter(g -> g.id.equals(id))
			.findFirst()
			.orElse(null);
	}

	public static List<Goal> getActiveGoals() {
		return new ArrayList<>(activeGoals);
	}

	public static List<Goal> getCompletedGoals() {
		List<Goal> completed = new ArrayList<>();
		for (Goal goal : activeGoals) {
			if (goal.isCompleted()) {
				completed.add(goal);
			}
		}
		return completed;
	}
}
