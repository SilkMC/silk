package net.silkmc.silk.commands.internal

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.brigadier.tree.CommandNode
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.multiplayer.ClientSuggestionContext
import net.minecraft.client.player.LocalPlayer
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.SuggestionBox
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.network.chat.ComponentUtils
import net.silkmc.silk.commands.ClientCommandSourceStack
import net.silkmc.silk.commands.event.CommandEvents
import net.silkmc.silk.commands.mixin.CommandBoxAccessor
import net.silkmc.silk.commands.sendFailure
import net.silkmc.silk.core.annotations.InternalSilkApi
import net.silkmc.silk.core.logging.logWarning

@InternalSilkApi
@Environment(EnvType.CLIENT)
object ClientCommandHandler {
    private var currentDispatcher: CommandDispatcher<ClientCommandSourceStack>? = null

    fun refreshDispatcher(context: CommandBuildContext) {
        val dispatcher = CommandDispatcher<ClientCommandSourceStack>()
        currentDispatcher = dispatcher

        CommandEvents.registerClient.invoke(CommandEvents.RegisterClientEvent(dispatcher, context))
        dispatcher.findAmbiguities { _, child, sibling, inputs ->
            logWarning("Ambiguity between arguments ${dispatcher.getPath(child)} and ${dispatcher.getPath(sibling)} with inputs: $inputs");
        }
    }

    fun applyCommands(suggestionBox: SuggestionBox) {
        if (suggestionBox === SuggestionBox.EMPTY) return

        @Suppress("UNCHECKED_CAST")
        val dispatcher = (suggestionBox as CommandBoxAccessor<SuggestionContext>).`silk$getDispatcher`()
        currentDispatcher?.root?.children?.forEach {
            @Suppress("UNCHECKED_CAST")
            dispatcher.root.addChild(it as CommandNode<SuggestionContext>)
        }
    }

    fun executeCommand(command: String, player: LocalPlayer): Boolean {
        val dispatcher = currentDispatcher ?: return false
        val source = player.connection.suggestionsProvider as ClientSuggestionContext

        var handled = true
        CommandBoxAccessor.`silk$runWithParseContext`({
            try {
                dispatcher.execute(command, source)
            } catch (exc: CommandSyntaxException) {
                if (exc.type == CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand()) {
                    handled = false
                } else {
                    source.sendFailure(ComponentUtils.fromMessage(exc.rawMessage))
                }
            }
        }, source)
        return handled
    }
}
