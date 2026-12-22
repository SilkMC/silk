package net.silkmc.silk.commands.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.silkmc.silk.commands.event.CommandEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class MixinCommands {

    /**
     * Commands no longer keeps a dispatcher. Since 26.4 the full tree is
     * built once and converted into a parse box and a suggestion box, so the
     * silk commands have to be registered while the vanilla tree is built.
     */
    @Inject(
        method = "registerVanillaCommands",
        at = @At("TAIL")
    )
    private static void onRegister(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext commandBuildContext, CallbackInfo ci) {
        CommandEvents.INSTANCE.getRegister().invoke(new CommandEvents.RegisterEvent(dispatcher, commandBuildContext, commandSelection));
    }
}
