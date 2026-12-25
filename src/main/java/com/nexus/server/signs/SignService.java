package com.nexus.server.signs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nexus.server.NexusServer;
import com.nexus.server.phone.PhoneService;
import com.nexus.server.phone.PhoneUI;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * Sign tags. Write [open], [bank] or [business] on the first line of a sign's front
 * (name on the second line), then right-click it with honeycomb to activate and lock it.
 */
public class SignService {
	private static final class Tag {
		String type;
		String owner;
		String ownerName;
		String title;
		boolean open;
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Map<String, Tag> tags = new HashMap<>();
	// Stays false if the file exists but cannot be read, so it is never overwritten
	private static boolean canSave = true;

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("signs.json");
	}

	public static void load() {
		tags = new HashMap<>();
		canSave = true;
		if (!Files.exists(file())) {
			return;
		}
		try {
			Map<String, Tag> read = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8),
				new TypeToken<HashMap<String, Tag>>() { }.getType());
			if (read != null) {
				tags = read;
			}
		} catch (Exception e) {
			canSave = false;
			NexusServer.LOGGER.error("Could not read signs.json; it will not be overwritten", e);
		}
	}

	private static void save() {
		if (!canSave) {
			return;
		}
		try {
			Files.createDirectories(file().getParent());
			Path tmp = file().resolveSibling("signs.json.tmp");
			Files.writeString(tmp, GSON.toJson(tags), StandardCharsets.UTF_8);
			Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save signs.json", e);
		}
	}

	private static String key(Level level, BlockPos pos) {
		return level.dimension().toString() + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
	}

	private static String line(SignBlockEntity sign, int i) {
		int n = 0;
		for (Component c : sign.getText(SignTextSlot.FRONT).getMessages(false)) {
			if (n++ == i) {
				return c.getString().trim();
			}
		}
		return "";
	}

	/** True if the sign in the world is still the one that was activated. */
	private static boolean matches(SignBlockEntity sign, Tag tag) {
		if (!sign.isWaxed()) {
			return false;
		}
		String shown = line(sign, 1);
		return switch (tag.type) {
			case "open" -> shown.equals("OPEN") || shown.equals("CLOSED");
			case "bank" -> shown.equals("BANK");
			default -> shown.equals(tag.title);
		};
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.isClientSide() || hand != InteractionHand.MAIN_HAND
					|| !(player instanceof ServerPlayer p) || p.isSpectator()) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) {
				return InteractionResult.PASS;
			}
			String key = key(level, pos);
			Tag tag = tags.get(key);
			if (tag != null && !matches(sign, tag)) {
				tags.remove(key);
				save();
				tag = null;
			}
			if (tag != null) {
				use(p, level, pos, sign, tag);
				return InteractionResult.SUCCESS;
			}
			return activate(p, level, pos, sign, key, p.getItemInHand(hand));
		});

		// Only the owner or an admin can break an activated sign
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
			if (!(blockEntity instanceof SignBlockEntity sign) || !(player instanceof ServerPlayer p)) {
				return true;
			}
			String key = key(world, pos);
			Tag tag = tags.get(key);
			if (tag == null) {
				return true;
			}
			if (matches(sign, tag) && !canManage(p, tag)) {
				PhoneService.tell(p, "\u00a7cThat sign belongs to " + tag.ownerName + ".");
				return false;
			}
			tags.remove(key);
			save();
			return true;
		});
	}

	private static boolean canManage(ServerPlayer p, Tag tag) {
		return p.getUUID().toString().equals(tag.owner) || PhoneService.isAdmin(p);
	}

	private static InteractionResult activate(ServerPlayer p, Level level, BlockPos pos, SignBlockEntity sign,
			String key, ItemStack held) {
		if (sign.isWaxed()) {
			return InteractionResult.PASS;
		}
		String type = switch (line(sign, 0).toLowerCase()) {
			case "[open]" -> "open";
			case "[bank]" -> "bank";
			case "[business]" -> "business";
			default -> null;
		};
		if (type == null) {
			return InteractionResult.PASS;
		}
		if (held.getItem() != Items.HONEYCOMB) {
			PhoneService.tell(p, "\u00a77Right-click with honeycomb to activate this sign.");
			return InteractionResult.PASS;
		}
		if (type.equals("bank") && !PhoneService.isAdmin(p)) {
			PhoneService.tell(p, "\u00a7cOnly admins can set up bank signs.");
			return InteractionResult.SUCCESS;
		}
		String title = line(sign, 1);
		if (type.equals("business") && title.isEmpty()) {
			PhoneService.tell(p, "\u00a7cWrite the business name on the second line first.");
			return InteractionResult.SUCCESS;
		}
		Tag tag = new Tag();
		tag.type = type;
		tag.owner = p.getUUID().toString();
		tag.ownerName = p.getName().getString();
		tag.title = title;
		tags.put(key, tag);
		save();
		held.consume(1, p);
		sign.setWaxed(true);
		paint(level, pos, sign, tag);
		PhoneService.tell(p, "\u00a7aSign activated." + (type.equals("open") ? " Right-click it to switch open or closed." : ""));
		return InteractionResult.SUCCESS;
	}

	private static void use(ServerPlayer p, Level level, BlockPos pos, SignBlockEntity sign, Tag tag) {
		switch (tag.type) {
			case "bank" -> PhoneUI.openApp(p, "banking");
			case "open" -> {
				if (canManage(p, tag)) {
					tag.open = !tag.open;
					save();
					paint(level, pos, sign, tag);
				} else {
					PhoneService.tell(p, tag.ownerName + (tag.open ? "'s place is \u00a7aopen\u00a7r." : "'s place is \u00a7cclosed\u00a7r."));
				}
			}
			default -> {
				PhoneService.tell(p, "\u00a7e" + tag.title + " \u00a77owned by \u00a7f" + tag.ownerName);
				PhoneService.tell(p, "\u00a77Pay with: /economy pay " + tag.ownerName + " <amount>");
			}
		}
	}

	/** Rewrites the front of the sign in glowing colour. */
	private static void paint(Level level, BlockPos pos, SignBlockEntity sign, Tag tag) {
		String middle;
		String bottom = tag.title;
		DyeColor colour;
		switch (tag.type) {
			case "open" -> {
				middle = tag.open ? "OPEN" : "CLOSED";
				colour = tag.open ? DyeColor.LIME : DyeColor.RED;
			}
			case "bank" -> {
				middle = "BANK";
				bottom = "Right-click";
				colour = DyeColor.LIGHT_BLUE;
			}
			default -> {
				middle = tag.title;
				bottom = tag.ownerName;
				colour = DyeColor.YELLOW;
			}
		}
		SignText.Mutable lines = sign.getText(SignTextSlot.FRONT).asMutable();
		lines.setLine(0, Component.empty());
		lines.setLine(1, Component.literal(middle).withStyle(ChatFormatting.BOLD));
		lines.setLine(2, Component.literal(bottom));
		lines.setLine(3, Component.empty());
		sign.setText(lines.asImmutable().withColor(colour).withGlowingText(true), SignTextSlot.FRONT);
		sign.setChanged();
		BlockState state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, 3);
	}
}
