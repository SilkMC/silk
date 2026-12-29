package net.silkmc.silk.commands.internal

import com.mojang.brigadier.arguments.*
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.arguments.*
import net.minecraft.commands.arguments.FloatArgument
import net.minecraft.commands.arguments.LongArgument
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.commands.arguments.blocks.BlockInput
import net.minecraft.commands.arguments.blocks.BlockStateArgument
import net.minecraft.commands.arguments.coordinates.BlockPosArgument
import net.minecraft.commands.arguments.coordinates.Coordinates
import net.minecraft.commands.arguments.item.ItemArgument
import net.minecraft.commands.arguments.item.ItemInput
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.scores.TeamColor
import java.util.*

object ArgumentTypeUtils {

    /**
     * Converts the given reified type [T] to an [ArgumentType].
     * Note that this function fails if there is no corresponding
     * [ArgumentType] mapped to [T].
     *
     * @param context the context which provides access to registries
     */
    @Suppress("UNUSED_PARAMETER")
    inline fun <reified T> fromReifiedType(context: CommandBuildContext): ArgumentType<T> {
        val type = when (T::class) {
            Boolean::class -> BooleanArgument.bool()
            Int::class -> IntegerArgument.integer()
            Long::class -> LongArgument.longArg()
            Float::class -> FloatArgument.floatArg()
            Double::class -> DoubleArgument.doubleArg()
            String::class -> StringArgument.string()

            UUID::class -> UuidArgument.uuid()

            Coordinates::class -> BlockPosArgument.blockPos()
            BlockInput::class -> BlockStateArgument.block()
            TeamColor::class -> TeamColorArgument.teamColor()
            Identifier::class -> IdentifierArgument.id()
            ItemInput::class -> ItemArgument.item()
            CompoundTag::class -> CompoundTagArgument.compoundTag()
            Tag::class -> NbtTagArgument.nbtTag()
            ParticleOptions::class -> ParticleArgument.particle()
            Component::class -> ComponentArgument.textComponent()
            GameProfileArgument.Result::class -> GameProfileArgument.gameProfile()

            // see ResourceArgument
            // Enchantment::class -> ItemEnchantmentArgument.enchantment()
            // MobEffect::class -> MobEffectArgument.effect()

            else -> throw IllegalArgumentException("The specified type '${T::class.qualifiedName}' does not have corresponding default argument type")
        }

        @Suppress("UNCHECKED_CAST")
        return type as ArgumentType<T>
    }

    fun <T> toSerializable(type: ArgumentType<T>): ArgumentType<T> {
        val converted: ArgumentType<*> = when (type) {
            is BoolArgumentType -> BooleanArgument.bool()
            is IntegerArgumentType -> IntegerArgument.integer(type.minimum, type.maximum)
            is LongArgumentType -> LongArgument.longArg(type.minimum, type.maximum)
            is FloatArgumentType -> FloatArgument.floatArg(type.minimum, type.maximum)
            is DoubleArgumentType -> DoubleArgument.doubleArg(type.minimum, type.maximum)
            is StringArgumentType -> when (type.type) {
                StringArgumentType.StringType.SINGLE_WORD -> StringArgument.word()
                StringArgumentType.StringType.GREEDY_PHRASE -> StringArgument.greedyString()
                else -> StringArgument.string()
            }
            else -> type
        }

        @Suppress("UNCHECKED_CAST")
        return converted as ArgumentType<T>
    }
}
