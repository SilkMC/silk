package net.silkmc.silk.commands

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.multiplayer.ClientSuggestionContext
import net.minecraft.client.player.LocalPlayer
import net.minecraft.commands.CommandSource
import net.minecraft.network.chat.Component
import net.minecraft.server.permissions.PermissionSet
import net.minecraft.server.permissions.PermissionSetSupplier

/**
 * The source of a client command. Client commands run locally, so this
 * source wraps the client instance and the current connection.
 */
class ClientCommandSourceStack(
    val minecraft: Minecraft,
    val connection: ClientPacketListener,
) : CommandSource, PermissionSetSupplier {

    override fun sendSystemMessage(message: Component) {
        minecraft.gui.hud.chat.addClientSystemMessage(message)
    }

    override fun acceptsSuccess(): Boolean = true

    override fun acceptsFailure(): Boolean = true

    override fun shouldInformAdmins(): Boolean = false

    override fun permissions(): PermissionSet =
        (connection.suggestionsProvider as? ClientSuggestionContext)?.permissions()
            ?: PermissionSet.NO_PERMISSIONS
}

val ClientCommandSourceStack.player: LocalPlayer
    get() = minecraft.player ?: error("Tried to access player while not in game")

val ClientCommandSourceStack.level: ClientLevel
    get() = Minecraft.getInstance().level ?: throw IllegalStateException("No client level loaded")

fun ClientCommandSourceStack.sendSuccess(message: Component) {
    sendSystemMessage(message)
}

fun ClientCommandSourceStack.sendFailure(message: Component) {
    sendSystemMessage(Component.empty().append(message).withStyle(ChatFormatting.RED))
}
