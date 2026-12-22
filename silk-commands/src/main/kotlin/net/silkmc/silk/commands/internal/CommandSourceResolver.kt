package net.silkmc.silk.commands.internal

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.ParseContext
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionSetSupplier
import net.silkmc.silk.commands.mixin.ServerPlayerSuggestionContextAccessor
import net.silkmc.silk.core.Silk
import net.silkmc.silk.core.annotations.InternalSilkApi

/**
 * Implemented by [ParseContext.Simple] (via mixin), allows attaching the
 * [CommandSourceStack] the parse context has been created for.
 */
@InternalSilkApi
interface ParseContextSourceHolder {
    @Suppress("FunctionName")
    fun `silk$getSource`(): CommandSourceStack?

    @Suppress("FunctionName")
    fun `silk$setSource`(source: CommandSourceStack?)
}

/**
 * Since Minecraft 26.4, requirements and suggestions of command nodes are no
 * longer evaluated against the actual command source. Depending on the
 * situation, they receive a [ParseContext] (while parsing), a [SuggestionContext]
 * (while suggesting) or just a [PermissionSetSupplier] (while sending the command
 * tree to the client).
 *
 * This object resolves the actual source silk commands are written against
 * from such a context.
 */
@InternalSilkApi
object CommandSourceResolver {

    class Resolved(
        val source: Any,
        /**
         * True if the source is not the real source of the command, but an
         * approximation (the server source with the permissions of the context).
         */
        val isFallback: Boolean,
    )

    /**
     * Attaches the given [source] to the given parse [context].
     */
    fun attach(context: Any?, source: CommandSourceStack) {
        when (context) {
            is ParseContextSourceHolder -> context.`silk$setSource`(source)
            // other mods (e.g. Fabric API) might wrap the vanilla parse context
            is Record -> forEachWrappedContext(context) { attach(it, source) }
        }
    }

    fun resolve(context: Any): Resolved? {
        return when (context) {
            is CommandSourceStack -> Resolved(context, false)
            is ServerPlayer -> Resolved(context.createCommandSourceStack(), false)
            is ServerPlayerSuggestionContextAccessor -> Resolved(context.`silk$getServerPlayer`().createCommandSourceStack(), false)
            is ParseContextSourceHolder -> context.`silk$getSource`()?.let { Resolved(it, false) } ?: fallback(context)
            // on the client, the source of client commands is the suggestion context
            is SuggestionContext -> Resolved(context, false)
            else -> {
                if (context is Record) {
                    forEachWrappedContext(context) { wrapped ->
                        val resolved = resolve(wrapped)
                        if (resolved != null && !resolved.isFallback) return resolved
                    }
                }
                fallback(context)
            }
        }
    }

    private fun fallback(context: Any): Resolved? {
        val permissions = (context as? PermissionSetSupplier)?.permissions() ?: return null
        val server = Silk.server ?: return null
        return Resolved(server.createCommandSourceStack()?.withPermission(permissions) ?: return null, true)
    }

    private inline fun forEachWrappedContext(record: Record, block: (ParseContext) -> Unit) {
        val components = record.javaClass.recordComponents ?: return
        for (component in components) {
            if (!ParseContext::class.java.isAssignableFrom(component.type)) continue
            val wrapped = runCatching { component.accessor.invoke(record) }.getOrNull() as? ParseContext ?: continue
            block(wrapped)
        }
    }
}
