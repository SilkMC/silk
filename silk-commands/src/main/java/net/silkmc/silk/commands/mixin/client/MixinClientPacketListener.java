package net.silkmc.silk.commands.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.world.flag.FeatureFlags;
import net.silkmc.silk.commands.internal.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener {

    @Inject(
        method = "handleLogin",
        at = @At("RETURN")
    )
    private void onHandleLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
        final var context = CommandBuildContext.simple(FeatureFlags.DEFAULT_FLAGS);
        ClientCommandHandler.INSTANCE.refreshDispatcher(context);
        ClientCommandHandler.INSTANCE.applyCommands(((ClientPacketListener) (Object) this).commandSuggestions());
    }

    @Inject(
        method = "sendCommand",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onSendCommand(String command, CallbackInfo ci) {
        final var player = Minecraft.getInstance().player;
        if (player != null) {
            if (ClientCommandHandler.INSTANCE.executeCommand(command, player)) {
                ci.cancel();
            }
        }
    }
}
