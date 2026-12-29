package net.silkmc.silk.commands.internal

import com.mojang.brigadier.builder.LiteralArgumentBuilder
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

        val source = CommandSourceResolver.resolve(permissionContext) ?: return false
        return sourceChecks.all { it.test(source) }
    }

    fun <T> cast(): SilkCommandRequirement<T> {
        @Suppress("UNCHECKED_CAST")
        return this as SilkCommandRequirement<T>
    }

    companion object {
        private val defaultRequirement: Predicate<*> = LiteralArgumentBuilder.literal<Any>("default").requirement

        private fun <S> from(existing: Predicate<S>?): SilkCommandRequirement<S> {
            @Suppress("UNCHECKED_CAST")
            return when {
                existing == null || existing === defaultRequirement -> SilkCommandRequirement(emptyList(), emptyList())
                existing is SilkCommandRequirement<*> -> existing.cast()
                existing is PermissionProviderCheck<*> -> SilkCommandRequirement(
                    listOf(Predicate { existing.test(it) }), emptyList()
                )
                // a custom requirement, e.g. set via the brigadier builder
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
