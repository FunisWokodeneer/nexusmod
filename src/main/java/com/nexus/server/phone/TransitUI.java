package com.nexus.server.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.nexus.server.transit.TransitService;
import net.minecraft.core.Holder;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.List;

/** The Trains screen: lines and, for admins, station and line setup. */
class TransitUI {

	private static JsonObject object(String... pairs) {
		JsonObject o = new JsonObject();
		for (int i = 0; i + 1 < pairs.length; i += 2) {
			o.addProperty(pairs[i], pairs[i + 1]);
		}
		return o;
	}

	private static void button(JsonArray buttons, String label, String command) {
		JsonObject action = command.contains("$(")
			? object("type", "minecraft:dynamic/run_command", "template", command)
			: object("type", "minecraft:run_command", "command", "/" + command);
		JsonObject o = object("label", label);
		o.add("action", action);
		buttons.add(o);
	}

	private static void picker(JsonArray inputs, String key, String label, List<String> names) {
		if (names.isEmpty()) {
			return;
		}
		JsonArray options = new JsonArray();
		for (String name : names) {
			options.add(object("id", name, "display", name));
		}
		JsonObject o = object("type", "minecraft:single_option", "key", key, "label", label);
		o.add("options", options);
		inputs.add(o);
	}

	static boolean show(ServerPlayer p) {
		JsonArray body = new JsonArray();
		JsonArray inputs = new JsonArray();
		JsonArray buttons = new JsonArray();
		List<String> lines = TransitService.lineNames();
		List<String> stations = TransitService.stationNames();
		if (lines.isEmpty()) {
			body.add(object("type", "minecraft:plain_message", "contents", "There are no train lines yet."));
		}
		for (String line : lines) {
			body.add(object("type", "minecraft:plain_message", "contents", TransitService.describe(line)));
		}
		button(buttons, "Refresh", "phone app trains");
		if (p.createCommandSourceStack().permissions().hasPermission(Permissions.COMMANDS_ADMIN)) {
			inputs.add(object("type", "minecraft:text", "key", "name", "label", "New name (one word)"));
			picker(inputs, "line", "Line", lines);
			picker(inputs, "station", "Station", stations);
			button(buttons, "Add station here", "station add $(name)");
			button(buttons, "Create line", "line create $(name)");
			if (!lines.isEmpty() && !stations.isEmpty()) button(buttons, "Add stop to line", "line addstop $(line) $(station)");
			if (!lines.isEmpty()) button(buttons, "Remove line", "line remove $(line)");
			if (!stations.isEmpty()) button(buttons, "Remove station", "station remove $(station)");
		}
		button(buttons, "Back", "phone");
		JsonObject o = object("type", "minecraft:multi_action", "title", "Trains");
		o.addProperty("pause", false);
		if (body.size() > 0) o.add("body", body);
		if (inputs.size() > 0) o.add("inputs", inputs);
		o.add("actions", buttons);
		o.add("exit_action", object("label", "Close"));
		Dialog dialog = Dialog.DIRECT_CODEC.parse(JsonOps.INSTANCE, o).result().orElse(null);
		if (dialog == null) {
			return false;
		}
		p.openDialog(Holder.direct(dialog));
		return true;
	}
}
