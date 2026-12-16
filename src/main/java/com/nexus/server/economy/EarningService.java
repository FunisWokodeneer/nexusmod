package com.nexus.server.economy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nexus.server.NexusServer;
import com.nexus.server.phone.PhoneService;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Earning money by playing: mining, harvesting crops and fighting monsters pay small rewards.
 * Each player can earn at most DAILY_CAP per day this way, so nobody can print unlimited money
 * (for example by placing and re-breaking blocks). Money from other players is not limited.
 * Creative-mode players earn nothing.
 */
public class EarningService {
	/** Most a player can earn per day from activities (the day changes at midnight Pacific time). */
	public static final double DAILY_CAP = 150.0;

	private static final ZoneId ZONE = ZoneId.of("America/Los_Angeles");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static class DayRecord {
		public String day;
		public double earned;
	}

	private static Map<String, DayRecord> records = new HashMap<>();
	private static final Set<UUID> capNotified = new HashSet<>();

	// ---------- rewards ----------

	/** How much breaking this block pays (0 = nothing). */
	public static double rewardFor(BlockState state) {
		Block b = state.getBlock();

		if (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE) return 0.5;
		if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE
			|| b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE) return 1.0;
		if (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE
			|| b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE) return 1.5;
		if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE) return 2.0;
		if (b == Blocks.NETHER_QUARTZ_ORE) return 1.0;
		if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE
			|| b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) return 8.0;
		if (b == Blocks.ANCIENT_DEBRIS) return 12.0;

		if (b == Blocks.STONE || b == Blocks.DEEPSLATE || b == Blocks.ANDESITE
			|| b == Blocks.DIORITE || b == Blocks.GRANITE) return 0.05;

		if (b instanceof CropBlock crop && crop.isMaxAge(state)) return 0.5;

		return 0;
	}

	public static final double MONSTER_KILL_REWARD = 2.0;

	// ---------- events ----------

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (player instanceof ServerPlayer sp && !sp.isCreative()) {
				double reward = rewardFor(state);
				if (reward > 0) {
					award(sp, reward);
				}
			}
		});

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed, source) -> {
			if (killer instanceof ServerPlayer sp && !sp.isCreative() && killed instanceof Monster) {
				award(sp, MONSTER_KILL_REWARD);
			}
		});
	}

	// ---------- daily cap ----------

	private static String today() {
		return LocalDate.now(ZONE).toString();
	}

	private static DayRecord recordFor(UUID id) {
		DayRecord r = records.computeIfAbsent(id.toString(), k -> new DayRecord());
		String today = today();
		if (!today.equals(r.day)) {
			r.day = today;
			r.earned = 0;
			capNotified.remove(id);
		}
		return r;
	}

	public static double earnedToday(UUID id) {
		return recordFor(id).earned;
	}

	/** Pays the player, up to what's left of today's cap. */
	public static void award(ServerPlayer p, double amount) {
		DayRecord r = recordFor(p.getUUID());
		double left = DAILY_CAP - r.earned;
		if (left <= 0) {
			if (capNotified.add(p.getUUID())) {
				PhoneService.tell(p, "§eYou've reached today's earning limit of $" + (int) DAILY_CAP
					+ ". Come back tomorrow, or earn from other players!");
			}
			return;
		}
		double paid = Math.min(amount, left);
		r.earned += paid;
		EconomySystem.getInstance().addFunds(p.getUUID(), paid);
		PhoneService.overlay(p, String.format("§a+$%.2f §7(today: $%.0f / $%.0f)", paid, r.earned, DAILY_CAP));
	}

	// ---------- saving ----------

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("earnings.json");
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Map<String, DayRecord> loaded = GSON.fromJson(reader, new TypeToken<Map<String, DayRecord>>() {}.getType());
			if (loaded != null) {
				records = loaded;
			}
		} catch (Exception e) {
			NexusServer.LOGGER.error("Could not load earnings.json (file left untouched)", e);
		}
	}

	public static void save() {
		Path path = file();
		Path tmp = path.resolveSibling("earnings.json.tmp");
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(records, writer);
			}
			try {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save earnings.json", e);
		}
	}
}
