package net.silkmc.silk.commands.internal

import net.minecraft.server.permissions.PermissionProviderCheck
import net.minecraft.server.permissions.PermissionSetSupplier
import net.silkmc.silk.core.annotations.InternalSilkApi
import java.util.function.Predicate

/**
 * The requirement of a silk command node.
 *
 * Minecraft only accepts [PermissionProviderCheck] as a node requirement since 26.4,
 * silk teaches it to accept this requirement as well (see `MixinCommandBox`).
 *
 * @param contextChecks checks which only need the permissions of the context
 * @param sourceChecks checks which need the actual command source
 */
@InternalSilkApi
class SilkCommandRequirement<S> private constructor(
    private val contextChecks: List<Predicate<PermissionSetSupplier>>,
    private val sourceChecks: List<Predicate<Any>>,
) : Predicate<S> {

    override fun test(context: S): Boolean {
        val permissionContext = context as? PermissionSetSupplier ?: return false
        if (!contextChecks.all { it.test(permissionContext) }) return false
        if (sourceChecks.isEmpty()) return true

        val resolved = CommandSourceResolver.resolve(permissionContext) ?: return false
        return if (resolved.isFallback) {
            // the source is only an approximation, the checks might not expect it
            try {
                sourceChecks.all { it.test(resolved.source) }
            } catch (_: Exception) {
                false
            }
        } else {
            sourceChecks.all { it.test(resolved.source) }
        }
    }

    fun <T> cast(): SilkCommandRequirement<T> {
        @Suppress("UNCHECKED_CAST")
        return this as SilkCommandRequirement<T>
    }

    companion object {
        private fun <S> from(existing: Predicate<S>?): SilkCommandRequirement<S> {
            @Suppress("UNCHECKED_CAST")
            return when (existing) {
                null -> SilkCommandRequirement(emptyList(), emptyList())
                is SilkCommandRequirement<*> -> existing.cast()
                is PermissionProviderCheck<*> -> SilkCommandRequirement(
                    listOf(Predicate { existing.test(it) }), emptyList()
                )
                // e.g. the default requirement of brigadier, or a custom one
                else -> SilkCommandRequirement(emptyList(), listOf(existing as Predicate<Any>))
            }
        }

        /**
         * Combines the [existing] requirement with a check which only needs
         * the permissions of the context.
         */
        fun <S> withContextCheck(existing: Predicate<S>?, check: (PermissionSetSupplier) -> Boolean): SilkCommandRequirement<S> {
            val base = from(existing)
            return SilkCommandRequirement(base.contextChecks + Predicate(check), base.sourceChecks)
        }

        /**
         * Combines the [existing] requirement with a check which needs the actual source.
         */
        fun <S> withSourceCheck(existing: Predicate<S>?, check: (S) -> Boolean): SilkCommandRequirement<S> {
            val base = from(existing)
            @Suppress("UNCHECKED_CAST")
            return SilkCommandRequirement(base.contextChecks, base.sourceChecks + Predicate { check(it as S) })
        }
    }
}
