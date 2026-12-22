package net.silkmc.silk.commands.internal

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.server.MinecraftServer
import net.silkmc.silk.core.annotations.InternalSilkApi
import java.util.concurrent.CompletableFuture

/**
 * Wraps the suggestion logic of a silk command node.
 *
 * Since 26.4, suggestion providers have to be [net.minecraft.commands.suggestions.CustomSuggestion]s.
 * This one is computed on the server (the client asks the server for it)
 * and resolves the actual source (see [CommandSourceResolver]) before
 * calling the [block].
 *
 * For client commands, the block is called on the client directly.
 */
@InternalSilkApi
class SilkSuggestion<S>(
    private val block: (context: CommandContext<S>, builder: SuggestionsBuilder) -> CompletableFuture<Suggestions>,
) : ServerOnlyCustomSuggestion {

    override fun generate(
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> {
        val resolved = CommandSourceResolver.resolve(context.source) ?: return builder.buildFuture()
        @Suppress("UNCHECKED_CAST")
        val sourceContext = (context as CommandContext<Any>).copyFor(resolved.source) as CommandContext<S>
        return block(sourceContext, builder)
    }

    override fun generate(
        server: MinecraftServer,
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> = generate(context, builder)
}
