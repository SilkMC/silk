package net.silkmc.silk.commands.mixin.client;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.silkmc.silk.commands.internal.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class MixinClientCommonPacketListenerImpl {

    @Shadow
    protected SuggestionBox commandSuggestions;

    /**
     * The server sent a new command tree, add the client commands to it,
     * so that they get suggestions and syntax highlighting in the chat.
     */
    @Inject(
        method = "handleCommands",
        at = @At("RETURN")
    )
    private void onHandleCommands(ClientboundCommandsPacket packet, CallbackInfo ci) {
        ClientCommandHandler.INSTANCE.applyCommands(commandSuggestions);
    }
}
