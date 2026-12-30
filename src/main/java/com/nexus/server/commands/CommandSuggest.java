package com.nexus.server.commands;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;

import java.util.Collection;
import java.util.function.Supplier;

/** Tab-completion filled in by the server. 26.4 no longer allows plain Brigadier suggestion lambdas. */
public final class CommandSuggest {
	private CommandSuggest() {
	}

	public static SuggestionProvider<CommandSourceStack> of(Supplier<? extends Collection<String>> options) {
		return SuggestionProviders.serverOnly((server, ctx, builder) -> SuggestionContext.suggest(options.get(), builder));
	}
}
