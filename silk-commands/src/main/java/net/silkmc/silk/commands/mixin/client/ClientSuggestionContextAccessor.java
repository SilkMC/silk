package net.silkmc.silk.commands.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientSuggestionContext.class)
public interface ClientSuggestionContextAccessor {

    @Accessor("connection")
    ClientPacketListener silk$getConnection();

    @Accessor("minecraft")
    Minecraft silk$getMinecraft();
}
