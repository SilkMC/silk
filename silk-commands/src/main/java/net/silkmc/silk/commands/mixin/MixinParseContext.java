package net.silkmc.silk.commands.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import net.silkmc.silk.commands.internal.CommandSourceResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Remembers the source a parse context has been created for, so that
 * requirements of silk commands can be checked against it.
 */
@Mixin(ParseContext.class)
public interface MixinParseContext {

    @Inject(
        method = "of(Lnet/minecraft/commands/CommandSourceStack;)Lnet/minecraft/commands/ParseContext;",
        at = @At("RETURN")
    )
    private static void onOfSource(CommandSourceStack source, CallbackInfoReturnable<ParseContext> cir) {
        CommandSourceResolver.INSTANCE.attach(cir.getReturnValue(), source);
    }

    @Inject(
        method = "of(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/commands/ParseContext;",
        at = @At("RETURN")
    )
    private static void onOfPlayer(ServerPlayer player, CallbackInfoReturnable<ParseContext> cir) {
        CommandSourceResolver.INSTANCE.attach(cir.getReturnValue(), player.createCommandSourceStack());
    }
}
